# WebSocket Message Images Event Documentation

## Overview
The WebSocket chat system now supports sending images with messages. When a user sends a CHAT_MESSAGE event with image keys, the server will:
1. Store the image references in the `message_images` table
2. Generate presigned URLs for each image
3. Broadcast the message with images (including presigned URLs) to all room members

## CHAT_MESSAGE Event with Images

### Client Sends (with Images)

```json
{
  "type": "CHAT_MESSAGE",
  "roomId": "56",
  "username": "John Doe",
  "message": "Check out these photos!",
  "data": {
    "imageKeys": [
      "images/1699876543210/uuid1.jpg",
      "images/1699876543210/uuid2.png",
      "images/1699876543210/uuid3.jpg"
    ]
  }
}
```

### Client Sends (Image Only, No Text)

```json
{
  "type": "CHAT_MESSAGE",
  "roomId": "56",
  "username": "John Doe",
  "message": "",
  "data": {
    "imageKeys": [
      "images/1699876543210/uuid1.jpg"
    ]
  }
}
```

### Client Sends (Text Only, No Images)

```json
{
  "type": "CHAT_MESSAGE",
  "roomId": "56",
  "username": "John Doe",
  "message": "Hello everyone!"
}
```

### Request Fields

- `type` (string, required): Must be "CHAT_MESSAGE"
- `roomId` (string, required): The room ID where the message is sent
- `username` (string, optional): Display name of the sender (defaults to userId)
- `message` (string, optional): Text content of the message
- `data` (object, optional): Additional data
  - `imageKeys` (array of strings, optional): S3 keys of uploaded images

**Note:** Either `message` must have content OR `imageKeys` must contain at least one image key.

### Server Broadcasts (with Images)

```json
{
  "type": "CHAT_MESSAGE",
  "roomId": "56",
  "userId": "19",
  "username": "John Doe",
  "message": "Check out these photos!",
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
      "text": "Check out these photos!",
      "translatedText": null
    },
    "metadata": "",
    "isDeleted": 0,
    "createdAt": "2024-11-18T10:15:43Z",
    "images": [
      {
        "imageId": 1,
        "messageId": 125,
        "imageKey": "images/1699876543210/uuid1.jpg",
        "originalName": "uuid1.jpg",
        "orderNo": 1,
        "presignedUrl": "https://your-bucket.s3.amazonaws.com/images/...?X-Amz-Algorithm=...",
        "presignedUrlExpiresAt": "2024-11-18T11:15:43Z"
      },
      {
        "imageId": 2,
        "messageId": 125,
        "imageKey": "images/1699876543210/uuid2.png",
        "originalName": "uuid2.png",
        "orderNo": 2,
        "presignedUrl": "https://your-bucket.s3.amazonaws.com/images/...?X-Amz-Algorithm=...",
        "presignedUrlExpiresAt": "2024-11-18T11:15:43Z"
      },
      {
        "imageId": 3,
        "messageId": 125,
        "imageKey": "images/1699876543210/uuid3.jpg",
        "originalName": "uuid3.jpg",
        "orderNo": 3,
        "presignedUrl": "https://your-bucket.s3.amazonaws.com/images/...?X-Amz-Algorithm=...",
        "presignedUrlExpiresAt": "2024-11-18T11:15:43Z"
      }
    ]
  }
}
```

### Response Data Fields

- `images` (array): List of image objects with presigned URLs
  - `imageId` (number): Unique ID for the image record
  - `messageId` (number): Associated message ID
  - `imageKey` (string): S3 key of the image
  - `originalName` (string): Original filename
  - `orderNo` (number): Display order (1-based)
  - `presignedUrl` (string): Temporary URL to access the image (valid for 60 minutes by default)
  - `presignedUrlExpiresAt` (string): ISO timestamp when the presigned URL expires

## Complete Workflow

### 1. Upload Images to S3 (Before Sending Message)

```javascript
// Step 1: Select multiple images
const files = document.getElementById('fileInput').files;

// Step 2: Get presigned upload URLs from backend
const response = await fetch('/api/v1/s3/presigned-upload-url/batch', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${token}`
  },
  body: JSON.stringify({
    files: Array.from(files).map(file => ({
      fileName: file.name,
      contentType: file.type
    }))
  })
});

const result = await response.json();
const presignedData = result.data.files;

// Step 3: Upload files directly to S3
const uploadPromises = Array.from(files).map(async (file, index) => {
  await fetch(presignedData[index].uploadUrl, {
    method: 'PUT',
    headers: {
      'Content-Type': presignedData[index].contentType
    },
    body: file
  });
  return presignedData[index].imageKey;
});

const imageKeys = await Promise.all(uploadPromises);
console.log('Uploaded image keys:', imageKeys);
```

### 2. Send Message with Image Keys via WebSocket

```javascript
// Send message with uploaded image keys
const message = {
  type: 'CHAT_MESSAGE',
  roomId: '56',
  username: 'John Doe',
  message: 'Check out these photos!', // Optional: can be empty for image-only messages
  data: {
    imageKeys: imageKeys // Array of S3 keys from step 1
  }
};

websocket.send(JSON.stringify(message));
```

### 3. Receive and Display Images

```javascript
websocket.onmessage = (event) => {
  const payload = JSON.parse(event.data);
  
  if (payload.type === 'CHAT_MESSAGE' && payload.data.images) {
    const images = payload.data.images;
    
    // Display images in chat
    images.forEach(image => {
      const img = document.createElement('img');
      img.src = image.presignedUrl;
      img.alt = image.originalName;
      img.dataset.imageKey = image.imageKey;
      img.dataset.expiresAt = image.presignedUrlExpiresAt;
      
      chatContainer.appendChild(img);
    });
  }
};
```

## Image Management

### Presigned URL Expiration

- **Default Expiration:** 60 minutes (configurable via `S3_PRESIGNED_URL_EXPIRATION_MINUTES`)
- **Automatic Refresh:** The backend will automatically refresh expired URLs when fetching messages
- **Client-Side Refresh:** Clients should monitor `presignedUrlExpiresAt` and request new URLs before expiration

### Getting Message Images via REST API

```bash
# Get all messages for a room (includes images with presigned URLs)
GET /api/v1/messages/room/{roomId}?limit=50&offset=0
```

Response includes images array for each message with current presigned URLs.

## Error Handling

### Validation Errors

```json
{
  "type": "ERROR",
  "roomId": "56",
  "message": "Message content or images are required",
  "timestamp": 1699876543210
}
```

### S3 Upload Errors

If image upload fails, the client should:
1. Retry the upload
2. Remove the failed imageKey from the array
3. Send message with remaining successful imageKeys

### Invalid Image Keys

If an invalid imageKey is provided:
- The server will skip that image
- Log an error
- Continue processing other valid images
- Still broadcast the message with successfully processed images

## Best Practices

### 1. Upload Images First
Always upload images to S3 before sending the WebSocket message. The imageKeys should reference already-uploaded files.

### 2. Validate File Types
Use the S3 upload endpoints which validate file types (jpg, jpeg, png, gif, webp by default).

### 3. Show Upload Progress
```javascript
// Show progress while uploading multiple images
for (let i = 0; i < files.length; i++) {
  const file = files[i];
  updateProgress(`Uploading ${i + 1}/${files.length}...`);
  await uploadFile(file, presignedData[i]);
}
```

### 4. Handle Presigned URL Expiration
```javascript
// Check if presigned URL is expired
function isExpired(expiresAt) {
  return new Date(expiresAt) < new Date();
}

// Refresh images if needed
if (message.data.images.some(img => isExpired(img.presignedUrlExpiresAt))) {
  // Fetch message again to get fresh presigned URLs
  await refreshMessage(message.data.messageId);
}
```

### 5. Limit Number of Images
Consider limiting the number of images per message:
```javascript
const MAX_IMAGES_PER_MESSAGE = 10;

if (imageKeys.length > MAX_IMAGES_PER_MESSAGE) {
  alert(`Maximum ${MAX_IMAGES_PER_MESSAGE} images allowed per message`);
  return;
}
```

### 6. Image Order
Images are displayed in the order they appear in the `imageKeys` array. The `orderNo` field reflects this order.

## Security Considerations

1. **Authentication Required:** WebSocket connection requires valid JWT token
2. **Room Membership:** Users can only send messages to rooms they're members of
3. **Presigned URLs:** Temporary URLs expire after configured time
4. **S3 Bucket Policy:** Ensure proper S3 bucket policies are configured
5. **File Validation:** Server validates image keys exist before generating presigned URLs

## Database Schema

```sql
CREATE TABLE message_images (
    image_id BIGINT NOT NULL AUTO_INCREMENT,
    message_id BIGINT NOT NULL,
    image_key VARCHAR(512) NOT NULL,
    original_name VARCHAR(255) NULL,
    order_no INT NOT NULL DEFAULT 1,
    presigned_url TEXT NULL,
    presigned_url_expires_at DATETIME NULL,
    PRIMARY KEY (image_id),
    FOREIGN KEY (message_id) REFERENCES messages(message_id) ON DELETE CASCADE,
    INDEX idx_message_images_message_id (message_id)
);
```

## Example: Complete Chat Application Flow

```javascript
class ChatWithImages {
  constructor(websocket) {
    this.ws = websocket;
  }

  async sendMessageWithImages(roomId, text, files) {
    try {
      // 1. Upload images to S3 if any
      let imageKeys = [];
      if (files && files.length > 0) {
        imageKeys = await this.uploadImages(files);
      }

      // 2. Send message via WebSocket
      this.ws.send(JSON.stringify({
        type: 'CHAT_MESSAGE',
        roomId: roomId,
        message: text,
        data: {
          imageKeys: imageKeys
        }
      }));

      console.log('Message sent with', imageKeys.length, 'images');
    } catch (error) {
      console.error('Failed to send message:', error);
    }
  }

  async uploadImages(files) {
    // Get presigned upload URLs
    const response = await fetch('/api/v1/s3/presigned-upload-url/batch', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${this.token}`
      },
      body: JSON.stringify({
        files: Array.from(files).map(f => ({
          fileName: f.name,
          contentType: f.type
        }))
      })
    });

    const result = await response.json();

    // Upload files to S3
    const uploadPromises = Array.from(files).map((file, i) => 
      fetch(result.data.files[i].uploadUrl, {
        method: 'PUT',
        headers: { 'Content-Type': result.data.files[i].contentType },
        body: file
      }).then(() => result.data.files[i].imageKey)
    );

    return Promise.all(uploadPromises);
  }

  displayMessage(messageData) {
    const messageEl = document.createElement('div');
    messageEl.className = 'message';

    // Add text
    if (messageData.message) {
      const textEl = document.createElement('p');
      textEl.textContent = messageData.message;
      messageEl.appendChild(textEl);
    }

    // Add images
    if (messageData.images && messageData.images.length > 0) {
      const imagesEl = document.createElement('div');
      imagesEl.className = 'message-images';

      messageData.images.forEach(img => {
        const imgEl = document.createElement('img');
        imgEl.src = img.presignedUrl;
        imgEl.alt = img.originalName;
        imgEl.onclick = () => this.openImageModal(img);
        imagesEl.appendChild(imgEl);
      });

      messageEl.appendChild(imagesEl);
    }

    chatContainer.appendChild(messageEl);
  }
}
```

## Summary

- **Upload images first** using the S3 presigned upload API
- **Send imageKeys array** in the CHAT_MESSAGE data field
- **Receive images with presigned URLs** in the broadcast message
- **Display images** using the presigned URLs
- **Monitor expiration** and refresh URLs as needed
- **Either text or images** must be present (or both)

