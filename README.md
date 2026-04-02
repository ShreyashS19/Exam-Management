# 🚀 **Exam Management System (EMS)**

> 🎓 A **Full-Stack Enterprise-Level Exam Management Platform** built with **Spring Boot + React + TypeScript** to manage exams, users, and academic workflows efficiently.

---

## 🧠 Project Overview

The **Exam Management System (EMS)** is a scalable, secure, and modular application designed to digitize academic exam workflows.

It provides:

* 🔐 Role-based authentication (SuperAdmin / Admin / Student)
* 📝 Complete exam lifecycle management
* 📊 Structured academic data handling
* ⚡ Modern UI with fast API-driven backend

📂 Based on your actual project structure: 

---

## ✨ Key Features

### 🔐 Authentication & Security

* JWT-based authentication
* Role-based access control (RBAC)
* Secure password encryption (BCrypt)
* Super Admin verification system

### 🛠 Admin Capabilities

* Manage Exams (CRUD)
* Manage Subjects
* Manage Exam Types
* Manage Exam Periods
* User Management

### 👨‍🎓 Student Features

* Registration & Login
* Dashboard access
* View exams & results

---

## 🏗️ System Architecture

```mermaid
flowchart LR
    A[React Frontend] -->|API Calls| B[Spring Boot Backend]
    B --> C[Service Layer]
    C --> D[Repository Layer]
    D --> E[(MySQL Database)]

    B --> F[JWT Authentication]
    F --> G[Spring Security Filter]

    subgraph Frontend
        A1[Pages]
        A2[Components]
        A3[API Layer]
    end

    subgraph Backend
        B1[Controllers]
        B2[Services]
        B3[Repositories]
        B4[Entities]
    end
```

---

## 🔄 Complete System Workflow

### 🔐 Authentication Flow

```mermaid
flowchart TD
    A[User] --> B[Login/Register]
    B --> C[Validate Credentials]
    C --> D{Role Check}
    D -->|SuperAdmin| E[Super Admin Panel]
    D -->|Admin| F[Admin Dashboard]
    D -->|Student| G[Student Dashboard]
```

---

### 🛠 Admin Workflow

```mermaid
flowchart TD
    A[Admin Login] --> B[Dashboard]

    B --> C[Manage Subjects]
    B --> D[Manage Exam Types]
    B --> E[Manage Periods]
    B --> F[Manage Exams]

    F --> G[Select Subject]
    G --> H[Select Type]
    H --> I[Select Period]
    I --> J[Create Exam]

    J --> K[Saved to Database]
```

---

### 📝 Exam Lifecycle

```mermaid
flowchart LR
    A[Create Exam] --> B[Schedule Exam]
    B --> C[Conduct Exam]
    C --> D[Evaluate]
    D --> E[Publish Results]
```

---

## 🧩 Backend Architecture (Spring Boot)

```mermaid
flowchart TD
    A[Controller Layer]
    --> B[Service Layer]
    --> C[Repository Layer]
    --> D[Database]

    B --> E[Business Logic]
    A --> F[REST APIs]
    C --> G[JPA/Hibernate]
```

---

## 🧰 Tech Stack

### 💻 Frontend

* React + TypeScript
* Vite
* Tailwind CSS
* ShadCN UI
* React Query

### ⚙️ Backend

* Spring Boot 3
* Spring Security
* JWT Authentication
* Spring Data JPA
* MySQL

### 🛢 Database

* MySQL

---

## 📁 Project Structure

```
exam-management-system/
│
├── backend/ (Spring Boot)
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   ├── security/
│   └── config/
│
├── frontend/ (React)
│   ├── components/
│   ├── pages/
│   ├── api/
│   ├── contexts/
│   └── layouts/
```

---

## 🔐 Security Flow (JWT)

```mermaid
sequenceDiagram
    participant User
    participant Frontend
    participant Backend
    participant Security

    User->>Frontend: Login Request
    Frontend->>Backend: API Call
    Backend->>Security: Validate User
    Security-->>Backend: Generate JWT
    Backend-->>Frontend: Return Token
    Frontend->>Backend: API with Token
    Backend->>Security: Verify Token
    Security-->>Backend: Access Granted
```

---

## ⚙️ Installation & Setup

### 🔹 Backend Setup

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Runs on:

```
http://localhost:8081
```

---

### 🔹 Frontend Setup

```bash
cd frontend
npm install
npm run dev
```

Runs on:

```
http://localhost:5173
```

---

## 🔑 Default Credentials

| Role       | Username   | Password  |
| ---------- | ---------- | --------- |
| SuperAdmin | superadmin | Super@123 |
| Admin      | admin      | Admin@123 |

---

## 📊 Database Schema Overview

```mermaid
erDiagram
    USER ||--o{ EXAM : creates
    SUBJECT ||--o{ EXAM : belongs_to
    EXAM_TYPE ||--o{ EXAM : categorizes
    PERIOD ||--o{ EXAM : scheduled_in

    USER {
        Long id
        String username
        String role
    }

    EXAM {
        Long id
        String title
        String date
    }
```

---

## 🚀 Key Highlights 

* ✅ Full-stack production-ready project
* ✅ Implemented JWT-based authentication
* ✅ Designed scalable REST APIs
* ✅ Clean layered architecture (Controller → Service → Repository)
* ✅ Role-based access control system
* ✅ Modular frontend with reusable components

---

## 📜 License

This project is for **academic and learning purposes**.

---



## ⭐ If you like this project

Give it a ⭐ on GitHub — it really helps!

---

