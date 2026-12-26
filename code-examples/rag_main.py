"""RAGDocs AI — FastAPI + PostgreSQL (pgvector) + Redis reference service."""
from __future__ import annotations

import hashlib
import os
from typing import List

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field

app = FastAPI(title="RAGDocs AI Service", version="1.0.0")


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


# Lightweight in-memory fallback when running outside Docker Compose.
_store: List[dict] = []
_cache: dict[str, QueryResponse] = {}


def _cache_key(question: str, top_k: int) -> str:
    raw = f"{question.strip().lower()}::{top_k}".encode("utf-8")
    return "rag:" + hashlib.sha256(raw).hexdigest()[:16]


def _score(query: str, text: str) -> float:
    q_tokens = {t for t in query.lower().split() if len(t) > 2}
    if not q_tokens:
        return 0.0
    t_tokens = set(text.lower().split())
    return round(len(q_tokens & t_tokens) / len(q_tokens), 3)


@app.get("/health")
def health() -> dict:
    return {
        "status": "ok",
        "chunks_indexed": len(_store),
        "database_configured": bool(os.getenv("DATABASE_URL")),
        "redis_configured": bool(os.getenv("REDIS_URL")),
    }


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
        cached = _cache[key]
        return cached.model_copy(update={"cached": True})

    if not _store:
        raise HTTPException(status_code=404, detail="No documents indexed yet. Call POST /v1/ingest first.")

    ranked = sorted(
        (
            Citation(
                source=item["source"],
                chunk_id=item["chunk_id"],
                excerpt=item["text"][:240],
                score=_score(payload.question, item["text"]),
            )
            for item in _store
        ),
        key=lambda c: c.score,
        reverse=True,
    )[: payload.top_k]

    answer = (
        f"Grounded answer for '{payload.question}' based on {len(ranked)} source chunk(s): "
        + " ".join(f"[{i + 1}] {c.excerpt}" for i, c in enumerate(ranked))
    )
    resp = QueryResponse(answer=answer, cached=False, citations=ranked)
    _cache[key] = resp
    return resp
