# 📝 Smart Task Management System

A production-ready REST API for task management built with **Spring Boot 3**, **Spring Security 6**, **JWT Authentication**, and **MySQL**.

## 🚀 Features

### 🔐 Authentication & Authorization
- User Registration & Login with JWT
- Role-based Access Control (ADMIN, MANAGER, USER)
- Secure Password Encryption (BCrypt)
- Email-based Password Reset

### ✅ Task Management
- Create, Read, Update, Delete Tasks
- Task Status: PENDING, IN_PROGRESS, COMPLETED, CANCELLED
- Task Priority: LOW, MEDIUM, HIGH, URGENT
- Due Date Tracking
- Soft Delete Support

### 🔍 Advanced Features
- Pagination & Sorting
- Filter Tasks by Status, Priority, Due Date
- Task Statistics (Count by Status)
- Audit Fields (Created/Updated By, Timestamps)

### 📧 Email Services
- Welcome Email on Registration
- Password Reset Email
- Email Verification (Optional)
- Task Reminder (Optional)

### 👥 User Management (Admin)
- View All Users
- Create New Users
- Activate/Deactivate Users
- Update User Details

---

## 🛠️ Tech Stack

| Technology | Version |
|------------|---------|
| Java | 17 |
| Spring Boot | 3.2.2 |
| Spring Security | 6.x |
| JWT | 0.11.5 |
| MySQL | 8.x |
| JPA/Hibernate | - |
| Lombok | - |
| Thymeleaf | - |
| Maven | - |

---

## 📋 Prerequisites

- JDK 17+
- MySQL 8+
- Maven
- Gmail Account (for email features)

---

## ⚙️ Installation & Setup

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/taskmanager.git
cd taskmanager

```
2. Configure MySQL Database
```aiignore
CREATE DATABASE taskmanager;
```
3. Configure application.yml
```aiignore
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/taskmanager
    username: your_username
    password: your_password

  mail:
    host: smtp.gmail.com
    port: 587
    username: your_email@gmail.com
    password: your_app_password
```
4. Build the Application
```aiignore
   bash
   mvn clean install
```
5. Run the Application
```aiignore
   bash
   mvn spring-boot:run
```

6. Access the Application

```aiignore
   Base URL: http://localhost:8080
   API Base Path: /api/v1
```
## 📚 API Documentation

### 🔐 Authentication APIs

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/v1/auth/register` | Register new user | ❌ |
| POST | `/api/v1/auth/login` | Login user | ❌ |
| POST | `/api/v1/auth/forgot-password` | Request password reset | ❌ |
| POST | `/api/v1/auth/reset-password` | Reset password with token | ❌ |
| POST | `/api/v1/auth/logout` | Logout user | ✅ |
| POST | `/api/v1/auth/refresh-token` | Refresh JWT token | ✅ |

### 👤 User Management APIs

| Method | Endpoint | Description | Role Required |
|--------|----------|-------------|---------------|
| GET | `/api/v1/users/me` | Get current logged-in user | USER |
| GET | `/api/v1/users/{id}` | Get user by ID | ADMIN or Owner |
| GET | `/api/v1/users` | Get all users (paginated) | ADMIN |
| POST | `/api/v1/users` | Create new user | ADMIN |
| PUT | `/api/v1/users/{id}` | Update user details | ADMIN or Owner |
| DELETE | `/api/v1/users/{id}` | Delete user (soft delete) | ADMIN |
| PATCH | `/api/v1/users/{id}/activate` | Activate user account | ADMIN |
| PATCH | `/api/v1/users/{id}/deactivate` | Deactivate user account | ADMIN |

### 📝 Task Management APIs

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/v1/tasks` | Create a new task | ✅ |
| GET | `/api/v1/tasks` | Get all tasks (paginated) | ✅ |
| GET | `/api/v1/tasks/{id}` | Get task by ID | ✅ |
| PUT | `/api/v1/tasks/{id}` | Update task | ✅ |
| DELETE | `/api/v1/tasks/{id}` | Delete task (soft delete) | ✅ |
| PATCH | `/api/v1/tasks/{id}/status` | Update task status | ✅ |
| GET | `/api/v1/tasks/filter` | Filter tasks by status/priority/dueDate | ✅ |
| GET | `/api/v1/tasks/stats/count` | Get total task count | ✅ |
| GET | `/api/v1/tasks/stats/status/{status}` | Get task count by status | ✅ |

### 📧 Password Reset APIs

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/v1/auth/forgot-password` | Request password reset email | ❌ |
| POST | `/api/v1/auth/reset-password` | Reset password using token | ❌ |

---

## 🔑 Request & Response Examples

### Register User
**Request:**
```json
{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "password123",
    "fullName": "John Doe"
}
```
Response:

```aiignore
{
    "success": true,
    "message": "Registration successful",
    "status": "SUCCESS",
    "data": {
        "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
        "tokenType": "Bearer",
        "userId": 1,
        "email": "john@example.com",
        "username": "john_doe",
        "role": "USER"
    }
}
```
Login User
Request:
```aiignore
{
    "email": "john@example.com",
    "password": "password123"
}
```
Response
```aiignore
{
    "success": true,
    "message": "Login successful",
    "status": "SUCCESS",
    "data": {
        "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
        "tokenType": "Bearer",
        "userId": 1,
        "email": "john@example.com",
        "username": "john_doe",
        "role": "USER"
    }
}
```

Create Task
Request:
```aiignore
{
    "title": "Complete Project",
    "description": "Finish the task management system",
    "status": "PENDING",
    "priority": "HIGH",
    "dueDate": "2025-12-31T23:59:59"
}
```
Response:
```aiignore
{
    "success": true,
    "message": "Task created successfully",
    "status": "SUCCESS",
    "data": {
        "id": 1,
        "title": "Complete Project",
        "description": "Finish the task management system",
        "status": "PENDING",
        "priority": "HIGH",
        "dueDate": "2025-12-31T23:59:59",
        "completedAt": null,
        "userId": 1,
        "username": "john_doe",
        "createdAt": "2025-01-15T10:30:00",
        "updatedAt": "2025-01-15T10:30:00"
    }
}
```
Get All Tasks (Paginated)
Request:

```aiignore
GET /api/v1/tasks?page=0&size=10&sortBy=createdAt&sortDir=desc
```
Response:
```aiignore
{
    "success": true,
    "message": "Tasks retrieved successfully",
    "status": "SUCCESS",
    "data": {
        "content": [...],
        "pageNumber": 0,
        "pageSize": 10,
        "totalElements": 25,
        "totalPages": 3,
        "first": true,
        "last": false,
        "hasNext": true,
        "hasPrevious": false
    }
}
```
Update Task Status
Request:
```aiignore
PATCH /api/v1/tasks/1/status?status=COMPLETED
```
Response:
```aiignore
{
    "success": true,
    "message": "Task status updated successfully",
    "status": "SUCCESS",
    "data": {
        "id": 1,
        "status": "COMPLETED",
        "completedAt": "2025-01-15T11:00:00"
    }
}
```

Forgot Password
Request:
```aiignore
{
    "email": "john@example.com"
}
```
Response:
```aiignore
{
    "success": true,
    "message": "Password reset email sent successfully",
    "status": "SUCCESS",
    "data": null
}
```
Reset Password
Request:
```aiignore
POST /api/v1/auth/reset-password?token=abc123&newPassword=newPassword123
```
Response:
```aiignore
{
"success": true,
"message": "Password reset successful",
"status": "SUCCESS",
"data": null
}
```
📊 HTTP Status Codes

## 📚 API Documentation

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/v1/auth/register` | Register new user | ❌ |
| POST | `/api/v1/auth/login` | Login user | ❌ |
| POST | `/api/v1/auth/forgot-password` | Request password reset | ❌ |
| POST | `/api/v1/auth/reset-password` | Reset password with token | ❌ |
| POST | `/api/v1/auth/logout` | Logout user | ✅ |
| POST | `/api/v1/auth/refresh-token` | Refresh JWT token | ✅ |
| GET | `/api/v1/users/me` | Get current user | ✅ |
| GET | `/api/v1/users/{id}` | Get user by ID | ✅ |
| GET | `/api/v1/users` | Get all users | ✅ |
| POST | `/api/v1/users` | Create user (Admin) | ✅ |
| PUT | `/api/v1/users/{id}` | Update user | ✅ |
| DELETE | `/api/v1/users/{id}` | Delete user | ✅ |
| POST | `/api/v1/tasks` | Create task | ✅ |
| GET | `/api/v1/tasks` | Get all tasks | ✅ |
| GET | `/api/v1/tasks/{id}` | Get task by ID | ✅ |
| PUT | `/api/v1/tasks/{id}` | Update task | ✅ |
| DELETE | `/api/v1/tasks/{id}` | Delete task | ✅ |
| PATCH | `/api/v1/tasks/{id}/status` | Update task status | ✅ |
| GET | `/api/v1/tasks/filter` | Filter tasks | ✅ |
| GET | `/api/v1/tasks/stats/count` | Get task count | ✅ |
| GET | `/api/v1/tasks/stats/status/{status}` | Get count by status | ✅ |

## 📊 HTTP Status Codes

| Status Code | Description |
|-------------|-------------|
| 200 | Success |
| 201 | Created |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 500 | Internal Server Error |

## 🧪 cURL Commands

```bash
# 1. Register User
curl -X POST http://localhost:8080/api/v1/auth/register -H "Content-Type: application/json" -d '{"username":"john","email":"john@example.com","password":"password123","fullName":"John Doe"}'

# 2. Login
curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d '{"email":"john@example.com","password":"password123"}'

# 3. Create Task
curl -X POST http://localhost:8080/api/v1/tasks -H "Content-Type: application/json" -H "Authorization: Bearer YOUR_TOKEN" -d '{"title":"My Task","description":"Task description","status":"PENDING","priority":"HIGH"}'

# 4. Get All Tasks
curl -X GET "http://localhost:8080/api/v1/tasks?page=0&size=10" -H "Authorization: Bearer YOUR_TOKEN"

# 5. Update Task Status
curl -X PATCH "http://localhost:8080/api/v1/tasks/1/status?status=COMPLETED" -H "Authorization: Bearer YOUR_TOKEN"

# 6. Forgot Password
curl -X POST http://localhost:8080/api/v1/auth/forgot-password -H "Content-Type: application/json" -d '{"email":"john@example.com"}'

# 7. Reset Password
curl -X POST "http://localhost:8080/api/v1/auth/reset-password?token=YOUR_TOKEN&newPassword=newpass123"

# 8. Get Current User
curl -X GET http://localhost:8080/api/v1/users/me -H "Authorization: Bearer YOUR_TOKEN"

# 9. Delete Task
curl -X DELETE http://localhost:8080/api/v1/tasks/1 -H "Authorization: Bearer YOUR_TOKEN"

```

---

## 👨‍💻 Developed By

**Anshuman Dalabehera**

- 📧 Email: anshumananshuman63@gmail.com

---

## 🙏 Thank You

**Smart Task Management System**  
Built with ❤️ using Spring Boot  
© 2026 Anshuman Dalehra. All Rights Reserved.

---

⭐ **Star this repository if you find it useful!**
