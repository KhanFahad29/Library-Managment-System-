# Library Management System

A full-stack library management web application. Admins manage books, members and loans. Students browse the catalogue and request books.

- **Backend:** Spring Boot 3.5 (Java 21), REST API, SQLite
- **Frontend:** React 19 + Vite
- **Auth:** session-based login with two roles, `ADMIN` and `STUDENT`

## Features

**Admin**
- Add, edit, delete and search books
- Add, edit, delete and search members
- Issue and return books (loan tracking with issue, due and return dates)
- Approve or reject book requests from students

**Student**
- Register and log in
- Browse and search the book catalogue
- Request books and track the status of their requests

## Project structure

```
SDA PROJECT/
│
├── LibraryManagementSystem/
│   ├── pom.xml
│   ├── Dockerfile
│   ├── library.db
│   │
│   └── src/
│       └── main/
│           └── java/
│               └── com/
│                   └── library/
│                       ├── Main.java
│                       ├── AdminSetup.java
│                       │
│                       ├── controller/
│                       │   ├── LoginController.java
│                       │   ├── MemberController.java
│                       │   ├── BookController.java
│                       │   ├── LoanController.java
│                       │   └── BookRequestController.java
│                       │
│                       ├── service/
│                       │   ├── MemberService.java
│                       │   ├── BookService.java
│                       │   ├── LoanService.java
│                       │   └── BookRequestService.java
│                       │
│                       ├── dao/
│                       │   ├── UserDAO.java
│                       │   ├── MemberDAO.java
│                       │   ├── BookDAO.java
│                       │   ├── LoanDAO.java
│                       │   └── BookRequestDAO.java
│                       │
│                       ├── model/
│                       │   ├── User.java
│                       │   ├── Member.java
│                       │   ├── Book.java
│                       │   ├── Loan.java
│                       │   └── BookRequest.java
│                       │
│                       └── util/
│                           ├── DatabaseConnection.java
│                           ├── DatabaseInitializer.java
│                           └── PasswordUtil.java
│
└── library-website/
    ├── package.json
    ├── index.html
    └── src/
        ├── App.jsx
        └── App.css
```

The backend follows a layered design: **controller -> service -> DAO -> database**.

## Prerequisites

- Java 21 (JDK)
- Maven 3.9+ (or IntelliJ IDEA, which includes it)
- Node.js 18 or newer, with npm

## Run locally

### 1. Start the backend

```bash
cd LibraryManagementSystem
mvn spring-boot:run
```

The API runs at **http://localhost:8081**. Tables are created automatically on startup if they are missing.

Run the backend from inside the `LibraryManagementSystem` folder. The database path is relative (`jdbc:sqlite:library.db`).

### 2. Point the frontend at your local backend

In `library-website/src/App.jsx`, set the API address:

```js
const API = 'http://localhost:8081/api'
```

The default value points to the deployed Render server. Change it back before you deploy.

### 3. Start the frontend

```bash
cd library-website
npm install
npm run dev
```

Open **http://localhost:5173**. Use this exact address, because the backend only allows CORS requests from `http://localhost:5173`.

## Default admin account

| Field | Value |
|---|---|
| Email | `admin@library.com` |
| Password | `Admin@12345` |

If you start with an empty database, run `AdminSetup.java` once to create this account. Change the password for any real deployment.

## API overview

| Area | Base path | Main endpoints |
|---|---|---|
| Auth | `/api/auth` | `POST /login`, `POST /register`, `GET /me`, `POST /logout` |
| Books | `/api/books` | list, add, `GET /search`, `PUT /{id}`, `DELETE /{id}` |
| Members | `/api/members` | list, add, `GET /search`, `PUT /{id}`, `DELETE /{id}` |
| Loans | `/api/loans` | `POST /issue`, `PUT /return/{id}`, list |
| Requests | `/api/requests` | create, `GET /my`, `PUT /{id}/approve`, `PUT /{id}/reject` |

Admin-only actions are checked on the server using the logged-in session's role.

## Database

SQLite file `library.db` with these tables: `books`, `members`, `loans`, `users`, `book_requests`.

## Configuration notes

`src/main/resources/application.properties`:

```properties
server.port=8081
server.servlet.session.cookie.same-site=none
server.servlet.session.cookie.secure=true
```

The cookie settings are needed for a deployed site (HTTPS, frontend and backend on different domains). If login does not persist locally (for example in Safari), comment out the last two lines while testing, and restore them before deploying.

## Docker (backend only)

```bash
cd LibraryManagementSystem
docker build -t library-backend .
docker run -p 8081:8081 library-backend
```

The image uses the `PORT` environment variable if it is set (this is how Render provides the port), otherwise 8081.

## Troubleshooting

| Problem | Fix |
|---|---|
| Frontend shows data from the old server | `API` in `App.jsx` still points to Render |
| Browser shows a CORS error | Open the site at `http://localhost:5173`, not `127.0.0.1` |
| Port 8081 already in use | Stop the other program, or run with `--server.port=8082` and update `API` |
| `Database connection failed` | Start the backend from inside `LibraryManagementSystem` |
| Login works but you are logged out on refresh | Comment out the secure cookie lines (see Configuration notes) |
| Build errors about Java version | Check that `java -version` shows 21 |

## Authors

- Hafiz Muhammad Fahad Ullah Khan
- Ahmad Bilal
