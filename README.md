# Java Desktop Quiz Management System

A Java Swing desktop application for user sign-up and login, taking quizzes, viewing scores, and entering quiz questions through an admin screen. The application stores its data in MySQL.

## Requirements

- JDK 8 or newer
- MySQL Server
- MySQL Connector/J (JDBC driver)
- IntelliJ IDEA, NetBeans, or another Java IDE (optional)

## Database setup

Start MySQL and create the database:

```sql
CREATE DATABASE quizdb;
USE quizdb;
```

The code expects these tables and columns. Create them before running the application:

```sql
CREATE TABLE login (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(150) NOT NULL
);

CREATE TABLE questions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    question_text TEXT NOT NULL,
    option_a VARCHAR(500) NOT NULL,
    option_b VARCHAR(500) NOT NULL,
    option_c VARCHAR(500) NOT NULL,
    option_d VARCHAR(500) NOT NULL,
    correct_option VARCHAR(20) NOT NULL
);

CREATE TABLE score (
    username VARCHAR(100) PRIMARY KEY,
    user_score INT NOT NULL DEFAULT 0
);

CREATE TABLE adminLoginTable (
    id INT PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL
);
```

The admin screen reads the record with `id = 3`; add the admin credentials you want to use, for example:

```sql
INSERT INTO adminLoginTable (id, username, password)
VALUES (3, 'admin', 'change-this-password');
```

Add questions using the admin screen, or insert them directly. `correct_option` should match the option format expected by the application (for example `A`, `B`, `C`, or `D`).

## Configure MySQL connection

The source currently has a local database URL and credentials in several Java classes. Update the connection settings in `UserLogin.java`, `UserSignup.java`, `QuestionLevelChoice.java`, `QuizWindow.java`, `adminLogin.java`, and `Logintableshowinfrontend.java` to match your MySQL username and password. Do not commit real credentials to a public repository; move them to environment variables or a local configuration file for your own deployment.

The connection URL is in this form:

```text
jdbc:mysql://localhost:3306/quizdb
```

## Add the JDBC driver

This repository does not include a Maven or Gradle build file. Download MySQL Connector/J from the official MySQL site and add its JAR to the project classpath:

- **IntelliJ IDEA:** `File` → `Project Structure` → `Modules` → `Dependencies` → `+` → `JARs or directories`.
- **NetBeans:** right-click the project → `Properties` → `Libraries` → `Add JAR/Folder`.
- **Command line:** include the connector JAR in the classpath when compiling and running.

## Run the application

Open the project in your IDE, make sure `src` is marked as a source folder, and run the class containing the application's first screen. `Main.java` currently only prints `Hello world!`; it does not launch the quiz UI. To run the UI directly, inspect `FirstChoiceFrame.java` and run its class if it has a `main` method, or add a launcher that creates the intended starting window on the Swing event dispatch thread.

For a class with a `main` method, command-line usage is:

```bash
javac -cp ".;path/to/mysql-connector-j.jar" -d out src/*.java
java -cp "out;path/to/mysql-connector-j.jar" FirstChoiceFrame
```

On macOS/Linux, replace the classpath semicolon (`;`) with a colon (`:`). Replace `FirstChoiceFrame` with the actual launcher class if needed.

## Troubleshooting

- **Communications link failure:** confirm MySQL is running and the host/port in the JDBC URL are correct.
- **Unknown database `quizdb`:** create the database using the SQL above.
- **No suitable driver / driver class not found:** add MySQL Connector/J to the runtime classpath.
- **Table doesn't exist / unknown column:** create the tables with the expected names and columns above.
- **Login or admin screen fails to connect:** check the configured database credentials and that the MySQL account can access `quizdb`.

## Project structure

Java source files are in `src/`. The UI is built with Swing, and database access uses JDBC.
