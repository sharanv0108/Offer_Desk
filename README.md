# Offer Desk

## 1. Project Overview

Offer Desk is a full-stack college placement management portal designed to
centralize campus recruitment activities and simplify communication between
students and placement officers.

The application allows placement officers to publish placement drives,
manage student accounts, review applications, remove applicants, and
finalize applicant lists. Students can browse placement opportunities,
manage their profiles, and apply for drives based on academic eligibility
requirements.

Public users can browse placement drives and view finalized applicant lists
without authentication.

The application consists of a React frontend, a Spring Boot REST API,
and a MySQL database. Authentication is implemented using JSON Web Tokens
(JWT), rotating refresh tokens, and role-based access control.

## 2. Features

### Public Users

- Browse published placement drives.
- View company information and job details.
- View application deadlines and eligibility criteria.
- View finalized applicant lists.

### Students

- Sign in using student credentials.
- Create and update personal profiles.
- Browse available placement drives.
- View placement-drive details and eligibility requirements.
- Apply for placement drives using saved profile information.
- Receive validation messages for unsuccessful applications.
- Restore authentication sessions.
- Sign out securely.

### Placement Officers

- Sign in using placement officer credentials.
- Create and update placement drives.
- Create student accounts.
- View and manage student profiles.
- Review placement-drive applications.
- Remove applicants before finalization.
- Finalize and publish applicant lists.

### Authentication and Security

- JWT-based authentication.
- Role-based authorization.
- BCrypt password hashing with a strength of 12.
- Access-token expiration.
- Single-use refresh-token rotation.
- Refresh-token revocation during logout.
- Protected administrative and student endpoints.
- Generic authentication failure messages.
- Configurable Cross-Origin Resource Sharing (CORS).
- Backend request validation.
- Centralized exception handling.
- Structured application, HTTP access, and audit logging with request
  correlation.

## 3. Technology Stack

### Frontend

| Technology | Version |
| --- | --- |
| React | 19.3.1 |
| React DOM | 19.3.1 |
| React Router DOM | 7.18.7 |
| Vite | 8.4.2 |
| Vite React Plugin | 6.3.1 |
| ESLint | 10.16.0 |
| JavaScript | ES6+ |
| HTML | HTML5 |
| CSS | CSS3 |
| npm | Dependency management |

Frontend dependency versions are based on the resolved versions in
`package-lock.json`.

### Backend

| Technology | Version / Description |
| --- | --- |
| Java | 17 |
| Spring Boot | 4.2.0 |
| Spring Security | Spring Boot managed |
| Spring Web MVC | Spring Boot managed |
| Spring Data JPA | Spring Boot managed |
| Hibernate | Spring Boot managed |
| Jakarta Bean Validation | Request validation |
| JJWT | 0.12.6 |
| Lombok | Spring Boot managed |
| Maven | 3.10.2 |
| Maven Wrapper | 3.3.4 |

The backend targets Java 17. Compatible newer JDK versions may also be
used to build and run the application.

### Database and Testing

| Technology | Purpose |
| --- | --- |
| MySQL 8 | Application database |
| H2 | In-memory test database |
| JUnit | Backend automated testing |
| Mockito | Mock-based unit testing |
| Spring Boot Test | Backend integration testing |
| MockMvc | HTTP endpoint testing |
| ESLint | Frontend static code analysis |

### Version Control

- Git
- GitHub

## 4. System Architecture

Offer Desk follows a client-server architecture with a React
single-page application and a modular monolithic Spring Boot backend.

### Frontend

The frontend is responsible for:

- Rendering the application interface.
- Managing client-side navigation using React Router.
- Managing authentication and placement-drive state using React Context.
- Collecting and validating user input.
- Communicating with backend REST endpoints.
- Managing access and refresh tokens.
- Rendering interfaces according to the authenticated user role.
- Handling loading, error, empty, and success states.

The frontend uses JavaScript and JSX with a centralized CSS stylesheet.

### Backend

The backend follows a feature-based package structure with separation
of application responsibilities.

| Component | Responsibility |
| --- | --- |
| Controller | Handles HTTP requests and responses |
| Service | Implements business logic and validation |
| Repository | Performs database operations |
| Entity | Represents persistent application data |
| DTO | Defines request and response structures |
| Mapper | Converts entities into response objects |
| Security | Handles authentication and authorization |
| Configuration | Configures application behavior |
| Exception Handler | Provides consistent error responses |

### Database

MySQL stores placement officer accounts, student accounts, student
profiles, placement drives, applications, and refresh tokens.

Spring Data JPA and Hibernate handle database persistence.

### Request Lifecycle

1. A user performs an operation through the frontend.
2. The frontend service sends an HTTP request using the API client.
3. Spring Security processes authentication and authorization.
4. The appropriate controller receives the request.
5. The service layer applies validation and business rules.
6. The repository layer performs database operations when required.
7. The backend returns a JSON response or an error response.
8. The frontend updates its application state and user interface.

During local development, Vite proxies `/api` requests to the Spring
Boot backend.

## 5. Project Structure

```text
Offer Desk/
├── backend/
│   ├── .mvn/
│   │   └── wrapper/
│   │       └── maven-wrapper.properties
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/offerdesk/offer_desk/
│   │   │   │       ├── admin/
│   │   │   │       ├── applications/
│   │   │   │       ├── auth/
│   │   │   │       ├── common/
│   │   │   │       ├── config/
│   │   │   │       ├── drives/
│   │   │   │       ├── logging/
│   │   │   │       ├── security/
│   │   │   │       ├── students/
│   │   │   │       └── OfferDeskApplication.java
│   │   │   └── resources/
│   │   │       ├── db/
│   │   │       │   └── manual/
│   │   │       │       ├── student_auth_migration.sql
│   │   │       │       └── student_directory_migration.sql
│   │   │       ├── application.properties.example
│   │   │       └── logback-spring.xml
│   │   └── test/
│   │       ├── java/
│   │       └── resources/
│   │           └── application-test.properties
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
├── frontend/
│   ├── public/
│   │   ├── icon.png
│   │   └── logo.svg
│   ├── src/
│   │   ├── components/
│   │   │   ├── admin/
│   │   │   ├── common/
│   │   │   ├── drives/
│   │   │   └── layout/
│   │   ├── constants/
│   │   ├── context/
│   │   ├── hooks/
│   │   ├── pages/
│   │   ├── routes/
│   │   ├── services/
│   │   ├── utils/
│   │   ├── App.jsx
│   │   ├── main.jsx
│   │   └── styles.css
│   ├── .env.example
│   ├── eslint.config.js
│   ├── index.html
│   ├── package-lock.json
│   ├── package.json
│   └── vite.config.js
├── .gitignore
└── README.md
```

Local configuration files and generated directories are excluded from
the structure above.

### Backend Packages

| Package | Responsibility |
| --- | --- |
| `admin` | Placement officer identity and account operations |
| `applications` | Placement-drive applications and eligibility validation |
| `auth` | Authentication, refresh-token management, and logout |
| `common` | Shared utilities, department catalog, and exception handling |
| `config` | Development account initialization |
| `drives` | Public and administrative placement-drive operations |
| `logging` | HTTP access logging and centralized audit logging |
| `security` | Spring Security configuration and JWT processing |
| `students` | Student accounts, profiles, and administrative management |

### Frontend Directories

| Directory | Responsibility |
| --- | --- |
| `components` | Reusable interface components and modals |
| `constants` | Shared application constants |
| `context` | Authentication and placement-drive state |
| `hooks` | Reusable React hooks |
| `pages` | Application pages and detail views |
| `routes` | Client-side navigation and authentication restrictions |
| `services` | Backend API communication and token management |
| `utils` | Shared formatting and utility functions |
| `public` | Static application assets |

### Frontend Entry Files

| File | Responsibility |
| --- | --- |
| `index.html` | HTML application entry point |
| `main.jsx` | React initialization and global stylesheet import |
| `App.jsx` | Application providers, layout, and routing |
| `styles.css` | Centralized application styling |

## 6. User Roles and Permissions

The application supports two authenticated roles and unauthenticated
public access.

| Access Level | Backend Authority | Description |
| --- | --- | --- |
| Public | None | Unauthenticated visitors |
| Student | `ROLE_STUDENT` | Student account and application operations |
| Placement Officer | `ROLE_ADMIN` | Administrative placement management |

### Permission Matrix

| Operation | Public | Student | Placement Officer |
| --- | --- | --- | --- |
| Browse placement drives | Yes | Yes | Yes |
| View placement-drive details | Yes | Yes | Yes |
| View finalized applicants | Yes | Yes | Yes |
| Manage own student profile | No | Yes | No |
| Apply for placement drives | No | Yes | No |
| Create student accounts | No | No | Yes |
| View student directory | No | No | Yes |
| Edit student profiles | No | No | Yes |
| Create placement drives | No | No | Yes |
| Update placement drives | No | No | Yes |
| View complete applicant records | No | No | Yes |
| Remove applicants | No | No | Yes |
| Finalize placement drives | No | No | Yes |

Backend authorization is enforced using Spring Security URL matchers
and method-level authorization.

Frontend access restrictions are implemented through authentication
guards and role-based interface rendering.

Frontend restrictions do not replace backend authorization.

## 7. Application Routes

| Route | Access | Description |
| --- | --- | --- |
| `/` | Public | Home page and placement-drive browsing |
| `/login` | Public | Student and placement officer authentication |
| `/drives` | Authenticated | Role-specific placement-drive interface |
| `/details` | Authenticated | Student profile or placement officer student directory |
| `*` | Public | Not-found page |

The `/drives` and `/details` routes render different interfaces
according to the authenticated user role.

## 8. Application Workflow

### 8.1. Authentication

1. The user opens the login page.
2. The user selects the student or placement officer login interface.
3. The user enters a username and password.
4. The backend validates the credentials.
5. Successful authentication returns an access token and refresh token.
6. The frontend stores the authenticated session.
7. The user is redirected to the placement-drive interface.

Both authenticated roles use the same backend login endpoint.

### 8.2. Student Account Creation

1. The placement officer opens the student directory.
2. The officer provides the student's roll number and register number.
3. The backend validates the supplied identifiers.
4. A student authentication account is created.
5. An initial student profile record is created.
6. The student signs in and completes the remaining profile information.

The student's username is derived from the roll number and normalized
to lowercase.

The current implementation uses the register number as the initial
password. The password is stored as a BCrypt hash.

This credential-generation mechanism is a known security limitation
and is not suitable for production use.

### 8.3. Student Profile Management

Student profiles contain the following information:

- Full name.
- Roll number.
- Register number.
- College email address.
- Department.
- CGPA.
- Phone number.
- Resume URL.

Students can create and update their profiles.

Established roll and register numbers cannot be changed by students.
Placement officers can correct these identifiers through the
administrative student directory.

Administrative changes to the roll number update the corresponding
username. Changes to the register number update the password hash.

Applicable student information in open applications is also updated
by the administrative profile-management workflow.

### 8.4. Placement-Drive Management

Placement officers create placement drives by providing:

- Company name.
- Job role.
- Job description.
- Job location.
- Compensation details.
- Application deadline.
- Minimum required CGPA.
- Eligible departments.
- Additional eligibility criteria.

The backend validates and persists the supplied information.

Published placement drives become available through the public
placement-drive listing.

Placement officers can modify drives before finalization.

### 8.5. Student Applications

1. The student browses available placement drives.
2. The student selects a placement drive.
3. The student reviews its details and eligibility requirements.
4. The student submits an application using the saved profile.
5. The backend verifies authentication and profile completeness.
6. The backend validates the deadline and drive status.
7. The backend checks department and CGPA eligibility.
8. The backend checks for duplicate applications.
9. An eligible application is stored in the database.
10. The frontend displays the application result.

The backend obtains applicant information from the authenticated
student's saved profile rather than accepting arbitrary applicant
information in the application request.

### 8.6. Applicant Management

Placement officers can retrieve and review the complete applicant
list for a placement drive.

Applicants can be removed while the drive remains unfinalized.

The applicant list remains editable until the placement officer
finalizes the drive.

### 8.7. Finalization and Publication

1. The placement officer reviews the remaining applicants.
2. The officer confirms finalization.
3. The backend verifies that the drive is not already finalized.
4. The backend verifies that at least one applicant remains.
5. The placement drive is marked as finalized.
6. New applications, applicant removal, and drive updates are blocked.
7. The finalized applicant list becomes publicly accessible.

Public finalized applicant responses contain:

- Roll number.
- Register number.
- Student name.
- Department.

Email addresses, phone numbers, CGPA values, and resume URLs are
excluded from public finalized applicant responses.

Finalization represents placement officer approval of the applicant
list. It does not independently establish that an employment offer
has been issued.

### 8.8. Logout

During logout, the frontend clears its authentication state and
requests revocation of the refresh token.

The user is returned to the login page with cleared credential fields.

Previously issued access tokens remain valid until their expiration
time.

## 9. Business Rules and Validation

### 9.1. Student Information

- Student usernames must be unique within the student account records.
- Student profile email addresses must be unique.
- Roll numbers must be unique.
- Register numbers must be unique.
- Student names and roll numbers are normalized to uppercase.
- Email addresses are normalized to lowercase.
- Login usernames are trimmed and normalized to lowercase.
- Established roll and register numbers are locked for student self-edits.
- Student applications require a complete saved profile.

### 9.2. Department Catalog

The application supports the following department values:

| Value | Department |
| --- | --- |
| `CSE` | Computer Science and Engineering |
| `IT` | Information Technology |
| `ECE` | Electronics and Communication Engineering |
| `EEE` | Electrical and Electronics Engineering |
| `Civil` | Civil Engineering |
| `Mech` | Mechanical Engineering |

Department values are normalized and validated against the supported
catalog.

### 9.3. Request Validation

| Field | Validation |
| --- | --- |
| Login username | Required; maximum 150 characters |
| Login password | Required; maximum 72 characters |
| Refresh token | Required; maximum 200 characters |
| Roll number | Required; maximum 50 characters |
| Register number | Required; maximum 50 characters |
| Email address | Valid email format; maximum 254 characters |
| CGPA | Between 0 and 10 |
| Phone number | Maximum 20 characters |
| Resume URL | Maximum 500 characters |
| Minimum required CGPA | Between 0 and 10 |
| Application deadline | Present or future date |
| Eligible departments | Non-empty collection; maximum 30 entries |
| Additional eligibility criteria | Non-empty collection; maximum 30 entries |

Additional field-level constraints are defined in backend request DTOs.

### 9.4. Application Eligibility

A student application is accepted only when:

- The placement drive exists.
- The student is authenticated.
- The student has a complete profile.
- The application deadline has not passed.
- The placement drive is not finalized.
- The student's department is eligible.
- The student's CGPA meets the minimum requirement.
- The student has not already applied for the drive.

Department membership and minimum CGPA are automatically enforced
by the backend.

Additional descriptive eligibility criteria are stored and displayed
but are not automatically evaluated.

### 9.5. Duplicate-Application Prevention

Duplicate applications are prevented using:

- Student account identity.
- Student email address.
- Roll number.
- Register number.

The database enforces a unique drive and student-email combination.

Additional duplicate checks are performed by the service layer.

### 9.6. Finalization Rules

- A finalized drive cannot be finalized again.
- A drive must contain at least one applicant before finalization.
- Finalized drives cannot accept new applications.
- Applicants cannot be removed after finalization.
- Placement drives cannot be modified after finalization.
- Finalized applicant information is available publicly only after
  finalization.

## 10. Database Design

### 10.1. Database Configuration

| Property | Value |
| --- | --- |
| Database management system | MySQL |
| Database name | `offer_desk_db` |
| Default host | `localhost` |
| Default port | `3306` |
| Persistence framework | Spring Data JPA |
| ORM framework | Hibernate |
| Development schema management | `update` |
| Test database | H2 |
| Test schema management | `create-drop` |
| Open Session in View | Disabled |

### 10.2. Database Entities

The application defines six JPA entities.

| Entity | Database Table | Responsibility |
| --- | --- | --- |
| `AdminUser` | `admin_users` | Placement officer authentication accounts |
| `StudentUser` | `student_users` | Student authentication accounts |
| `StudentProfile` | `student_profiles` | Student academic and personal information |
| `CompanyDrive` | `company_drives` | Placement-drive information |
| `DriveApplication` | `drive_applications` | Student placement-drive applications |
| `RefreshToken` | `admin_refresh_token` | Refresh-token persistence |

The refresh-token table retains its legacy administrative table name
but supports both student and placement officer accounts.

### 10.3. Collection Tables

The `CompanyDrive` entity uses additional collection tables.

| Table | Responsibility |
| --- | --- |
| `drive_eligible_departments` | Stores eligible departments for placement drives |
| `drive_eligibility_criteria` | Stores additional eligibility criteria |

The six entity mappings and two collection mappings define eight
application tables. The actual deployed schema depends on Hibernate
schema generation and any existing database migrations.

### 10.4. Entity Responsibilities

#### AdminUser

Stores placement officer account information:

- Account identifier.
- Username.
- BCrypt password hash.
- Role.

#### StudentUser

Stores student authentication information:

- Account identifier.
- Username.
- BCrypt password hash.

#### StudentProfile

Stores student profile information:

- Associated student account.
- Student name.
- Roll number.
- Register number.
- Email address.
- Department.
- CGPA.
- Phone number.
- Resume URL.

The profile uses the associated student account identifier as its
primary key.

Administrative account creation initially creates a roll-number and
register-number profile stub. The student completes the remaining
fields after authentication.

#### CompanyDrive

Stores placement-drive information:

- Drive identifier.
- Company name.
- Job role.
- Job description.
- Location.
- Compensation.
- Application deadline.
- Minimum CGPA.
- Eligible departments.
- Additional eligibility criteria.
- Finalization status.
- Finalization timestamp.

#### DriveApplication

Stores placement-drive applications:

- Application identifier.
- Associated placement drive.
- Associated student account, where present.
- Student name.
- Email address.
- Roll number.
- Register number.
- Department.
- CGPA.
- Phone number.
- Resume URL.
- Application timestamp.

Applicant information is retained in the application record.

#### RefreshToken

Stores refresh-token information:

- Token identifier.
- Unique UUID token.
- Associated student or placement officer account.
- Expiration timestamp.

### 10.5. Entity Relationships

| Source | Target | Relationship |
| --- | --- | --- |
| `StudentProfile` | `StudentUser` | One-to-one |
| `DriveApplication` | `CompanyDrive` | Many-to-one |
| `DriveApplication` | `StudentUser` | Many-to-one; nullable association |
| `RefreshToken` | `AdminUser` | Many-to-one; optional association |
| `RefreshToken` | `StudentUser` | Many-to-one; optional association |
| `CompanyDrive` | Eligible departments | Element collection |
| `CompanyDrive` | Eligibility criteria | Element collection |

Refresh tokens are associated with the corresponding authenticated
account type.

### 10.6. Database Integrity

Database integrity is supported through:

- Primary keys.
- Foreign-key relationships.
- Unique account usernames.
- Unique student profile email addresses.
- Unique roll and register numbers.
- Unique refresh tokens.
- Unique placement-drive and applicant-email combinations.
- Backend validation and service-level business rules.

## 11. REST API Reference

The backend exposes 20 REST API endpoints.

Default backend URL:

```text
http://localhost:8080
```

API base path:

```text
/api
```

Protected endpoints require a valid access token:

```http
Authorization: Bearer <accessToken>
```

Requests containing JSON bodies use:

```http
Content-Type: application/json
```

### 11.1. Authentication API

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| POST | `/api/auth/login` | Public | Authenticate a student or placement officer |
| POST | `/api/auth/refresh` | Public | Rotate a valid refresh token |
| POST | `/api/auth/logout` | Public | Revoke a refresh token |
| GET | `/api/auth/me` | Admin | Retrieve the authenticated placement officer |

Refresh and logout require the appropriate refresh token in the
request body.

### 11.2. Public Placement-Drive API

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/companies` | Retrieve placement drives |
| GET | `/api/companies/{companyId}` | Retrieve a placement drive |
| GET | `/api/companies/{companyId}/finalized-applicants` | Retrieve finalized applicants |

These endpoints do not require authentication.

### 11.3. Student API

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/student/me` | Retrieve the authenticated student account |
| GET | `/api/student/profile` | Retrieve the student profile |
| PUT | `/api/student/profile` | Create or update the student profile |
| POST | `/api/student/companies/{companyId}/apply` | Apply for a placement drive |

All endpoints require the `STUDENT` role.

The application endpoint does not require an applicant-information
request body. The backend uses the authenticated student's profile.

### 11.4. Administrative Student API

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/admin/students` | Retrieve the student directory |
| POST | `/api/admin/students` | Create a student account |
| PUT | `/api/admin/students/{studentUserId}` | Update a student profile |

All endpoints require the `ADMIN` role.

### 11.5. Administrative Placement-Drive API

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/admin/companies` | Retrieve drives and applicant counts |
| POST | `/api/admin/companies` | Create a placement drive |
| PUT | `/api/admin/companies/{companyId}` | Update a placement drive |
| GET | `/api/admin/companies/{companyId}/applications` | Retrieve applicants |
| DELETE | `/api/admin/companies/{companyId}/applications/{applicationId}` | Remove an applicant |
| POST | `/api/admin/companies/{companyId}/finalize` | Finalize a placement drive |

All endpoints require the `ADMIN` role.

### 11.6. API Parameters

| Parameter | Description |
| --- | --- |
| `companyId` | Placement-drive identifier |
| `applicationId` | Placement-drive application identifier |
| `studentUserId` | Student authentication account identifier |

### 11.7. Login Request

```http
POST /api/auth/login
Content-Type: application/json
```

Example request using a local development account:

```json
{
  "username": "admin",
  "password": "Admin@12345"
}
```

Example successful placement officer response:

```json
{
  "accessToken": "<access-token>",
  "refreshToken": "<refresh-token>",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "admin": {
    "id": 1,
    "username": "admin",
    "role": "ADMIN"
  }
}
```

Successful student authentication returns a `student` object instead
of the `admin` object.

The student object contains:

- `id`
- `username`
- `role`
- `profileCreated`

Token values shown in the example are placeholders.

### 11.8. Refresh Request

```http
POST /api/auth/refresh
Content-Type: application/json
```

```json
{
  "refreshToken": "<refresh-token>"
}
```

A successful refresh returns a new access token and refresh token.

### 11.9. Logout Request

```http
POST /api/auth/logout
Content-Type: application/json
```

```json
{
  "refreshToken": "<refresh-token>"
}
```

A successful logout returns `204 No Content`.

### 11.10. Student Account Creation Request

```http
POST /api/admin/students
Authorization: Bearer <accessToken>
Content-Type: application/json
```

```json
{
  "studentId": "SAMPLE001",
  "registerNumber": "100000000001"
}
```

A successful account creation returns `201 Created`.

The values shown are fictional examples.

### 11.11. Placement-Drive Response Fields

The `CompanyDriveResponse` DTO contains:

| Field | Description |
| --- | --- |
| `id` | Placement-drive identifier |
| `companyName` | Company name |
| `role` | Job role |
| `description` | Job description |
| `location` | Job location |
| `salaryPackage` | Compensation details |
| `applicationDeadline` | Application deadline |
| `minimumCgpa` | Minimum required CGPA |
| `eligibleDepartments` | Eligible department collection |
| `eligibilityCriteria` | Additional eligibility criteria |
| `finalized` | Finalization status |
| `finalizedAt` | Finalization timestamp |
| `applicantCount` | Number of applicants |

### 11.12. Applicant Response Fields

The `ApplicationResponse` DTO contains:

- `id`
- `studentName`
- `studentEmail`
- `studentId`
- `registerNumber`
- `department`
- `cgpa`
- `phone`
- `resumeUrl`
- `appliedAt`

Complete applicant records are restricted to placement officers.

### 11.13. Finalized Applicant Response Fields

The `FinalizedStudentResponse` DTO contains:

- `studentId`
- `registerNumber`
- `studentName`
- `department`

These fields are available through the public finalized-applicant
endpoint.

### 11.14. Administrative Student Response Fields

The `AdminStudentResponse` DTO contains:

- `id`
- `studentId`
- `registerNumber`
- `studentName`
- `studentEmail`
- `department`
- `cgpa`
- `phone`
- `resumeUrl`

### 11.15. HTTP Status Codes

| Status Code | Description |
| --- | --- |
| `200 OK` | Successful request |
| `201 Created` | Resource or application created |
| `204 No Content` | Successful operation without a response body |
| `400 Bad Request` | Invalid request or validation failure |
| `401 Unauthorized` | Missing, invalid, or unsuccessful authentication |
| `403 Forbidden` | Insufficient access permissions |
| `404 Not Found` | Requested resource does not exist |
| `409 Conflict` | Duplicate resource or invalid state transition |
| `422 Unprocessable Content` | Student does not satisfy eligibility requirements |
| `500 Internal Server Error` | Unexpected server-side failure |

The applicable successful response status depends on the endpoint.

### 11.16. Error Response Format

The backend uses Spring `ProblemDetail` responses with the following
content type:

```http
Content-Type: application/problem+json
```

Example authentication error:

```json
{
  "title": "Unauthorized",
  "status": 401,
  "detail": "Invalid username or password"
}
```

Validation responses may contain an additional `errors` object with
field-level validation messages.

Application exceptions are handled through centralized exception
handling and security exception handling.

## 12. Authentication and Authorization

### 12.1. Access Tokens

Access tokens are signed JWTs used to authenticate protected requests.

The JWT contains:

- Subject.
- Issued-at timestamp.
- Expiration timestamp.

JWTs are signed using an HMAC key derived from a Base64-encoded
signing secret.

The signing secret must decode to at least 32 bytes.

The default access-token lifetime is one hour.

User authorities are loaded through the backend account lookup
rather than being trusted from role claims embedded in the JWT.

### 12.2. Refresh Tokens

Refresh tokens are opaque UUID values persisted in the database.

The default refresh-token lifetime is seven days.

Refresh-token handling includes:

- Database-backed token persistence.
- Expiration validation.
- Single-use token rotation.
- Pessimistic locking during rotation.
- Deletion of the previously used token.
- Token revocation during logout.

Previously used refresh tokens cannot be used again after successful
rotation.

Refresh tokens are currently stored as plaintext UUID values in
the database.

### 12.3. Frontend Authentication State

The frontend stores authentication session information in browser
`localStorage` using the key:

```text
offerDeskSession
```

The frontend authentication implementation supports:

- Access-token persistence.
- Refresh-token persistence.
- Role-based session handling.
- Automatic authorization headers.
- Automatic refresh following authentication failures.
- Concurrent refresh-request coordination.
- Session restoration.
- Session clearing during logout.

Student sessions are restored using `/api/student/me`.

Placement officer sessions are restored using `/api/auth/me`.

### 12.4. Password Management

Passwords are hashed using BCrypt with a strength of 12.

Passwords are not returned through API responses.

Authentication failures use generic error messages to avoid directly
revealing whether a username exists.

Password change, password reset, forced password change, and account
lockout mechanisms are not currently implemented.

### 12.5. Spring Security

The backend security configuration includes:

- Stateless HTTP session management.
- JWT authentication filtering.
- URL-based role restrictions.
- Method-level authorization.
- Configurable CORS origins.
- Disabled CSRF protection for the current bearer-token API design.
- Disabled cross-origin credential sharing.

The configured CORS methods include:

```text
GET, POST, PUT, PATCH, DELETE, OPTIONS
```

Authentication does not use browser cookies or server-side HTTP
sessions.

## 13. Prerequisites

Install the following software before running the application.

| Software | Requirement |
| --- | --- |
| Git | Required for repository cloning |
| Java Development Kit | Java 17 or a compatible newer version |
| Node.js | 20.19+ within Node 20, or 22.12+ |
| npm | Compatible with the selected Node.js version |
| MySQL | MySQL 8 |

Use maintained runtime versions that satisfy the project's dependency
requirements.

A separate Maven installation is not required because the backend
includes the Maven Wrapper.

Verify the installed development tools:

```powershell
git --version
java -version
javac -version
node --version
npm --version
mysql --version
```

## 14. Installation and Configuration

### 14.1. Clone the Repository

```powershell
git clone https://github.com/sharanv0108/Offer_Desk.git
cd Offer_Desk
```

### 14.2. Configure MySQL

Ensure that the MySQL server is installed and running.

The application uses the following database:

```text
offer_desk_db
```

The JDBC connection URL includes:

```text
createDatabaseIfNotExist=true
```

The database can therefore be created automatically if the configured
MySQL account has the required permissions.

Alternatively, create the database manually:

```sql
CREATE DATABASE IF NOT EXISTS offer_desk_db;
```

The default database username is `root`.

A dedicated database account is recommended for shared or production
environments.

### 14.3. Configure the Backend

From the project root:

```powershell
cd backend
```

For a fresh installation, create the local application configuration
from the provided template:

```powershell
Copy-Item src/main/resources/application.properties.example `
    src/main/resources/application.properties
```

Do not overwrite an existing local configuration without reviewing
and preserving its required settings.

Configure the MySQL password:

```powershell
$env:DB_PASSWORD="your-mysql-password"
```

If using a different MySQL username:

```powershell
$env:DB_USERNAME="your-mysql-username"
```

The local `application.properties` file must not be committed to Git.

Use `application.properties.example` as the reference for supported
configuration properties.

### 14.4. Configure the Frontend

From the project root:

```powershell
cd frontend
npm ci
```

The `npm ci` command installs dependencies according to the committed
`package-lock.json` file.

A separate frontend environment file is not required for the default
local development proxy configuration.

For a custom API configuration, create a local `.env` file using
`.env.example` as the template.

## 15. Environment Variables

### 15.1. Backend

| Variable | Default | Description |
| --- | --- | --- |
| `DB_USERNAME` | `root` | MySQL username |
| `DB_PASSWORD` | Required | MySQL password |
| `JWT_SECRET` | Development secret | Base64-encoded JWT signing secret |
| `JWT_EXPIRATION_MS` | `3600000` | Access-token lifetime in milliseconds |
| `REFRESH_TOKEN_EXPIRATION_MS` | `604800000` | Refresh-token lifetime in milliseconds |
| `ADMIN_SEED_ENABLED` | `true` | Enables development placement officer initialization |
| `ADMIN_USERNAME` | `admin` | Development placement officer username |
| `ADMIN_PASSWORD` | `Admin@12345` | Development placement officer password |
| `STUDENT_SEED_ENABLED` | `true` | Enables development student initialization |
| `STUDENT_USERNAME` | `student` | Development student username |
| `STUDENT_PASSWORD` | `Student@12345` | Development student password |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Comma-separated permitted frontend origins |

The documented account passwords are public development defaults.
They must not be used for shared or production deployments.

The default JWT secret is also intended exclusively for local
development.

### 15.2. Token Configuration Properties

The backend reads token expiration values using the following
Spring configuration properties:

```properties
app.jwt.expiration-ms=${JWT_EXPIRATION_MS:3600000}
app.jwt.refresh-expiration-ms=${REFRESH_TOKEN_EXPIRATION_MS:604800000}
```

Token expiration values are specified in milliseconds.

The following legacy properties are not consumed by the current
implementation:

```properties
app.jwt.expiration-minutes
app.jwt.issuer
app.auth.refresh-token-days
```

Existing local configurations should be updated to use the supported
property names.

### 15.3. Frontend

| Variable | Default Behavior | Description |
| --- | --- | --- |
| `VITE_API_URL` | Same-origin API requests | Backend origin for direct API communication |

Example:

```env
VITE_API_URL=http://localhost:8080
```

The API origin should not contain a trailing slash.

Variables prefixed with `VITE_` may be exposed to the browser.
Confidential information must not be placed in frontend environment
variables.

## 16. Running the Application

Start the backend and frontend in separate terminals.

### 16.1. Backend

From the project root:

```powershell
cd backend

$env:DB_PASSWORD="your-mysql-password"

.\mvnw.cmd spring-boot:run
```

The default backend URL is:

```text
http://localhost:8080
```

For Linux or macOS:

```bash
cd backend

export DB_PASSWORD="your-mysql-password"

./mvnw spring-boot:run
```

The required local application configuration must exist before
starting the backend.

### 16.2. Frontend

Open a separate terminal from the project root:

```powershell
cd frontend

npm ci

npm run dev
```

The frontend normally runs at:

```text
http://localhost:5173
```

Open the URL displayed by the Vite development server.

### 16.3. Frontend and Backend Communication

The Vite development server proxies requests beginning with `/api`
to:

```text
http://localhost:8080
```

This allows same-origin API communication through the frontend
development server.

For separate frontend and backend origins, configure the frontend:

```env
VITE_API_URL=http://localhost:8080
```

Configure the backend to permit the frontend origin:

```powershell
$env:CORS_ALLOWED_ORIGINS="http://localhost:5173"
```

`VITE_API_URL` identifies the backend origin.

`CORS_ALLOWED_ORIGINS` identifies the frontend origins permitted
to access the backend directly.

## 17. Development Accounts

The application supports automatic development account initialization
through `DataInitializer`.

### Placement Officer Account

| Property | Value |
| --- | --- |
| Username | `admin` |
| Password | `Admin@12345` |
| Role | `ADMIN` |

The placement officer account is initialized when:

- Administrative seeding is enabled.
- The administrator table is empty.
- The configured seed password satisfies the initialization length
  requirement of at least eight characters.

Existing placement officer accounts are not overwritten.

### Student Account

| Property | Value |
| --- | --- |
| Username | `student` |
| Password | `Student@12345` |
| Role | `STUDENT` |

The development student account is initialized when student seeding
is enabled and the configured username does not already exist.

The student seed creates an authentication account without a profile.

The student must complete the required profile information after
signing in.

### Disabling Development Accounts

Disable automatic account initialization using:

```powershell
$env:ADMIN_SEED_ENABLED="false"
$env:STUDENT_SEED_ENABLED="false"
```

Disabling account initialization does not remove or change previously
created accounts.

Development accounts must be secured or removed separately before
deployment to a shared environment.

## 18. Building the Application

### 18.1. Backend Build

From the project root:

```powershell
cd backend

.\mvnw.cmd clean package
```

The generated build output is available in:

```text
backend/target/
```

Based on the configured Maven artifact name and version, the expected
executable JAR is:

```text
offer_desk-0.0.1-SNAPSHOT.jar
```

To run the packaged backend from the backend directory:

```powershell
$env:DB_PASSWORD="your-mysql-password"

java -jar target/offer_desk-0.0.1-SNAPSHOT.jar
```

Use the actual generated JAR filename if the project version changes.

### 18.2. Frontend Build

From the project root:

```powershell
cd frontend

npm ci

npm run build
```

The optimized frontend build is generated in:

```text
frontend/dist/
```

### 18.3. Frontend Build Preview

From the frontend directory:

```powershell
npm run preview
```

The preview server is intended for local verification of the
production build.

It is not intended to serve as the production hosting server.

## 19. Testing and Code Quality

### 19.1. Backend Testing

The backend contains automated unit and integration tests.

The test configuration uses an in-memory H2 database with development
account seeding disabled.

A running MySQL server is not required for the configured backend
test suite.

Run the backend tests:

```powershell
cd backend

.\mvnw.cmd test
```

Run the complete Maven verification lifecycle:

```powershell
.\mvnw.cmd clean verify
```

Test reports are generated in:

```text
backend/target/surefire-reports/
```

### 19.2. Test Coverage Scope

The backend test suite covers:

- Application context initialization.
- Placement officer account lookup.
- Authentication endpoints.
- JWT generation and validation.
- Refresh-token rotation.
- Security exception handling.
- CORS behavior.
- Centralized exception handling.
- Development data initialization.
- Placement-drive operations.
- Application eligibility.
- Student account management.
- Student profile management.
- Role-based access restrictions.
- Applicant management.
- Finalization and publication.

The source inventory contains:

| Metric | Count |
| --- | --- |
| Backend test source files | 18 |
| Test classes containing test methods | 17 |
| Statically identified `@Test` methods | 68 |

One test source file provides shared test-data utilities.

These figures describe the test source inventory and do not represent
a current test execution result. The suite includes authentication,
authorization, business-rule, HTTP access logging, and audit-logging
coverage.

### 19.3. Frontend Code Quality

Run ESLint:

```powershell
cd frontend

npm run lint
```

Verify the frontend production build:

```powershell
npm run build
```

Automated frontend unit and integration tests are not currently
implemented.

### 19.4. Backend Logging

The backend writes three categories of logs through Logback:

| Logger / File | Contents |
| --- | --- |
| Application root → `logs/application.log` | Startup, diagnostics, and sanitized unexpected errors |
| `offerdesk.access` → `logs/access.log` | HTTP method, normalized path, status, duration, request ID |
| `offerdesk.audit` → `logs/audit.log` | Authentication, authorization, and important business events |

When the backend is started from the `backend/` directory, log files
are created under `backend/logs/` by default. Daily and size-based
rotation, GZIP archives, 30-day retention, and a 300 MB archive size
cap are configured in `logback-spring.xml`. The `test` profile logs
to the console only.

Audit success events for transactional operations are recorded after
commit. Request IDs are generated per API request, returned in the
`X-Request-ID` response header, and included in access and audit log
lines. Runtime log directories and archives are excluded from Git.

### 19.5. Functional Verification

The following operations should be verified before releasing changes:

- Public placement-drive browsing.
- Placement officer and student authentication.
- Invalid credential handling.
- Student account creation.
- Student profile creation and modification.
- Administrative student profile modification.
- Placement-drive creation and modification.
- Eligible and ineligible applications.
- Duplicate-application prevention.
- Applicant review and removal.
- Placement-drive finalization.
- Public finalized applicant retrieval.
- Unauthorized access restrictions.
- Access-token refresh.
- Session restoration.
- Logout.
- Responsive interface behavior.

H2-based testing does not replace database compatibility testing
against MySQL.

## 20. Database Schema Management

The development configuration uses Hibernate automatic schema
management:

```properties
spring.jpa.hibernate.ddl-auto=update
```

The test configuration uses:

```properties
spring.jpa.hibernate.ddl-auto=create-drop
```

Flyway and Liquibase are not currently implemented.

### Manual Database Migrations

The repository includes the following manual migration scripts:

```text
backend/src/main/resources/db/manual/student_auth_migration.sql

backend/src/main/resources/db/manual/student_directory_migration.sql
```

These scripts support upgrades of existing database schemas.

They are not automatically executed by a configured migration
framework.

Fresh installations use the application entity mappings for
schema initialization.

Before executing a manual migration:

- Create a complete database backup.
- Review the SQL script.
- Verify compatibility with the existing database schema.
- Test the migration in a separate environment.
- Execute the scripts only when their applicable migration
  requirements are satisfied.

Version-controlled database migration management is recommended
before deployment across multiple environments.

## 21. Security Considerations

### 21.1. Implemented Security Controls

- BCrypt password hashing.
- JWT signature and expiration validation.
- Role-based backend authorization.
- Method-level access restrictions.
- Refresh-token expiration and rotation.
- Refresh-token revocation.
- Stateless HTTP authentication.
- Backend request validation.
- Configurable CORS restrictions.
- Generic authentication failure responses.

### 21.2. Sensitive Information Management

The following information must not be committed to the repository:

- Database passwords.
- JWT signing secrets.
- Production credentials.
- Access tokens.
- Refresh tokens.
- Confidential environment configuration.
- Real student records.
- Database exports containing personal information.

Configuration templates may contain placeholders or explicitly
designated development defaults.

Local configuration files should obtain confidential values through
environment variables rather than hardcoded credentials.

### 21.3. Student Credential and Privacy Risk

The current student account creation mechanism uses the roll number
as the username and the register number as the initial password.

The public finalized-applicant API also exposes student roll numbers
and register numbers.

This combination creates a significant account security risk because
publicly accessible identifiers may reveal student login credentials.

Before deployment:

- Replace register-number-based passwords with secure, randomly
  generated temporary credentials.
- Require students to establish independent passwords.
- Implement password change and recovery mechanisms.
- Remove unnecessary identifiers from public API responses.
- Review access restrictions for finalized applicant information.

The current implementation should not be used with real student
records in a publicly accessible environment until these issues
are addressed.

### 21.4. Production Security Requirements

Before production deployment:

- Replace the default JWT signing secret.
- Disable development account initialization.
- Secure or remove existing development accounts.
- Externalize confidential configuration.
- Use HTTPS.
- Restrict CORS to trusted origins.
- Use a dedicated database account.
- Implement authentication rate limiting.
- Implement secure password lifecycle management.
- Review browser-side token storage.
- Consider hashed refresh-token persistence.
- Review access-token revocation requirements.
- Review and harden the existing audit and access logging for
  production retention, monitoring, and alerting requirements.
- Review public exposure of student information.
- Introduce version-controlled database migrations.
- Perform dependency and application security verification.

These measures are recommended improvements and are not presented
as implemented features.

## 22. Known Limitations

### Functional Limitations

- Placement-drive deletion is not implemented.
- Student account deletion is not implemented.
- Password change and password reset are not implemented.
- Descriptive eligibility criteria are not automatically evaluated.
- Minimum CGPA eligibility is enforced by the backend rather than
  by the frontend application form.
- The frontend does not directly consume every available backend
  endpoint.

### Security Limitations

- Student initial passwords are derived from register numbers.
- Public finalized applicants include student roll and register numbers.
- Refresh tokens are stored as plaintext UUID values.
- Authentication tokens are stored in browser `localStorage`.
- Access tokens remain valid until expiration after logout.
- Login rate limiting and account lockout are not implemented.
- HTTPS enforcement is not implemented.
- Secure cookie-based authentication is not implemented.
- Physical log-file rollover has not been operationally verified
  under load.

### Technical Limitations

- Database schema management uses Hibernate automatic updates.
- Database migrations require manual execution.
- Frontend automated tests are not implemented.
- H2 tests do not provide complete MySQL-specific verification.
- The student directory interface may fall back to applicant records
  if the administrative student-directory request fails.
- No dedicated production configuration profile is implemented.
- No automated CI/CD workflow is configured.

## 23. Repository Management

The repository contains application source code, test code, dependency
configuration, build configuration, environment templates, and project
documentation.

The root `.gitignore` is organized into frontend, backend, and common
sections.

Generated directories and confidential local configuration are
excluded from version control.

Important ignored paths include:

```text
frontend/node_modules/
frontend/dist/
frontend/.vite/
backend/target/
backend/src/main/resources/application.properties
backend/logs/
logs/
*.log
```

Local environment files, IDE-generated files, and operating-system
temporary files are also excluded.

The following files should remain tracked:

- Backend and frontend source files.
- Automated test files.
- `pom.xml`.
- Maven Wrapper scripts and configuration.
- `package.json`.
- `package-lock.json`.
- `application.properties.example`.
- `logback-spring.xml`.
- `.env.example`.
- Manual database migration scripts.
- `.gitignore`.
- `README.md`.

This README serves as the central project documentation.

## 24. Troubleshooting

### Database Connection Failure

Verify that:

- MySQL is running.
- The configured database host and port are correct.
- The database username is correct.
- `DB_PASSWORD` is defined in the backend terminal.
- The configured database account has the required permissions.
- The local `application.properties` file exists.

### Backend Port Already in Use

The default backend port is `8080`.

Stop the conflicting application or configure a different backend
port and update the frontend API configuration accordingly.

### Frontend Installation Failure

Verify that a compatible Node.js and npm version is installed.

From the frontend directory:

```powershell
npm ci
```

### Frontend Cannot Connect to Backend

Verify that:

- The backend is running.
- The backend port is correct.
- The Vite proxy target is correct.
- `VITE_API_URL` is correct when explicitly configured.
- The frontend origin is permitted by the backend CORS configuration
  when direct cross-origin requests are used.

### Authentication Failure

Verify that:

- The account exists.
- The username and password are correct.
- The appropriate login interface is selected.
- Development account initialization is enabled when required.
- The JWT signing configuration is consistent.
- The access or refresh token has not expired.

### Unexpected Token Expiration

Ensure that the local backend configuration uses:

```properties
app.jwt.expiration-ms
app.jwt.refresh-expiration-ms
```

Legacy minute-based and day-based configuration properties are not
consumed by the current implementation.

### Student Application Rejected

Verify that:

- The student is authenticated.
- The student profile is complete.
- The application deadline has not passed.
- The student's department is eligible.
- The student's CGPA meets the minimum requirement.
- The student has not already applied.
- The placement drive has not been finalized.