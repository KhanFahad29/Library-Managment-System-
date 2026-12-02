
package com.library.util;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseInitializer {

    public static void createTables() {

        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement()) {

            st.execute("""
                CREATE TABLE IF NOT EXISTS books (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    author TEXT NOT NULL,
                    isbn TEXT UNIQUE,
                    quantity INTEGER NOT NULL
                )
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS members (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    email TEXT UNIQUE NOT NULL,
                    phone TEXT,
                    registration_date TEXT
                )
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS schema_migrations (
                    version INTEGER PRIMARY KEY
                )
            """);

            if (!migrationDone(con, 2)) {

                st.execute("PRAGMA foreign_keys = OFF");
                con.setAutoCommit(false);

                try {
                    migrateLoans(st);
                    migrateRequests(st);
                    migrateUsers(st);

                    st.execute(
                            "INSERT INTO schema_migrations(version) VALUES(2)"
                    );

                    con.commit();

                } catch (SQLException e) {
                    con.rollback();
                    throw e;

                } finally {
                    con.setAutoCommit(true);
                    st.execute("PRAGMA foreign_keys = ON");
                }
            }

            createFinalTables(st);

            System.out.println("Database initialized successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Database initialization failed!", e);
        }
    }

    private static boolean migrationDone(Connection con, int version)
            throws SQLException {

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT version FROM schema_migrations WHERE version=" + version
             )) {

            return rs.next();
        }
    }

    private static void migrateLoans(Statement st) throws SQLException {

        if (!tableExists(st, "loans")) {
            return;
        }

        boolean hasBookTitle = columnExists(st, "loans", "book_title");
        boolean hasMemberName = columnExists(st, "loans", "member_name");

        String bookTitle = hasBookTitle
                ? "COALESCE(l.book_title, b.title)"
                : "b.title";

        String memberName = hasMemberName
                ? "COALESCE(l.member_name, m.name)"
                : "m.name";

        st.execute("""
            CREATE TABLE loans_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                book_id INTEGER,
                member_id INTEGER,
                book_title TEXT,
                member_name TEXT,
                issue_date TEXT NOT NULL,
                due_date TEXT NOT NULL,
                return_date TEXT,
                FOREIGN KEY(book_id) REFERENCES books(id)
                    ON DELETE SET NULL,
                FOREIGN KEY(member_id) REFERENCES members(id)
                    ON DELETE SET NULL
            )
        """);

        st.execute("""
            INSERT INTO loans_new
            (id, book_id, member_id, book_title, member_name,
             issue_date, due_date, return_date)
            SELECT l.id, l.book_id, l.member_id,
                   """ + bookTitle + ", " + memberName + """
                   , l.issue_date, l.due_date, l.return_date
            FROM loans l
            LEFT JOIN books b ON l.book_id = b.id
            LEFT JOIN members m ON l.member_id = m.id
        """);

        st.execute("DROP TABLE loans");
        st.execute("ALTER TABLE loans_new RENAME TO loans");
    }

    private static void migrateRequests(Statement st) throws SQLException {

        if (!tableExists(st, "book_requests")) {
            return;
        }

        boolean hasBookTitle =
                columnExists(st, "book_requests", "book_title");

        boolean hasMemberName =
                columnExists(st, "book_requests", "member_name");

        String bookTitle = hasBookTitle
                ? "COALESCE(r.book_title, b.title)"
                : "b.title";

        String memberName = hasMemberName
                ? "COALESCE(r.member_name, m.name)"
                : "m.name";

        st.execute("""
            CREATE TABLE book_requests_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                book_id INTEGER,
                member_id INTEGER,
                book_title TEXT,
                member_name TEXT,
                status TEXT NOT NULL DEFAULT 'PENDING'
                    CHECK(status IN ('PENDING','APPROVED','REJECTED')),
                request_date TEXT NOT NULL,
                processed_date TEXT,
                FOREIGN KEY(book_id) REFERENCES books(id)
                    ON DELETE SET NULL,
                FOREIGN KEY(member_id) REFERENCES members(id)
                    ON DELETE SET NULL
            )
        """);

        st.execute("""
            INSERT INTO book_requests_new
            (id, book_id, member_id, book_title, member_name,
             status, request_date, processed_date)
            SELECT r.id, r.book_id, r.member_id,
                   """ + bookTitle + ", " + memberName + """
                   , r.status, r.request_date, r.processed_date
            FROM book_requests r
            LEFT JOIN books b ON r.book_id = b.id
            LEFT JOIN members m ON r.member_id = m.id
        """);

        st.execute("DROP TABLE book_requests");
        st.execute(
                "ALTER TABLE book_requests_new RENAME TO book_requests"
        );
    }

    private static void migrateUsers(Statement st) throws SQLException {

        if (!tableExists(st, "users")) {
            return;
        }

        st.execute("""
            CREATE TABLE users_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL CHECK(role IN ('ADMIN','STUDENT')),
                member_id INTEGER UNIQUE,
                FOREIGN KEY(member_id) REFERENCES members(id)
                    ON DELETE SET NULL
            )
        """);

        st.execute("""
            INSERT INTO users_new
            (id, name, email, password_hash, role, member_id)
            SELECT id, name, email, password_hash, role, member_id
            FROM users
        """);

        st.execute("DROP TABLE users");
        st.execute("ALTER TABLE users_new RENAME TO users");
    }

    private static void createFinalTables(Statement st)
            throws SQLException {

        st.execute("""
            CREATE TABLE IF NOT EXISTS loans (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                book_id INTEGER,
                member_id INTEGER,
                book_title TEXT,
                member_name TEXT,
                issue_date TEXT NOT NULL,
                due_date TEXT NOT NULL,
                return_date TEXT,
                FOREIGN KEY(book_id) REFERENCES books(id)
                    ON DELETE SET NULL,
                FOREIGN KEY(member_id) REFERENCES members(id)
                    ON DELETE SET NULL
            )
        """);

        st.execute("""
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL CHECK(role IN ('ADMIN','STUDENT')),
                member_id INTEGER UNIQUE,
                FOREIGN KEY(member_id) REFERENCES members(id)
                    ON DELETE SET NULL
            )
        """);

        st.execute("""
            CREATE TABLE IF NOT EXISTS book_requests (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                book_id INTEGER,
                member_id INTEGER,
                book_title TEXT,
                member_name TEXT,
                status TEXT NOT NULL DEFAULT 'PENDING'
                    CHECK(status IN ('PENDING','APPROVED','REJECTED')),
                request_date TEXT NOT NULL,
                processed_date TEXT,
                FOREIGN KEY(book_id) REFERENCES books(id)
                    ON DELETE SET NULL,
                FOREIGN KEY(member_id) REFERENCES members(id)
                    ON DELETE SET NULL
            )
        """);
    }

    private static boolean tableExists(Statement st, String table)
            throws SQLException {

        try (ResultSet rs = st.executeQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name='"
                        + table + "'")) {

            return rs.next();
        }
    }

    private static boolean columnExists(
            Statement st, String table, String column)
            throws SQLException {

        try (ResultSet rs = st.executeQuery(
                "PRAGMA table_info(" + table + ")")) {

            while (rs.next()) {
                if (column.equalsIgnoreCase(rs.getString("name"))) {
                    return true;
                }
            }
        }

        return false;
    }
}
