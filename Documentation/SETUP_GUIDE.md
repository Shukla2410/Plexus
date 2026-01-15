# Plexus - Setup Guide

## Detailed Installation & Setup Instructions

---

## 📋 Prerequisites

### 1. Java Development Kit (JDK 17+)
Download and install from: https://adoptium.net/

**Verify installation:**
```powershell
java --version
```

### 2. Web Browser
Any modern browser: Chrome, Firefox, Edge, Safari

---

## 🚀 Running the Application

### Backend Server

1. Open PowerShell/Terminal
2. Navigate to the backend folder:
```powershell
cd "C:\path\to\PBL Project (ChatRoom)\Backend (Spring Boot Server)"
```

3. Run the server:
```powershell
.\mvnw.cmd spring-boot:run
```

4. Wait for startup (first run downloads dependencies):
```
Started ChatApplication in X.XXX seconds
```

5. Server runs on: http://localhost:8080

### Frontend Client

1. Navigate to: `Frontend (Web Client)/`
2. Double-click `index.html` to open in browser
3. Or open with browser: File → Open → select `index.html`

---

## 🔧 Configuration

### Change Server Port
Edit: `Backend (Spring Boot Server)/src/main/resources/application.yml`
```yaml
server:
  port: 8080  # Change to desired port
```

### Change Server URL in Frontend
Edit: `Frontend (Web Client)/js/app.js`
```javascript
const CONFIG = {
    serverUrl: 'http://localhost:8080',  // Update if port changed
};
```

---

## 🧪 Testing the Application

### Test Checklist

| Test | How to Verify |
|------|---------------|
| Server running | Open http://localhost:8080 - no error |
| Frontend loads | Login page appears with "Server online" |
| Registration | Create account → redirects to chat |
| Public chat | Send message → appears instantly |
| Multi-user | Open 2 tabs, login as different users |
| Private message | Send `@username message` → only recipient sees it |
| Typing indicator | Type in one tab → shows in other |
| Emoji | Click emoji button → picker appears |

---

## 🐞 Troubleshooting

### "Server offline" on login page
- Ensure server is running in terminal
- Check for errors in terminal output
- Verify port 8080 is not in use

### "mvn is not recognized"
- Use `.\mvnw.cmd` instead of `mvn`
- This wrapper auto-downloads Maven

### Messages not appearing
- Check browser console (F12) for errors
- Refresh the page
- Restart the server

---

## 📁 File Reference

| File | Purpose |
|------|---------|
| `ChatApplication.java` | Application entry point |
| `WebSocketConfig.java` | WebSocket/STOMP configuration |
| `ChatController.java` | Handles messages |
| `AuthController.java` | Login/Register endpoints |
| `UserService.java` | User management logic |
| `index.html` | Main UI |
| `app.js` | WebSocket client logic |
| `style.css` | Custom styling |
