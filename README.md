# The Cozy Corner Community Library — Javalin & Layered MVC Demo

Team presentation repository combining **Topic B03 (MVC & Layered Architecture)** and **Topic A14 (Javalin: Lightweight Java REST Applications)**.

## Repository Structure
- `demo-app/` — Java 17 + Maven + Javalin 7 REST API and interactive HTML/JS View
- `slides/` — Team presentation deck (`.pptx`)

## Architecture Overview (4-Layer MVC)
1. **View (`src/main/resources/public/index.html`)**: Single-page dashboard consuming the REST endpoints via `fetch()`.
2. **Presentation / Controller (`com.team.library.controller.BookController`)**: Maps HTTP routes, query/path parameters, and JSON payloads to HTTP status codes (`200`, `201`, `204`, `400`, `404`, `409`).
3. **Business Logic / Service (`com.team.library.service.LibraryService`)**: Enforces domain rules (stock checks, duplicate borrow prevention, validation, and shelf statistics) independently of HTTP.
4. **Persistence / Repository (`com.team.library.repository.BookRepository`)**: Thread-safe `ConcurrentHashMap` storage pre-seeded with starter books.

## REST API Endpoints
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/books` | List all books (supports `?q=<keyword>` and `?available=true`) |
| `GET` | `/api/books/stats` | View live shelf and loan statistics |
| `GET` | `/api/books/{id}` | Retrieve a single book by ID |
| `POST` | `/api/books` | Donate/add a new book (`201 Created`) |
| `POST` | `/api/books/{id}/borrow` | Borrow a copy (`{"readerName": "..."}`) |
| `POST` | `/api/books/{id}/return` | Return a copy with optional review note |
| `DELETE` | `/api/books/{id}` | Remove a book when all copies are on the shelf (`204 No Content`) |

## How to Run Locally
1. Open `demo-app/pom.xml` in IntelliJ IDEA as a Maven project (requires **Java 17+**).
2. Run `com.team.library.LibraryApp`.
3. Open **http://localhost:7070/** for the web interface or **http://localhost:7070/api/books** for raw JSON.