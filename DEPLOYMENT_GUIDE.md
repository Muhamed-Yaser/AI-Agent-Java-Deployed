# Deployment and testing guide

## Uploaded SQL scope

The supplied `ai-agent.sql` contains only `conversations` and `conversation_messages`. It contains no orders, customers, products, or inventory. The current tools now query `store_orders` and `store_customers`; their empty table definitions are in `db/tidb-schema.sql`. Until real demo-safe data is imported/mapped, lookups correctly return no record. Do not put real customer PII in a public demo.

## 1. TiDB setup

1. Create a TiDB Cloud Starter cluster and database.
2. If you want to preserve old conversations, import `ai-agent.sql` into the new database first.
3. Run `db/tidb-schema.sql`. Existing conversation tables are retained by `CREATE TABLE IF NOT EXISTS`; the two empty store tables are created.
4. Confirm these tables exist: `conversations`, `conversation_messages`, `store_customers`, `store_orders`.

If you do not need the old conversation history, skip importing `ai-agent.sql` and run the schema file on an empty database.

The two store tables are a minimal contract for the existing tools. If your actual store database has different columns, adjust the SQL in `StoreToolExecutor` or map safe demo data into these tables.

## 2. Local run on Windows PowerShell

Set these variables in the same PowerShell window. Use the exact TiDB host, port, database, username, password, and TLS options from TiDB Cloud's Connect panel:

```powershell
$env:GROQ_API_KEY="YOUR_GROQ_API_KEY"
$env:GROQ_MODEL="openai/gpt-oss-120b"
$env:DB_URL="jdbc:mysql://YOUR_TIDB_HOST:4000/YOUR_DATABASE?sslMode=VERIFY_IDENTITY"
$env:DB_USERNAME="YOUR_TIDB_USERNAME"
$env:DB_PASSWORD="YOUR_TIDB_PASSWORD"
```

For local MySQL instead, set `DB_URL` to `jdbc:mysql://localhost:3306/ai-agent?serverTimezone=UTC` and set your local credentials.

Run:

```powershell
.\mvnw.cmd spring-boot:run
```

Open `http://localhost:8080`.

## 3. API smoke test

Create a session:

```http
POST http://localhost:8080/agents/session
```

Use its returned `sessionId` here:

```http
POST http://localhost:8080/agents/chat
Content-Type: application/json

{
  "message": "Hello",
  "sessionId": "PASTE_SESSION_ID"
}
```

Load visible conversation history:

```http
GET http://localhost:8080/agents/session/PASTE_SESSION_ID/messages
```

Health check: `GET http://localhost:8080/api/isAlive`.

## 4. Render deployment

1. Push the project to GitHub. Do not commit `.env` files or secrets.
2. In Render choose **New > Web Service**, connect the repository, and select **Docker**.
3. Add environment variables:
   - `GROQ_API_KEY`: Groq API key
   - `GROQ_MODEL`: `openai/gpt-oss-120b` (optional)
   - `DB_URL`: TiDB JDBC URL from the TiDB Connect panel, with the TLS options TiDB specifies
   - `DB_USERNAME`: TiDB username
   - `DB_PASSWORD`: TiDB password
4. Deploy. Render provides `PORT`, which the app uses automatically.
5. Open the Render URL. Frontend and API share one origin; no separate frontend host or CORS setup is needed.

The Dockerfile limits JVM heap sizing to reduce memory pressure on the free instance. Free services may sleep while idle, so the first request after inactivity can be slow. This is a demo deployment, not production availability.

## 5. Session behavior and security

- Each browser gets a random UUID session created by the backend.
- The browser stores the session ID in localStorage and reloads prior user/assistant messages after refresh.
- **New chat** creates another independent session.
- A session ID is a bearer credential. Anyone who obtains it can read and continue that conversation. This demo has no user accounts; use synthetic demo data only and never expose private customer information.
