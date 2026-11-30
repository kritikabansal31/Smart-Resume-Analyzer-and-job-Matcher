-- ==============================================================
-- Smart Resume Analyzer & Job Matcher Database Setup Script
-- ==============================================================

CREATE DATABASE IF NOT EXISTS resume_analyzer;
USE resume_analyzer;

-- 1. Users Table (Authentication)
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    role ENUM('admin','candidate') DEFAULT 'candidate'
);

-- Default Admin User
INSERT IGNORE INTO users (user_id, username, password, email, role)
VALUES (1, 'admin', 'admin123', 'admin@example.com', 'admin');

-- 2. Candidates Table (Profile Details)
CREATE TABLE IF NOT EXISTS candidates (
    candidate_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(50),
    location VARCHAR(100),
    total_experience VARCHAR(50),
    education VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 3. Jobs Table (Job Postings & Requirements)
CREATE TABLE IF NOT EXISTS jobs (
    job_id INT AUTO_INCREMENT PRIMARY KEY,
    job_title VARCHAR(100) NOT NULL,
    company_name VARCHAR(100) DEFAULT 'TechCorp',
    description TEXT,
    location VARCHAR(100) DEFAULT 'Remote',
    experience_required DECIMAL(3,1) DEFAULT 0.0,
    education_required VARCHAR(100) DEFAULT 'Bachelor',
    created_by INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('active','closed') DEFAULT 'active'
);

-- 4. Resumes Table (Parsed Resume Storage)
CREATE TABLE IF NOT EXISTS resumes (
    resume_id INT AUTO_INCREMENT PRIMARY KEY,
    candidate_id INT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    content TEXT,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id) ON DELETE CASCADE
);

-- 5. Match Results Table (Compatibility Scores)
CREATE TABLE IF NOT EXISTS match_results (
    match_id INT AUTO_INCREMENT PRIMARY KEY,
    candidate_id INT NOT NULL,
    job_id INT NOT NULL,
    matching_score DECIMAL(5,2) NOT NULL,
    matched_skills INT DEFAULT 0,
    total_skills INT DEFAULT 0,
    missing_skills TEXT,
    matched_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id) ON DELETE CASCADE,
    FOREIGN KEY (job_id) REFERENCES jobs(job_id) ON DELETE CASCADE
);

-- Seed Sample Job Openings
INSERT IGNORE INTO jobs (job_id, job_title, company_name, description, location, created_by)
VALUES 
(1, 'Java Backend Developer', 'Apex Solutions', 'SKILLS:java, sql, spring boot, rest api, git\nDESC:Looking for a proactive Java backend engineer proficient in microservices and database design.', 'Remote', 1),
(2, 'Full Stack Web Developer', 'Innovatech', 'SKILLS:java, javascript, html, css, react, sql\nDESC:Seeking a full stack developer capable of building modern interactive web applications.', 'Bengaluru', 1);

SELECT 'Database configuration and schema creation completed successfully.' AS Status;
