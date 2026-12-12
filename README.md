# AI Agent — Store Support Demo

Spring Boot 4 / Java 21 application with a Groq-powered agent, MySQL-compatible persistence, and a built-in chat UI.

## Local setup

1. Create a MySQL database named `ai-agent`.
2. Run `db/tidb-schema.sql` against it (or use the existing compatible conversation tables and add the two `store_*` tables).
3. Set environment variables: `GROQ_API_KEY`, `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.
4. Run `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).
5. Open `http://localhost:8080`.

The UI creates a random server-side session and stores its ID in browser localStorage. A session ID is a bearer credential: do not share it. This demo has no user accounts. Use synthetic/demo customer data only; do not expose real customer PII through a public unauthenticated demo.

## Store data

The existing uploaded SQL export contained only `conversations` and `conversation_messages`; it did not contain orders, customers, products, or inventory. The two existing order/customer tools now query `store_orders` and `store_customers`. Those tables are created empty by `db/tidb-schema.sql`. Map/import sanitized store data into them before expecting order/customer lookups to return records.

## Render

Create a Web Service from this GitHub repository and choose Docker. Set these environment variables in Render:

- `GROQ_API_KEY` — secret Groq API key
- `GROQ_MODEL` — optional; defaults to `openai/gpt-oss-120b`
- `DB_URL` — TiDB JDBC URL, including host, port, database, and TLS parameters from TiDB Connect
- `DB_USERNAME` — TiDB username
- `DB_PASSWORD` — TiDB password

Render supplies `PORT`; the app uses it automatically. Run `db/tidb-schema.sql` once on TiDB before the first deploy. Do not put credentials in Git.

## API

- `POST /agents/session` creates a session and returns `{ "sessionId": "..." }`.
- `POST /agents/chat` body: `{ "message": "...", "sessionId": "..." }`.
- `GET /api/isAlive` health smoke test.
