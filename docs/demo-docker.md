# Isolated Docker Demo Environment

This Compose file uses its own MongoDB service, `healthtwin_demo_db`, named volume
`healthtwin_ai_demo_mongodb_storage_v1`, and private Compose network. It does not mount
the existing `mongo_data` volume. MongoDB has no published host port, and its
application user is created with `readWrite` access only to the demo database.
The backend connects to that database explicitly through `SPRING_DATA_MONGODB_URI`
and runs with the `demo` profile.

## Configure and start later

From the project root in PowerShell:

1. Generate unique synthetic account emails and strong passwords locally:

   ```powershell
   .\scripts\generate_demo_credentials.ps1
   ```

   The script refuses to overwrite an existing `.env.demo`, writes four synthetic
   `.invalid` email addresses and unique cryptographically generated 32-character
   passwords, and does not print the generated values. `.env.demo` is ignored by
   Git. Keep the file private and do not commit or share it.

2. Edit `.env.demo` locally to fill the blank MongoDB root and application
   credentials and a private JWT secret. Use URL-safe MongoDB credentials.
   The generator intentionally leaves these infrastructure values blank.

3. Check that the Docker daemon is available before running Compose:

   ```powershell
$ErrorActionPreference = 'Stop'
   docker info --format '{{.ServerVersion}}'
   if ($LASTEXITCODE -ne 0) { throw 'Docker daemon unavailable; aborting.' }
   ```

4. Validate the demo Compose configuration without starting containers:

   ```powershell
$ErrorActionPreference = 'Stop'
   docker compose --env-file .env.demo -p healthtwin-ai-demo -f docker-compose.demo.yml config --quiet
   if ($LASTEXITCODE -ne 0) { throw 'Demo Compose validation failed; aborting.' }
   ```

5. Start the isolated demo stack when ready:

   ```powershell
$ErrorActionPreference = 'Stop'
   docker compose --env-file .env.demo -p healthtwin-ai-demo -f docker-compose.demo.yml up --build
   if ($LASTEXITCODE -ne 0) { throw 'Demo startup failed.' }
   ```

The explicit `healthtwin-ai-demo` project name keeps this stack separate from the
normal Compose project in the same directory. Run these commands from the project
root in PowerShell. Each command checks its exit status and stops on failure.

The frontend is available at `http://localhost:15173`; the backend API is
available at `http://localhost:18080`. MongoDB is reachable only from the
Compose network. On the first startup, the backend seeds the four demo accounts
and synthetic history because the new database is empty. Later starts skip
seeding when its user collection is non-empty; changing environment values does
not change existing passwords. To run `scripts\seed_demo_data.py`, make the
eight demo variables available in the PowerShell process through a secure local
environment source and set `APP_BACKEND_URL` to
`http://localhost:18080/api`. The script only verifies login; it does not seed.

The `scripts\verify_all_workflows.py` script and `scripts\e2e\` tests can write
to the database through the backend. Do not run them against the normal
development backend. Run tests only after the isolated demo backend at
`http://127.0.0.1:18080/health` has been verified ready, and only when their API
target is the demo backend. The E2E tests accept `HEALTHTWIN_API_BASE` and
`HEALTHTWIN_HEALTH_URL`; set them to the demo API and health URLs. The workflow
verification script currently targets port 8080 directly, so do not run it
against the normal backend or as-is with this demo stack.

## Stop the demo stack later

From the project root, stop only the isolated demo project:

```powershell
$ErrorActionPreference = 'Stop'
docker compose --env-file .env.demo -p healthtwin-ai-demo -f docker-compose.demo.yml down
if ($LASTEXITCODE -ne 0) { throw 'Demo shutdown failed.' }
```

The `down` command without `-v` preserves the demo database volume. **Never use
`docker compose down -v`** for this stack; it deletes the demo database volume.
Keep the explicit project name and Compose file on shutdown so the normal
Compose project is not targeted. Validation, startup, and shutdown commands
must stop if Docker or Compose reports an error.
