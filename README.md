# SearchHub Catalog Search

Small Spring Boot search API and React + Bootstrap 5 search page implementing the search requirements from the Greenfield spec. Login, admin features, and deployment are excluded per instructions.

## Prerequisites
- Java 17+ (or Java 21)
- Maven 3.8+
- Node.js 18+ and npm

## Run Tests
```bash
cd backend
mvn test
Run the Backend
Bash
cd backend
mvn spring-boot:run
API runs at http://localhost:8080/api/products/search.

## Example requests:

http://localhost:8080/api/products/search?q=alpha&category=TOOLS&page=0&size=2

http://localhost:8080/api/products/search?q=A%2BB

http://localhost:8080/api/products/search?q=.*

## Run the Frontend
In a second terminal:

Bash
cd frontend
npm install
npm run dev
UI runs at http://localhost:5173 and proxies /api requests to http://localhost:8080.

## Implemented Search Requirements
Seeded in memory with 50,007 products (the 7 deterministic fixtures FIX-001 through FIX-007 plus 50,000 generated P000000–P049999 items) so no external database setup is required to run locally.

Literal prefix matching (startsWith on trimmed, lowercase nameKey using Locale.ROOT), never regex (A+B matches only FIX-005; .* returns 0 items).

Returns only active=true products, sorted deterministically by nameKey ascending then id ascending.

Public response DTO omits internal fields (nameKey, active).

Strict query validation returning HTTP 400 JSON errors (q max 80 chars, exact case-sensitive category enum TOOLS/OFFICE/ELECTRONICS, page 0–1000, size 1–100, non-numeric params).

React + Bootstrap 5 UI with 300 ms debounced input, AbortController + request sequence guard against stale responses, page reset on filter change, USD price formatting, Previous/Next pagination, and loading/empty/error states.

For MongoDB at scale, replace ProductRepository with indexed queries backed by { active: 1, nameKey: 1, _id: 1 } and { active: 1, category: 1, nameKey: 1, _id: 1 }.