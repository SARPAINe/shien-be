# WebSocket Quick Reference Guide

A condensed reference for the WebSocket implementation in the chat system.

---

## Connection

### WebSocket URL
```
ws://localhost:8080/api/v1/chat/ws?token=YOUR_JWT_TOKEN
```

### Quick Connect (JavaScript)
```javascript
const ws = new WebSocket(`ws://localhost:8080/api/v1/chat/ws?token=${jwtToken}`);

ws.onopen = () => console.log('Connected');
ws.onmessage = (e) => handleMessage(JSON.parse(e.data));
ws.onerror = (e) => console.error('Error:', e);
ws.onclose = (e) => console.log('Closed:', e.code);
```

---

## Message Types Quick Reference

| Type | Direction | Purpose |
|------|-----------|---------|
| `CHAT_MESSAGE` | ↕️ Both | Send/receive chat messages |
| `TTT_MESSAGE` | ↕️ Both | Translation updates (follows CHAT_MESSAGE) |
| `MESSAGE_SEEN` | → Server | Mark message as read |
| `READ_RECEIPT_UPDATED` | ← Client | Read receipt broadcast |
| `ROOM_INFO` | ← Client | Room information |
| `CREATE_ROOM` | ↕️ Both | Create room / Room created notification |
| `ROOM_EVENT` | ← Client | Room membership changes |
| `MESSAGE_DELETE` | ← Client | Message deletion notification |
| `ERROR` | ← Client | Error notification |

**Legacy (not actively used):**
- `JOIN_ROOM`, `LEAVE_ROOM`, `USER_JOINED`, `USER_LEFT` - Auto-join handles this now

---

## Send Messages

### 1. Chat Message (Text Only)
```javascript
ws.send(JSON.stringify({
  type: 'CHAT_MESSAGE',
  roomId: '56',
  message: 'Hello everyone!'
}));
```

### 2. Chat Message (With Images)
```javascript
ws.send(JSON.stringify({
  type: 'CHAT_MESSAGE',
  roomId: '56',
  message: 'Check these out!',
  data: {
    imageKeys: ['images/123/uuid1.jpg', 'images/123/uuid2.jpg']
  }
}));
```

### 3. Translation
```javascript
ws.send(JSON.stringify({
  type: 'TTT_MESSAGE',
  roomId: '56',
  messageId: 112,
  data: {
    japaneseText: 'こんにちは',
    vietnameseText: 'Xin chào'
  }
}));
```

### 4. Mark Message as Seen
```javascript
ws.send(JSON.stringify({
  type: 'MESSAGE_SEEN',
  roomId: '56',
  messageId: 125,
  data: {
    roomSeq: 45
  }
}));
```

### 5. Create Room
```javascript
ws.send(JSON.stringify({
  type: 'CREATE_ROOM',
  roomId: '123',
  data: ['19', '20', '21']  // Array of user IDs
}));
```

---

## Receive Messages

### Message Handler Template
```javascript
ws.onmessage = (event) => {
  const payload = JSON.parse(event.data);
  
  switch (payload.type) {
    case 'ROOM_INFO':
      handleRoomInfo(payload);
      break;
    case 'CHAT_MESSAGE':
      handleChatMessage(payload);
      break;
    case 'TTT_MESSAGE':
      handleTranslation(payload);
      break;
    case 'READ_RECEIPT_UPDATED':
      handleReadReceipt(payload);
      break;
    case 'CREATE_ROOM':
      handleCreateRoom(payload);
      break;
    case 'ROOM_EVENT':
      handleRoomEvent(payload);
      break;
    case 'MESSAGE_DELETE':
      handleMessageDelete(payload);
      break;
    case 'ERROR':
      handleError(payload);
      break;
  }
};
```

### 1. Handle Chat Message
```javascript
function handleChatMessage(payload) {
  const { roomId, data } = payload;
  const {
    messageId,
    roomSeq,
    senderUserId,
    firstName,
    lastName,
    body,
    createdAt,
    images
  } = data;
  
  // Add to UI
  addMessageToUI({
    id: messageId,
    roomId: roomId,
    sender: `${firstName} ${lastName}`,
    text: body.text,
    timestamp: createdAt,
    images: images || []
  });
}
```

### 2. Handle Translation
```javascript
function handleTranslation(payload) {
  const { messageId, data } = payload;
  
  // Update message with translations
  updateMessageTranslation(messageId, {
    ja: data.japaneseText,
    vi: data.vietnameseText,
    id: data.indonesianText,
    tl: data.tagalogText
  });
}
```

### 3. Handle Read Receipt
```javascript
function handleReadReceipt(payload) {
  const { roomId, userId, newLastReadSeq } = payload.data;
  
  // Update UI to show read status
  updateReadIndicators(roomId, userId, newLastReadSeq);
}
```

### 4. Handle Room Info
```javascript
function handleRoomInfo(payload) {
  const rooms = payload.data;
  
  // Initialize UI with rooms
  if (Array.isArray(rooms)) {
    rooms.forEach(room => {
      addRoomToList(room);
    });
  } else if (rooms && rooms.action === 'ROOM_CREATED') {
    // Room creation confirmation
    showNotification('success', payload.message);
  }
}
```

### 5. Handle Create Room
```javascript
function handleCreateRoom(payload) {
  const { roomId, message, data } = payload;
  
  // User was added to a new room
  if (data.action === 'ROOM_CREATED') {
    showNotification('info', message);
    // Refresh room list or add room to UI
    fetchAndAddRoom(roomId);
  }
}
```

### 6. Handle Room Event
```javascript
function handleRoomEvent(payload) {
  const { roomId, memberCount, data } = payload;
  const { eventType, eventText, userId, firstName, lastName, avatarUrl } = data;
  
  // Update member count
  updateRoomMemberCount(roomId, memberCount);
  
  // Show system message in room
  addSystemMessage(roomId, eventText);
  
  // Update member list based on event type
  if (eventType === 'USER_ADDED') {
    addMemberToRoom(roomId, { userId, firstName, lastName, avatarUrl });
  } else if (eventType === 'USER_REMOVED' || eventType === 'USER_LEFT') {
    removeMemberFromRoom(roomId, userId);
  }
}
```

### 7. Handle Message Delete
```javascript
function handleMessageDelete(payload) {
  const { roomId, data } = payload;
  const { messageId, deletedText } = data;
  
  // Replace message content with deleted placeholder
  updateMessageAsDeleted(roomId, messageId, deletedText);
}
```

### 8. Handle Error
```javascript
function handleError(payload) {
  console.error('Server error:', payload.message);
  showNotification('error', payload.message);
}
```

---

## Complete Frontend Implementation

### WebSocket Manager Class
```javascript
class WebSocketManager {
  constructor() {
    this.ws = null;
    this.reconnectAttempts = 0;
    this.maxReconnectAttempts = 5;
    this.reconnectDelay = 3000;
  }

  connect(jwtToken) {
    this.ws = new WebSocket(
      `ws://localhost:8080/api/v1/chat/ws?token=${jwtToken}`
    );

    this.ws.onopen = () => {
      console.log('WebSocket connected');
      this.reconnectAttempts = 0;
    };

    this.ws.onmessage = (event) => {
      this.handleMessage(JSON.parse(event.data));
    };

    this.ws.onerror = (error) => {
      console.error('WebSocket error:', error);
    };

    this.ws.onclose = (event) => {
      console.log('WebSocket closed:', event.code);
      this.attemptReconnect(jwtToken);
    };
  }

  attemptReconnect(jwtToken) {
    if (this.reconnectAttempts < this.maxReconnectAttempts) {
      this.reconnectAttempts++;
      console.log(`Reconnecting... Attempt ${this.reconnectAttempts}`);
      
      setTimeout(() => {
        this.connect(jwtToken);
      }, this.reconnectDelay);
    } else {
      console.error('Max reconnection attempts reached');
    }
  }

  send(payload) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify(payload));
    } else {
      console.error('WebSocket not connected');
    }
  }

  disconnect() {
    if (this.ws) {
      this.ws.close();
      this.ws = null;
    }
  }

  handleMessage(payload) {
    // Implement message routing here
    console.log('Received:', payload);
  }
}

// Usage
const wsManager = new WebSocketManager();
wsManager.connect(jwtToken);
```

---

## Image Upload Flow

### Complete Image Send Process
```javascript
async function sendMessageWithImages(roomId, text, files) {
  const imageKeys = [];

  // 1. Upload each image to S3
  for (const file of files) {
    // Get presigned URL
    const response = await fetch('/api/v1/s3/presigned-url', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${jwtToken}`
      },
      body: JSON.stringify({
        fileName: file.name,
        fileType: file.type
      })
    });

    const { presignedUrl, imageKey } = await response.json();

    // Upload to S3
    await fetch(presignedUrl, {
      method: 'PUT',
      body: file,
      headers: {
        'Content-Type': file.type
      }
    });

    imageKeys.push(imageKey);
  }

  // 2. Send message via WebSocket
  ws.send(JSON.stringify({
    type: 'CHAT_MESSAGE',
    roomId: roomId,
    message: text,
    data: {
      imageKeys: imageKeys
    }
  }));
}
```

---

## Backend Components

### Key Classes

| Class | Purpose | Location |
|-------|---------|----------|
| `ChatWebSocket` | WebSocket endpoint | `/websocket/ChatWebSocket.java` |
| `ChatRoomSessionManager` | Connection management | `/websocket/ChatRoomSessionManager.java` |
| `ChatEventHandler` | Business logic | `/websocket/ChatEventHandler.java` |
| `WebSocketJwtValidator` | JWT validation | `/websocket/WebSocketJwtValidator.java` |
| `ReadReceiptService` | Read receipts | `/websocket/service/ReadReceiptService.java` |
| `WebSocketMessagePayload` | Message DTO | `/websocket/dto/WebSocketMessagePayload.java` |

### Key Methods

**ChatWebSocket:**
- `@OnOpen onOpen()` - Connection establishment
- `@OnClose onClose()` - Connection cleanup
- `@OnTextMessage onMessage()` - Message routing

**ChatEventHandler:**
- `handleChatMessage()` - Process and broadcast messages
- `handleTranslationMessage()` - Process translations
- `handleMessageSeen()` - Update read receipts
- `broadcastToRoom()` - Send to all room members

**ChatRoomSessionManager:**
- `registerConnection()` - Register user connection
- `joinRoom()` - Add user to room
- `leaveRoom()` - Remove user from room
- `getRoomMembers()` - Get all room users

---

## Authentication

### JWT Requirements
```json
{
  "user_id": 123,
  "sessionId": "uuid-string",
  "iat": 1699876543,
  "exp": 1699880143
}
```

### Connection Flow
1. Client connects with JWT in query parameter
2. Server validates JWT signature
3. Server extracts userId and sessionId
4. Server verifies sessionId against database
5. Server closes any existing connection for user
6. Server registers new connection
7. Server auto-joins user to their rooms

---

## Common Patterns

### Debounce Message Seen
```javascript
const debouncedMarkSeen = debounce((roomId, messageId, roomSeq) => {
  ws.send(JSON.stringify({
    type: 'MESSAGE_SEEN',
    roomId: roomId.toString(),
    messageId: messageId,
    data: { roomSeq: roomSeq }
  }));
}, 500);
```

### Queue Messages When Offline
```javascript
class MessageQueue {
  constructor(ws) {
    this.ws = ws;
    this.queue = [];
  }

  send(payload) {
    if (this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify(payload));
    } else {
      this.queue.push(payload);
    }
  }

  flush() {
    while (this.queue.length > 0) {
      const payload = this.queue.shift();
      this.send(payload);
    }
  }
}
```

### Refresh Expired Presigned URLs
```javascript
async function getImageUrl(image) {
  const now = new Date();
  const expiresAt = new Date(image.presignedUrlExpiresAt);

  if (now > expiresAt) {
    // URL expired, refresh it
    const response = await fetch(
      `/api/v1/s3/presigned-url/${image.imageKey}`
    );
    const { presignedUrl } = await response.json();
    return presignedUrl;
  }

  return image.presignedUrl;
}
```

---

## Error Handling

### Common Errors

| Error Message | Cause | Solution |
|--------------|-------|----------|
| "Authentication failed" | Invalid JWT | Check token validity, refresh if expired |
| "Another device has connected" | Multi-login | Expected behavior, inform user |
| "You are not in this room" | User not member | Refresh room list |
| "Message content or images are required" | Empty message | Validate before sending |

### Error Handler
```javascript
function handleError(payload) {
  const { message, roomId } = payload;

  console.error('Server error:', message);

  if (message.includes('Authentication failed')) {
    // Redirect to login
    window.location.href = '/login';
  } else if (message.includes('not in this room')) {
    // Refresh rooms
    refreshRoomList();
  } else {
    // Generic error notification
    showNotification('error', message);
  }
}
```

---

## Testing

### Test in Browser Console
```javascript
// Connect
const ws = new WebSocket('ws://localhost:8080/api/v1/chat/ws?token=YOUR_JWT');
ws.onmessage = (e) => console.log('Received:', JSON.parse(e.data));

// Send chat message
ws.send(JSON.stringify({
  type: 'CHAT_MESSAGE',
  roomId: '56',
  message: 'Test message'
}));

// Send translation
ws.send(JSON.stringify({
  type: 'TTT_MESSAGE',
  roomId: '56',
  messageId: 112,
  data: { japaneseText: 'テスト' }
}));

// Mark as seen
ws.send(JSON.stringify({
  type: 'MESSAGE_SEEN',
  roomId: '56',
  messageId: 125,
  data: { roomSeq: 45 }
}));
```

---

## Troubleshooting

### Connection Issues

**Problem:** Connection closes immediately
```
Check: JWT token validity
Check: sessionId matches database
Check: Token not expired
```

**Problem:** "Another device has connected"
```
This is expected when logging in elsewhere
Check if user logged in on another device
```

### Message Issues

**Problem:** Messages not received
```
Check: User is in room (auto-join on connect)
Check: WebSocket connection is open (readyState === 1)
Check: Session ID still valid
```

**Problem:** "You are not in this room"
```
Check: Room membership in database
Check: Auto-join worked correctly
Verify: Correct roomId
```

---

## Performance Tips

### Frontend
1. **Debounce frequent events** (e.g., message seen)
2. **Queue offline messages** and send when reconnected
3. **Validate before sending** to avoid server errors
4. **Cache room data** to reduce API calls
5. **Lazy load images** with intersection observer

### Backend
1. **Validate session once** and cache result
2. **Use concurrent maps** for thread-safe operations
3. **Close invalid connections** quickly
4. **Batch database operations** when possible
5. **Log at appropriate levels** (debug vs info vs error)

---

## Security Checklist

- ✅ JWT signature validation
- ✅ Session ID verification against database
- ✅ Single active session enforcement
- ✅ Room membership validation for all operations
- ✅ Input validation and sanitization
- ✅ Prepared statements for SQL (no injection)
- ✅ CORS configuration for WebSocket
- ✅ Connection cleanup on errors

---

## Database Tables

### Key Tables for WebSocket

**users:**
- `user_id`, `session_id`, `native_language`

**messages:**
- `message_id`, `room_id`, `sender_user_id`, `room_seq`, `body`, `created_at`

**message_translations:**
- `translation_id`, `message_id`, `japanese_text`, `vietnamese_text`, `indonesian_text`, `tagalog_text`

**message_images:**
- `image_id`, `message_id`, `image_key`, `order_no`

**room_read_offsets:**
- `room_id`, `user_id`, `last_read_message_room_seq`

**rooms:**
- `room_id`, `room_name`, `last_message_seq`

---

## Environment Variables

```properties
# JWT Secret
jp.co.scft.shienbe.jwt.secret=your-secret-key

# WebSocket Path (default)
quarkus.websockets.path=/api/v1/chat/ws
```

---

## Related Documentation

- **Complete Workflow:** `WEBSOCKET_WORKFLOW_COMPLETE.md`
- **Flowcharts:** `WEBSOCKET_FLOWCHARTS.md`
- **Message Images:** `WEBSOCKET_MESSAGE_IMAGES_DOCUMENTATION.md`
- **Translations:** `TTT_MESSAGE_EVENT_DOCUMENTATION.md`
- **S3 API:** `S3_API_DOCUMENTATION.md`

---

## Quick Commands

### Start Server
```bash
./gradlew quarkusDev
```

### Test WebSocket
```bash
# Using websocat
websocat "ws://localhost:8080/api/v1/chat/ws?token=JWT"
```

### View Logs
```bash
tail -f logs/application.log | grep WebSocket
```

---

**Version:** 1.0  
**Last Updated:** December 10, 2025  
**Format:** Quick Reference Guide

