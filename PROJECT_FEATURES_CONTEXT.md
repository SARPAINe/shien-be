# Shien-BE Project - Complete Features Context

## Project Overview

**Shien-BE** is a backend application for a Foreigner Support (Shien) system built with **Quarkus** framework. It provides a real-time chat platform with multi-language translation support, designed to help foreigners communicate effectively in Japan.

**Tech Stack:**

- **Framework:** Quarkus (Supersonic Subatomic Java Framework)
- **Language:** Java 21
- **Build Tool:** Gradle 9.1.0
- **Database:** MySQL with Flyway migrations
- **ORM:** MyBatis
- **WebSocket:** Quarkus WebSockets Next
- **Cloud Storage:** AWS S3
- **Authentication:** JWT (HMAC256)
- **API Documentation:** OpenAPI/Swagger UI

---

## Core Features

### 1. Authentication & Authorization System

#### JWT-based Authentication

- **Access Token:** Short-lived token for API access
- **Refresh Token:** Long-lived token for renewing access tokens
- **Token Storage:** Refresh tokens stored in `user_tokens` table
- **Password Security:** BCrypt password hashing

#### Endpoints:

- `POST /api/v1/auth/login` - User login with email/password
- `POST /api/v1/auth/logout` - Logout from current device
- `POST /api/v1/auth/logout-all/{userId}` - Logout from all devices
- `POST /api/v1/auth/refresh` - Refresh access token
- `PUT /api/v1/auth/users/{userId}/status` - Update user status (active/inactive)

#### Single Active Session

- Only one WebSocket connection per user at a time
- New login invalidates previous sessions
- Session ID stored in database and validated on every WebSocket broadcast
- Automatic disconnection of stale connections
- Implemented via `session_id` column in users table (V17 migration)

#### Features:

- Cookie-based refresh token storage (secure in production)
- Configurable token expiration times
- JWT claims include: userId, email, sessionId
- Centralized authentication filter (`JwtAuthFilter`)

---

### 2. User Management System

#### User Profile Features

- Multi-language support (Japanese, Vietnamese, Indonesian, Tagalog)
- User status management (active/inactive)
- Profile image upload with S3 integration
- Romanized name support (using Jakaroma library)
- Avatar URL with presigned URL auto-refresh

#### User API Endpoints:

- `GET /api/v1/users` - Get all users
- `GET /api/v1/users/{id}` - Get user by ID
- `POST /api/v1/users` - Create new user (registration)
- `PUT /api/v1/users/{id}` - Update user details
- `DELETE /api/v1/users/{id}` - Delete user
- `POST /api/v1/users/profile/image/presigned-url` - Generate presigned URL for profile image upload
- `PUT /api/v1/users/profile/image` - Update profile image after S3 upload

#### User Entity Fields:

- Basic info: firstName, lastName, email, romanizedName
- Authentication: passwordHash, sessionId
- Profile: avatarUrl, imageKey, presignedUrlExpiresAt
- Settings: nativeLanguage (ja/vi/id/tl), status (active/inactive)
- Timestamps: createdAt, updatedAt (UTC)

---

### 3. Real-Time Chat System (WebSocket)

#### WebSocket Architecture

- **Endpoint:** `/api/v1/chat/ws?token={JWT_TOKEN}`
- **Protocol:** JSON-based message exchange
- **Connection:** Single connection per user, multi-room support
- **Authentication:** JWT token validation on connection
- **Session Management:** `ChatRoomSessionManager` tracks all active connections

#### Message Types:

##### 1. CHAT_MESSAGE

Send and receive chat messages with optional images.

```json
{
  "type": "CHAT_MESSAGE",
  "roomId": "56",
  "username": "John Doe",
  "message": "Hello everyone!",
  "data": {
    "imageKeys": ["images/123/uuid.jpg"]
  }
}
```

##### 2. TTT_MESSAGE (Translation Update)

Update message translations.

```json
{
  "type": "TTT_MESSAGE",
  "roomId": "56",
  "messageId": "125",
  "data": {
    "japaneseText": "こんにちは",
    "vietnameseText": "Xin chào"
  }
}
```

##### 3. MESSAGE_SEEN (Read Receipt)

Mark messages as seen.

```json
{
  "type": "MESSAGE_SEEN",
  "roomId": "56",
  "data": {
    "lastSeenMessageSeq": 45
  }
}
```

##### 4. READ_RECEIPT_UPDATED

Broadcasted when someone reads messages.

```json
{
  "type": "READ_RECEIPT_UPDATED",
  "roomId": "56",
  "data": {
    "userId": 19,
    "lastSeenMessageSeq": 45,
    "firstName": "John",
    "lastName": "Doe"
  }
}
```

##### 5. ROOM_EVENT

System events about room activities.

```json
{
  "type": "ROOM_EVENT",
  "roomId": "56",
  "message": "John Doe added Jane Smith",
  "data": {
    "eventText": "John Doe added Jane Smith",
    "afterMessageId": 145,
    "createdAt": "2025-11-19T10:30:00"
  }
}
```

##### 6. ROOM_INFO

Room information and history.

```json
{
  "type": "ROOM_INFO",
  "roomId": "56",
  "data": {
    "roomInfo": {...},
    "messageHistory": [...],
    "roomEvents": [...]
  }
}
```

##### 7. ERROR

Error notifications.

```json
{
  "type": "ERROR",
  "message": "Authentication failed",
  "code": "INVALID_TOKEN"
}
```

#### Key WebSocket Features:

- **Auto-Join Rooms:** Users automatically join their rooms on connection
- **Broadcast Logic:** Messages sent only to room members
- **Session Validation:** Every broadcast validates sessionId against database
- **Connection Management:** Automatic cleanup of stale connections
- **History Loading:** Configurable message history on room join
- **Multi-Room Support:** Single connection handles multiple rooms

#### WebSocket Components:

- `ChatWebSocket` - Main WebSocket endpoint handler
- `ChatRoomSessionManager` - Connection and room membership management
- `ChatEventHandler` - Business logic for message handling and broadcasting
- `WebSocketJwtValidator` - JWT validation and session verification
- `ReadReceiptService` - Read receipt tracking and broadcasting

---

### 4. Room Management System

#### Room Features

- Multi-user chat rooms
- Room avatars with S3 integration
- Member management (add/remove)
- Room name customization
- Auto-generated names from member names
- Last message tracking
- Unread message count per user
- Room metadata support

#### Room API Endpoints:

- `GET /api/v1/rooms` - Get all rooms for authenticated user
- `GET /api/v1/rooms/{roomId}` - Get room details
- `POST /api/v1/rooms` - Create new room with optional avatar
- `POST /api/v1/rooms/add` - Add members to room (creates ROOM_EVENT)
- `POST /api/v1/rooms/leave` - Leave room (creates ROOM_EVENT)
- `DELETE /api/v1/rooms/{roomId}/members/{userId}` - Remove member from room
- `GET /api/v1/rooms/{roomId}/events` - Get room events in message range

#### Room Entity:

- roomId, roomName, metadata
- Avatar: imageKey, presignedUrl, presignedUrlExpiresAt
- Statistics: memberCount, messageCount, lastRoomSeq
- Last message: lastMessageId, lastMessageAt
- Timestamps: createdAt (UTC)

#### Room Events System:

- **Event Types:** MEMBER_ADDED, MEMBER_LEFT, ROOM_NAME_UPDATED
- **Storage:** `room_events` table with event templates
- **Broadcasting:** Real-time WebSocket notifications
- **Context:** Tracks afterMessageId for chronological ordering
- **Internationalization:** Template-based event messages with placeholder replacement

---

### 5. Message System

#### Message Features

- Text messages with multi-language translation
- Image attachments (multiple images per message)
- Message soft delete with custom deletion text
- Message seen/read tracking
- Room sequence numbers for ordering
- Message metadata support

#### Message API Endpoints:

- `GET /api/v1/messages/room/{roomId}` - Get all messages in room (includes deleted)
- `GET /api/v1/messages/{messageId}` - Get specific message
- `POST /api/v1/messages` - Create new message (prefer WebSocket)
- `PUT /api/v1/messages/{messageId}` - Update message
- `DELETE /api/v1/messages/{messageId}` - Soft delete message
- `PUT /api/v1/messages/{messageId}/translation` - Create/update translation
- `GET /api/v1/messages/{messageId}/translation` - Get message translation

#### Message Entity:

- messageId, roomId, roomSeq
- senderUserId, senderLanguage
- body (text content)
- metadata (optional)
- isDeleted, deletedText
- createdAt (UTC)

#### Translation System:

- **Supported Languages:** Japanese (ja), Vietnamese (vi), Indonesian (id), Tagalog (tl)
- **Auto-Creation:** Translation record created with sender's language on message send
- **Manual Updates:** REST API for adding/updating translations
- **Flexible Storage:** `message_translations` table with individual language columns
- **Upsert Logic:** Smart update preserving existing translations

#### Message Response Format:

```json
{
  "messageId": 123,
  "senderLanguage": "ja",
  "body": {
    "japaneseText": "こんにちは",
    "vietnameseText": "Xin chào",
    "indonesianText": null,
    "tagalogText": null
  },
  "isDeleted": 0,
  "deletedText": null,
  "images": [
    {
      "imageId": 1,
      "imageKey": "images/123/uuid.jpg",
      "presignedUrl": "https://...",
      "orderNo": 1
    }
  ]
}
```

#### Deleted Messages:

- Soft delete preserves message record
- Custom deletion text: "User {userId} deleted the message"
- Multilingual support via V14 migration
- UI displays deletedText instead of message body
- Database constraint ensures deletedText is set when isDeleted=1

---

### 6. Message Images System

#### Image Features

- Multiple images per message (batch upload)
- Direct S3 upload via presigned URLs
- Automatic presigned URL generation and refresh
- Image order preservation
- Original filename tracking

#### Message Image Flow:

1. Get presigned upload URLs: `POST /api/v1/s3/presigned-upload-url/batch`
2. Upload images directly to S3 (PUT to presigned URL)
3. Send message via WebSocket with imageKeys
4. Server stores image references in `message_images` table
5. Server broadcasts message with presigned URLs
6. Frontend displays images using presigned URLs

#### Message Images Table:

- imageId, messageId, imageKey
- originalName, orderNo
- presignedUrl, presignedUrlExpiresAt
- createdAt (UTC)

---

### 7. AWS S3 Integration

#### S3 Features

- Direct browser-to-S3 uploads (recommended)
- Traditional server upload fallback
- Presigned URL generation for secure access
- Time-limited URLs (configurable expiration)
- File type validation (jpg, jpeg, png, gif, webp)
- File size limits (configurable, default 10MB)

#### S3 API Endpoints:

- `POST /api/v1/s3/upload` - Traditional upload via backend
- `POST /api/v1/s3/presigned-upload-url` - Generate single presigned upload URL
- `POST /api/v1/s3/presigned-upload-url/batch` - Generate multiple presigned upload URLs
- `POST /api/v1/s3/presigned-url` - Generate presigned download URL by imageKey
- `GET /api/v1/s3/presigned-url/{imageKey}` - Generate presigned download URL by imageKey
- `DELETE /api/v1/s3/{imageKey}` - Delete image from S3

#### S3 Configuration:

```properties
AWS_REGION=ap-northeast-1
AWS_ACCESS_KEY_ID=your-key
AWS_SECRET_ACCESS_KEY=your-secret
S3_BUCKET_NAME=your-bucket
S3_PRESIGNED_URL_EXPIRATION_MINUTES=60
S3_PRESIGNED_URL_REFRESH_BUFFER_MINUTES=1
S3_ALLOWED_FILE_EXTENSIONS=jpg,jpeg,png,gif,webp
S3_MAX_FILE_SIZE_MB=10
```

#### S3 Key Structure:

```
images/{timestamp}/{uuid}.{extension}
```

Example: `images/1732454123456/a1b2c3d4-e5f6-7890-abcd-ef1234567890.jpg`

#### Presigned URL Auto-Refresh:

- User profile images
- Room avatars
- Message images
- Automatic regeneration when expired or near expiration
- Buffer time to prevent expired URLs reaching frontend

---

### 8. Review Text System

#### Review Text Features

- Save text snippets for later review/memorization
- Multi-language support (same as messages)
- Status tracking (memorized/unmemorized)
- Statistics (total, memorized, unmemorized counts)
- Filtering by status
- Pagination support

#### Review Text API Endpoints:

- `GET /api/v1/review-texts` - Get all review texts for user
- `GET /api/v1/review-texts/{id}` - Get specific review text
- `POST /api/v1/review-texts` - Create new review text
- `PUT /api/v1/review-texts/{id}` - Update review text
- `DELETE /api/v1/review-texts/{id}` - Delete review text
- `POST /api/v1/review-texts/update-status` - Update memorization status
- `GET /api/v1/review-texts/stats` - Get statistics
- `GET /api/v1/review-texts/filter` - Filter by status (memorized/unmemorized)

#### Review Text Entity:

- reviewTextId, userId
- Multi-language text: japaneseText, vietnameseText, indonesianText, tagalogText
- isMemorized (0/1)
- createdAt, updatedAt (UTC)

#### Configuration:

```properties
review.text.default-limit=20
review.text.memorized-or-unmemorized-limit=20
review.text.default-offset=0
review.text.max-limit=100
review.text.max-user-limit=1000
```

---

### 9. Canned Messages System

#### Canned Message Features

- Pre-defined multi-language phrases
- Three categories: Greetings (あいさつ), Reports (報告), Life (生活)
- System-wide canned messages
- User-specific temporary messages
- Recent messages tracking
- Position/order management

#### Three Message Types:

##### 1. System Canned Messages

- Pre-defined phrases in all 4 languages
- Grouped by category
- Read-only for users
- Seeded via SQL migration

##### 2. My Temp Canned Messages

- User-created custom phrases
- Japanese text + native language text
- Customizable position/order
- Per-user storage

##### 3. Recent Canned Messages

- Tracks recently used canned messages (system or temp)
- Automatically updated on usage
- Helps quick access to frequently used phrases

#### Canned Message API Endpoints:

- `GET /api/v1/canned` - Get all system canned messages
- `GET /api/v1/canned/recent` - Get recent messages for user
- `POST /api/v1/canned/recent` - Add to recent (mark as used)
- `GET /api/v1/canned/my-temp` - Get user's temp messages
- `POST /api/v1/canned/my-temp` - Create temp message
- `PUT /api/v1/canned/my-temp/{id}` - Update temp message
- `DELETE /api/v1/canned/my-temp/{id}` - Delete temp message
- `PUT /api/v1/canned/my-temp/reorder` - Reorder temp messages

#### Database Schema:

- `system_canned_message` - System-wide phrases
- `my_temp_canned_message` - User-created phrases
- `recent_canned_message` - Recently used tracking

---

### 10. Read Receipt System

#### Read Receipt Features

- Track last read message per user per room
- Real-time broadcasting of read status
- Room sequence-based tracking
- Automatic offset updates
- WebSocket-based notifications

#### How It Works:

1. User views messages in a room
2. Frontend sends `MESSAGE_SEEN` event with lastSeenMessageSeq
3. Backend updates `room_read_offsets` table
4. Backend broadcasts `READ_RECEIPT_UPDATED` to all room members
5. Other users see updated read status

#### Read Receipt Table:

```sql
room_read_offsets (
  user_id,
  room_id,
  last_read_message_room_seq,
  last_read_at
)
```

#### Features:

- Per-user, per-room tracking
- Room sequence-based (not message ID)
- Automatic unread count calculation
- Real-time synchronization

---

### 11. Romanization Service

#### Romanization Features

- Converts Japanese text to Romanized form (Romaji)
- Uses Jakaroma library
- Automatic romanization on user registration
- Updates romanizedName field in users table

#### Usage:

- Automatically applied when creating/updating users
- Helps with name display in Latin alphabet
- Useful for international user interfaces

---

### 12. Database & Migrations

#### Database Management

- **Tool:** Flyway
- **Auto-migration:** Runs on application startup
- **Versioning:** Sequential version numbers (V1, V2, V3...)
- **Baseline:** Supports baseline on migrate
- **Repair:** Optional repair at start

#### Migration History:

- **V1:** Initial schema (users, rooms, canned messages)
- **V2:** Add romanized_name to users
- **V3:** Add messages table
- **V4:** Add message_translations table
- **V5:** Add review_texts table
- **V6:** Add room_read_offsets table
- **V7:** Populate room_read_offsets for existing rooms
- **V8:** Add message_images table
- **V9:** Add room_events table
- **V10:** Add image_key and presigned_url_expires_at to users
- **V11:** Alter timestamp columns to use UTC_TIMESTAMP(6)
- **V12:** Add image_key, presigned_url, presigned_url_expires_at to rooms
- **V13:** Add deleted_text column to messages with constraint
- **V14:** Update deleted_text language format
- **V15:** Add event_type to room_events
- **V16:** Change event_text to TEXT type
- **V17:** Add session_id to users for single active session

#### Key Database Tables:

1. **users** - User accounts and profiles
2. **user_tokens** - JWT refresh tokens
3. **rooms** - Chat rooms
4. **room_members** - Room membership junction
5. **room_read_offsets** - Read receipt tracking
6. **room_events** - Room activity events
7. **messages** - Chat messages
8. **message_translations** - Multi-language translations
9. **message_images** - Message image attachments
10. **review_texts** - Saved text for review
11. **system_canned_message** - Pre-defined phrases
12. **my_temp_canned_message** - User custom phrases
13. **recent_canned_message** - Recently used phrases

---

### 13. API Architecture

#### Layered Architecture:

```
Resource Layer (REST Controllers)
    ↓
Service Layer (Business Logic)
    ↓
Repository Layer (Data Access)
    ↓
Mapper Layer (MyBatis SQL)
    ↓
Database (MySQL)
```

#### Common Components:

- **ApiResponse<T>:** Standardized response wrapper
- **BusinessException:** Base exception class
- **ResourceNotFoundException:** 404 errors
- **ResourceAlreadyExistsException:** 409 conflicts
- **AuthenticationException:** 401 auth errors
- **GlobalExceptionMapper:** Centralized exception handling
- **JwtAuthFilter:** Request authentication filter

#### API Versioning:

- Base URL: `/api/v1`
- Current Version: v1
- URL path versioning strategy

#### API Documentation:

- **OpenAPI:** Available at `/openapi`
- **Swagger UI:** Available at `/swagger-ui` (always included)
- **Info:** Complete API documentation with examples

---

### 14. Security Features

#### Authentication & Authorization:

- JWT-based authentication with HMAC256
- Access token + refresh token pattern
- Session ID validation
- Single active session enforcement
- Token revocation support
- Password hashing with BCrypt

#### WebSocket Security:

- JWT validation on connection
- Session ID verification on every broadcast
- Room membership authorization
- Automatic disconnection of invalid sessions

#### API Security:

- All endpoints require authentication (except login)
- User-scoped operations (users can only modify their own data)
- Room membership validation
- File type and size validation

#### CORS Configuration:

- Enabled for development
- Configurable origins, methods, headers
- Credentials support
- Production-ready configuration available

---

### 15. Configuration & Environment

#### Key Configuration Properties:

```properties
# Database
DB_USERNAME, DB_PASSWORD, DB_URL

# JWT
JWT_SECRET, JWT_ACCESS_EXPIRES, JWT_REFRESH_EXPIRES

# Cookies
COOKIE_SECURE (false in dev, true in prod)

# Room
ROOM_DEFAULT_LIMIT, ROOM_DEFAULT_OFFSET, ROOM_MAX_LIMIT
ROOM_NAME_MAX_LENGTH, ROOM_MESSAGE_HISTORY_LIMIT

# Review Text
REVIEW_TEXT_DEFAULT_LIMIT, REVIEW_TEXT_MAX_LIMIT

# AWS S3
AWS_REGION, AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY
S3_BUCKET_NAME, S3_PRESIGNED_URL_EXPIRATION_MINUTES
S3_ALLOWED_FILE_EXTENSIONS, S3_MAX_FILE_SIZE_MB

# Logging
LOG_LEVEL, APP_LOG_LEVEL
```

#### Environment Profiles:

- **dev:** Development mode (CORS open, debug logging)
- **prod:** Production mode (secure cookies, restricted CORS)

---

### 16. Development Features

#### Dev Mode:

- Live coding with hot reload: `./gradlew quarkusDev`
- Dev UI: `http://localhost:8080/q/dev/`
- Swagger UI: `http://localhost:8080/swagger-ui`

#### Build & Run:

```bash
make clean   # Clean build artifacts
make build   # Build application
make dev     # Run in dev mode
make start   # Clean, build, and run
```

#### Testing:

- HTML test pages: `test-message-seen.html`, `test-s3-upload.html`
- Room creation page: `Room_Creation_Page.html`

---

## Documentation

### Available Documentation:

1. **API_DOCUMENTATION.md** - REST API reference
2. **WEBSOCKET_README.md** - WebSocket documentation suite overview
3. **WEBSOCKET_WORKFLOW_COMPLETE.md** - Complete WebSocket workflow
4. **WEBSOCKET_FLOWCHARTS.md** - Visual diagrams and flows
5. **WEBSOCKET_QUICK_REFERENCE.md** - Quick reference guide
6. **WEBSOCKET_MESSAGE_IMAGES_DOCUMENTATION.md** - Image messaging guide
7. **S3_API_DOCUMENTATION.md** - S3 integration guide
8. **S3_MODULE_README.md** - S3 module details
9. **S3_CORS_SETUP_GUIDE.md** - S3 CORS configuration
10. **TRANSLATION_API_DOCUMENTATION.md** - Translation system guide
11. **TTT_MESSAGE_EVENT_DOCUMENTATION.md** - Translation event details
12. **ROOM_EVENTS_DOCUMENTATION.md** - Room events guide
13. **ROOM_AVATAR_IMPLEMENTATION.md** - Room avatar guide
14. **ROOM_AVATAR_AUTO_REFRESH.md** - Auto-refresh mechanism
15. **USER_PROFILE_IMAGE_IMPLEMENTATION.md** - User profile images
16. **MESSAGE_RESPONSE_FORMAT_UPDATE.md** - Message format changes
17. **DELETED_TEXT_IMPLEMENTATION.md** - Deleted messages guide
18. **SINGLE_ACTIVE_SESSION_IMPLEMENTATION.md** - Session management
19. **COMPLETE_DATABASE_SCHEMA.sql** - Full database schema
20. **IMPLEMENTATION_SUMMARY.md** - Implementation overview
21. **DTO_TO_RECORD_CONVERSION.md** - DTO patterns
22. **QUICK_START_SINGLE_SESSION.md** - Quick start guide

---

## Technology Highlights

### Quarkus Framework:

- Supersonic startup time
- Low memory footprint
- Reactive and imperative programming models
- Native executable support (GraalVM)
- Developer-friendly dev mode

### WebSocket Implementation:

- Quarkus WebSockets Next
- Reactive streams
- Connection pooling
- Message broadcasting
- Session management

### MyBatis:

- SQL mapper framework
- XML-based SQL queries
- Camel case mapping
- Custom type handlers
- Dynamic SQL support

### AWS Integration:

- S3 SDK v2
- Presigned URL generation
- Direct browser uploads
- IAM-based authentication

### Validation:

- Hibernate Validator
- Bean validation annotations
- Custom validators

---

## Deployment & Production

### Packaging:

```bash
./gradlew build  # Creates quarkus-run.jar
```

### Native Executable:

```bash
./gradlew build -Dquarkus.native.enabled=true
```

### Docker Support:

- Dockerfile.jvm (JVM-based)
- Dockerfile.native (Native executable)
- Dockerfile.native-micro (Minimal native)
- Dockerfile.legacy-jar (Legacy uber-jar)

### Production Checklist:

- Set `COOKIE_SECURE=true`
- Configure production CORS origins
- Set appropriate JWT expiration times
- Configure S3 bucket policies
- Set up database connection pooling
- Enable production logging levels
- Configure SSL/TLS certificates

---

## Key Design Patterns

1. **Layered Architecture:** Clear separation of concerns (Resource → Service → Repository)
2. **DTO Pattern:** Java Records for immutable data transfer
3. **Repository Pattern:** Abstract data access layer
4. **Service Interface Pattern:** Business logic abstraction
5. **Builder Pattern:** For complex object construction
6. **Factory Pattern:** For entity creation
7. **Singleton Pattern:** Application-scoped services
8. **Observer Pattern:** WebSocket message broadcasting
9. **Strategy Pattern:** Message type handling
10. **Template Pattern:** Standardized API responses

---

## Performance Optimizations

1. **Direct S3 Uploads:** Bypass backend for file uploads
2. **Presigned URLs:** Time-limited, secure access without authentication
3. **Connection Pooling:** Database connection reuse
4. **Single WebSocket:** One connection for multiple rooms
5. **Auto-Join:** Reduce frontend connection overhead
6. **Lazy Loading:** Images and translations loaded on demand
7. **Pagination:** Large result sets split into pages
8. **Database Indexing:** Optimized queries on foreign keys
9. **Caching:** Presigned URLs cached until near expiration
10. **Batch Operations:** Batch image uploads and broadcasts

---

## Project Statistics

- **Lines of Code:** ~50,000+ (estimated)
- **REST Endpoints:** 50+ endpoints
- **WebSocket Message Types:** 7 types
- **Database Tables:** 13 tables
- **Migrations:** 17 versions
- **Services:** 13+ service classes
- **Resources:** 7 resource classes
- **Supported Languages:** 4 (ja, vi, id, tl)
- **Documentation Files:** 20+ markdown documents

---

## Future Considerations

### Potential Enhancements:

1. **Real-time Translation API Integration** (Google Translate, DeepL)
2. **Voice Messages** with audio file support
3. **Video Call Integration** (WebRTC)
4. **Push Notifications** (FCM, APNS)
5. **Message Search** with full-text indexing
6. **User Blocking/Reporting**
7. **Admin Dashboard**
8. **Analytics & Metrics**
9. **Rate Limiting**
10. **Message Reactions** (emoji reactions)
11. **Typing Indicators**
12. **Message Editing**
13. **Message Forwarding**
14. **Group Chat Permissions** (admin, moderator)
15. **File Sharing** (documents, PDFs)

---

## Conclusion

Shien-BE is a comprehensive, production-ready backend system for multilingual real-time communication. It combines modern technologies (Quarkus, WebSocket, AWS S3) with solid architectural patterns to deliver a scalable, secure, and feature-rich platform for supporting foreigner communication needs in Japan.

The system's key strengths are:

- **Real-time Communication:** WebSocket-based instant messaging
- **Multi-language Support:** 4 languages with translation system
- **Security:** JWT authentication, single active session, presigned URLs
- **Scalability:** Direct S3 uploads, connection pooling, efficient broadcasting
- **Developer Experience:** Comprehensive documentation, Swagger UI, hot reload
- **Production Ready:** Docker support, native compilation, environment profiles

---

**Document Version:** 1.0  
**Last Updated:** January 21, 2026  
**Generated By:** GitHub Copilot  
**Project Version:** 1.0.0
