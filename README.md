# Stanislav Myshkin — Full-Stack, AI/LLM, Dashboards, Android & API Portfolio

Interactive showcase of **16 digital products & UI concepts** across **Web Development**, **B2B SaaS Dashboards**, **AI/LLM & RAG Systems**, **REST APIs**, **Android Apps**, and **Python Automation**.

## Tech Stack
- **Frontend:** HTML5, CSS3, JavaScript, TypeScript, React, Next.js, Vue
- **Backend & APIs:** Python (FastAPI, Django), Node.js, REST API, Webhooks, Stripe / YooKassa
- **Databases & Infra:** PostgreSQL, SQL, pgvector, Redis, Docker, Docker Compose, Linux, Git
- **AI / LLM:** RAG pipelines, hybrid search with source citations, AI agents, OpenAI / Gemini APIs
- **Mobile & Automation:** Android (Kotlin, Jetpack Compose, Flutter), Telegram bots (`aiogram 3`), Playwright scrapers

---

## Featured Projects

### Dashboards & Analytics
| Project | Description | Preview |
|---|---|---|
| **MedControl** | Real-time medical equipment monitoring dashboard with KPI cards, utilization charts & alerts | ![MedControl](assets/01_medcontrol.jpg) |
| **NexaFlow** | B2B SaaS revenue analytics dashboard (MRR, churn, funnels, billing) | ![NexaFlow](assets/03_nexaflow.jpg) |
| **VoltGrid** | Interactive EV charging station map with live availability & filters | ![VoltGrid](assets/07_voltgrid.jpg) |

### AI / RAG & Backend APIs
| Project | Description | Preview |
|---|---|---|
| **RAGDocs AI** | Enterprise knowledge base over PDF/MD/CSV/Notion with inline citations & `pgvector` | ![RAGDocs AI](assets/15_ragdocs_ai.png) |
| **PaySync API** | Multi-tenant REST API gateway, Stripe webhooks, idempotency keys & retry queues | ![PaySync API](assets/16_paysync_api.png) |
| **Chronos AI** | Visual node-based workflow studio for AI agents & webhook automation | ![Chronos AI](assets/10_chronos_ai.jpg) |

### Websites & E-Commerce
| Project | Description | Preview |
|---|---|---|
| **Meridian Trading Academy** | Structured educational landing page with high-contrast hero & onboarding flow | ![Meridian](assets/02_meridian.jpg) |
| **Veloce** | Luxury exotic car rental website with editorial dark theme & booking bar | ![Veloce](assets/04_veloce.jpg) |
| **Aether Studio** | Minimalist Swiss-grid architecture & interior design portfolio | ![Aether](assets/05_aether.jpg) |
| **Kora Roastery** | Specialty coffee e-commerce storefront with subscriptions & product grid | ![Kora](assets/06_kora.jpg) |
| **PulseFit** | Fitness & wellness coaching platform landing page with progress widgets | ![PulseFit](assets/08_pulsefit.jpg) |
| **NovaEstate** | Luxury real estate discovery portal with search filters & listings grid | ![NovaEstate](assets/09_novaestate.jpg) |

### Android Apps & Automation
| Project | Description | Preview |
|---|---|---|
| **FinPulse Android** | Material 3 personal banking app concept (Kotlin / Jetpack Compose) | ![FinPulse](assets/11_finpulse_android.png) |
| **NordicMart Android** | Express grocery delivery app with live courier tracking (Flutter) | ![NordicMart](assets/12_nordicmart_android.png) |
| **ParseFlow Pro** | Async Playwright price monitor & scraper with proxy pool & XLSX/JSON export | ![ParseFlow](assets/13_parseflow_desktop.png) |
| **BotForge AI** | Multi-bot Telegram & Mini Apps studio with inline keyboards & CRM sync | ![BotForge](assets/14_botforge_telegram.png) |


---

## Runnable Full-Stack, Backend, Mobile & CLI Apps

| Module | Stack | Run Command |
|---|---|---|
| [`backend/rag-service/`](backend/rag-service/) | FastAPI + PostgreSQL (`pgvector`) + Redis + Docker + wired `RAGDocs AI` UI | `docker compose up --build` (or `uvicorn main:app --reload`) |
| [`backend/django-crm/`](backend/django-crm/) | Django 5 + DRF + SQLite/PostgreSQL | `python manage.py makemigrations crm_app && python manage.py migrate && python manage.py runserver` |
| [`android/FinPulse/`](android/FinPulse/) | Native Kotlin + Jetpack Compose + Material 3 ([`FinPulse.apk`](https://github.com/krisgoodly-arch/portfolio/releases/download/v1.0.0/FinPulse.apk)) | Open in Android Studio or `./gradlew assembleRelease` |
| [`android/NordicMart/`](android/NordicMart/) | Native Kotlin + Jetpack Compose + Material 3 ([`NordicMart.apk`](https://github.com/krisgoodly-arch/portfolio/releases/download/v1.0.0/NordicMart.apk)) | Open in Android Studio or `./gradlew assembleRelease` |
| [`mobile/flutter_pulse/`](mobile/flutter_pulse/) | Flutter (Dart, Material 3) | `flutter create . && flutter run` |
| [`desktop/csharp-cli/`](desktop/csharp-cli/) | C# (.NET 8) CSV → JSON analytics CLI | `dotnet run -- sales.csv report.json` |
