# Library Management System

A full-stack Library Management System that allows administrators to manage books, members, and loans, while students can browse the book catalogue, register, log in, and request books online.

## Technologies Used

| Component | Technology |
|---|---|
| Backend | Spring Boot 3.5 |
| Programming Language | Java 21 |
| Frontend | React 19 + Vite |
| Database | SQLite |
| API | REST API |
| Authentication | Session-based authentication |
| Build Tool | Maven |
| Deployment | Render + Vercel |
| Version Control | Git + GitHub |

## Features

### Admin Features
- Add, update, delete, and search books.
- Add, update, delete, and search members.
- Issue books to members.
- Return issued books.
- Track loan history, including issue, due, and return dates.
- Approve or reject student book requests.
- Manage library records through the admin dashboard.

### Student Features
- Register and log in securely.
- Browse the available book catalogue.
- Search for books.
- Submit book requests.
- Track the status of submitted requests.

### Additional Features
- Role-based access control (`ADMIN` and `STUDENT`).
- Session-based authentication.
- RESTful API architecture.
- Database initialization on application startup.
- Loan and book request history preservation.
- Responsive React frontend.

## Project Structure

```text
SDA PROJECT/
│
├── LibraryManagementSystem/
│   ├── pom.xml
│   ├── Dockerfile
│   ├── library.db
│   │
│   └── src/main/java/com/library/
│       ├── Main.java
│       ├── AdminSetup.java
│       │
│       ├── controller/
│       │   ├── LoginController.java
│       │   ├── MemberController.java
│       │   ├── BookController.java
│       │   ├── LoanController.java
│       │   └── BookRequestController.java
│       │
│       ├── service/
│       │   ├── MemberService.java
│       │   ├── BookService.java
│       │   ├── LoanService.java
│       │   └── BookRequestService.java
│       │
│       ├── dao/
│       │   ├── UserDAO.java
│       │   ├── MemberDAO.java
│       │   ├── BookDAO.java
│       │   ├── LoanDAO.java
│       │   └── BookRequestDAO.java
│       │
│       ├── model/
│       │   ├── User.java
│       │   ├── Member.java
│       │   ├── Book.java
│       │   ├── Loan.java
│       │   └── BookRequest.java
│       │
│       └── util/
│           ├── DatabaseConnection.java
│           ├── DatabaseInitializer.java
│           └── PasswordUtil.java
│
└── library-website/
    ├── package.json
    ├── index.html
    └── src/
        ├── App.jsx
        └── App.css
```

## System Architecture

The backend follows a layered architecture:

**Controller → Service → DAO → Database**

- **Controller Layer:** Handles incoming HTTP requests and API responses.
- **Service Layer:** Contains application business logic.
- **DAO Layer:** Handles database operations.
- **Model Layer:** Defines application data objects.
- **Database Layer:** Stores books, members, users, loans, and book requests.

## Prerequisites

Install the following before running the project:

- Java Development Kit (JDK) 21
- Maven 3.9 or newer
- Node.js 18 or newer
- npm
- IntelliJ IDEA or another Java IDE (optional)

## Running the Project Locally

### 1. Start the Backend

Open a terminal and navigate to the backend directory:

```bash
cd LibraryManagementSystem
```

Run the Spring Boot application:

```bash
mvn spring-boot:run
```

The backend API will be available at:

```text
http://localhost:8081
```

Database tables are initialized automatically when the application starts, if they do not already exist.

**Important:** Run the backend from inside the `LibraryManagementSystem` directory because the SQLite database path is relative:

```text
jdbc:sqlite:library.db
```

### 2. Configure the Frontend API

Open:

```text
library-website/src/App.jsx
```

For local development, set:

```javascript
const API = 'http://localhost:8081/api';
```

Before deploying, restore the production backend URL.

### 3. Start the Frontend

Open another terminal and navigate to the frontend directory:

```bash
cd library-website
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

Open the application:

```text
http://localhost:5173
```

Use this exact address for local testing because the backend CORS configuration allows this origin.

## Default Admin Account

For an empty database, the default administrator account can be created using `AdminSetup.java`.

| Field | Value |
|---|---|
| Email | `admin@library.com` |
| Password | `Admin@12345` |
| Role | `ADMIN` |

**Security Note:** Change the default administrator password before using the application in a real environment.

## API Endpoints

| Module | Endpoint | Description |
|---|---|---|
| Authentication | `/api/auth/login` | User login |
| Authentication | `/api/auth/register` | Student registration |
| Authentication | `/api/auth/me` | Get logged-in user |
| Authentication | `/api/auth/logout` | User logout |
| Books | `/api/books` | List and add books |
| Books | `/api/books/search` | Search books |
| Books | `/api/books/{id}` | Update or delete a book |
| Members | `/api/members` | List and add members |
| Members | `/api/members/search` | Search members |
| Members | `/api/members/{id}` | Update or delete a member |
| Loans | `/api/loans/issue` | Issue a book |
| Loans | `/api/loans/return/{id}` | Return a book |
| Requests | `/api/requests` | Submit a book request |
| Requests | `/api/requests/my` | View student requests |
| Requests | `/api/requests/{id}/approve` | Approve a request |
| Requests | `/api/requests/{id}/reject` | Reject a request |

Administrative operations are protected by server-side session and role checks.

## Database

The application uses SQLite for data storage.

The database contains the following main tables:

- `books` – Stores book information.
- `members` – Stores library member information.
- `users` – Stores user login credentials and roles.
- `loans` – Stores book issue and return records.
- `book_requests` – Stores student book requests and their statuses.

Loan and request records retain historical book and member information when related records are deleted.

## Configuration

The backend configuration is located at:

```text
src/main/resources/application.properties
```

Example:

```properties
server.port=8081
server.servlet.session.cookie.same-site=none
server.servlet.session.cookie.secure=true
```

For local development over HTTP, configure the session cookies appropriately. For production deployment over HTTPS, use secure cookie settings.

## Docker Deployment

Build the backend Docker image:

```bash
cd LibraryManagementSystem
docker build -t library-backend .
```

Run the container:

```bash
docker run -p 8081:8081 library-backend
```

The Docker configuration supports the `PORT` environment variable used by Render, with port `8081` as the default.

**Database Note:** The SQLite database inside a Docker container requires persistent storage for production data. A normal container filesystem may not retain changes across redeployments.

## Deployment

The project is deployed using:

| Component | Platform |
|---|---|
| Frontend | Vercel |
| Backend | Render |
| Source Code | GitHub |

- **Frontend:** https://library-website-ruddy.vercel.app/
- **Backend:** https://library-managment-system-36nl.onrender.com
- **GitHub Repository:** https://github.com/KhanFahad29/Library-Managment-System-

## Troubleshooting

| Problem | Possible Solution |
|---|---|
| Frontend displays old server data | Check the API URL in `App.jsx`. |
| CORS error | Use `http://localhost:5173` for local testing. |
| Port 8081 already in use | Stop the other process or configure another port. |
| Database connection failed | Run the backend from the `LibraryManagementSystem` directory. |
| Login session does not persist | Check session cookie and CORS configuration. |
| Java version error | Verify that `java -version` reports Java 21. |
| Backend takes time to respond | A free Render instance may be waking up after inactivity. |

## Authors

- **Hafiz Muhammad Fahad Ullah Khan**
- **Ahmad Bilal**

---

**Library Management System**  
