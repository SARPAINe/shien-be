# S3 Module - Implementation Guide

## Overview
The S3 module provides a complete solution for uploading images to AWS S3 and generating time-limited presigned URLs for secure access to stored images.

## Module Structure

```
src/main/java/jp/co/scft/shienbe/s3/
├── config/
│   ├── S3Config.java              # Configuration properties for S3
│   └── S3ClientProducer.java      # AWS SDK S3 client bean producer
├── dto/
│   ├── ImageUploadResponseDto.java     # Response for image upload
│   ├── PresignedUrlRequestDto.java     # Request for presigned URL
│   └── PresignedUrlResponseDto.java    # Response for presigned URL
├── exception/
│   ├── InvalidFileException.java       # Exception for invalid files
│   └── S3UploadException.java          # Exception for S3 operations
├── resource/
│   └── S3Resource.java                 # REST API endpoints
└── service/
    └── S3Service.java                  # Business logic for S3 operations
```

## Setup Instructions

### 1. AWS Prerequisites

#### Create an S3 Bucket
1. Log in to AWS Console
2. Navigate to S3 service
3. Click "Create bucket"
4. Choose a unique bucket name
5. Select your preferred region (e.g., ap-northeast-1)
6. Configure bucket settings:
   - Block all public access (recommended)
   - Enable versioning (optional)
   - Add appropriate tags

#### Create IAM User with S3 Permissions
1. Navigate to IAM service
2. Create a new user for programmatic access
3. Attach the following policy (or create a custom one):

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "s3:PutObject",
                "s3:GetObject",
                "s3:DeleteObject",
                "s3:ListBucket",
                "s3:HeadObject"
            ],
            "Resource": [
                "arn:aws:s3:::your-bucket-name",
                "arn:aws:s3:::your-bucket-name/*"
            ]
        }
    ]
}
```

4. Save the Access Key ID and Secret Access Key

#### Configure CORS (if accessing from browser)
Add CORS configuration to your S3 bucket:

```json
[
    {
        "AllowedHeaders": ["*"],
        "AllowedMethods": ["GET", "PUT", "POST", "DELETE"],
        "AllowedOrigins": ["*"],
        "ExposeHeaders": ["ETag"]
    }
]
```

### 2. Environment Configuration

Add the following environment variables to your `.env` file:

```bash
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

### 3. Dependencies

The following dependencies have been added to `build.gradle`:

```groovy
implementation 'io.quarkus:quarkus-hibernate-validator'
implementation platform('software.amazon.awssdk:bom:2.20.26')
implementation 'software.amazon.awssdk:s3'
```

## API Endpoints

### 1. Upload Image
**POST** `/api/s3/upload`

Upload an image file to S3 bucket.

**Request:**
- Content-Type: `multipart/form-data`
- Form field: `file` (the image file)

**Example (cURL):**
```bash
curl -X POST http://localhost:8080/api/s3/upload \
  -F "file=@/path/to/image.jpg"
```

**Response:**
```json
{
  "status": "success",
  "statusCode": 200,
  "message": "Request processed successfully",
  "data": {
    "imageKey": "images/1699876543210/123e4567-e89b-12d3-a456-426614174000.jpg",
    "imageUrl": "https://your-bucket.s3.amazonaws.com/...",
    "bucket": "your-bucket-name",
    "fileName": "example.jpg"
  }
}
```

### 2. Generate Presigned URL (POST)
**POST** `/api/s3/presigned-url`

Generate a presigned URL for accessing an S3 object.

**Request Body:**
```json
{
  "imageKey": "images/1699876543210/123e4567-e89b-12d3-a456-426614174000.jpg"
}
```

**Response:**
```json
{
  "status": "success",
  "statusCode": 200,
  "message": "Request processed successfully",
  "data": {
    "presignedUrl": "https://your-bucket.s3.amazonaws.com/...",
    "imageKey": "images/1699876543210/123e4567-e89b-12d3-a456-426614174000.jpg",
    "expiresInMinutes": 120
  }
}
```

### 3. Generate Presigned URL (GET)
**GET** `/api/s3/presigned-url/{imageKey}?expirationMinutes=120`
**GET** `/api/s3/presigned-url/{imageKey}`
Generate a presigned URL using GET method.

**Example:**
```bash
curl -X GET "http://localhost:8080/api/s3/presigned-url/images%2F1699876543210%2F123e4567-e89b-12d3-a456-426614174000.jpg?expirationMinutes=120"
curl -X GET "http://localhost:8080/api/s3/presigned-url/images%2F1699876543210%2F123e4567-e89b-12d3-a456-426614174000.jpg"

### 4. Delete Image
**DELETE** `/api/s3/{imageKey}`

Delete an image from S3 bucket.

**Example:**
```bash
curl -X DELETE "http://localhost:8080/api/s3/images%2F1699876543210%2F123e4567-e89b-12d3-a456-426614174000.jpg"
```

## Features

### File Validation
- ✅ Validates file extensions (configurable)
- ✅ Validates file size (configurable max size)
- ✅ Validates content type (only image/* allowed)

### S3 Key Generation
Images are stored with auto-generated keys in the format:
```
images/{timestamp}/{uuid}.{extension}
```

Example: `images/1699876543210/123e4567-e89b-12d3-a456-426614174000.jpg`

### Presigned URLs
- ✅ Temporary, secure URLs for accessing private S3 objects
- ✅ Configurable expiration time
- ✅ No authentication required to access the URL within expiration time

### Error Handling
- ✅ InvalidFileException: Invalid file type or size
- ✅ S3UploadException: S3 operation failures
- ✅ Proper HTTP status codes (400, 404, 500)

## Usage Examples

### JavaScript/TypeScript (Frontend)

#### Upload Image
```typescript
async function uploadImage(file: File): Promise<string> {
  const formData = new FormData();
  formData.append('file', file);

  const response = await fetch('http://localhost:8080/api/s3/upload', {
    method: 'POST',
    body: formData
  });

  const result = await response.json();
  
  if (result.status === 'success') {
    console.log('Image uploaded:', result.data.imageKey);
    return result.data.imageKey; // Save this for future reference
  }
  
  throw new Error(result.message);
}
```

#### Get Presigned URL
```typescript
async function getImageUrl(imageKey: string): Promise<string> {
  const response = await fetch('http://localhost:8080/api/s3/presigned-url', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      imageKey
    })
  });

  const result = await response.json();
  
  if (result.status === 'success') {
    return result.data.presignedUrl; // Use this URL to display the image
  }
  
  throw new Error(result.message);
}
```

#### Complete Example: Upload and Display
```typescript
// HTML: <input type="file" id="fileInput" accept="image/*">
// HTML: <img id="previewImage" />

const fileInput = document.getElementById('fileInput') as HTMLInputElement;
const previewImage = document.getElementById('previewImage') as HTMLImageElement;

fileInput.addEventListener('change', async (e) => {
  const file = (e.target as HTMLInputElement).files?.[0];
  if (!file) return;

  try {
    // Upload the image
    const imageKey = await uploadImage(file);
    console.log('Image uploaded with key:', imageKey);

    // Get presigned URL
    const imageUrl = await getImageUrl(imageKey);
    
    // Display the image
    previewImage.src = imageUrl;
    
    // Store imageKey in your database for future reference
    // await saveImageKeyToDatabase(imageKey);
    
  } catch (error) {
    console.error('Error:', error);
    alert('Failed to upload image');
  }
});
```

### React Example
```tsx
import { useState } from 'react';

function ImageUploader() {
  const [imageUrl, setImageUrl] = useState<string>('');
  const [imageKey, setImageKey] = useState<string>('');
  const [uploading, setUploading] = useState(false);

  const handleFileUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setUploading(true);

    try {
      // Upload
      const formData = new FormData();
      formData.append('file', file);

      const uploadResponse = await fetch('http://localhost:8080/api/s3/upload', {
        method: 'POST',
        body: formData
      });

      const uploadResult = await uploadResponse.json();

      if (uploadResult.status === 'success') {
        setImageKey(uploadResult.data.imageKey);
        setImageUrl(uploadResult.data.imageUrl);
      }
    } catch (error) {
      console.error('Upload failed:', error);
    } finally {
      setUploading(false);
    }
  };

  return (
    <div>
      <input 
        type="file" 
        accept="image/*" 
        onChange={handleFileUpload}
        disabled={uploading}
      />
      {uploading && <p>Uploading...</p>}
      {imageUrl && (
        <div>
          <p>Image Key: {imageKey}</p>
          <img src={imageUrl} alt="Uploaded" style={{ maxWidth: '400px' }} />
        </div>
      )}
    </div>
  );
}
```

## Integration with Database

When storing user profiles, messages, or other entities with images:

### 1. Store Image Key in Database
```sql
CREATE TABLE user_profiles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    profile_image_key VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### 2. Retrieve and Generate URL When Needed
```java
// In your service class
public UserProfileDto getUserProfile(Long userId) {
    UserProfile profile = userProfileRepository.findByUserId(userId);
    
    String profileImageUrl = null;
    if (profile.getProfileImageKey() != null) {
        // Generate presigned URL for the image
        profileImageUrl = s3Service.generatePresignedUrl(
            profile.getProfileImageKey(), 
            60 // 60 minutes
        );
    }
    
    return new UserProfileDto(
        profile.getUserId(),
        profile.getName(),
        profileImageUrl
    );
}
```

## Security Considerations

1. **File Validation**: The module validates file types and sizes to prevent abuse
2. **Private Bucket**: Keep your S3 bucket private and use presigned URLs
3. **IAM Permissions**: Use minimal IAM permissions (principle of least privilege)
4. **Presigned URL Expiration**: Use appropriate expiration times (default: 60 minutes)
5. **CORS**: Configure CORS only for trusted domains in production
6. **Environment Variables**: Never commit AWS credentials to version control

## Cost Optimization

1. **S3 Lifecycle Policies**: Set up lifecycle policies to archive or delete old images
2. **CloudFront**: Use CloudFront CDN for frequently accessed images
3. **Image Compression**: Compress images on the frontend before upload
4. **Monitoring**: Monitor S3 usage and costs using AWS Cost Explorer

## Troubleshooting

### Issue: "Access Denied" Error
**Solution**: Check IAM permissions and bucket policy

### Issue: "Bucket not found"
**Solution**: Verify bucket name and AWS region configuration

### Issue: "File too large"
**Solution**: Adjust `S3_MAX_FILE_SIZE_MB` or compress the image

### Issue: "Invalid file type"
**Solution**: Check `S3_ALLOWED_FILE_EXTENSIONS` configuration

## API Documentation

Access the complete API documentation via Swagger UI:
```
http://localhost:8080/swagger-ui
```

## Testing

You can test the API using the Swagger UI or tools like Postman/cURL.

For comprehensive API documentation, refer to [S3_API_DOCUMENTATION.md](S3_API_DOCUMENTATION.md)

---

## Next Steps

1. ✅ Configure AWS credentials and S3 bucket
2. ✅ Test image upload functionality
3. ✅ Test presigned URL generation
4. ✅ Integrate with your frontend application
5. ✅ Add authentication/authorization if needed
6. ✅ Set up monitoring and logging
7. ✅ Configure production environment

For questions or issues, please refer to the main project documentation.
# Database Configuration
DB_USERNAME=your_db_username
DB_PASSWORD=your_db_password
DB_URL=jdbc:mysql://localhost:3306/shienbe?useSSL=false&serverTimezone=UTC

# MyBatis Configuration
MYBATIS_MAP_CAMEL_CASE=true

# Application Configuration
APP_PORT=8080
LOG_LEVEL=INFO
APP_LOG_LEVEL=DEBUG

# JWT Configuration
JWT_SECRET=your-jwt-secret-key-change-this-in-production
JWT_ACCESS_EXPIRES=3600
JWT_REFRESH_EXPIRES=604800

# Cookie Security
COOKIE_SECURE=false

# Room Configuration
ROOM_DEFAULT_LIMIT=20
ROOM_DEFAULT_OFFSET=0
ROOM_MAX_LIMIT=100
ROOM_NAME_MAX_LENGTH=100
ROOM_MESSAGE_HISTORY_LIMIT=50

# Review Text Configuration
REVIEW_TEXT_DEFAULT_LIMIT=20
REVIEW_TEXT_MEMORIZED_OR_UNMEMORIZED_LIMIT=10
REVIEW_TEXT_DEFAULT_OFFSET=0
REVIEW_TEXT_MAX_LIMIT=100
REVIEW_TEXT_MAX_USER_LIMIT=50

# AWS S3 Configuration
AWS_REGION=ap-northeast-1
AWS_ACCESS_KEY_ID=your-aws-access-key-id
AWS_SECRET_ACCESS_KEY=your-aws-secret-access-key

# S3 Bucket Configuration
S3_BUCKET_NAME=your-s3-bucket-name
S3_PRESIGNED_URL_EXPIRATION_MINUTES=60
S3_ALLOWED_FILE_EXTENSIONS=jpg,jpeg,png,gif,webp
S3_MAX_FILE_SIZE_MB=10

