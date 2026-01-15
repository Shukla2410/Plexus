# Plexus 💬

A production-ready multi-user web chat application built with **Java Spring Boot** and **Vanilla JavaScript**. Designed for performance, scalability, and seamless user experience.

---

## ️🤖 Technology Stack

This project leverages a robust modern stack to ensure reliability and speed.

### Backend (Server)
- **Java 17**: Core language chosen for its strong typing, performance, and ecosystem.
- **Spring Boot 3.3**: Framework for rapid application development, providing dependency injection and auto-configuration.
- **Spring WebSocket (STOMP)**: Enables real-time, bi-directional communication between client and server.
- **Spring Data JPA**: Abstraction layer for database interactions, simplifying CRUD operations.
- **Hibernate**: ORM (Object-Relational Mapping) tool to map Java objects to database tables.
- **H2 Database**: Embedded, file-based database used for persistent local development storage.
- **MySQL Driver**: Production-ready JDBC driver (ready for cloud deployment).
- **JJWT (Java JWT)**: Library for generating and verifying JSON Web Tokens for stateless authentication.
- **BCrypt**: Industry-standard hashing algorithm for securely storing user passwords.

### Frontend (Client)
- **HTML5**: semantic structure of the application.
- **Vanilla JavaScript (ES6+)**: Core logic, handling DOM manipulation and WebSocket events without heavy framework overhead.
- **Tailwind CSS**: Utility-first CSS framework for rapid, responsive, and modern UI design.
- **SockJS**: JavaScript library that provides a WebSocket-like object, ensuring compatibility across all browsers.
- **STOMP.js**: Client-side library for communicating with the STOMP protocol over WebSockets.
- **Glassmorphism UI**: modern design aesthetic using background blur and translucency.

---

## 📂 Project Structure

A clean, modular architecture ensures maintainability.

```text
PBL Project (ChatRoom)/
│
├── 📁 Backend (Spring Boot Server)/      # The application core
│   ├── pom.xml                           # Maven dependencies (JPA, WebSockets, JWT, etc.)
│   └── src/main/java/com/chatroom/
│       ├── ChatApplication.java          # Entry point
│       ├── config/                       # Configuration classes
│       │   ├── WebSocketConfig.java      # STOMP/MessageBroker setup
│       │   ├── SecurityConfig.java       # JWT filters & password encoding
│       │   └── CorsConfig.java           # Cross-Origin Resource Sharing settings
│       ├── controller/                   # API & WebSocket endpoints
│       │   ├── AuthController.java       # Login/Register REST APIs
│       │   └── ChatController.java       # Real-time message routing
│       ├── model/                        # Database Entities & DTOs
│       │   ├── User.java                 # User entity (JPA)
│       │   ├── ChatRoom.java             # Room entity (JPA)
│       │   └── MessageEntity.java        # Message history entity (JPA)
│       ├── repository/                   # Data Access Layer
│       │   ├── UserRepository.java       # SQL queries for Users
│       │   └── MessageRepository.java    # SQL queries for Messages
│       ├── security/                     # Security logic
│       │   ├── JwtUtil.java              # Token generation logic
│       │   └── XssUtils.java             # Input sanitization
│       └── service/                      # Business Logic
│           ├── UserService.java          # User management logic
│           └── RoomService.java          # Room creation/joining logic
│
└── 📁 Frontend (Web Client)/             # The user interface
    ├── index.html                        # Single Page Application entry
    ├── css/
    │   └── style.css                     # Custom animations & glass effects
    └── js/
        └── app.js                        # Client logic, Socket handling, UI state
```

---

## 🚀 Features

Each feature is implemented with specific technologies to ensure optimal performance.

1.  **Secure Authentication** (Spring Security + JWT + BCrypt)
    -   Stateless login using JSON Web Tokens.
    -   Passwords hashed with BCrypt before storage.
    -   Persisted user sessions via LocalStorage.

2.  **Real-Time Global Chat** (WebSocket + STOMP + SockJS)
    -   Instant message delivery to all connected users.
    -   Automatic reconnection strategies if internet drops.

3.  **Chat Rooms & Secrets** (JPA + UUID)
    -   Create named public rooms.
    -   Create **Secret Rooms** (by leaving name empty) which generate a unique Room ID shareable only via link/code.

4.  **Persistent History** (H2 Database + Spring Data JPA)
    -   Messages are saved to disk.
    -   Joining a room automatically loads the last 20 messages.

5.  **Private Messaging** (User Queues)
    -   Send direct messages using `@username` syntax.
    -   Routed specifically to the target user's secure WebSocket queue.

6.  **Security & Sanitization** (Custom XssUtils)
    -   All inputs are sanitized to prevent Cross-Site Scripting (XSS) attacks.
    -   HTML entities are escaped before rendering.

7.  **Live Presence** (WebSocket Event Listeners)
    -   Real-time "User Joined" and "User Left" notifications.
    -   Live counter of online users.

---

## ⚡ Quick Start

Follow these steps to run the project locally.

### Prerequisites
- Java 17 or higher
- A modern web browser (Chrome/Edge/Firefox)

### 1. Start the Backend
The server handles the database and WebSocket connections.

```powershell
cd "Backend (Spring Boot Server)"
.\mvnw.cmd spring-boot:run
```
*Wait for "Started ChatApplication" log message.*

### 2. Launch the Client
Simply open the `index.html` file in your browser.
*   Navigate to `Frontend (Web Client)/`
*   Double-click `index.html`

---

## ❔ How to Use

1.  **Register/Login**: Create a unique username. Your session is saved, so you don't need to login every time.
2.  **Lobby**:
    -   **Create Room**: Enter a name to make a public room. Leave empty for a hidden/secret room.
    -   **Join Room**: Click any room in the list or paste a Secret Room ID.
3.  **Chatting**:
    -   Type and hit Enter to send.
    -   To Private Message: type `@username hello there!`
4.  **Database Inspection**: Since the database is local, you can inspect it anytime (see below).

---

## 🗄️ Database Management (H2 Console)

This project uses a **file-based H2 Database** which persists data to `./data/chatroom.mv.db`. You can view raw data using the built-in console.

1.  **URL**: `http://localhost:8080/h2-console`
2.  **Driver Class**: `org.h2.Driver`
3.  **JDBC URL**: `jdbc:h2:file:./data/chatroom`
4.  **User Name**: `sa`
5.  **Password**: *(Leave Empty)*

### 🔍 Useful Queries

**View All Users**
```sql
SELECT * FROM USERS;
```

**View All Messages (Global & Private)**
```sql
SELECT * FROM MESSAGES ORDER BY TIMESTAMP DESC;
```

**Find a Specific Secret Room ID**
```sql
SELECT * FROM ROOMS WHERE IS_SECRET = TRUE;
```

**Reset Data (Clear All Tables)**  
*⚠️ Warning: This checks out everyone and deletes all history.*
```sql
TRUNCATE TABLE ROOM_MEMBERS;
TRUNCATE TABLE MESSAGES;
TRUNCATE TABLE ROOMS;
TRUNCATE TABLE USERS;
```

---

## 📜 License

This project is licensed under the **MIT License**.
You are free to use, modify, and distribute this software for any purpose.
