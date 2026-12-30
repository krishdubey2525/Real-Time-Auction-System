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

## 🏗️ Project Architecture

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
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/krishdubey2525/Real-Time-Auction-System.git
```

Navigate into the project:

```bash
cd Real-Time-Auction-System
```

### 2. Configure MySQL

Create a database:

```sql
CREATE DATABASE auction_db;
```

Create your local configuration file:

`src/main/resources/application.properties`

Add the following configuration and replace the placeholders with your own MySQL credentials:

```properties
spring.application.name=auction-system
server.port=8080

spring.datasource.url=jdbc:mysql://localhost:3306/auction_db
spring.datasource.username=YOUR_DB_USERNAME
spring.datasource.password=YOUR_DB_PASSWORD
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true
```

**Note:** The actual `application.properties` file is intentionally excluded from this repository for security reasons.

### 3. Run the Spring Boot Backend

From the project root:

```bash
mvnw.cmd spring-boot:run
```

The backend will start at:

```text
http://localhost:8080
```

### 4. Run the React Frontend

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

```bash
mvnw.cmd test
```

The project includes unit tests, integration tests, repository tests, and controller tests using JUnit 5, Mockito, Spring Boot Test, and H2.

## 🔐 Security

- Passwords are stored using BCrypt hashing.
- Spring Security handles authentication and authorization.
- Role-based access distinguishes buyers and sellers.
- CSRF protection is enabled.
- Database credentials are not committed to GitHub.

## 👨‍💻 Author

**Krish Dubey**

GitHub: [@krishdubey2525](https://github.com/krishdubey2525)

## 📌 Project Status

Developed as a full-stack Java portfolio project to demonstrate backend development, frontend integration, database management, application security, auction workflows, and software testing.
