# Message Translation API Documentation

## Overview
REST API endpoints for creating, updating, and retrieving message translations. These endpoints allow you to add translations for messages in any of the 4 supported languages.

## Base URL
```
/api/v1/messages
```

## Endpoints

### 1. Create or Update Message Translation
**PUT** `/api/v1/messages/{messageId}/translation`

Creates a new translation or updates an existing one for a specific message. All language fields are optional - you only need to provide the languages you want to add/update.

**Path Parameters:**
- `messageId` (Long) - The ID of the message to translate

**Request Body:**
```json
{
  "japaneseText": "こんにちは",
  "vietnameseText": "Xin chào",
  "indonesianText": "Halo",
  "tagalogText": "Kamusta"
}
```

**All fields are optional.** You can provide any combination:
```json
{
  "japaneseText": "こんにちは"
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Translation created/updated successfully",
  "data": {
    "translationId": 1,
    "messageId": 123,
    "japaneseText": "こんにちは",
    "vietnameseText": "Xin chào",
    "indonesianText": "Halo",
    "tagalogText": "Kamusta"
  }
}
```

**Error Response (404 Not Found):**
```json
{
  "success": false,
  "message": "Message not found with ID: 123"
}
```

---

### 2. Get Message Translation
**GET** `/api/v1/messages/{messageId}/translation`

Retrieves all available translations for a specific message.

**Path Parameters:**
- `messageId` (Long) - The ID of the message

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "translationId": 1,
    "messageId": 123,
    "japaneseText": "こんにちは",
    "vietnameseText": "Xin chào",
    "indonesianText": null,
    "tagalogText": null
  }
}
```

**Response (404 Not Found):**
```json
{
  "success": true,
  "message": "No translation found for this message",
  "data": null
}
```

---

## How It Works

### Automatic Translation Creation
When a message is created via WebSocket (`CHAT_MESSAGE` event):
1. The system fetches the sender's `nativeLanguage` from the users table
2. Creates a translation record automatically with the message text in the sender's language
3. Other language fields are set to NULL for future translation

Example: If a Vietnamese user sends "Xin chào":
- Message saved with `body = "Xin chào"`
- Translation created with:
  - `vietnameseText = "Xin chào"`
  - `japaneseText = NULL`
  - `indonesianText = NULL`
  - `tagalogText = NULL`

### Manual Translation Addition
Use the **PUT** endpoint to add translations in other languages:

```bash
curl -X PUT "http://localhost:8080/api/v1/messages/123/translation" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "japaneseText": "こんにちは",
    "indonesianText": "Halo",
    "tagalogText": "Kamusta"
  }'
```

After this call, the translation record will have all 4 languages populated.

---

## Database Schema

### message_translations table
```sql
CREATE TABLE message_translations (
    translation_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    message_id BIGINT NOT NULL UNIQUE,
    japanese_text TEXT,
    vietnamese_text TEXT,
    indonesian_text TEXT,
    tagalog_text TEXT,
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (message_id) REFERENCES messages(message_id) ON DELETE CASCADE
);
```

---

## Supported Languages

| Code | Language | Field Name |
|------|----------|------------|
| `ja` | Japanese | japaneseText |
| `vi` | Vietnamese | vietnameseText |
| `id` | Indonesian | indonesianText |
| `tl` | Tagalog | tagalogText |

---

## Implementation Details

### Upsert Behavior
The PUT endpoint uses MySQL's `ON DUPLICATE KEY UPDATE` with `COALESCE` to implement smart upsert:
- If no translation exists, it creates a new one
- If a translation exists, it only updates the fields you provide
- Fields with `null` values in the request are **preserved** (not overwritten)

Example SQL:
```sql
INSERT INTO message_translations (message_id, japanese_text, vietnamese_text, indonesian_text, tagalog_text)
VALUES (?, ?, ?, ?, ?)
ON DUPLICATE KEY UPDATE
    japanese_text = COALESCE(VALUES(japanese_text), japanese_text),
    vietnamese_text = COALESCE(VALUES(vietnamese_text), vietnamese_text),
    indonesian_text = COALESCE(VALUES(indonesian_text), indonesian_text),
    tagalog_text = COALESCE(VALUES(tagalog_text), tagalog_text)
```

---

## Authentication
All endpoints require JWT authentication. Include the JWT token in the Authorization header:
```
Authorization: Bearer <your_jwt_token>
```

---

## Use Cases

### 1. Translation Service Integration
After a message is created with only the sender's language, you can use an external translation API (Google Translate, DeepL, etc.) to translate the text into other languages, then update the translation using the PUT endpoint.

### 2. Manual Translation Correction
If an automatic translation is incorrect, you can manually update specific language fields.

### 3. Partial Updates
You can update just one language without affecting others:
```json
{
  "japaneseText": "Updated Japanese text only"
}
```

---

## Error Handling

### Common Errors
- **400 Bad Request**: Invalid request format
- **401 Unauthorized**: Missing or invalid JWT token
- **404 Not Found**: Message ID does not exist
- **500 Internal Server Error**: Database or server error

---

## Example Integration Flow

1. **User sends message via WebSocket:**
   ```json
   {
     "type": "CHAT_MESSAGE",
     "roomId": "1",
     "message": "Xin chào"
   }
   ```

2. **System creates message and translation automatically:**
   - `messages` table: messageId=123, body="Xin chào"
   - `message_translations` table: messageId=123, vietnameseText="Xin chào"

3. **Translation service calls API to add other languages:**
   ```bash
   PUT /api/v1/messages/123/translation
   {
     "japaneseText": "こんにちは",
     "indonesianText": "Halo",
     "tagalogText": "Kamusta"
   }
   ```

4. **Client retrieves message with all translations:**
   ```bash
   GET /api/v1/messages/123/translation
   ```

---

## Testing with cURL

### Create/Update Translation
```bash
curl -X PUT "http://localhost:8080/api/v1/messages/1/translation" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "japaneseText": "こんにちは",
    "vietnameseText": "Xin chào"
  }'
```

### Get Translation
```bash
curl -X GET "http://localhost:8080/api/v1/messages/1/translation" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

