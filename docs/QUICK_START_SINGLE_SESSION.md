# Single Active Session - Quick Start Guide

## 🎯 What Was Implemented

Your WebSocket system now enforces **single active device** logic:
- Only the most recent login session can connect and receive messages
- Old sessions are automatically disconnected
- Stolen or expired tokens cannot receive events

## 🚀 Quick Deploy

### Step 1: Database Migration
```bash
cd /home/shaharin/Desktop/Project_files/SocioFuture/foreigner-shien-tools/shien-be
./gradlew flywayMigrate
```

Expected output:
```
Successfully applied 1 migration to schema `your_database`
```

### Step 2: Build & Start
```bash
./gradlew clean build
./gradlew quarkusDev
```

## ✅ Testing Scenarios

### Test 1: Single Device Login
```bash
# Login as user
POST /api/v1/auth/login
{
  "email": "test@example.com",
  "password": "password"
}

# Response includes JWT with sessionId claim
{
  "accessToken": "eyJ...",
  "userId": 1
}

# Connect WebSocket
ws://localhost:8080/api/v1/chat/ws?token=eyJ...
# ✅ Should connect successfully
```

### Test 2: Multi-Device Disconnect
```bash
# Device A: Login and connect WebSocket
# ✅ Connected successfully

# Device B: Login with same user
POST /api/v1/auth/login (same credentials)

# Device B: Connect WebSocket
# ✅ Device B connects
# ✅ Device A receives: "Another device has connected with your account"
# ✅ Device A disconnected
```

### Test 3: Old Token Rejection
```bash
# Save old JWT token
OLD_TOKEN=eyJ...

# Login again (generates new session_id)
POST /api/v1/auth/login

# Try connecting with OLD_TOKEN
ws://localhost:8080/api/v1/chat/ws?token=$OLD_TOKEN
# ❌ Connection rejected: "Invalid token or session expired"
```

### Test 4: Event Delivery Validation
```bash
# Device A: Connected with valid session
# Device B: Has stale connection (old session_id)

# Send message to room
POST /api/v1/rooms/1/messages
{
  "body": "Hello"
}

# ✅ Device A receives message via WebSocket
# ❌ Device B receives NOTHING (silent skip)
```

## 📊 Monitoring

### Log Messages to Watch

**Successful Connection:**
```
User 123 connected with session abc-123-def
```

**Session Validation:**
```
Session ID mismatch for user 123 - not sending event. Connection: old-abc, DB: new-xyz
```

**Forced Disconnect:**
```
Closing old session for user 123: old=abc-123, new=def-456
```

**Authentication Failure:**
```
Authentication failed: Invalid token or session expired
```

## 🔍 Verification Checklist

After deployment, verify:

- [ ] **Login Flow**
  - New login generates session_id
  - JWT includes sessionId claim
  - Database updated with session_id

- [ ] **WebSocket Connection**
  - Valid session connects successfully
  - Invalid session is rejected
  - Old connection is closed on new login

- [ ] **Event Broadcasting**
  - Messages delivered to active session only
  - Stale sessions receive nothing
  - No errors in broadcast logs

- [ ] **Token Refresh**
  - Refresh generates new session_id
  - Old WebSocket must reconnect
  - Old session stops receiving events

## 🐛 Troubleshooting

### Problem: WebSocket won't connect
**Check:**
1. JWT token includes `sessionId` claim
2. Database has session_id for user
3. Token session_id matches database value

**Solution:**
```bash
# Login again to get fresh JWT
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"password"}'
```

### Problem: Both devices stay connected
**Check:**
1. ChatWebSocket.onOpen closes old connection
2. SessionManager properly replaces old session
3. Logs show "Closing existing connection"

**Solution:** Verify ChatWebSocket.onOpen implementation

### Problem: No messages received
**Check:**
1. Connection established successfully
2. Session ID matches database
3. User joined the room

**Debug:**
```bash
# Check database session_id
SELECT user_id, session_id FROM users WHERE user_id = 123;

# Compare with JWT claim
# Decode JWT at https://jwt.io
```

### Problem: Migration failed
**Error:** Column session_id already exists

**Solution:**
```sql
-- Check if column exists
SHOW COLUMNS FROM users LIKE 'session_id';

-- If exists but wrong type, fix it:
ALTER TABLE users MODIFY COLUMN session_id CHAR(36) NOT NULL;
```

## 📝 API Changes

### JWT Token Structure (NEW)
```json
{
  "user_id": 123,
  "sessionId": "550e8400-e29b-41d4-a716-446655440000",
  "iat": 1701792000,
  "exp": 1701795600
}
```

### Login Response (UNCHANGED)
```json
{
  "userId": 123,
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "status": "active",
  "nativeLanguage": "ja",
  "accessToken": "eyJ...",
  "refreshToken": "eyJ...",
  "expiresAt": "2025-12-05T10:00:00Z"
}
```

### WebSocket Connection (UNCHANGED)
```
ws://localhost:8080/api/v1/chat/ws?token=JWT_TOKEN
```

### WebSocket Error Response (NEW)
```json
{
  "type": "ERROR",
  "message": "Authentication failed: Invalid token or session expired",
  "timestamp": 1701792000000
}
```

## 🎓 Key Concepts

### Session ID
- **What**: UUID generated on login
- **Where**: Stored in `users.session_id` column
- **Purpose**: Identifies the current active session
- **Lifetime**: Until next login or token refresh

### Validation Points
1. **Connection**: JWT validated, session_id checked
2. **Broadcast**: Before every message send
3. **Result**: Only matching session receives events

### Security Model
```
Login → Generate UUID → Store in DB → Include in JWT
         ↓
WebSocket Connect → Extract from JWT → Verify against DB
         ↓
Broadcast Event → Fetch from DB → Compare → Send or Skip
```

## 📚 Documentation

- **Full Guide**: `docs/SINGLE_ACTIVE_SESSION_IMPLEMENTATION.md`
- **Summary**: `docs/IMPLEMENTATION_SUMMARY.md`
- **This Guide**: `docs/QUICK_START_SINGLE_SESSION.md`

## 💡 Tips

1. **Client Implementation**: Store JWT, reconnect on 401/disconnect
2. **Token Expiry**: Implement token refresh before expiry
3. **User Experience**: Show "Logged in from another device" message
4. **Monitoring**: Track session validation failures
5. **Performance**: Consider caching session_id (invalidate on login)

## 🎉 Success Indicators

You'll know it's working when:
- ✅ One device login disconnects other devices
- ✅ Old tokens can't connect
- ✅ Stale connections receive no events
- ✅ Logs show session validation messages
- ✅ No duplicate message deliveries

---

**Need Help?** Check the full documentation or contact the development team.

**Version**: 1.0
**Last Updated**: December 5, 2025

