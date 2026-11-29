# Library_frontend_and_backend

Clinic management project with a Spring Boot backend and React frontends.

## Run the backend

Set the PostgreSQL password in PowerShell, then start Spring Boot:

```powershell
$env:DB_PASSWORD = "your-postgres-password"
.\mvnw.cmd spring-boot:run
```

## Run the frontend

```powershell
cd library-frontend
npm install
npm run dev
```

The login screen is a frontend-only form; authentication is not connected to the backend.
Use the Office Management link or open `http://localhost:5173/office` to add, search, and delete offices.
