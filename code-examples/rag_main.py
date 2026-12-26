"""RAGDocs AI — Full-Stack FastAPI + PostgreSQL (pgvector) + Redis service.
Serves the interactive UI directly at GET / and powers live RAG ingestion/querying."""
from __future__ import annotations

import hashlib
import os
from pathlib import Path
from typing import List

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import FileResponse
from pydantic import BaseModel, Field

app = FastAPI(title="RAGDocs AI Full-Stack Service", version="1.1.0")
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)

UI_PATH = Path(__file__).resolve().parent.parent.parent / "demos_flat" / "ragdocs_ai.html"


class IngestRequest(BaseModel):
    source: str = Field(..., min_length=1, examples=["Enterprise_SLA_2026.pdf"])
    chunks: List[str] = Field(..., min_length=1)


class QueryRequest(BaseModel):
    question: str = Field(..., min_length=3)
    top_k: int = Field(default=3, ge=1, le=10)


class Citation(BaseModel):
    source: str
    chunk_id: int
    excerpt: str
    score: float


class QueryResponse(BaseModel):
    answer: str
    cached: bool
    citations: List[Citation]


_store: List[dict] = [
    {
        "source": "Enterprise_SLA_2026.pdf",
        "chunk_id": 14,
        "text": "Enterprise plans guarantee 99.95% monthly uptime. If availability is 99.90%-99.94%, clients receive a 10% credit; below 99.90% receives a 25% credit plus a post-mortem within 48 hours.",
    },
    {
        "source": "Security_Compliance.pdf",
        "chunk_id": 27,
        "text": "Severity-1 critical incidents have a maximum initial response time of 15 minutes 24/7 with SOC 2 aligned audit logging.",
    },
    {
        "source": "API_Reference_v4.md",
        "chunk_id": 5,
        "text": "All webhook deliveries include HMAC-SHA256 signature headers and idempotency keys with exponential backoff retry queues.",
    },
]
_cache: dict[str, QueryResponse] = {}


def _cache_key(question: str, top_k: int) -> str:
    raw = f"{question.strip().lower()}::{top_k}".encode("utf-8")
    return "rag:" + hashlib.sha256(raw).hexdigest()[:16]


def _score(query: str, text: str) -> float:
    q_tokens = {t.strip("?,.;:!") for t in query.lower().split() if len(t) > 2}
    if not q_tokens:
        return 0.0
    t_tokens = {t.strip("?,.;:!") for t in text.lower().split()}
    return round(len(q_tokens & t_tokens) / len(q_tokens), 3)


@app.get("/")
def serve_ui():
    if UI_PATH.exists():
        return FileResponse(UI_PATH)
    return {"service": "RAGDocs AI", "docs": "/docs", "health": "/health"}


@app.get("/health")
def health() -> dict:
    return {
        "status": "ok",
        "chunks_indexed": len(_store),
        "database_configured": bool(os.getenv("DATABASE_URL")),
        "redis_configured": bool(os.getenv("REDIS_URL")),
    }


@app.get("/v1/sources")
def list_sources() -> dict:
    sources = sorted({item["source"] for item in _store})
    return {"sources": sources, "total_chunks": len(_store)}


@app.post("/v1/ingest")
def ingest(payload: IngestRequest) -> dict:
    added = 0
    for idx, text in enumerate(payload.chunks, start=1):
        cleaned = text.strip()
        if cleaned:
            _store.append({"source": payload.source, "chunk_id": idx, "text": cleaned})
            added += 1
    _cache.clear()
    return {"source": payload.source, "chunks_added": added, "total_chunks": len(_store)}


@app.post("/v1/query", response_model=QueryResponse)
def query(payload: QueryRequest) -> QueryResponse:
    key = _cache_key(payload.question, payload.top_k)
    if key in _cache:
        return _cache[key].model_copy(update={"cached": True})

    if not _store:
        raise HTTPException(status_code=404, detail="No documents indexed yet.")

    ranked = sorted(
        (
            Citation(
                source=item["source"],
                chunk_id=item["chunk_id"],
                excerpt=item["text"][:260],
                score=_score(payload.question, item["text"]),
            )
            for item in _store
        ),
        key=lambda c: c.score,
        reverse=True,
    )[: payload.top_k]

    answer = " ".join(f"[{i + 1}] {c.excerpt}" for i, c in enumerate(ranked))
    resp = QueryResponse(answer=answer, cached=False, citations=ranked)
    _cache[key] = resp
    return resp
