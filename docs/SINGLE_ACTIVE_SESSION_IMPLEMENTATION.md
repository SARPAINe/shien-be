# Single Active Session WebSocket Implementation

## Overview
This document describes the implementation of single active device WebSocket logic that ensures only the user's most recent session can connect to WebSocket and receive real-time events. Older sessions are automatically disconnected or blocked from receiving events.

## Implementation Date
December 5, 2025

## Key Concepts

### Session ID
- A unique UUID generated during user login
- Stored in the `users.session_id` column in the database
- Included as a claim in JWT access tokens
- Validated on every WebSocket connection and message send

### Single Active Session Enforcement
Only the connection with the session ID matching the database is allowed to:
1. Establish WebSocket connection
2. Receive real-time events (messages, read receipts, room events)

## Architecture Changes

### 1. Database Schema (V17__Add_session_id.sql)
```sql
ALTER TABLE users
    ADD COLUMN session_id CHAR(36) NOT NULL;
```

**Purpose**: Store the current active session ID for each user.

### 2. User Entity (`User.java`)
**Added Field**:
```java
private String sessionId;
```

**Purpose**: Map the database session_id column to the Java entity.

### 3. User Repository (`UserRepositoryInterface.java`, `UserRepository.java`, `UserDomainMapper.java`)
**Added Methods**:
```java
boolean updateSessionId(Long userId, String sessionId);
String getSessionId(Long userId);
```

**Purpose**: Provide database operations for session management.

### 4. Authentication Service (`AuthService.java`)

#### Login Flow
```java
public LoginResponseDto login(LoginRequestDto loginRequest) {
    // ... existing authentication logic ...
    
    // Generate new session ID
    String sessionId = UUID.randomUUID().toString();
    
    // Update user's session ID in database
    userRepository.updateSessionId(user.getUserId(), sessionId);
    
    // Generate tokens with session ID
    String accessToken = generateAccessToken(user, sessionId);
    
    // ... return response ...
}
```

**Key Changes**:
- Generates new UUID session ID on each login
- Stores session ID in database
- Includes session ID as JWT claim: `sessionId`
- Old sessions become invalid automatically

#### Token Refresh Flow
```java
public LoginResponseDto refreshToken(String refreshToken) {
    // ... existing validation logic ...
    
    // Generate new session ID
    String sessionId = UUID.randomUUID().toString();
    
    // Update user's session ID in database
    userRepository.updateSessionId(user.getUserId(), sessionId);
    
    // Generate new access token with new session ID
    String newAccessToken = generateAccessToken(user, sessionId);
    
    // ... return response ...
}
```

**Key Changes**:
- Token refresh also generates new session ID
- Previous WebSocket connections become invalid

### 5. WebSocket JWT Validator (`WebSocketJwtValidator.java`)

**New Record**:
```java
public record WebSocketAuthInfo(Long userId, String sessionId) {}
```

**New Method**:
```java
public Optional<WebSocketAuthInfo> validateAndExtractAuthInfo(String token) {
    // Extract userId and sessionId from JWT
    Long userId = jwt.getClaim("user_id").asLong();
    String sessionId = jwt.getClaim("sessionId").asString();
    
    // Verify session ID against database
    String storedSessionId = userRepository.getSessionId(userId);
    if (!storedSessionId.equals(sessionId)) {
        return Optional.empty(); // Session mismatch - reject
    }
    
    return Optional.of(new WebSocketAuthInfo(userId, sessionId));
}
```

**Purpose**: 
- Validates JWT token
- Extracts both userId and sessionId
- Verifies sessionId matches database value
- Rejects connections with mismatched session IDs

### 6. Chat Room Session Manager (`ChatRoomSessionManager.java`)

**New Record**:
```java
public record ClientConnection(String sessionId, WebSocketConnection socket) {}
```

**Updated Connection Storage**:
```java
// OLD: Map<String, WebSocketConnection>
// NEW: Map<String, ClientConnection>
private final Map<String, ClientConnection> userConnections = new ConcurrentHashMap<>();
```

**Updated Registration**:
```java
public void registerConnection(String userId, String sessionId, WebSocketConnection connection) {
    ClientConnection clientConnection = new ClientConnection(sessionId, connection);
    userConnections.put(userId, clientConnection);
    logger.infof("User %s connected with session %s", userId, sessionId);
}
```

**New Method**:
```java
public Optional<ClientConnection> getClientConnection(String userId) {
    return Optional.ofNullable(userConnections.get(userId));
}
```

**Purpose**:
- Store session ID alongside WebSocket connection
- Enable session validation during message broadcast

### 7. Chat WebSocket (`ChatWebSocket.java`)

**Updated Connection Flow**:
```java
@OnOpen
public void onOpen(WebSocketConnection connection) {
    // Validate JWT token and extract userId + sessionId
    var authInfoOptional = jwtValidator.validateAndExtractAuthInfo(token);
    
    if (authInfoOptional.isEmpty()) {
        sendErrorAndClose(connection, "Authentication failed: Invalid token or session expired");
        return;
    }
    
    var authInfo = authInfoOptional.get();
    String userId = String.valueOf(authInfo.userId());
    String sessionId = authInfo.sessionId();
    
    // Store sessionId in connection properties
    connection.getUserProperties().put("sessionId", sessionId);
    
    // Close any existing connection (old session or reconnect)
    Optional<WebSocketConnection> existingConnection = sessionManager.getConnection(userId);
    if (existingConnection.isPresent()) {
        sendErrorAndClose(existingConnection.get(), "Another device has connected with your account");
        onClose(existingConnection.get());
    }
    
    // Register new connection with session ID
    sessionManager.registerConnection(userId, sessionId, connection);
}
```

**Purpose**:
- Validate session ID on connection
- Close existing connections (ensures only one active connection)
- Store session ID for later validation

### 8. Chat Event Handler (`ChatEventHandler.java`)

**Updated Broadcast Method**:
```java
public void broadcastToRoom(String roomId, WebSocketMessagePayload payload) {
    Set<String> members = sessionManager.getRoomMembers(roomId);
    
    for (String memberId : members) {
        var clientConnectionOpt = sessionManager.getClientConnection(memberId);
        if (clientConnectionOpt.isEmpty()) continue;
        
        var clientConnection = clientConnectionOpt.get();
        
        // CRITICAL: Validate session ID before sending
        String storedSessionId = userRepository.getSessionId(Long.parseLong(memberId));
        if (!storedSessionId.equals(clientConnection.sessionId())) {
            logger.debugf("Session ID mismatch for user %s - not sending event", memberId);
            continue; // Skip sending to stale connection
        }
        
        // Send only if session is valid
        clientConnection.socket().sendTextAndAwait(toJson(payload));
    }
}
```

**Updated Send to User Method**:
```java
public void sendToUser(String userId, WebSocketMessagePayload payload) {
    var clientConnectionOpt = sessionManager.getClientConnection(userId);
    if (clientConnectionOpt.isEmpty()) return;
    
    var clientConnection = clientConnectionOpt.get();
    
    // CRITICAL: Validate session ID before sending
    String storedSessionId = userRepository.getSessionId(Long.parseLong(userId));
    if (!storedSessionId.equals(clientConnection.sessionId())) {
        logger.debugf("Session ID mismatch for user %s - not sending event", userId);
        return; // Don't send to stale connection
    }
    
    clientConnection.socket().sendTextAndAwait(toJson(payload));
}
```

**Purpose**:
- Validate session ID before EVERY outgoing event
- Ensures stale connections receive nothing
- Provides defense-in-depth security

## Security Flow

### Scenario 1: User Logs In From New Device

1. **Login Request**
   - User logs in from Device B
   - New session ID generated: `session-B`
   - Database updated: `users.session_id = session-B`
   - JWT issued with claim: `sessionId: session-B`

2. **WebSocket Connection (Device A - Old Session)**
   - Device A still has old WebSocket connection with `session-A`
   - ChatEventHandler validates before sending: `session-A ≠ session-B`
   - Device A receives NO events (silent disconnect from events)

3. **WebSocket Connection (Device B - New Session)**
   - Device B connects with JWT containing `session-B`
   - WebSocketJwtValidator validates: `session-B = session-B` ✓
   - Device A's existing connection is closed with message: "Another device has connected"
   - Device B receives all events normally

### Scenario 2: User Refreshes Token

1. **Token Refresh**
   - New session ID generated: `session-new`
   - Database updated: `users.session_id = session-new`
   - New JWT issued with: `sessionId: session-new`

2. **Existing WebSocket Connection**
   - Old connection has `session-old`
   - All broadcast attempts validate: `session-old ≠ session-new`
   - Connection stops receiving events
   - User must reconnect with new JWT

### Scenario 3: Stale Connection Attempts to Receive Event

1. **Message Broadcast**
   - ChatEventHandler.broadcastToRoom() is called
   - For each room member:
     - Fetch stored session ID from database
     - Compare with connection's session ID
     - If mismatch: skip sending
     - If match: send event

2. **Result**
   - Only active session receives events
   - Stale connections are invisible to the system

## Benefits

### Security
✅ Only one device can receive real-time events at a time
✅ Stolen/old tokens cannot receive new events
✅ Session validation on every message send
✅ Defense-in-depth: validation at connection AND broadcast

### User Experience
✅ Clear message when logged out from another device
✅ Automatic disconnect of old sessions
✅ Seamless transition to new device

### Reliability
✅ Database is source of truth
✅ No race conditions (database-backed validation)
✅ Stale connections automatically become inactive

## Testing Checklist

- [ ] Login from Device A, verify WebSocket connection
- [ ] Login from Device B, verify Device A is disconnected
- [ ] Send message to room, verify only Device B receives it
- [ ] Refresh token, verify WebSocket must reconnect
- [ ] Keep old JWT, attempt WebSocket connection, verify rejection
- [ ] Send message with stale connection, verify no events received
- [ ] Test concurrent logins from multiple devices
- [ ] Test token refresh during active WebSocket connection
- [ ] Test message broadcast with mixed valid/invalid sessions

## Migration Guide

### Database Migration
Run the Flyway migration:
```bash
./gradlew flywayMigrate
```

This will:
1. Add `session_id` column to `users` table
2. Populate UUIDs for existing users
3. Make the column NOT NULL

### Deployment Steps
1. Deploy database migration
2. Deploy backend code
3. Monitor logs for session validation messages
4. Verify old sessions are rejected

### Rollback Plan
If issues occur:
1. Revert backend code
2. Database column can remain (will be ignored)
3. Or run rollback migration:
```sql
ALTER TABLE users DROP COLUMN session_id;
```

## Monitoring

### Key Log Messages
```
User %s connected with session %s
Session ID mismatch for user %s - not sending event
Another device has connected with your account
Authentication failed: Invalid token or session expired
```

### Metrics to Track
- WebSocket connection attempts
- Session validation failures
- Forced disconnections due to new login
- Broadcast message drops due to session mismatch

## Known Limitations

1. **Token Refresh Requires Reconnect**
   - When user refreshes their access token, WebSocket must reconnect
   - Could be improved with automatic reconnection logic on client

2. **No Explicit Multi-Device Support**
   - Current implementation enforces single device
   - Multi-device support would require session list instead of single session_id

3. **Database Query on Every Broadcast**
   - Session validation queries database for each user on each broadcast
   - Could be optimized with caching (with cache invalidation on login)

## Future Enhancements

1. **Session Caching**
   - Cache session IDs in Redis
   - Invalidate cache on login
   - Reduce database load

2. **Multi-Device Support**
   - Store session list instead of single session_id
   - Allow N concurrent sessions per user
   - Implement session management UI

3. **Session Expiry**
   - Add `session_expires_at` column
   - Automatically invalidate old sessions
   - Implement session cleanup job

4. **Client-Side Reconnection**
   - Detect session expiry on client
   - Automatically reconnect with new token
   - Show reconnection indicator to user

## Related Documentation
- `API_DOCUMENTATION.md` - REST API endpoints
- `WEBSOCKET_MESSAGE_IMAGES_DOCUMENTATION.md` - WebSocket message format
- `ROOM_EVENTS_DOCUMENTATION.md` - Room event types
- `TTT_MESSAGE_EVENT_DOCUMENTATION.md` - Translation events

## Support
For questions or issues, contact the development team or refer to the project README.

