# User Profile Image Implementation

## Overview
This implementation adds profile image upload functionality for users, following the same S3-based pattern used for message images. Users can upload profile pictures which are stored in S3 with presigned URLs for secure access.

## Database Schema

The `users` table has been extended with:
- `image_key` VARCHAR(512) - Stores the S3 key for the profile image
- `presigned_url_expires_at` DATETIME - Tracks when the presigned URL expires
- `avatar_url` VARCHAR(255) - Stores the presigned URL for avatar display

## Implementation Pattern

Following the message image implementation pattern:

### 1. Entity Model (User.java)
- Added `imageKey` and `presignedUrlExpiresAt` fields
- Updated constructors and getters/setters

### 2. Data Access Layer (UserDomainMapper.java)
- Updated all SELECT queries to include new fields
- Updated INSERT/UPDATE statements to handle new fields

### 3. Service Layer

#### UserImageService (New)
Handles S3 operations for user profile images:
- `generatePresignedUrlForAvatar(User)` - Generates presigned URL from image key
- `needsPresignedUrlRefresh(User)` - Checks if URL needs regeneration
- `updateUserProfileImage(Long, String)` - Updates user with new image key

#### UserService (Updated)
- Integrated `UserImageService`
- `getUserById()` now automatically refreshes expired presigned URLs

### 4. DTO Layer

#### UserDto (Updated)
- Added `presignedUrlExpiresAt` field
- Updated `from()` method to include new field

#### UserProfileImageUpdateDto (New)
- Simple DTO for updating profile image
- Contains only `imageKey` field with validation

### 5. Resource Layer (UserResource.java)

Added two new endpoints:

#### POST /api/v1/users/profile/image/presigned-url
Generate presigned URL for uploading profile image directly to S3.

**Request:**
```json
{
  "fileName": "profile.jpg",
  "contentType": "image/jpeg"
}
```

**Response:**
```json
{
  "status": "success",
  "statusCode": 200,
  "message": "Presigned URL generated successfully",
  "data": {
    "uploadUrl": "https://bucket.s3.amazonaws.com/...",
    "imageKey": "images/1234567890/uuid.jpg",
    "expirationMinutes": 60,
    "contentType": "image/jpeg"
  }
}
```

#### PUT /api/v1/users/profile/image
Update user profile image after uploading to S3.

**Request:**
```json
{
  "imageKey": "images/1234567890/uuid.jpg"
}
```

**Response:**
```json
{
  "status": "success",
  "statusCode": 200,
  "message": "Profile image updated successfully",
  "data": {
    "userId": 1,
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "avatarUrl": "https://bucket.s3.amazonaws.com/...",
    "presignedUrlExpiresAt": "2025-11-19T12:00:00Z",
    ...
  }
}
```

## Usage Flow

### Frontend Implementation

```typescript
async function uploadProfileImage(file: File, authToken: string) {
  // Step 1: Get presigned upload URL
  const urlResponse = await fetch('/api/v1/users/profile/image/presigned-url', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${authToken}`
    },
    body: JSON.stringify({
      fileName: file.name,
      contentType: file.type
    })
  });

  const urlData = await urlResponse.json();
  
  // Step 2: Upload file directly to S3
  await fetch(urlData.data.uploadUrl, {
    method: 'PUT',
    headers: {
      'Content-Type': urlData.data.contentType
    },
    body: file
  });

  // Step 3: Update user profile with image key
  const updateResponse = await fetch('/api/v1/users/profile/image', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${authToken}`
    },
    body: JSON.stringify({
      imageKey: urlData.data.imageKey
    })
  });

  const userData = await updateResponse.json();
  return userData.data;
}
```

## Key Features

1. **Direct S3 Upload**: Files are uploaded directly from frontend to S3, reducing server load
2. **Presigned URLs**: Secure, time-limited access to images
3. **Automatic URL Refresh**: Expired presigned URLs are automatically regenerated when fetching user data
4. **Consistent Pattern**: Follows the same implementation pattern as message images
5. **Validation**: File type and size validation on the server side

## Security Considerations

1. **Authentication Required**: All endpoints require valid JWT authentication
2. **User-Scoped**: Users can only update their own profile images
3. **S3 Presigned URLs**: Time-limited access (configurable expiration)
4. **File Type Validation**: Only image files are allowed (configurable extensions)
5. **File Size Limits**: Configurable maximum file size

## Configuration

Required environment variables (already configured for S3):
```properties
AWS_REGION=ap-northeast-1
AWS_ACCESS_KEY_ID=your-access-key
AWS_SECRET_ACCESS_KEY=your-secret-key
S3_BUCKET_NAME=your-bucket
S3_PRESIGNED_URL_EXPIRATION_MINUTES=60
S3_ALLOWED_FILE_EXTENSIONS=jpg,jpeg,png,gif,webp
S3_MAX_FILE_SIZE_MB=10
```

## Registration Flow Integration

During user registration:
1. User can optionally provide `imageKey` in registration if they pre-uploaded an image
2. If no image provided, `imageKey` remains null
3. Users can add profile image later using the update endpoints

## Profile Retrieval Flow

When fetching user profile (GET /api/v1/users/{id}):
1. User data is retrieved from database
2. If `imageKey` exists and presigned URL is expired or null:
   - New presigned URL is generated automatically
   - `avatarUrl` and `presignedUrlExpiresAt` are updated
3. Response includes valid presigned URL in `avatarUrl`

## Testing

Example test scenarios:
1. Upload profile image with valid credentials ✓
2. Fetch user profile with expired presigned URL (should auto-refresh) ✓
3. Try to upload without authentication (should fail) ✓
4. Try to upload invalid file type (should fail) ✓
5. Update profile image multiple times ✓

## Files Modified/Created

### Created:
- `UserImageService.java` - Interface for user image operations
- `UserImageServiceImpl.java` - Implementation of user image service
- `UserProfileImageUpdateDto.java` - DTO for profile image updates

### Modified:
- `User.java` - Added imageKey and presignedUrlExpiresAt fields
- `UserDomainMapper.java` - Updated all queries to include new fields
- `UserDto.java` - Added presignedUrlExpiresAt field
- `UserService.java` - Integrated UserImageService, auto-refresh URLs
- `UserResource.java` - Added profile image upload endpoints

### Database:
- `V9__Add_image_key_and_expiry_to_users.sql` - Migration already exists
