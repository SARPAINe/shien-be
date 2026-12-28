# Room System Events Feature Documentation

## Overview
The Room System Events feature tracks and broadcasts important room activities such as when users are added to a room or when users leave a room. These events are stored in the database and broadcasted in real-time via WebSocket to all connected room members.

## Database Schema

The feature uses the `room_events` table with the following structure:

```sql
CREATE TABLE IF NOT EXISTS room_events (
    event_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    room_id BIGINT NOT NULL,
    after_message_id BIGINT NULL,
    event_text VARCHAR(500) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE,
    INDEX idx_room_events_room_message (room_id, after_message_id)
);
```

**Key Fields:**
- `event_id`: Auto-generated unique identifier for the event
- `room_id`: The room where the event occurred
- `after_message_id`: The latest message ID in the room when the event occurred (can be NULL if no messages exist)
- `event_text`: Human-readable description of the event
- `created_at`: Timestamp when the event was created

## Architecture

### Components Created

#### 1. Model Layer
- **`RoomEvent.java`**: Entity class representing a room event

#### 2. DTO Layer (Java Records)
- **`RoomEventDto.java`**: Immutable record for room event data transfer
- **`RoomEventsResponse.java`**: Immutable record for API response containing multiple events

#### 3. Repository Layer
- **`RoomEventMapper.java`**: MyBatis mapper interface for database operations
- **`RoomEventRepositoryInterface.java`**: Repository interface
- **`RoomEventRepository.java`**: Repository implementation

#### 4. Service Layer
- **`RoomEventServiceInterface.java`**: Service interface
- **`RoomEventService.java`**: Service implementation with business logic

#### 5. Resource Layer
- **`RoomResource.java`**: REST endpoint added for fetching room events

#### 6. WebSocket Layer
- **`ChatEventHandler.java`**: Enhanced with `broadcastRoomEvent()` method
- **`WebSocketMessagePayload.java`**: Enhanced with `ROOM_EVENT` message type

## Features

### 1. Event Creation and Broadcasting

#### When Users Are Added to a Room
**Endpoint:** `POST /api/v1/rooms/add`

**What Happens:**
1. New members are added to the room
2. A room event is created with text like: "John Doe added Jane Smith, Bob Johnson"
3. The event is saved to the database with the latest message ID
4. A WebSocket message is broadcasted to all connected room members

**Event Text Format:**
```
{Adder Name} added {Added User 1}, {Added User 2}, ...
```

**Example:**
```
John Doe added Jane Smith, Bob Johnson
```

#### When a User Leaves a Room
**Endpoint:** `POST /api/v1/rooms/leave`

**What Happens:**
1. User is removed from the room
2. A room event is created with text like: "John Doe left the room"
3. The event is saved to the database with the latest message ID
4. A WebSocket message is broadcasted to all remaining room members

**Event Text Format:**
```
{User Name} left the room
```

**Example:**
```
John Doe left the room
```

### 2. WebSocket Broadcasting

When a room event occurs, all connected users in the room receive a WebSocket message:

**WebSocket Event Payload:**
```json
{
  "type": "ROOM_EVENT",
  "roomId": "56",
  "message": "John Doe added Jane Smith",
  "timestamp": 1700395800000,
  "data": {
    "eventText": "John Doe added Jane Smith",
    "afterMessageId": 145,
    "createdAt": "2025-11-19T10:30:00"
  }
}
```

**Fields:**
- `type`: Always `"ROOM_EVENT"` for room system events
- `roomId`: The room where the event occurred
- `message`: Human-readable event text
- `timestamp`: Unix timestamp in milliseconds
- `data.eventText`: Same as message field
- `data.afterMessageId`: The latest message ID when event occurred (can be null)
- `data.createdAt`: ISO 8601 timestamp of event creation

### 3. Fetching Room Events

**Endpoint:** `GET /api/v1/rooms/{roomId}/events`

**Query Parameters:**
- `min` (required): Minimum message ID (inclusive)
- `max` (required): Maximum message ID (inclusive)

**Example Request:**
```
GET /api/v1/rooms/56/events?min=100&max=150
```

**Example Response:**
```json
{
  "status": "success",
  "message": "Room events retrieved successfully",
  "data": {
    "roomId": 56,
    "minMessageId": 100,
    "maxMessageId": 150,
    "events": [
      {
        "eventId": 1,
        "roomId": 56,
        "afterMessageId": 145,
        "eventText": "John Doe added Jane Smith",
        "createdAt": "2025-11-19T10:30:00"
      },
      {
        "eventId": 2,
        "roomId": 56,
        "afterMessageId": 130,
        "eventText": "Bob Johnson left the room",
        "createdAt": "2025-11-19T09:15:00"
      }
    ]
  }
}
```

**Response Codes:**
- `200`: Events retrieved successfully
- `400`: Invalid parameters (e.g., min > max, negative values)
- `403`: User is not a member of the room
- `404`: Room not found

## Service Methods

### RoomEventService

#### `createUserAddedEvent()`
```java
RoomEventDto createUserAddedEvent(Long roomId, Long adderUserId, List<Long> addedUserIds)
```
**Purpose:** Creates a room event when users are added to a room.

**Process:**
1. Validates that room and users exist
2. Finds the latest message ID in the room
3. Generates human-readable event text
4. Saves the event to the database
5. Returns the created event DTO

#### `createUserLeftEvent()`
```java
RoomEventDto createUserLeftEvent(Long roomId, Long userId)
```
**Purpose:** Creates a room event when a user leaves a room.

**Process:**
1. Validates that room and user exist
2. Finds the latest message ID in the room
3. Generates human-readable event text
4. Saves the event to the database
5. Returns the created event DTO

#### `findEventsByMessageRange()`
```java
List<RoomEventDto> findEventsByMessageRange(Long roomId, Long minMessageId, Long maxMessageId, Long userId)
```
**Purpose:** Retrieves room events within a message ID range.

**Process:**
1. Validates user exists and is a member of the room
2. Queries events from the database
3. Returns list of event DTOs ordered by after_message_id DESC

## Repository Methods

### RoomEventRepository

#### `create()`
```java
Long create(RoomEvent roomEvent)
```
Inserts a new room event into the database and returns the generated event ID.

#### `findByRoomIdAndMessageRange()`
```java
List<RoomEvent> findByRoomIdAndMessageRange(Long roomId, Long minMessageId, Long maxMessageId)
```
Retrieves room events where `after_message_id` is between the specified range.

**SQL Query:**
```sql
SELECT event_id, room_id, after_message_id, event_text, created_at
FROM room_events
WHERE room_id = :roomId
  AND after_message_id BETWEEN :minMessageId AND :maxMessageId
ORDER BY after_message_id DESC
```

#### `findLatestMessageIdByRoomId()`
```java
Long findLatestMessageIdByRoomId(Long roomId)
```
Finds the latest message ID in a room. Returns `NULL` if no messages exist.

**SQL Query:**
```sql
SELECT MAX(message_id)
FROM messages
WHERE room_id = :roomId
```

## Integration Points

### 1. Room Service Integration
The `RoomService` has been enhanced to:
- Inject `RoomEventService` and `ChatEventHandler`
- Create and broadcast room events in `addRoomMembers()` method
- Create and broadcast room events in `leaveRoom()` method

### 2. WebSocket Integration
The `ChatEventHandler` has been enhanced with:
- New `broadcastRoomEvent()` method to send events to all room members
- Support for the new `ROOM_EVENT` message type

### 3. REST API Integration
The `RoomResource` has been enhanced with:
- New GET endpoint for fetching room events
- Input validation for query parameters
- Authorization check (user must be a room member)

## Usage Examples

### Backend Integration Example

```java
// In RoomService.addRoomMembers()
RoomEventDto roomEvent = roomEventService.createUserAddedEvent(roomId, userId, memberIds);
chatEventHandler.broadcastRoomEvent(
    roomId,
    roomEvent.eventText(),
    roomEvent.afterMessageId(),
    roomEvent.createdAt() != null ? String.valueOf(roomEvent.createdAt()) : null
);
```

### Frontend WebSocket Handling Example

```javascript
// WebSocket message handler
socket.onmessage = (event) => {
  const payload = JSON.parse(event.data);
  
  if (payload.type === 'ROOM_EVENT') {
    const { roomId, data } = payload;
    const { eventText, afterMessageId, createdAt } = data;
    
    // Display system message in the chat UI
    displaySystemMessage(roomId, eventText, createdAt);
    
    // Optionally insert the event at the correct position
    // based on afterMessageId
    insertEventAfterMessage(roomId, afterMessageId, eventText);
  }
};
```

### Frontend API Call Example

```javascript
// Fetch room events when loading message history
async function loadRoomEvents(roomId, minMessageId, maxMessageId) {
  const response = await fetch(
    `/api/v1/rooms/${roomId}/events?min=${minMessageId}&max=${maxMessageId}`,
    {
      headers: {
        'Authorization': `Bearer ${authToken}`
      }
    }
  );
  
  const result = await response.json();
  return result.data.events;
}
```

## Best Practices

### 1. Event Ordering
Room events are ordered by `after_message_id` DESC, allowing clients to:
- Display events in chronological order alongside messages
- Insert events at the correct position in the message timeline

### 2. Handling NULL after_message_id
When `after_message_id` is NULL (no messages exist yet):
- Display the event at the top of the room timeline
- Or display it as a room creation event

### 3. Real-time Updates
- Always listen for WebSocket `ROOM_EVENT` messages
- Update the UI immediately when receiving events
- Fetch events via REST API only for historical data (pagination)

### 4. Error Handling
- Handle cases where users might not receive WebSocket events (offline)
- Fetch missed events when reconnecting or loading message history
- Display appropriate error messages for API failures

## Performance Considerations

### 1. Database Indexing
The `idx_room_events_room_message` index on `(room_id, after_message_id)` ensures:
- Fast queries when fetching events by message range
- Efficient joins with the messages table

### 2. WebSocket Broadcasting
- Events are only sent to connected users
- Failed broadcasts are logged but don't block the operation
- Connection status is checked before sending

### 3. Batch Operations
When adding multiple users:
- Single event is created with all user names
- Single WebSocket broadcast for all additions
- Efficient database transaction

## Testing

### Manual Testing

1. **Test User Addition:**
   - Add users to a room via `POST /api/v1/rooms/add`
   - Verify event is created in database
   - Verify WebSocket message is received by all room members
   - Check event text format is correct

2. **Test User Leaving:**
   - Remove user via `POST /api/v1/rooms/leave`
   - Verify event is created in database
   - Verify WebSocket message is received by remaining members
   - Check event text format is correct

3. **Test Event Retrieval:**
   - Fetch events via `GET /api/v1/rooms/{roomId}/events`
   - Verify events are ordered correctly
   - Test boundary conditions (min=max, no events, etc.)

### Integration Testing

```java
@Test
void testCreateUserAddedEvent() {
    // Given
    Long roomId = 1L;
    Long adderUserId = 2L;
    List<Long> addedUserIds = List.of(3L, 4L);
    
    // When
    RoomEventDto event = roomEventService.createUserAddedEvent(
        roomId, adderUserId, addedUserIds
    );
    
    // Then
    assertNotNull(event.eventId());
    assertEquals(roomId, event.roomId());
    assertTrue(event.eventText().contains("added"));
}
```

## Troubleshooting

### Issue: Events not appearing in database
**Solution:** Check that:
- Room exists in the database
- Users exist and are active
- Transaction is committed successfully

### Issue: WebSocket events not received
**Solution:** Check that:
- User is connected to WebSocket
- User has joined the room via WebSocket
- Connection is still active (not closed)

### Issue: after_message_id is always NULL
**Solution:** This is expected when:
- Room has no messages yet
- Check if messages table has entries for the room

## Future Enhancements

1. **Event Types**: Add more event types (room created, room name changed, etc.)
2. **Event Metadata**: Store additional JSON metadata for complex events
3. **Event Reactions**: Allow users to react to system events
4. **Event Filtering**: Filter events by type when fetching
5. **Event Aggregation**: Combine multiple similar events (e.g., "5 users joined")

## Summary

The Room System Events feature provides:
- ✅ Automatic event creation for user additions and departures
- ✅ Real-time WebSocket broadcasting to room members
- ✅ REST API for fetching historical events
- ✅ Human-readable event text generation
- ✅ Integration with existing message timeline
- ✅ Production-ready implementation with validation and error handling

All components follow best practices:
- Immutable DTOs using Java Records
- Interface-based design for testability
- Comprehensive validation
- Transactional consistency
- Clean separation of concerns

