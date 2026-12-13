# Offer Desk

Offer Desk is a college placement-drive portal. The Spring Boot backend provides admin
authentication, company-drive management, student applications, applicant curation, and finalized
results. The React frontend consumes these endpoints (public browsing plus the authenticated
placement-officer flows).

## Implemented Features

- Placement officer login with username and password
- Stateless JWT access tokens and rotating, revocable refresh tokens
- BCrypt password hashing (strength 12)
- Generic authentication errors that do not reveal whether a username exists
- Protected admin profile endpoint and refresh-token logout
- Development admin account created automatically when the database is empty
- Development student account created automatically when no student username exists
- Public company-drive listing and details
- Student login and profile management
- Admin student directory with login/account creation and profile editing
- Unique register numbers, with roll and register numbers locked for student self-edits
- Validated department catalog (`CSE`, `IT`, `ECE`, `EEE`, `Civil`, `Mech`)
- Authenticated student applications with department, CGPA, and duplicate checks
- Admin-only applicant review and removal before finalization
- Public finalized applicant roll, register number, name, and department after officer approval
- Integration tests for login, refresh rotation, eligibility, applicant curation, and publication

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
│       │   ├── admin/          # Admin domain, repository, services, admin API, seed
│       │   ├── applications/   # Student application domain, repository, API DTOs, service
│       │   ├── auth/           # Login/me API, JWT and refresh-token domain/repository/services
│       │   ├── common/         # Global API exception handling
│       │   ├── drives/         # Public drive API, drive domain/repository/DTOs/services
│       │   ├── security/       # Security configuration, JWT filter and exception handling
│       │   ├── students/       # Student accounts, profiles, APIs and services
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
The local `application.properties` file is ignored by Git. For a fresh checkout, copy
`backend/offer_desk/src/main/resources/application.properties.example` to
`backend/offer_desk/src/main/resources/application.properties` before starting the backend.

If upgrading a database created by the previous email-based admin model, run this once before
starting the updated application. It preserves the old email as the new username and the BCrypt
hash as the password value, while removing the obsolete lockout/profile columns:

```sql
ALTER TABLE admin_users
    DROP INDEX uk_admin_users_email,
    CHANGE COLUMN email username VARCHAR(150) NOT NULL,
    CHANGE COLUMN password_hash password VARCHAR(100) NOT NULL,
    DROP COLUMN full_name,
    DROP COLUMN enabled,
    DROP COLUMN failed_login_attempts,
    DROP COLUMN locked_until,
    DROP COLUMN last_login_at,
    DROP COLUMN created_at,
    DROP COLUMN updated_at,
    ADD CONSTRAINT uk_admin_users_username UNIQUE (username);
```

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
| `JWT_SECRET` | development secret | Base64-encoded JWT signing secret; must decode to at least 32 bytes |
| `JWT_EXPIRATION_MS` | `3600000` | Access-token lifetime in milliseconds |
| `REFRESH_TOKEN_EXPIRATION_MS` | `604800000` | Refresh-token lifetime in milliseconds |
| `ADMIN_SEED_ENABLED` | `true` | Create the default admin when the table is empty |
| `ADMIN_USERNAME` | `admin` | Seeded admin username |
| `ADMIN_PASSWORD` | `Admin@12345` | Seeded admin password |
| `STUDENT_SEED_ENABLED` | `true` | Create the default student when no student account exists |
| `STUDENT_USERNAME` | `student` | Seeded student username |
| `STUDENT_PASSWORD` | `Student@12345` | Seeded student password |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Comma-separated allowed frontend origins |

> The seed account is for local development only. Change its password and set a strong
> `JWT_SECRET` before any shared or production deployment. The default JWT secret is not safe
> outside local development.

## Complete Feature Plan

1. **Placement officer access:** Store only admin ID, username, BCrypt password, and role; sign in
   using username/password; issue JWT access tokens and rotating refresh tokens; revoke refresh
   tokens at logout.
2. **Publish a drive:** Admin creates a company drive with company and role details, location,
   compensation, deadline, minimum CGPA, eligible departments, and additional criteria.
3. **Student discovery/application:** Students browse drives and details, maintain a profile with
   name, roll number, register number, college email, department, CGPA, phone, and resume URL, then
   apply using that saved profile. The roll number is the student's student ID. Student name and
   roll number are stored in uppercase. The API validates deadline and structured eligibility and
   prevents duplicate applications. Students cannot change their roll or register number once set;
   the placement office can correct them through the admin student directory.
4. **Applicant curation:** Admin retrieves all applicant records by company-drive ID and can remove
   ineligible/unselected applicants while the list is still open.
5. **Finalize and publish:** Admin finalizes a drive's remaining applicants. Finalization closes
   applications and applicant deletion; the public finalized-list endpoint becomes available.
   Public results include roll number, register number, student name, and department, but not email,
   phone, CGPA, or resume.

### Backend entities

- `AdminUser`: exactly ID, username, BCrypt password, and role.
- `StudentUser`: student login username and BCrypt password hash.
- `StudentProfile`: one profile per student, with unique email, roll number (`studentId`), and
  register number. Admin-created accounts start as a roll/register-only stub until the student
  completes the remaining fields.
- `RefreshToken`: random UUID token and expiry tied to either an admin or a student; the row is
  deleted when the token is used or on logout.
- `CompanyDrive`: company/role information, eligibility data, application deadline, and finalization
  state. Eligible departments are restricted to the catalog.
- `DriveApplication`: one student's application to one drive, linked to the student account; unique
  per drive/email, with service checks for repeated roll, register number, and account.

### API overview

| Method | Path | Access | Purpose |
|---|---|---|---|
| `POST` | `/api/auth/login` | Public | Verify admin or student credentials; return access and refresh tokens |
| `POST` | `/api/auth/refresh` | Public | Rotate the submitted refresh token |
| `POST` | `/api/auth/logout` | Public | Revoke the submitted refresh token |
| `GET` | `/api/auth/me` | Admin | Return current admin profile |
| `GET` | `/api/companies` | Public | List current company drives |
| `GET` | `/api/companies/{companyId}` | Public | Read company and eligibility details |
| `GET` | `/api/companies/{companyId}/finalized-applicants` | Public, finalized drives only | Read approved public results |
| `GET` | `/api/student/me` | Student | Read the current student account |
| `GET` | `/api/student/profile` | Student | Read the saved profile |
| `PUT` | `/api/student/profile` | Student | Create or update the saved profile (roll/register locked once set) |
| `POST` | `/api/student/companies/{companyId}/apply` | Student | Apply using the saved profile |
| `GET` | `/api/admin/students` | Admin | List complete profiles and pending student accounts |
| `POST` | `/api/admin/students` | Admin | Create a roll/register account with an initial password |
| `PUT` | `/api/admin/students/{studentId}` | Admin | Edit a student's full profile (including roll/register) |
| `GET` | `/api/admin/companies` | Admin | List drives and applicant counts |
| `POST` | `/api/admin/companies` | Admin | Create a company drive |
| `PUT` | `/api/admin/companies/{companyId}` | Admin | Update a drive before it is finalized |
| `GET` | `/api/admin/companies/{companyId}/applications` | Admin | Read full applicant records for one drive |
| `DELETE` | `/api/admin/companies/{companyId}/applications/{applicationId}` | Admin | Remove an applicant before finalization |
| `POST` | `/api/admin/companies/{companyId}/finalize` | Admin | Close applications and publish the remaining applicants |

Admin requests use `Authorization: Bearer <accessToken>`. Validation failures return
`application/problem+json`; duplicate applications and invalid state transitions return `409`,
ineligible applications return `422`, and missing drives/applications return `404`.

## Authentication API

### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "Admin@12345"
}
```

Successful response (`200 OK`):

```json
{
  "accessToken": "eyJ...",
  "refreshToken": "opaque-refresh-token",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "admin": {
    "id": 1,
    "username": "admin",
    "role": "ADMIN"
  }
}
```

A student signs in through the same endpoint; the response contains a `student` object
(`id`, `username`, `role`, `profileCreated`) instead of `admin`. The frontend stores the role so it
can restore a student session through `/api/student/me` and an admin session through
`/api/auth/me`.

The refresh token is an opaque UUID stored in the shared refresh-token table. Refresh requests
rotate the token, so a previously used refresh token cannot be reused. No cookies or server-side
HTTP sessions are used.

### Current Admin

```http
GET /api/auth/me
Authorization: Bearer <accessToken>
```

### Refresh and logout

```http
POST /api/auth/refresh
Content-Type: application/json

{"refreshToken":"opaque-refresh-token"}
```

Returns a new access token and refresh token. Logout uses `POST /api/auth/logout` with the refresh
token in the JSON body and deletes that token. The current access JWT remains valid until expiry;
it is not stored server-side.

### Error Responses

Errors use `application/problem+json`:

```json
{
  "title": "Unauthorized",
  "status": 401,
  "detail": "Invalid username or password"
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

### Connecting the frontend to the backend

The Vite dev server proxies `/api` to `http://localhost:8080`, so start the backend first, then run
`npm run dev` from `frontend/`. The browser calls the API same-origin and CORS is not involved.

For a split deployment (frontend served from a different origin), set `VITE_API_URL` to the backend
origin (no trailing slash), e.g. `VITE_API_URL=http://localhost:8080`, and add that origin to the
backend's `CORS_ALLOWED_ORIGINS`. See `frontend/.env.example`.

The frontend supports both seeded accounts: the placement officer (`admin` / `Admin@12345`) and the
student (`student` / `Student@12345`). It stores the access and refresh tokens for whichever role
signed in and transparently refreshes the access token on a `401`. Admin screens call the
`/api/admin/**` endpoints, while student screens call `/api/student/**` to manage the profile and
apply using the saved profile.

## Security Notes

- Passwords are stored as BCrypt hashes and are never returned by the API.
- Login failures use the same response for unknown usernames and wrong passwords.
- Admin routes require `ROLE_ADMIN`; student routes require `ROLE_STUDENT`. Company browsing and
  finalized public results are intentionally public; submitting an application requires a student
  account and saved profile.
- Refresh tokens are rotated on use and revoked on logout.
- CORS is restricted to explicitly configured origins and does not allow credentials.
- Security is stateless; no cookie or server-side session authentication is used.
- Schema creation currently uses JPA `ddl-auto=update`; move to versioned migrations (Flyway or
  Liquibase) before the schema is shared across environments.

For an existing database, run `backend/offer_desk/sql/student_auth_migration.sql` once before
starting the updated backend. It adds `student_users` and extends the existing
`admin_refresh_token` table without replacing existing admin token rows. When upgrading a database
that already has the previous student-profile schema, also run
`backend/offer_desk/sql/student_directory_migration.sql`; it adds register numbers and the
application/account link, then backfills legacy rows.

Student accounts can be created through `POST /api/admin/students`, which sets the login username
to the roll number and the password to the register number, and creates a roll/register profile
stub. Editing a student's roll or register number updates the login credentials to match. The
development student seed only creates a login when no student username matches; it does not create
a profile, so the student completes details on first use.

## Frontend scope

The React frontend consumes the public drive endpoints for browsing, drive details, applications,
and finalized results; the student JWT endpoints for account/profile management and applying; and
the admin APIs for sign-in, drive creation/editing, applicant management, and finalization. Session
state is backed by the JWT access token with a rotating refresh token for both roles; browser-local
student overrides and the demo email-only sign-in have been removed.
