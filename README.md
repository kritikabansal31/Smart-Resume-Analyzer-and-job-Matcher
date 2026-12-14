# Smart Resume Analyzer & Job Matcher
### Terminal-Based Java Application

---

## Project Overview

**Smart Resume Analyzer** is an object-oriented Java console application designed to streamline talent evaluation and candidate screening. It allows candidates and hiring managers to:
- Register and authenticate candidate accounts securely.
- Parse plain-text (.txt) resumes and extract key sections (skills, experience, education, projects, certifications).
- Compare candidate skill sets against specific job opening requirements using set operations.
- Generate compatibility match percentages and identify missing skill gaps.
- Rank candidates on a job leaderboard using the Java Stream API.
- Dispatch asynchronous notification events using a multithreaded Producer-Consumer queue.

---
.
## Core Java Concepts Implemented

| Concept | Implementation Details |
|---|---|
| **Classes & Objects** | Encapsulated domain models (`Candidate`, `Job`, `Resume`, `MatchResult`) |
| **Encapsulation** | Private instance variables with strict getters and setters |
| **Inheritance** | `Candidate` extends `Person` base entity |
| **Interfaces & Polymorphism** | `Printable` interface implemented by `Person`, `Job`, `Resume`, and `MatchResult` |
| **Generics** | `GenericPrinter<T extends Printable>` utility for generic entity printing |
| **Collections Framework** | `ArrayList` (dynamic lists), `HashSet` (unique skill tokens), `HashMap` |
| **String & StringBuilder** | Dynamic document processing in `ResumeParser` |
| **File Handling (I/O)** | Safe `BufferedReader` and `FileReader` using try-with-resources |
| **Multithreading** | Producer-Consumer architecture (`NotificationProducer`, `NotificationConsumer`) |
| **Inter-Thread Communication** | Synchronized bounded queue with `wait()` and `notifyAll()` in `NotificationBuffer` |
| **Stream API & Lambdas** | `filter`, `map`, `sorted`, `distinct`, `limit`, and `skip` in `JobMatcher` |
| **Database Connectivity (JDBC)** | Relational persistence with transactions, `PreparedStatement`, and SQL injection defense |

---

## Project Architecture

```
.
├── src/
│   ├── Main.java                 # Entry point, menu navigation, session management
│   ├── Person.java               # Abstract parent class (Encapsulation & Inheritance)
│   ├── Candidate.java            # Candidate domain model (extends Person, implements Printable)
│   ├── Printable.java            # Interface defining entity printable contracts
│   ├── GenericPrinter.java       # Generic class bounded by <T extends Printable>
│   ├── Resume.java               # Model representing parsed candidate resume data
│   ├── Job.java                  # Model representing employer job requirements
│   ├── MatchResult.java          # Model capturing match scores and missing skill gaps
│   ├── ResumeParser.java         # Document parser for extracting resume sections
│   ├── JobMatcher.java           # Skill matching logic utilizing Streams and Lambdas
│   ├── NotificationBuffer.java   # Synchronized buffer for multithreaded messaging
│   ├── NotificationProducer.java # Runnable producer thread
│   ├── NotificationConsumer.java # Runnable consumer thread
│   ├── CandidateDAO.java         # Relational database operations for candidate accounts
│   ├── ResumeDAO.java            # Relational database operations for resume records
│   ├── JobDAO.java               # Relational database operations for job vacancies
│   ├── MatchResultDAO.java       # Relational database operations for match scores
│   ├── DatabaseConnection.java   # MySQL JDBC singleton connection provider
│   └── DatabaseSetup.java        # Automatic database schema and table initialization
│
├── database/
│   └── setup.sql                 # SQL schema script to configure MySQL tables
│
├── sample_resume/
│   ├── sample_resume.txt         # General sample candidate resume
│   ├── resume_backend_dev.txt    # Backend Java specialist sample resume
│   └── resume_fullstack_dev.txt  # Full-stack developer sample resume
│
├── lib/
│   └── mysql-connector-j-26.10.0.jar  # MySQL JDBC Driver
│
├── compile.bat                   # Script to build Java bytecode into out/
├── compile_and_run.bat           # One-click script to compile and launch the application
└── check_db.bat                  # Script to verify MySQL database health
```

---

## Setup & Execution Guide

### Prerequisites
1. **Java Development Kit (JDK 8 or higher)** installed and added to your `PATH`.
2. **MySQL Server** installed and running on `localhost:3306`.
3. MySQL JDBC Driver located inside the `lib/` directory (`lib/mysql-connector-j-26.10.0.jar`).

### Database Setup
1. Log in to MySQL command line or MySQL Workbench:
   ```bash
   mysql -u root -p
   ```
2. Execute the setup script:
   ```sql
   source database/setup.sql;
   ```
   *(Alternatively, run the queries inside `database/setup.sql` in MySQL Workbench.)*
3. Configure your local MySQL password in `src/DatabaseConnection.java`:
   ```java
   private static final String PASSWORD = "your_mysql_password";
   ```

### Compile & Launch
- Run the build and launch script:
  ```cmd
  compile_and_run.bat
  ```
- Or run manually from the terminal:
  ```cmd
  javac -cp "lib/mysql-connector-j-26.10.0.jar" -d out src/*.java
  java -cp "out;lib/mysql-connector-j-26.10.0.jar" Main
  ```

---

## Application Navigation Flow

```
========================================
         SMART RESUME ANALYZER          
========================================
  1.  Register Candidate Profile
  2.  Candidate Login
  3.  Upload Resume (.txt file)
  4.  View Current Resume Details
  5.  Post Job Requirements
  6.  Match Resume Against Job Opening
  7.  View Candidate Matching History
  8.  Rank Applicants by Job Compatibility
  9.  Analyze Missing Skill Gaps
 10.  List All Registered Candidates
 11.  Logout Current Session
 12.  Execute Multithreading Notification Demo
 13.  Exit Application
========================================
```

1. **Register & Login**: Create an account and log in to begin a candidate session.
2. **Upload Resume**: Provide the path to a `.txt` resume (e.g. `sample_resume\resume_backend_dev.txt`).
3. **Explore Openings & Match**: Post new job openings or match against existing jobs to view immediate percentage ratings and missing skill gaps.
4. **Rank Applicants**: View a sorted leaderboard of all candidates evaluated for a specific role.
5. **Multithreading**: Option 12 initiates background Producer-Consumer thread communication using thread-safe synchronization.

---

## Viva & Technical Evaluation Q&A

- **Q: How does the application demonstrate Polymorphism?**
  - **A**: The `Printable` interface declares `void printDetails()`. Classes `Person`, `Candidate`, `Job`, `Resume`, and `MatchResult` each provide specialized implementations. The `GenericPrinter<T extends Printable>` class accepts any of these types polymorphically.
- **Q: Why use Bounded Generics (`<T extends Printable>`)?**
  - **A**: It guarantees type-safety at compile time while allowing reusable utility methods to invoke `printDetails()` across diverse entities without explicit type casting.
- **Q: How does Inter-Thread Communication work here?**
  - **A**: In `NotificationBuffer`, `produce()` places an alert into the buffer and calls `notifyAll()` to wake consumer threads. If the buffer is full, it invokes `wait()`, releasing the intrinsic monitor lock.
- **Q: Why use `PreparedStatement` over `Statement` in DAO classes?**
  - **A**: `PreparedStatement` pre-compiles parameterized SQL queries, protecting against SQL injection attacks and improving execution efficiency.
- **Q: How is the Stream API utilized in candidate matching?**
  - **A**: Skill strings are split and filtered into unique normalized sets. Streams filter intersecting skills, compute skill difference gaps, sort match percentages, and collect analytical aggregates.
