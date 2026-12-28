# S3 Module API Documentation

## Overview
The S3 module provides functionality for uploading images to AWS S3 and generating presigned URLs for secure, time-limited access to stored images. It supports both traditional backend uploads and modern direct-to-S3 uploads using presigned URLs.

## Configuration

Add the following environment variables to your configuration:

```properties
# AWS Credentials
AWS_REGION=ap-northeast-1
AWS_ACCESS_KEY_ID=your-access-key-id
AWS_SECRET_ACCESS_KEY=your-secret-access-key

# S3 Bucket Configuration
S3_BUCKET_NAME=your-bucket-name
S3_PRESIGNED_URL_EXPIRATION_MINUTES=60
S3_ALLOWED_FILE_EXTENSIONS=jpg,jpeg,png,gif,webp
S3_MAX_FILE_SIZE_MB=10
```

## API Endpoints

### 1. Upload Image (Traditional Upload via Backend)

Upload an image file to S3 bucket through the backend server. The file data passes through your backend.

**Endpoint:** `POST /api/v1/s3/upload`

**Content-Type:** `multipart/form-data`

**Request Parameters:**
- `file` (form-data, required): The image file to upload

**Response (200 OK):**
```json
{
  "status": "success",
  "statusCode": 200,
  "data": {
    "imageKey": "images/1699876543210/123e4567-e89b-12d3-a456-426614174000.jpg",
    "imageUrl": "https://your-bucket.s3.amazonaws.com/...",
    "bucket": "your-bucket-name",
    "fileName": "example.jpg"
  },
  "message": null
}
```

**Error Responses:**
- `400 Bad Request`: Invalid file type or file size exceeds limit
- `500 Internal Server Error`: Failed to upload image

**Example (cURL):**
```bash
curl -X POST http://localhost:8080/api/v1/s3/upload \
  -F "file=@/path/to/image.jpg" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Use Case:** Simple uploads where backend validation/processing is needed before S3 upload.

---

### 2. Generate Presigned Upload URL - Single File (Recommended)

Generate a presigned URL for uploading a single image directly from frontend to S3, bypassing the backend. This is the **recommended approach for production** as it reduces server load and improves performance.

**Endpoint:** `POST /api/v1/s3/presigned-upload-url`

**Content-Type:** `application/json`

**Request Body:**
```json
{
  "fileName": "profile.jpg",
  "contentType": "image/jpeg"
- `fileName` (string, required): The original file name with extension
- `contentType` (string, required): The MIME type of the file (must be image/*)

**Request Fields:**
- `fileName` (string, required): The original file name with extension
- `contentType` (string, required): The MIME type of the file (must be image/*)

**Note:** URL expiration time is configured on the server via `S3_PRESIGNED_URL_EXPIRATION_MINUTES` environment variable.

**Response (200 OK):**
```json
{
  "status": "success",
  "statusCode": 200,
  "data": {
    "uploadUrl": "https://your-bucket.s3.amazonaws.com/images/1699876543210/uuid.jpg?X-Amz-Algorithm=...",
    "imageKey": "images/1699876543210/123e4567-e89b-12d3-a456-426614174000.jpg",
    "contentType": "image/jpeg"
  },
  "message": null
}
```

**Response Fields:**
- `uploadUrl`: The presigned URL to upload the file (use PUT method)
- `imageKey`: The S3 key where the file will be stored - **save this in your database**
- `expirationMinutes`: How long the URL is valid
- `400 Bad Request`: Invalid file type or missing required fields
- `400 Bad Request`: Invalid file type or missing required fields
- `400 Bad Request`: Invalid file type or missing required fields
- `500 Internal Server Error`: Failed to generate presigned URL

**Frontend Upload Flow:**
1. Call this endpoint to get `uploadUrl` and `imageKey`
2. Use HTTP PUT to upload the file directly to S3 using the `uploadUrl`
3. Set the `Content-Type` header to match the `contentType` from the response
4. Store the `imageKey` in your database for future retrieval

**Example (cURL):**
```bash
# Step 1: Get presigned upload URL
RESPONSE=$(curl -X POST http://localhost:8080/api/v1/s3/presigned-upload-url \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "fileName": "profile.jpg",
    "contentType": "image/jpeg",
    "expirationMinutes": 15
    "contentType": "image/jpeg",

# Extract upload URL from response
UPLOAD_URL=$(echo $RESPONSE | jq -r '.data.uploadUrl')

# Step 2: Upload file to S3 using the presigned URL
curl -X PUT "$UPLOAD_URL" \
  -H "Content-Type: image/jpeg" \
  --data-binary "@/path/to/profile.jpg"
```

**JavaScript/TypeScript Example:**
```typescript
async function uploadImageDirectly(file: File): Promise<string> {
  // Step 1: Get presigned upload URL
  const urlResponse = await fetch('http://localhost:8080/api/v1/s3/presigned-upload-url', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({
      fileName: file.name,
      contentType: file.type
    })
  });

  const urlResult = await urlResponse.json();
  if (urlResult.status !== 'success') {
    throw new Error('Failed to get upload URL');
  }

  // Step 2: Upload file directly to S3
  const uploadResponse = await fetch(urlResult.data.uploadUrl, {
    method: 'PUT',
    headers: {
      'Content-Type': urlResult.data.contentType
    },
    body: file
  });

  if (!uploadResponse.ok) {
    throw new Error('Failed to upload to S3');
  }

  console.log('Image uploaded successfully!');
  // Save this imageKey to your database
  return urlResult.data.imageKey;
}
```

**Benefits:**
- ✅ Reduces server load (no file data passes through backend)
- ✅ Faster uploads (direct to S3)
- ✅ Better scalability
- ✅ Lower bandwidth costs
- ✅ **Recommended for production use**

---

### 3. Generate Presigned Upload URLs - Multiple Files (Batch)

Generate presigned URLs for uploading multiple images at once. Perfect for message attachments or photo galleries where users can upload multiple files simultaneously.

**Endpoint:** `POST /api/v1/s3/presigned-upload-url/batch`

**Content-Type:** `application/json`

**Request Body:**
```json
{
  "files": [
    {
      "fileName": "photo1.jpg",
      "contentType": "image/jpeg"
    },
    {
      "fileName": "photo2.png",
      "contentType": "image/png"
    },
    {
      "fileName": "photo3.jpg",
      "contentType": "image/jpeg"
    }
  ]
}
```

**Request Fields:**
- `files` (array, required): List of files to generate presigned URLs for
  - `fileName` (string, required): The original file name with extension
  - `contentType` (string, required): The MIME type of the file

**Note:** URL expiration time is configured on the server via `S3_PRESIGNED_URL_EXPIRATION_MINUTES` environment variable.

**Response (200 OK):**
```json
{
  "status": "success",
  "statusCode": 200,
  "data": {
    "files": [
      {
        "uploadUrl": "https://your-bucket.s3.amazonaws.com/images/.../uuid1.jpg?X-Amz-Algorithm=...",
        "imageKey": "images/1699876543210/uuid1.jpg",
        "contentType": "image/jpeg"
      },
        "uploadUrl": "https://your-bucket.s3.amazonaws.com/images/.../uuid2.png?X-Amz-Algorithm=...",
        "imageKey": "images/1699876543210/uuid2.png",
        "contentType": "image/png"
      },
      {
        "imageKey": "images/1699876543210/uuid3.jpg",
        "contentType": "image/jpeg"
      }
    ],
    "totalFiles": 3
  "message": null
}
```

**Error Responses:**
- `400 Bad Request`: Invalid file type, empty files list, or missing required fields
- `500 Internal Server Error`: Failed to generate presigned URLs

**JavaScript/TypeScript Example:**
```typescript
async function uploadMultipleImages(files: File[]): Promise<string[]> {
  // Step 1: Get presigned upload URLs for all files
  const filesData = files.map(file => ({
    fileName: file.name,
    contentType: file.type
  }));

  const urlResponse = await fetch('http://localhost:8080/api/v1/s3/presigned-upload-url/batch', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({
      expirationMinutes: 15
      files: filesData
      files: filesData
    })
  });

  const urlResult = await urlResponse.json();
  if (urlResult.status !== 'success') {
  const uploadPromises = files.map(async (file, index) => {
    const presignedData = urlResult.data.files[index];
    
    const uploadResponse = await fetch(presignedData.uploadUrl, {
      method: 'PUT',
      headers: {
        'Content-Type': presignedData.contentType
      },
      body: file
    });

    if (!uploadResponse.ok) {
      throw new Error(`Failed to upload ${file.name}`);
    }

    return presignedData.imageKey;
  });

  // Wait for all uploads to complete
  const imageKeys = await Promise.all(uploadPromises);
  console.log('All files uploaded successfully!');
  
  // Save these imageKeys to your database
  return imageKeys;
}
```

**Use Case:** Chat message attachments, photo galleries, bulk uploads where multiple files are selected at once.

---

### 4. Generate Presigned Download URL (POST)

Generate a time-limited presigned URL for downloading/accessing an image from S3.

**Endpoint:** `POST /api/v1/s3/presigned-url`

**Content-Type:** `application/json`

**Request Body:**
```json
{
  "imageKey": "images/1699876543210/123e4567-e89b-12d3-a456-426614174000.jpg"
}
```

**Request Fields:**
- `imageKey` (string, required): The S3 key of the image

**Note:** URL expiration time is configured on the server via `S3_PRESIGNED_URL_EXPIRATION_MINUTES` environment variable.

**Response (200 OK):**
```json
  "status": "success",
  "statusCode": 200,
  "data": {
    "presignedUrl": "https://your-bucket.s3.amazonaws.com/images/...?X-Amz-Algorithm=...",
    "imageKey": "images/1699876543210/123e4567-e89b-12d3-a456-426614174000.jpg",
    "expiresInMinutes": 60
  },
  "message": null
}
```

**Error Responses:**
- `400 Bad Request`: Invalid request body or missing imageKey
- `404 Not Found`: Image not found in S3
- `500 Internal Server Error`: Failed to generate presigned URL

**Example (cURL):**
```bash
curl -X POST http://localhost:8080/api/v1/s3/presigned-url \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "expirationMinutes": 60
---
    "imageKey": "images/1699876543210/123e4567-e89b-12d3-a456-426614174000.jpg"
---
---


### 5. Generate Presigned Download URL (GET)

Generate a time-limited presigned URL for downloading/accessing an image from S3 using a simple GET request.

**Endpoint:** `GET /api/v1/s3/presigned-url/{imageKey}`

**Path Parameters:**
**Query Parameters:**
- `expirationMinutes` (integer, optional): URL expiration time in minutes (default: 60)

**Response (200 OK):**

  "status": "success",
**Response (200 OK):**

  "status": "success",
**Response (200 OK):**
**Note:** URL expiration time is configured on the server via `S3_PRESIGNED_URL_EXPIRATION_MINUTES` environment variable.
  "status": "success",
  "statusCode": 200,
  "data": {
    "presignedUrl": "https://your-bucket.s3.amazonaws.com/images/...?X-Amz-Algorithm=...",
    "imageKey": "images/1699876543210/123e4567-e89b-12d3-a456-426614174000.jpg",
    "expiresInMinutes": 60
  },
  "message": null
}
```

**Error Responses:**
- `404 Not Found`: Image not found in S3
- `500 Internal Server Error`: Failed to generate presigned URL

**Example (cURL):**
```bash
# URL encode the imageKey (replace / with %2F)
curl -X GET "http://localhost:8080/api/v1/s3/presigned-url/images%2F1699876543210%2F123e4567-e89b-12d3-a456-426614174000.jpg?expirationMinutes=60" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**JavaScript Example:**
curl -X GET "http://localhost:8080/api/v1/s3/presigned-url/images%2F1699876543210%2F123e4567-e89b-12d3-a456-426614174000.jpg" \
async function getImageUrl(imageKey) {
  // URL encode the imageKey
  const encodedKey = encodeURIComponent(imageKey);
  
  const response = await fetch(
    `http://localhost:8080/api/v1/s3/presigned-url/${encodedKey}`,
    {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    }
  );
  
  const result = await response.json();
  return result.data.presignedUrl;
}
```

---

## Features

### File Validation
- **Allowed Extensions**: Configurable via `S3_ALLOWED_FILE_EXTENSIONS` (default: jpg, jpeg, png, gif, webp)
- **Max File Size**: Configurable via `S3_MAX_FILE_SIZE_MB` (default: 10 MB)
- **Content Type Validation**: Only image/* content types are accepted

### S3 Key Generation
Images are stored with auto-generated keys in the format:
```
images/{timestamp}/{uuid}.{extension}
```
Example: `images/1699876543210/123e4567-e89b-12d3-a456-426614174000.jpg`

This ensures:
- Unique file names (no collisions)
- Organized by upload time
- Easy to identify and manage

### Presigned URLs
- **Temporary, secure URLs** for accessing private S3 objects
- **Configurable expiration** time (default: 60 minutes for downloads, 15 for uploads)
- **No authentication required** to access the URL within expiration time
- **Automatic URL generation** with AWS signatures

---
- **Server-side configured expiration** time (set via `S3_PRESIGNED_URL_EXPIRATION_MINUTES` environment variable, default: 60 minutes)
## CORS Configuration

- **Consistent expiration time** across all API endpoints for security and simplicity
For direct S3 uploads to work from browsers, you must configure CORS on your S3 bucket. See `S3_CORS_SETUP_GUIDE.md` for detailed instructions.

**Quick CORS Setup:**
1. Go to AWS S3 Console
2. Select your bucket → Permissions tab
3. Edit "Cross-origin resource sharing (CORS)"
4. Add this configuration:

```json
[
    {
        "AllowedHeaders": ["*"],
        "AllowedMethods": ["GET", "PUT", "POST", "DELETE", "HEAD"],
        "AllowedOrigins": ["*"],
        "ExposeHeaders": ["ETag"],
        "MaxAgeSeconds": 3000
    }
]
```

**Note:** For production, replace `"AllowedOrigins": ["*"]` with your actual frontend domain(s).

---

## Testing

Use the included `test-s3-upload.html` file to test the presigned upload functionality:

1. Open `test-s3-upload.html` in your browser
2. Configure your API base URL
3. Select one or multiple image files
4. Click "Upload to S3"
5. Watch real-time progress and logs
6. Copy the returned image keys to save in your database

**Features of Test Tool:**
- Single and multiple file upload support
- Real-time progress tracking
- Automatic endpoint selection (single vs batch)
- Detailed logging
- CORS error detection and help
- Image key display for database storage

---

## Error Handling

### InvalidFileException
Thrown when:
- File extension is not in the allowed list
- File size exceeds the maximum allowed size
- File has no valid extension
- Content type is not an image type

### S3UploadException
Thrown when:
- Upload to S3 fails
- Presigned URL generation fails
- Object deletion fails
- Error checking object existence

---

## Best Practices

### For Production Use:

1. **Use Presigned Upload URLs** (Endpoints 2 & 3)
   - Reduces server bandwidth and load
   - Faster uploads for end users
   - Better scalability

2. **Store Image Keys in Database**
   - Save the returned `imageKey` in your database
   - Generate presigned download URLs on-demand when needed
   - Don't store the presigned URLs (they expire)

3. **Configure Appropriate Expiration Times**

4. **Implement Error Handling**
   - Handle CORS errors with helpful messages

4. **Implement Error Handling**
   - Handle CORS errors with helpful messages
   - Consider your typical use case (uploads and downloads use the same expiration)
   - Consider your typical use case (uploads and downloads use the same expiration)
   - Retry failed uploads
   - Validate files on frontend before requesting presigned URLs
   - Consider your typical use case (uploads and downloads use the same expiration)

5. **Security**
   - Use authentication tokens for API endpoints
   - Restrict CORS to your frontend domain(s) in production
   - Set appropriate S3 bucket policies
   - Don't expose presigned URLs publicly (they're temporary tokens)

### Example Workflow (Recommended):

**Uploading Images:**
1. User selects file(s) in frontend
2. Frontend calls `/api/v1/s3/presigned-upload-url` or `/batch`
3. Frontend uploads directly to S3 using presigned URL(s)
4. Frontend sends imageKey(s) to your backend API
5. Backend saves imageKey(s) to database

**Displaying Images:**
1. Backend retrieves imageKey from database
2. Backend calls `/api/v1/s3/presigned-url` to get temporary URL
3. Backend returns presigned URL to frontend
4. Frontend displays image using the presigned URL
5. URL expires after configured time (auto-refresh if needed)

---

## Dependencies

The module uses the following dependencies:
- `io.quarkus:quarkus-amazon-s3`
- `software.amazon.awssdk:s3:2.20.26`

Make sure these are included in your `build.gradle` file.

---

## Summary

| Endpoint | Method | Use Case |
|----------|--------|----------|
| `/api/v1/s3/upload` | POST | Traditional upload via backend |
| `/api/v1/s3/presigned-upload-url` | POST | Single file direct upload (recommended) |
| `/api/v1/s3/presigned-upload-url/batch` | POST | Multiple files direct upload |
| `/api/v1/s3/presigned-url` | POST | Get download URL (POST) |
| `/api/v1/s3/presigned-url/{key}` | GET | Get download URL (GET) |

**Recommended Approach:** Use endpoints 2 or 3 for uploads and endpoint 5 for downloads.

