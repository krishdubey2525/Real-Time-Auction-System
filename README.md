# 🔨 Real-Time Auction & Bidding System

A full-stack web application that allows users to create auctions, browse available products, and participate in competitive bidding. Built using Java, Spring Boot, React, and MySQL.

## 🚀 Project Overview

The Real-Time Auction & Bidding System provides a platform where users can register as buyers or sellers.

Sellers can create and manage auctions, while buyers can browse auctions and place bids. The application includes secure authentication, role-based access control, bid validation, and automatic auction management.

## ✨ Key Features

### 👤 User Management

- User registration and login.
- Secure password hashing using BCrypt.
- Role-based access control (BUYER and SELLER).
- Session-based authentication.
- CSRF protection.

### 🏷️ Auction Management

- Create new auctions.
- View available auctions.
- View detailed auction information.
- Update and cancel auctions.
- Auction status management:
  - UPCOMING
  - ACTIVE
  - ENDED
  - CANCELLED

### 💰 Bidding System

- Buyers can place bids on active auctions.
- Bid amount validation.
- Prevents sellers from bidding on their own auctions.
- Prevents consecutive bids by the same buyer.
- Maintains bid history.
- Uses database locking to handle concurrent bidding.
- Automatic 30-second inactivity countdown after the first valid bid, subject to the auction's scheduled end time.

### ⚙️ Backend Features

- RESTful API architecture.
- Layered architecture (Controller, Service, Repository).
- Centralized exception handling.
- Scheduled auction status management.
- WebSocket configuration for real-time communication.

### 🧪 Testing

- JUnit 5 for unit testing.
- Mockito for mocking dependencies.
- Spring Boot integration testing.
- MockMvc for controller testing.
- Repository testing with H2 database.

## 🛠️ Technologies Used

| Category | Technologies |
|---|---|
| Backend | Java 23, Spring Boot |
| Frontend | React.js, JavaScript, HTML, CSS |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, BCrypt |
| Communication | REST APIs, WebSocket |
| Testing | JUnit 5, Mockito, MockMvc, H2 |
| Build Tool | Maven |
| Frontend Tool | Vite |
| API Testing | Postman |
| Version Control | Git, GitHub |

## 🏗️ Project Structure

```text
Real-Time-Auction-System/
│
├── frontend/
│   ├── src/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── App.jsx
│   │   └── App.css
│   └── package.json
│
├── src/
│   ├── main/
│   │   ├── java/com/auction/auction_system/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   ├── scheduler/
│   │   │   └── service/
│   │   │
│   │   └── resources/
│   │
│   └── test/
│       ├── java/
│       └── resources/
│
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## 💻 Installation and Setup

### Prerequisites

Make sure you have installed:

- Java JDK 23
- Maven
- Node.js and npm
- MySQL Server

### 1. Run the Spring Boot Backend

From the project root, execute:

```cmd
mvnw.cmd spring-boot:run
```

The backend will start at:

```text
http://localhost:8080
```

### 2. Run the React Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

The frontend will be available at:

```text
http://localhost:5173
```

## 🧪 Running Tests

To execute backend tests:

```cmd
mvnw.cmd test
```

The project includes unit tests, integration tests, repository tests, and controller tests using JUnit 5, Mockito, Spring Boot Test, and H2.

## 🔐 Security

- Passwords are stored using BCrypt hashing.
- Spring Security handles authentication and authorization.
- Role-based access distinguishes buyers and sellers.
- CSRF protection is enabled.
- Database credentials are kept out of the GitHub repository.

## 👨‍💻 Author

**Krish Dubey**

GitHub: [@krishdubey2525](https://github.com/krishdubey2525)

## 📌 Project Status

Developed as a full-stack Java portfolio project to demonstrate backend development, frontend integration, database management, application security, auction workflows, and software testing.

---

**Real-Time Auction & Bidding System — Bringing Competitive Bidding Online.** 🔨
