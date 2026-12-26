# RAGDocs AI — Full-Stack FastAPI + pgvector + Redis Service

Complete runnable RAG service integrated directly with the **`RAGDocs AI`** web UI (`demos/ragdocs_ai.html`).

## Run locally
```bash
pip install -r requirements.txt
uvicorn main:app --reload --port 8000
```
Open:
- UI: `http://localhost:8000/`
- Swagger API Docs: `http://localhost:8000/docs`
- Health: `http://localhost:8000/health`

## Run with Docker Compose (FastAPI + PostgreSQL/pgvector + Redis)
```bash
docker compose up --build
```
