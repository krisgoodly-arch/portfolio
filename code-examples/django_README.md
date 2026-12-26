# Django REST CRM API

Complete runnable Django 5 + Django REST Framework CRM project with client/deal models, idempotency keys, stage filtering, and pipeline summary endpoint.

## Run locally
```bash
pip install -r requirements.txt
python manage.py makemigrations crm_app
python manage.py migrate
python manage.py runserver 8001
```
Endpoints:
- `GET/POST http://localhost:8001/api/v1/clients/`
- `GET/POST http://localhost:8001/api/v1/deals/?stage=qualified`
- `GET http://localhost:8001/api/v1/deals/summary/`
- `http://localhost:8001/admin/`
