# Room Avatar Auto-Refresh Implementation

## Overview
This implementation adds automatic presigned URL refresh logic for room avatar images, following the same pattern used for user profile images and message images.

## How It Works

### 1. Presigned URL Expiration Detection

The system checks if a room's presigned URL needs refresh based on:
- **Missing URL**: `presignedUrl` is null
- **Missing Expiry**: `presignedUrlExpiresAt` is null  
- **Near Expiration**: Current time + buffer minutes >= expiry time

The buffer time (default: 1 minute) is configured via `s3.presigned-url.refresh-buffer-minutes` in `application.properties`.

### 2. Auto-Refresh Triggers

Presigned URLs are automatically refreshed when:

#### A. Fetching Room List (`GET /api/v1/rooms`)
- Checks each room's presigned URL expiration
- Automatically refreshes expired/near-expiry URLs
- Updates database with new URL and expiry time
- Returns refreshed URLs in response

#### B. Fetching Room Details (`GET /api/v1/rooms/{roomId}`)
- Checks room's presigned URL expiration
- Automatically refreshes if needed
- Updates database with new URL and expiry time
- Returns refreshed URL in response

#### C. Creating Room with Avatar (`POST /api/v1/rooms`)
- Generates presigned URL on creation
- Saves URL and expiry time to database

### 3. Implementation Details

#### New Methods in RoomImageService

**`boolean needsPresignedUrlRefresh(Room room)`**
- Checks if a Room entity needs URL refresh
- Returns true if URL is missing, expiry is missing, or near expiration

**`boolean needsPresignedUrlRefresh(RoomInfo roomInfo)`**
- Checks if a RoomInfo entity needs URL refresh
- Used for room list queries

**`RoomInfo refreshPresignedUrlForRoom(RoomInfo roomInfo)`**
- Fetches full Room entity by ID
- Generates new presigned URL using S3Service
- Calculates new expiry time (now + expiration minutes)
- Updates Room in database
- Updates RoomInfo with refreshed URL
- Returns updated RoomInfo

#### Updated Methods in RoomService

**`getAllRoomsByUserId()`**
```java
// Auto-refresh room avatar presigned URLs if needed
rooms = rooms.stream()
    .map(roomInfo -> {
        if (roomInfo.getPresignedUrl() != null && !roomInfo.getPresignedUrl().trim().isEmpty()) {
            return roomImageService.refreshPresignedUrlForRoom(roomInfo);
        }
        return roomInfo;
    })
    .collect(Collectors.toList());
```

**`getRoomById()`**
```java
// Auto-refresh room avatar presigned URL if needed
if (room.getImageKey() != null && !room.getImageKey().trim().isEmpty()) {
    if (roomImageService.needsPresignedUrlRefresh(room)) {
        room = roomImageService.updateRoomAvatarPresignedUrl(room);
    }
}
```

### 4. Database Updates

When a presigned URL is refreshed, the following fields are updated in the `rooms` table:
- `presigned_url` - New presigned URL for accessing the avatar
- `presigned_url_expires_at` - New expiration timestamp (UTC)

The `image_key` remains unchanged as it's the permanent S3 key.

### 5. Configuration

The auto-refresh behavior is controlled by these environment variables:

```properties
# Presigned URL expiration time (how long URLs are valid)
s3.presigned-url.expiration-minutes=60

# Refresh buffer time (refresh URLs this many minutes before expiry)
s3.presigned-url.refresh-buffer-minutes=1
```

## Comparison with Existing Implementations

### User Profile Images
```java
// UserImageServiceImpl.java
@Override
public boolean needsPresignedUrlRefresh(User user) {
    if (user == null || user.getImageKey() == null) return false;
    if (user.getPresignedUrlExpiresAt() == null) return true;
    
    Integer bufferMinutes = s3Config.getPresignedUrlRefreshBufferMinutes();
    LocalDateTime refreshThreshold = LocalDateTime.now().plusMinutes(bufferMinutes);
    
    return user.getPresignedUrlExpiresAt().isBefore(refreshThreshold);
}
```

### Message Images
```java
// MessageImageServiceImpl.java
@Override
public List<MessageImageDto> getMessageImages(Long messageId) {
    List<Message.MessageImage> images = messageImageMapper.findByMessageId(messageId);
    
    // Check if presigned URLs need refresh
    boolean needsRefresh = false;
    for (Message.MessageImage image : images) {
        if (image.getPresignedUrlExpiresAt() == null ||
            image.getPresignedUrlExpiresAt().isBefore(LocalDateTime.now())) {
            needsRefresh = true;
            break;
        }
    }
    
    if (needsRefresh) {
        return refreshPresignedUrls(images);
    }
    
    return convertToDtos(images);
}
```

### Room Avatars (NEW)
```java
// RoomImageServiceImpl.java
@Override
public boolean needsPresignedUrlRefresh(Room room) {
    if (room == null || room.getImageKey() == null) return false;
    if (room.getPresignedUrlExpiresAt() == null) return true;
    
    Integer bufferMinutes = s3Config.getPresignedUrlRefreshBufferMinutes();
    LocalDateTime refreshThreshold = LocalDateTime.now().plusMinutes(bufferMinutes);
    
    return room.getPresignedUrlExpiresAt().isBefore(refreshThreshold);
}

@Override
@Transactional
public RoomInfo refreshPresignedUrlForRoom(RoomInfo roomInfo) {
    Room room = roomRepository.findById(roomInfo.getRoomId());
    if (needsPresignedUrlRefresh(room)) {
        String presignedUrl = s3Service.generatePresignedUrl(room.getImageKey());
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(expirationMinutes);
        
        room.setPresignedUrl(presignedUrl);
        room.setPresignedUrlExpiresAt(expiresAt);
        roomRepository.updateRoom(room);
        
        roomInfo.setPresignedUrl(presignedUrl);
    }
    return roomInfo;
}
```

## Benefits

✅ **Automatic**: No manual intervention needed, URLs refresh automatically
✅ **Consistent**: Uses same pattern as user and message images
✅ **Efficient**: Only refreshes when needed (near expiration)
✅ **Reliable**: Updates database to persist refreshed URLs
✅ **Transparent**: Works seamlessly for API consumers
✅ **Configurable**: Expiration and buffer times are configurable

## Example Scenarios

### Scenario 1: Fresh Room with Avatar
```
1. Room created with avatar at 10:00 AM
2. Presigned URL generated, expires at 11:00 AM
3. User fetches room list at 10:30 AM
   - URL still valid (30 mins remaining)
   - No refresh needed
   - Returns existing URL
```

### Scenario 2: Expired URL
```
1. Room created with avatar at 10:00 AM
2. Presigned URL generated, expires at 11:00 AM
3. User fetches room list at 11:05 AM
   - URL expired (5 mins ago)
   - Auto-refresh triggered
   - New URL generated, expires at 12:05 PM
   - Database updated
   - Returns new URL
```

### Scenario 3: Near Expiration (with 1-min buffer)
```
1. Room created with avatar at 10:00 AM
2. Presigned URL generated, expires at 11:00 AM
3. User fetches room list at 10:59:30 AM
   - URL expires in 30 seconds (< 1 min buffer)
   - Auto-refresh triggered
   - New URL generated, expires at 11:59:30 AM
   - Database updated
   - Returns new URL
```

## API Response Examples

### GET /api/v1/rooms (with auto-refresh)
```json
{
  "status": "success",
  "code": 200,
  "data": [
    {
      "roomId": 123,
      "roomName": "Project Team",
      "lastMessageAt": "2024-11-24T10:35:00Z",
      "memberCount": 4,
      "lastMessageBody": "Hello team!",
      "unreadMessageCount": 2,
      "scrollToBottom": false,
      "avatarUrl": "https://bucket.s3.amazonaws.com/images/1732454123456/uuid.jpg?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=...&X-Amz-Date=20241124T173000Z&X-Amz-Expires=3600&X-Amz-SignedHeaders=host&X-Amz-Signature=..."
    }
  ]
}
```

### GET /api/v1/rooms/{roomId} (with auto-refresh)
```json
{
  "status": "success",
  "code": 200,
  "data": {
    "roomId": 123,
    "roomName": "Project Team",
    "memberCount": 4,
    "messageCount": 150,
    "avatarUrl": "https://bucket.s3.amazonaws.com/images/1732454123456/uuid.jpg?X-Amz-Algorithm=...",
    "members": [
      {"userId": 1},
      {"userId": 2},
      {"userId": 3},
      {"userId": 4}
    ]
  }
}
```

## Testing the Auto-Refresh

### Manual Testing Steps

1. **Create a room with avatar**
   ```bash
   # Upload avatar and create room
   curl -X POST http://localhost:8080/api/v1/rooms \
     -H "Authorization: Bearer {token}" \
     -H "Content-Type: application/json" \
     -d '{"roomName":"Test Room","memberIds":[2,3],"imageKey":"images/123/uuid.jpg"}'
   ```

2. **Verify initial URL**
   - Note the `avatarUrl` in response
   - Note the `presigned_url_expires_at` in database

3. **Wait for near expiration**
   - Configure short expiration: `s3.presigned-url.expiration-minutes=2`
   - Wait ~1.5 minutes

4. **Fetch room list or details**
   ```bash
   curl -X GET http://localhost:8080/api/v1/rooms \
     -H "Authorization: Bearer {token}"
   ```

5. **Verify auto-refresh**
   - Check response has new `avatarUrl` (different signature)
   - Check database `presigned_url_expires_at` is updated
   - Check logs for "Refreshed presigned URL for room"

### Expected Log Output
```
INFO  [jp.co.scft.shienbe.room.service.RoomImageServiceImpl] Refreshed presigned URL for room: roomId=123
```

## Performance Considerations

### Database Queries
- Auto-refresh requires fetching full Room entity (if not already loaded)
- Single UPDATE query per room that needs refresh
- Minimal overhead for rooms with valid URLs

### Optimization
- Refresh check is fast (timestamp comparison)
- Only refreshes when truly needed (buffer-based)
- Batch operations possible for multiple rooms

### Scalability
- Each room refresh is independent
- Can be parallelized if needed
- Database updates are transactional

## Troubleshooting

### URLs not refreshing
1. Check `s3.presigned-url.refresh-buffer-minutes` configuration
2. Verify `presigned_url_expires_at` is set in database
3. Check application logs for errors
4. Ensure S3 credentials are valid

### URLs expiring too quickly
1. Increase `s3.presigned-url.expiration-minutes`
2. Increase `s3.presigned-url.refresh-buffer-minutes`

### Database not updating
1. Ensure `@Transactional` annotation is present
2. Check database permissions
3. Verify `updateRoom()` method in repository

## Future Enhancements

Potential improvements:
1. **Background Job**: Periodically refresh all expiring URLs
2. **Caching**: Cache presigned URLs in Redis with TTL
3. **Batch Refresh**: Refresh multiple rooms in single transaction
4. **Metrics**: Track refresh rate and failures
5. **Lazy Refresh**: Only refresh when URL is actually accessed
