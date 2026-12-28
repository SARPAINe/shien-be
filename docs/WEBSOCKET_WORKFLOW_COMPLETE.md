# WebSocket Complete Workflow Documentation

## Table of Contents
1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Message Types](#message-types)
4. [Backend Components](#backend-components)
5. [Security](#security)
6. [Error Handling](#error-handling)

---

## Overview

The WebSocket implementation provides real-time bidirectional communication for a multi-room chat system. It supports:
- Single active session per user
- Multi-room chat (one connection, multiple rooms)
- Real-time message delivery
- Message translations
- Read receipts
- Image attachments
- Room events and notifications

### Key Features
- **JWT Authentication**: Secure WebSocket connections with JWT tokens
- **Session Management**: Single active session enforcement per user
- **Auto-join Rooms**: Users automatically join their rooms on connection
- **Real-time Updates**: Instant message delivery, translations, and read receipts
- **Image Support**: Send and receive images with messages
- **Multi-language Support**: Built-in translation system

---

## Architecture

### System Components

```
┌─────────────┐         WebSocket         ┌──────────────────┐
│   Frontend  │◄────────────────────────►│  ChatWebSocket   │
│   Client    │     (ws://host/api/v1)   │                  │
└─────────────┘                           └──────────────────┘
                                                    │
                                                    │ manages
                                                    ▼
                                          ┌──────────────────┐
                                          │ ChatRoomSession  │
                                          │    Manager       │
                                          └──────────────────┘
                                                    │
                                                    │ uses
                                                    ▼
                                          ┌──────────────────┐
                                          │  ChatEventHandler│
                                          └──────────────────┘
                                                    │
                                   ┌────────────────┼────────────────┐
                                   ▼                ▼                ▼
                          ┌────────────┐  ┌─────────────┐  ┌──────────────┐
                          │  Message   │  │    Room     │  │ ReadReceipt  │
                          │  Service   │  │   Service   │  │   Service    │
                          └────────────┘  └─────────────┘  └──────────────┘
                                   │                │                │
                                   └────────────────┴────────────────┘
                                                    │
                                                    ▼
                                          ┌──────────────────┐
                                          │    Database      │
                                          └──────────────────┘
```

### Component Responsibilities

| Component | Responsibility |
|-----------|---------------|
| **ChatWebSocket** | WebSocket endpoint, message routing, authentication |
| **ChatRoomSessionManager** | Connection management, room membership tracking |
| **ChatEventHandler** | Business logic, message broadcasting, event handling |
| **WebSocketJwtValidator** | JWT validation, session verification |
| **ReadReceiptService** | Read receipt tracking and updates |
| **MessageService** | Message CRUD operations, persistence |
| **RoomService** | Room operations, member management |

---

## Connection Flow

#### Phase 1: Authentication
1. Client connects with JWT token as query parameter
2. Server extracts token from query string
3. Server validates JWT and extracts userId + sessionId
4. Server verifies sessionId against database

#### Phase 2: Session Enforcement
1. Check for existing connection with same userId
2. If found, close existing connection (single session enforcement)
3. Register new connection with sessionId

#### Phase 3: Auto-join Rooms
1. Fetch all rooms user is a member of
2. Automatically join user to all rooms via SessionManager
3. Send ROOM_INFO message to client with room list

#### Phase 4: Active Connection
- Connection is ready for bidirectional communication
- User can send/receive messages in all joined rooms

#### Phase 5: Disconnection
1. Client closes connection or network failure
2. Server's @OnClose handler triggered
3. Remove user from all rooms
4. Cleanup connection from SessionManager

---

## Message Types

### Overview of Message Types

| Message Type | Direction | Purpose |
|-------------|-----------|---------|
| `ROOM_INFO` | Server → Client | Connection status, room information |
| `CHAT_MESSAGE` | Bidirectional | Send/receive chat messages |
| `TTT_MESSAGE` | Bidirectional | Translation updates (follows CHAT_MESSAGE) |
| `MESSAGE_SEEN` | Client → Server | Mark message as read |
| `READ_RECEIPT_UPDATED` | Server → Client | Broadcast read receipt update |
| `ROOM_EVENT` | Server → Client | Room system events (user added/removed) |
| `MESSAGE_DELETE` | Server → Client | Message deletion notification |
| `CREATE_ROOM` | Client → Server, Server → Client | Create room / Room created notification |
| `JOIN_ROOM` | Client → Server | User requests to join a room (legacy) |
| `LEAVE_ROOM` | Client → Server | User requests to leave a room (legacy) |
| `USER_JOINED` | Server → Client | Notification that user joined (legacy) |
| `USER_LEFT` | Server → Client | Notification that user left (legacy) |
| `ERROR` | Server → Client | Error messages |

**Note:** `JOIN_ROOM`, `LEAVE_ROOM`, `USER_JOINED`, and `USER_LEFT` are defined in the enum but not actively used since users auto-join rooms on connection. `ROOM_EVENT` is used instead for room membership changes.

### Detailed Message Specifications

#### 1. CHAT_MESSAGE

**Client Sends:**
```json
{
  "type": "CHAT_MESSAGE",
  "roomId": "56",
  "username": "John Doe",
  "message": "Hello everyone!",
  "data": {
    "imageKeys": ["images/123/uuid1.jpg", "images/123/uuid2.jpg"]
  }
}
```

**Server Broadcasts:**
```json
{
  "type": "CHAT_MESSAGE",
  "roomId": "56",
  "userId": "19",
  "username": "John Doe",
  "message": "Hello everyone!",
  "timestamp": 1699876543210,
  "data": {
    "messageId": 125,
    "roomSeq": 45,
    "senderUserId": 19,
    "firstName": "John",
    "lastName": "Doe",
    "avatarUrl": "https://...",
    "messageSeen": 0,
    "senderLanguage": "en",
    "body": {
      "text": "Hello everyone!",
      "translatedText": null
    },
    "metadata": "",
    "isDeleted": 0,
    "createdAt": "2024-11-18T10:15:43Z",
    "images": [
      {
        "imageId": 1,
        "messageId": 125,
        "imageKey": "images/123/uuid1.jpg",
        "originalName": "photo.jpg",
        "orderNo": 1,
        "presignedUrl": "https://s3.../",
        "presignedUrlExpiresAt": "2024-11-18T11:15:43Z"
      }
    ]
  }
}
```

**Flow:**
1. Client sends message with optional image keys
2. Server validates user is in room
3. Server persists message to database
4. Server creates message_images records with presigned URLs
5. Server broadcasts to all room members

---

#### 2. TTT_MESSAGE (Translation)

**Client Sends:**
```json
{
  "type": "TTT_MESSAGE",
  "roomId": "56",
  "messageId": 112,
  "data": {
    "japaneseText": "こんにちは",
    "vietnameseText": "Xin chào"
  }
}
```

**Server Broadcasts:**
```json
{
  "type": "TTT_MESSAGE",
  "roomId": "56",
  "userId": "19",
  "timestamp": 1699876543210,
  "messageId": 112,
  "translationId": 45,
  "senderLanguage": "en",
  "data": {
    "japaneseText": "こんにちは",
    "vietnameseText": "Xin chào"
  }
}
```

**Flow:**
1. Client sends translation for specific message
2. Server validates user is in room
3. Server updates/creates translation record
4. Server broadcasts updated translations to all room members

---

#### 3. MESSAGE_SEEN

**Client Sends:**
```json
{
  "type": "MESSAGE_SEEN",
  "roomId": "56",
  "messageId": 125,
  "data": {
    "roomSeq": 45
  }
}
```

**Server Broadcasts:**
```json
{
  "type": "READ_RECEIPT_UPDATED",
  "roomId": "56",
  "userId": "19",
  "timestamp": 1699876543210,
  "data": {
    "roomId": 56,
    "userId": 19,
    "oldLastReadSeq": 40,
    "newLastReadSeq": 45
  }
}
```

**Flow:**
1. Client sends MESSAGE_SEEN when user views message
2. Server updates room_read_offset table
3. Server broadcasts READ_RECEIPT_UPDATED to all room members
4. Other clients update UI to show read status

---

#### 4. ROOM_INFO

**Server Sends (on connection):**
```json
{
  "type": "ROOM_INFO",
  "message": "Auto-joined 3 rooms.",
  "timestamp": 1699876543210,
  "data": [
    {
      "roomId": 56,
      "roomName": "General Chat",
      "roomType": "group",
      "roomDescription": "Main discussion",
      "roomAvatarUrl": "https://...",
      "createdBy": 1,
      "createdAt": "2024-01-01T00:00:00Z",
      "isDeleted": 0,
      "lastMessageSeq": 45
    }
  ]
}
```

---

#### 5. CREATE_ROOM

**Client Sends:**
```json
{
  "type": "CREATE_ROOM",
  "roomId": "123",
  "data": ["19", "20", "21"]
}
```

**Server Sends to Room Creator:**
```json
{
  "type": "ROOM_INFO",
  "roomId": "123",
  "message": "Room created successfully. 2 member(s) joined, 1 offline",
  "timestamp": 1699876543210,
  "data": {
    "action": "ROOM_CREATED",
    "roomId": "123",
    "joinedCount": 2,
    "offlineCount": 1,
    "totalMembers": 3
  }
}
```

**Server Sends to Each Member:**
```json
{
  "type": "CREATE_ROOM",
  "roomId": "123",
  "message": "You have been added to room 123",
  "timestamp": 1699876543210,
  "data": {
    "action": "ROOM_CREATED",
    "roomId": "123",
    "addedBy": "19"
  }
}
```

**Flow:**
1. Client sends CREATE_ROOM with roomId and member IDs
2. Server auto-joins online members to the room
3. Server sends notification to each online member
4. Server sends confirmation to creator with join statistics

---

#### 6. ROOM_EVENT

**Server Broadcasts:**
```json
{
  "type": "ROOM_EVENT",
  "roomId": "56",
  "timestamp": 1699876543210,
  "memberCount": 5,
  "data": {
    "eventType": "USER_ADDED",
    "eventText": "John Doe joined the room",
    "userId": 19,
    "firstName": "John",
    "lastName": "Doe",
    "avatarUrl": "https://...",
    "roomName": "General Chat"
  }
}
```

**Event Types:**
- `USER_ADDED` - User was added to the room
- `USER_REMOVED` - User was removed from the room
- `USER_LEFT` - User left the room voluntarily

**Flow:**
1. Room membership changes via API (add/remove user)
2. Server broadcasts ROOM_EVENT to all room members
3. Clients update member list in UI

---

#### 7. MESSAGE_DELETE

**Server Broadcasts:**
```json
{
  "type": "MESSAGE_DELETE",
  "roomId": "56",
  "timestamp": 1699876543210,
  "data": {
    "messageId": 125,
    "deletedText": "John Doe deleted a message"
  }
}
```

**Flow:**
1. User deletes message via API
2. Server marks message as deleted in database
3. Server broadcasts MESSAGE_DELETE to all room members
4. Clients update UI to show deleted message placeholder

---

#### 8. ERROR

**Server Sends:**
```json
{
  "type": "ERROR",
  "roomId": "56",
  "message": "You are not in this room",
  "timestamp": 1699876543210
}
```

---

## Backend Components

### 1. ChatWebSocket.java

**Purpose**: WebSocket endpoint and message router

**Key Methods:**

```java
@OnOpen
public void onOpen(WebSocketConnection connection)
```
- Validates JWT token
- Enforces single session per user
- Auto-joins user to their rooms
- Sends ROOM_INFO message

```java
@OnClose
public void onClose(WebSocketConnection connection)
```
- Removes user from all rooms
- Cleans up connection
- Logs disconnection

```java
@OnTextMessage
public void onMessage(String message, WebSocketConnection connection)
```
- Parses incoming JSON messages
- Routes to appropriate handler based on message type
- Validates room membership
- Handles errors

**Message Type Handlers:**
- `CHAT_MESSAGE`: Delegates to `eventHandler.handleChatMessage()`
- `TTT_MESSAGE`: Delegates to `eventHandler.handleTranslationMessage()`
- `MESSAGE_SEEN`: Delegates to `eventHandler.handleMessageSeen()`

---

### 2. ChatRoomSessionManager.java

**Purpose**: Manages WebSocket connections and room memberships

**Data Structures:**
```java
// userId -> ClientConnection(sessionId, WebSocketConnection)
Map<String, ClientConnection> userConnections

// roomId -> Set<userId>
Map<String, Set<String>> roomMembers

// userId -> Set<roomId>
Map<String, Set<String>> userRooms
```

**Key Methods:**

```java
void registerConnection(String userId, String sessionId, WebSocketConnection connection)
```
- Registers user connection with session ID
- Initializes user's room set

```java
boolean joinRoom(String userId, String roomId)
```
- Adds user to room membership
- Updates both roomMembers and userRooms maps
- Returns false if user not connected

```java
boolean leaveRoom(String userId, String roomId)
```
- Removes user from room membership
- Cleans up empty rooms

```java
Set<String> getRoomMembers(String roomId)
```
- Returns all users currently in a room
- Used for broadcasting

```java
Optional<ClientConnection> getClientConnection(String userId)
```
- Returns user's connection with session ID
- Used for session validation

---

### 3. ChatEventHandler.java

**Purpose**: Business logic and message broadcasting

**Key Methods:**

```java
void handleChatMessage(String userId, String username, String roomId, 
                       String message, List<String> imageKeys)
```
**Flow:**
1. Verify user is in room
2. Get user's native language from database
3. Create MessageCreateRequest
4. Persist message via MessageService
5. Create message images with presigned URLs
6. Build message data payload
7. Broadcast to all room members

```java
void handleTranslationMessage(String userId, String roomId, 
                               Long messageId, MessageTranslationRequest request)
```
**Flow:**
1. Verify user is in room
2. Get sender's native language
3. Update translation via MessageService
4. Build translation data payload
5. Broadcast to all room members

```java
void handleMessageSeen(String userId, MessageSeenEvent event)
```
**Flow:**
1. Verify user is in room
2. Update read offset via ReadReceiptService
3. Build read receipt payload
4. Broadcast to all room members

```java
void broadcastToRoom(String roomId, WebSocketMessagePayload payload)
```
**Flow:**
1. Get all room members
2. For each member:
   - Get client connection with session ID
   - Validate session ID against database
   - Send message if session valid and connection open
3. Handle failures gracefully

---

### 4. WebSocketJwtValidator.java

**Purpose**: JWT validation and session verification

```java
Optional<WebSocketAuthInfo> validateAndExtractAuthInfo(String token)
```
**Flow:**
1. Verify JWT signature using HMAC256
2. Extract userId and sessionId claims
3. Query database for stored sessionId
4. Compare session IDs
5. Return WebSocketAuthInfo if valid

**Security Features:**
- JWT signature verification
- Session ID validation against database
- Prevents replay attacks with old tokens
- Enforces single active session per user

---

### 5. ReadReceiptService.java

**Purpose**: Manage read receipts

```java
@Transactional
ReadReceiptUpdateResult updateLastReadSeq(long userId, long roomId, long newSeq)
```
**Flow:**
1. Load existing RoomReadOffset from database
2. Compare newSeq with oldSeq
3. Update only if newSeq > oldSeq
4. Return update result with old and new values
5. Return null if no update needed


## Security

### 1. Authentication & Authorization

**JWT Token Requirements:**
- Must include `user_id` claim
- Must include `sessionId` claim
- Must be signed with HMAC256
- Passed as query parameter: `?token=JWT`

**Session Validation:**
1. JWT signature verified
2. SessionId extracted from JWT
3. SessionId compared with database value
4. Connection rejected if mismatch

**Benefits:**
- Prevents unauthorized access
- Enforces single active session
- Prevents replay attacks with old tokens
- Invalidates WebSocket when user logs out

---

### 2. Room Membership Validation

Every message operation validates:
```java
if (!sessionManager.isUserInRoom(userId, roomId)) {
    sendError(userId, roomId, "You are not in this room");
    return;
}
```

**Prevents:**
- Users sending messages to rooms they're not in
- Unauthorized access to room content
- Message injection attacks

---

### 3. Connection Security

**Single Session Enforcement:**
- Only one active WebSocket per user
- New connection closes old connection
- Prevents session hijacking
- Ensures consistent state

**Session ID Validation:**
- Every broadcast checks session ID
- Messages not sent to invalid sessions
- Automatic cleanup of stale connections

---

### 4. Data Validation

**Input Validation:**
- Room ID required and validated
- Message type validated against enum
- User membership verified
- Image keys validated

**Output Sanitization:**
- All data serialized via Jackson
- No raw SQL injection possible
- Prepared statements used

---

## Error Handling

### 1. Connection Errors

**Invalid Token:**
```json
{
  "type": "ERROR",
  "message": "Authentication failed: Invalid token or session expired"
}
```
Then connection closed.

**Session Mismatch:**
```json
{
  "type": "ERROR",
  "message": "Another device has connected with your account"
}
```
Then connection closed.

---

### 2. Message Errors

**Not in Room:**
```json
{
  "type": "ERROR",
  "roomId": "56",
  "message": "You are not in this room",
  "timestamp": 1699876543210
}
```

**Invalid Message Format:**
```json
{
  "type": "ERROR",
  "roomId": "56",
  "message": "Message content or images are required",
  "timestamp": 1699876543210
}
```