# Room Avatar Upload Implementation

## Overview
This implementation adds room avatar/profile image upload functionality during room creation, following the same S3 upload pattern used for user profile images and chat message images.

## Implementation Summary

### 1. Database Schema
The rooms table already has the necessary columns (added via migration V12):
- `image_key` VARCHAR(255) - Stores the S3 key of the uploaded room avatar
- `presigned_url` TEXT - Stores the presigned URL for accessing the avatar
- `presigned_url_expires_at` DATETIME(6) - Stores the expiration time of the presigned URL

### 2. Backend Changes

#### Model Updates
**Room.java**
- Added `imageKey`, `presignedUrl`, and `presignedUrlExpiresAt` fields
- Updated constructor and added getters/setters

**RoomInfo.java**
- Added `presignedUrl` field for room list queries
- Updated constructor and added getters/setters

#### DTO Updates
**RoomCreateRequest.java**
- Added `imageKey` parameter to accept S3 key during room creation
- Updated `toRoomEntity()` to set imageKey on the Room entity

**RoomCreateResponse.java**
- Added `avatarUrl` field to return presigned URL in response

**RoomDto.java**
- Added `avatarUrl` field for room list responses

#### Repository/Mapper Updates
**RoomMapper.java**
- Updated `insert()` SQL to include `image_key` column
- Updated `findById()` SQL to select `image_key`, `presigned_url`, `presigned_url_expires_at`
- Updated `update()` SQL to update image-related columns
- Updated `findAllRoomInfoByUserId()` SQL to select and group by `presigned_url`

#### Service Layer
**RoomImageService.java** (New Interface)
- Defines contract for room avatar presigned URL management

**RoomImageServiceImpl.java** (New Implementation)
- Implements `updateRoomAvatarPresignedUrl()` method
- Checks if presigned URL is expired or missing
- Generates new presigned URL using S3Service
- Updates room in database with new presigned URL and expiration time

**RoomService.java**
- Injected `RoomImageService`
- Updated `createRoom()` to generate presigned URL if imageKey is provided

### 3. Frontend Implementation

#### Room_Creation_Page.html
A complete HTML page for room creation with the following features:

**Form Fields:**
- Access Token (required) - JWT token for authentication
- Room Name (optional) - Auto-generated from member names if empty
- Member IDs (required) - Comma-separated list of user IDs to add to room
- Room Avatar (optional) - Image file upload for room avatar
- Metadata (optional) - Additional room metadata

**Upload Flow:**
1. User selects room avatar image file
2. Frontend validates file type (JPEG, PNG, GIF, WebP) and size (max 5MB)
3. Frontend calls `/api/v1/s3/presigned-upload-url` to get presigned upload URL
4. Frontend uploads file directly to S3 using presigned URL
5. Frontend receives imageKey from S3 upload
6. Frontend calls `/api/v1/rooms` with room data including imageKey
7. Backend generates presigned URL for the uploaded image
8. Backend saves room with imageKey, presignedUrl, and presignedUrlExpiresAt
9. Response includes avatarUrl (presigned URL) for immediate display

**User Experience:**
- Real-time validation and error feedback
- Loading states with spinner
- Toast notifications for status updates
- Form auto-clear after successful creation
- Proper error highlighting

## S3 Folder Structure

The implementation reuses the existing S3 key generation pattern:
```
images/{timestamp}/{uuid}.{extension}
```

**Example:**
```
images/1732454123456/a1b2c3d4-e5f6-7890-abcd-ef1234567890.jpg
```

This is the same structure used for:
- User profile images
- Chat message images
- **Now: Room avatars**

## API Usage

### Create Room with Avatar

**Endpoint:** `POST /api/v1/rooms`

**Headers:**
```
Authorization: Bearer {access_token}
Content-Type: application/json
```

**Request Body:**
```json
{
  "roomName": "Project Team",
  "memberIds": [2, 3, 4],
  "metadata": "Project discussion room",
  "imageKey": "images/1732454123456/a1b2c3d4-e5f6-7890-abcd-ef1234567890.jpg"
}
```

**Response:**
```json
{
  "status": "success",
  "code": 200,
  "message": "Success",
  "data": {
    "roomId": 123,
    "roomName": "Project Team",
    "memberCount": 4,
    "createdAt": "2024-11-24T10:30:00Z",
    "avatarUrl": "https://your-bucket.s3.amazonaws.com/images/1732454123456/a1b2c3d4-e5f6-7890-abcd-ef1234567890.jpg?X-Amz-..."
  }
}
```

### Get Room List (includes avatar)

**Endpoint:** `GET /api/v1/rooms`

**Response:**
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
      "avatarUrl": "https://your-bucket.s3.amazonaws.com/images/1732454123456/a1b2c3d4-e5f6-7890-abcd-ef1234567890.jpg?X-Amz-..."
    }
  ]
}
```

## Presigned URL Management

The implementation follows the same pattern as user profile images:

1. **On Room Creation:** If `imageKey` is provided, a presigned URL is generated and stored
2. **URL Expiration:** Presigned URLs expire based on configured duration (default: 60 minutes)
3. **Auto-Refresh:** The `RoomImageService` can be used to refresh expired URLs
4. **Lazy Loading:** Presigned URLs are only generated when needed

## Testing the Implementation

### Using Room_Creation_Page.html

1. Open `Room_Creation_Page.html` in a browser
2. Enter your access token (obtain via login API)
3. Optionally enter a room name
4. Enter comma-separated member IDs (e.g., "2,3,4")
5. Optionally upload a room avatar image
6. Click "Create Room"
7. The page will:
   - Upload the avatar to S3
   - Create the room with the imageKey
   - Display success message with room details

### Using cURL

```bash
# Step 1: Get presigned upload URL
curl -X POST http://10.15.15.141:8080/api/v1/s3/presigned-upload-url \
  -H "Content-Type: application/json" \
  -d '{
    "fileName": "room-avatar.jpg",
    "contentType": "image/jpeg"
  }'

# Response will include uploadUrl and imageKey

# Step 2: Upload file to S3
curl -X PUT "{{uploadUrl}}" \
  -H "Content-Type: image/jpeg" \
  --data-binary @room-avatar.jpg

# Step 3: Create room with imageKey
curl -X POST http://10.15.15.141:8080/api/v1/rooms \
  -H "Authorization: Bearer {{access_token}}" \
  -H "Content-Type: application/json" \
  -d '{
    "roomName": "My Team Room",
    "memberIds": [2, 3, 4],
    "imageKey": "{{imageKey_from_step1}}"
  }'
```

## Key Features

✅ **Follows Existing Patterns:** Uses the same S3 upload logic as user and message images
✅ **Presigned URLs:** Secure, time-limited access to room avatars
✅ **Auto URL Generation:** Presigned URL automatically generated on room creation
✅ **Database Persistence:** imageKey, presignedUrl, and expiration time stored in database
✅ **Optional Upload:** Room avatar is optional, rooms can be created without one
✅ **Frontend Validation:** File type and size validation before upload
✅ **Direct S3 Upload:** Files uploaded directly from browser to S3, reducing server load
✅ **Error Handling:** Comprehensive error handling and user feedback

## Compatibility with Existing Code

This implementation is fully compatible with:
- User profile image upload (same S3 service and folder structure)
- Message image upload (same presigned URL pattern)
- Existing room creation flow (imageKey is optional)
- Database migration V12 (columns already exist)

## Future Enhancements

Potential improvements for future iterations:
1. **Update Room Avatar:** Add endpoint to update existing room's avatar
2. **Delete Room Avatar:** Add endpoint to remove room avatar
3. **Image Optimization:** Add image resizing/compression before upload
4. **Multiple Images:** Support multiple room images (gallery)
5. **URL Refresh API:** Add endpoint to refresh expired presigned URLs
6. **Room Folder Structure:** Consider organizing by room ID: `rooms/{roomId}/avatar.jpg`

## Notes

- The current implementation uses a flat folder structure: `images/{timestamp}/{uuid}.{extension}`
- This is consistent with user and message images
- If needed, the folder structure can be changed in `S3Service.generateS3Key()` method
- Presigned URL expiration time is configurable via `S3_PRESIGNED_URL_EXPIRATION_MINUTES` environment variable
