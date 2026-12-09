# Offer Desk

Offer Desk is a portal for managing offers. It currently contains a React frontend shell and a
Spring Boot backend that implements the first feature: secure admin authentication.

## Implemented Features

- Admin login with email and password
- JWT bearer-token authentication
- BCrypt password hashing (strength 12)
- Account lockout after 5 failed attempts for 15 minutes
- Generic authentication errors that do not reveal whether an email exists
- Protected admin profile endpoint and stateless logout
- Development admin account created automatically when the database is empty
- Integration tests for login, lockout, validation, JWT handling, and protected routes

## Technology Stack

### Frontend

- React
- JavaScript (ES6+)
- JSX
- HTML5
- CSS3
- Vite
- React Router DOM
- ESLint
- npm

### Backend

- Java 17+ (tested with Java 26)
- Spring Boot 4.2
- Spring Security 7
- Spring Data JPA / Hibernate
- MySQL 8
- JJWT (JSON Web Tokens)
- Lombok
- Maven

## Folder Structure

```text
Offer Desk/
├── .gitignore
├── README.md
├── backend/
│   └── offer_desk/
│       ├── src/main/java/com/offerdesk/offer_desk/
│       │   ├── admin/          # Admin entity, role, repository, account service
│       │   ├── auth/           # Login API, DTOs, JWT security, auth service
│       │   ├── common/         # Global API exception handling
│       │   ├── config/         # Security configuration and dev admin seed
│       │   └── OfferDeskApplication.java
│       ├── src/main/resources/application.properties
│       ├── src/test/           # Integration and JWT tests, H2 test profile
│       └── pom.xml
└── frontend/
    ├── public/
    │   └── favicon.svg
    ├── src/
    │   ├── assets/
    │   │   ├── images/
    │   │   └── icons/
    │   ├── components/
    │   │   ├── common/
    │   │   └── layout/
    │   │       ├── Navbar.jsx
    │   │       ├── Footer.jsx
    │   │       └── Layout.jsx
    │   ├── pages/
    │   │   ├── Home.jsx
    │   │   └── NotFound.jsx
    │   ├── routes/
    │   │   └── AppRoutes.jsx
    │   ├── services/
    │   ├── hooks/
    │   ├── context/
    │   ├── utils/
    │   ├── styles/
    │   │   ├── global.css
    │   │   ├── navbar.css
    │   │   └── footer.css
    │   ├── App.jsx
    │   └── main.jsx
    ├── index.html
    ├── package.json
    ├── package-lock.json
    ├── eslint.config.js
    └── vite.config.js
```

## Running the Backend

Prerequisites:

- Java 17 or newer
- MySQL 8 running locally
- A MySQL account that can create the `offer_desk_db` database (the default is `root`)

The backend reads the MySQL password from the `DB_PASSWORD` environment variable. The database
itself is created on first start because the JDBC URL includes `createDatabaseIfNotExist=true`.

PowerShell:

```powershell
$env:DB_PASSWORD="your-mysql-password"
cd backend/offer_desk
.\mvnw.cmd spring-boot:run
```

Command Prompt:

```bat
set DB_PASSWORD=your-mysql-password
cd backend\offer_desk
mvnw.cmd spring-boot:run
```

The API starts at `http://localhost:8080`.

### Backend Environment Variables

| Variable | Default | Purpose |
|---|---|---|
| `DB_USERNAME` | `root` | MySQL user |
| `DB_PASSWORD` | none (required) | MySQL password |
| `JWT_SECRET` | development secret | JWT signing secret; must be at least 32 characters |
| `JWT_EXPIRATION_MINUTES` | `60` | Access-token lifetime |
| `MAX_FAILED_LOGIN_ATTEMPTS` | `5` | Failed logins before lockout |
| `ACCOUNT_LOCK_DURATION_MINUTES` | `15` | Lockout duration |
| `ADMIN_SEED_ENABLED` | `true` | Create the default admin when the table is empty |
| `ADMIN_EMAIL` | `admin@offerdesk.local` | Seeded admin email |
| `ADMIN_PASSWORD` | `Admin@12345` | Seeded admin password |
| `ADMIN_FULL_NAME` | `Offer Desk Admin` | Seeded admin display name |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Comma-separated allowed frontend origins |

> The seed account is for local development only. Change its password and set a strong
> `JWT_SECRET` before any shared or production deployment. The default JWT secret is not safe
> outside local development.

## Admin Authentication API

### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "admin@offerdesk.local",
  "password": "Admin@12345"
}
```

Successful response (`200 OK`):

```json
{
  "accessToken": "eyJ...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "admin": {
    "id": 1,
    "email": "admin@offerdesk.local",
    "fullName": "Offer Desk Admin",
    "role": "ADMIN",
    "lastLoginAt": "2026-12-09T10:15:30Z"
  }
}
```

### Current Admin

```http
GET /api/auth/me
Authorization: Bearer <accessToken>
```

### Logout

```http
POST /api/auth/logout
Authorization: Bearer <accessToken>
```

Returns `204 No Content`. JWTs are stateless in this version, so logout is completed by the
client discarding the token. Server-side token revocation can be added later.

### Error Responses

Errors use `application/problem+json`:

```json
{
  "title": "Unauthorized",
  "status": 401,
  "detail": "Invalid email or password"
}
```

Validation errors include an `errors` object with field-level messages.

## Running Backend Tests

Tests use an in-memory H2 database and do not need MySQL:

```powershell
cd backend/offer_desk
.\mvnw.cmd test
```

## Frontend Setup

Prerequisites:

- Node.js 20.19 or newer
- npm

From the project root, install the frontend dependencies:

```bash
cd frontend
npm install
```

Start the development server:

```bash
npm run dev
```

Then open the URL printed in the terminal (usually `http://localhost:5173`).

Check the code with ESLint:

```bash
npm run lint
```

Create an optimized production build:

```bash
npm run build
```

Preview the production build locally:

```bash
npm run preview
```

The build output is created in `frontend/dist`.

> The React login page and protected admin routes are the next feature. The backend API and CORS
> configuration are ready for them.

## Security Notes

- Passwords are stored as BCrypt hashes and are never returned by the API.
- Login failures use the same response for unknown emails, wrong passwords, disabled accounts,
  and locked accounts.
- Five failed attempts lock the account for 15 minutes by default.
- The API is stateless; CSRF protection is disabled for the bearer-token flow.
- Only `POST /api/auth/login` and `/error` are public; every other route requires a valid token.
- CORS is restricted to the configured frontend origins.
- Schema creation currently uses JPA `ddl-auto=update`; move to versioned migrations (Flyway or
  Liquibase) before the schema is shared across environments.

## Next Feature

The next iteration will add the React admin login page, authentication context, protected routes,
and logout, connecting to these backend endpoints.
