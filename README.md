# 🛡️ ExamGuard-X
### AI-Powered Zero-Trust Platform for Examination Paper Security

![Java](https://img.shields.io/badge/Java-Spring%20Boot-orange)
![React](https://img.shields.io/badge/Frontend-React-blue)
![Python](https://img.shields.io/badge/AI-Python-yellow)
![MySQL](https://img.shields.io/badge/Database-MySQL-blue)
![Security](https://img.shields.io/badge/Security-Zero%20Trust-green)
![License](https://img.shields.io/badge/Project-Academic-purple)

**ExamGuard-X** is an AI-powered, zero-trust examination security platform designed to protect question papers throughout their lifecycle. It aims to prevent unauthorized access, detect potential paper leaks, trace suspicious activities, and support digital forensic investigations across online and offline examination processes.

The platform combines Java-based backend security, AI-powered content analysis, and a modern React dashboard to provide centralized examination security management.

---

## 🚀 Key Features

### 🔐 1. Secure Question Paper Management
- Secure question paper creation and management.
- Paper approval and release workflows.
- AES-GCM encryption for sensitive paper data.
- SHA-256 integrity verification.
- Role-Based Access Control (RBAC).
- JWT-based authentication.

### 🤖 2. AI-Powered Leak Detection
- OCR-based text extraction using PaddleOCR.
- Text similarity analysis using TF-IDF.
- Cosine Similarity for detecting matching content.
- Suspicious content identification.
- Risk assessment for potential paper leaks.

### 📝 3. Online Examination Security
- Online examination management.
- Exam scheduling and student attempts.
- Answer submission and result management.
- Secure examination workflows.

### 🖨️ 4. Offline Examination Security
- Controlled question paper printing.
- Forensic watermarking for paper traceability.
- Print authorization management.
- Distribution tracking.
- Chain-of-custody monitoring.

### 🔍 5. Investigation and Threat Monitoring
- Security threat event monitoring.
- Failed login detection.
- Audit logging of important activities.
- Investigation support.
- Paper traceability and forensic evidence management.

### 📊 6. Security Dashboard
- Centralized security dashboard.
- Paper lifecycle monitoring.
- Examination management.
- Leak detection results.
- Audit logs and threat monitoring.
- System health monitoring.

---

## 🏗️ Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React.js, JavaScript, HTML5, CSS3 |
| Backend | Java, Spring Boot |
| Database | MySQL |
| Authentication | Spring Security, JWT, MFA, RBAC |
| AI Service | Python, FastAPI |
| OCR | PaddleOCR, OpenCV |
| AI Detection | TF-IDF, Cosine Similarity |
| Caching | Redis |
| Messaging | Apache Kafka |
| Security | AES-GCM, SHA-256 |
| Containerization | Docker |
| API Communication | REST APIs |

---

## 🏛️ System Architecture

```text
             EXAMGUARD-X PLATFORM
                      |
          +-----------+-----------+
          |                       |
     React Frontend          REST APIs
          |                       |
          +-----------+-----------+
                      |
             Spring Boot Backend
                      |
       +--------------+--------------+
       |              |              |
   Security       Paper           Exam
   Module         Management      Management
       |              |              |
       +--------------+--------------+
                      |
             MySQL Database
                      |
       +--------------+--------------+
       |              |              |
     Redis          Kafka         AI Service
                                  (FastAPI)
                                      |
                              +-------+-------+
                              |               |
                            OCR          Similarity
                         (PaddleOCR)     Detection
```

---

## 📂 Project Modules

- **Dashboard:** Centralized examination security monitoring.
- **Paper Management:** Question paper creation, approval, encryption, and release.
- **Exams:** Examination administration and scheduling.
- **Online Exam:** Digital examination workflows.
- **Offline Exam:** Printing and physical paper distribution workflows.
- **Leak Detection:** AI-based suspicious content analysis.
- **Investigation:** Security incident investigation and traceability.
- **Audit Logs:** Monitoring and recording security activities.
- **Reports:** Examination security reporting.
- **Settings:** User, authentication, and system configuration.

---

## ⚙️ Installation and Setup

### Prerequisites

Install the following before running the project:

- Java Development Kit (JDK)
- Node.js and npm
- Python 3
- MySQL
- Docker Desktop
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/GAURAV3323/examguard-x.git

cd examguard-x
```

### 2. Start the Backend

Navigate to the Spring Boot backend directory:

```bash
cd examguard-x
```

Run the application using Maven:

```bash
mvn spring-boot:run
```

Backend default address:

```text
http://localhost:8080
```

### 3. Start the Frontend

Navigate to the React frontend directory:

```bash
cd frontend
npm install
npm run dev
```

Frontend default address:

```text
http://localhost:5173
```

### 4. Start the AI Service

Navigate to the AI service directory and activate your Python virtual environment.

Install dependencies using the project's requirements file:

```bash
pip install -r requirements.txt
```

Start the FastAPI application using its configured entry point.

AI service:

```text
http://localhost:8002
```

*Note: Adjust directory names, environment variables, database configuration, and startup commands according to the actual project structure.*

### 5. Start Infrastructure Services

Use Docker Compose if the project's Docker Compose configuration is available:

```bash
docker compose up -d
```

Configure MySQL, Redis, and Kafka according to the project's application configuration.

---

## 🔒 Security Approach

ExamGuard-X follows a Zero-Trust security approach:

- Verify every authenticated request.
- Apply role-based access restrictions.
- Encrypt sensitive examination data.
- Verify document integrity.
- Maintain audit trails.
- Monitor suspicious activities.
- Support forensic investigation and traceability.

---

## 🎯 Project Objectives

1. Reduce the risk of examination question paper leakage.
2. Protect question papers during storage, approval, printing, and distribution.
3. Detect potential leaks using AI-based content similarity analysis.
4. Strengthen examination security through authentication and access control.
5. Improve investigation through audit records and forensic traceability.

---

## 👨‍💻 Developer

**Gaurav Tripathi**

B.E. Computer Science and Engineering | 2027

Interested in Java Full Stack Development, Artificial Intelligence, and Cybersecurity.

- GitHub: https://github.com/GAURAV3323
- Project Repository: https://github.com/GAURAV3323/examguard-x

**Project Type:** Individual Final-Year Academic Project  
**Institution:** Institute of Engineering and Technology, Agra

---

## ⭐ Support

If you find this project interesting, consider giving the repository a star!

---

*ExamGuard-X — Securing Examinations Through AI, Automation, and Zero-Trust Security.*
