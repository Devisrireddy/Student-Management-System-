# Student Management System

A full-stack web application to manage student records. Add, view, search, update and delete students from the browser.

## Tech stack

| Layer | Technology |
| --- | --- |
| Front end | HTML and CSS (pages are served by the Java back end) |
| Back end | Java 17 (built-in `com.sun.net.httpserver` web server, JDBC) |
| Database | SQL (SQLite file, created automatically) |
| Build tool | Maven |

## Features

- Add a student (roll number, name, email, department, year, phone)
- View all students in a table
- Search by name, roll number or department
- Edit and delete students
- Input validation and duplicate roll number check
- Safe SQL (prepared statements) and HTML escaping

## Project structure

```
student-management-system/
├── pom.xml
├── schema.sql
└── src/main/java/com/devisri/sms/
    ├── Main.java                 starts the server
    ├── StudentController.java    routes requests and validates input
    ├── StudentDao.java           all SQL queries (JDBC)
    ├── Database.java             connection and table creation
    ├── Student.java              data model
    └── Pages.java                HTML pages
```

## How to run

1. Install **Java 17 or newer** and **Maven**.
2. In the project folder run:

   ```
   mvn compile exec:java
   ```

3. Open **http://localhost:8080** in your browser.

The database file `students.db` is created in the project folder on first run.

## Pages

| URL | Method | What it does |
| --- | --- | --- |
| `/` | GET | List students (add `?q=text` to search) |
| `/add` | GET / POST | Show form / save a new student |
| `/edit?id=1` | GET / POST | Show form / update a student |
| `/delete` | POST | Delete a student |

## Author

Chenchu Devisri
