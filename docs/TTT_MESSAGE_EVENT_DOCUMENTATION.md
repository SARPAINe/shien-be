# TTT_MESSAGE Event Documentation

## Overview
The `TTT_MESSAGE` (Translation Text Message) event allows clients to send translation updates for messages. When received, the server updates the translation table and broadcasts the translated message to all room members.

## Implementation Details

### 1. Event Type
- **Event Name**: `TTT_MESSAGE`
- **Purpose**: Update message translations and broadcast to room members
- **Location**: Added to `MessageType` enum in `WebSocketMessagePayload.java`

### 2. Client Request Format

#### WebSocket Message Structure
```json
{
  "type": "TTT_MESSAGE",
  "roomId": "56",
  "messageId": 112,
  "data": {
    "japaneseText": "初めてのインドメッセージ"
  }
}
```

#### Required Fields
- `type`: Must be `"TTT_MESSAGE"`
- `roomId`: The room ID where the message belongs
- `messageId`: The ID of the message to translate (at root level, not in data)

#### Optional Translation Fields (in data object)
All language fields are optional - only include the languages you want to update:
- `data.japaneseText`: Japanese translation
- `data.vietnameseText`: Vietnamese translation
- `data.indonesianText`: Indonesian translation
- `data.tagalogText`: Tagalog translation

### 3. Server Response Format

#### Broadcast Message to All Room Members
```json
{
  "type": "TTT_MESSAGE",
  "roomId": "123",
  "userId": "789",
  "timestamp": 1699876543210,
  "data": {
    "messageId": 456,
    "translationId": 101,
  "messageId": 456,
  "translationId": 101,
  "senderLanguage": "ja",
  "data": {
    "tagalogText": "Kumusta"
  }
}
```

#### Response Fields
- `type`: Will be `"TTT_MESSAGE"`
- `roomId`: The room ID
- `userId`: The user who submitted the translation
- `timestamp`: Server timestamp
- `data.messageId`: The message ID that was translated
- `data.translationId`: The translation record ID
- `data.nativeLanguage`: The native language of the message sender (e.g., "ja", "vi", "id", "tl")
- `messageId`: The message ID that was translated
- `translationId`: The translation record ID
- `senderLanguage`: The native language of the message sender (e.g., "ja", "vi", "id", "tl")
- `data`: Object containing only translation text fields
  - `data.japaneseText`: Japanese translation (if available)
  - `data.vietnameseText`: Vietnamese translation (if available)
  - `data.indonesianText`: Indonesian translation (if available)
  - `data.tagalogText`: Tagalog translation (if available)
#### Receiving Translation Updates
```javascript
// Client-side example
websocket.onmessage = (event) => {
  const payload = JSON.parse(event.data);
  if (payload.type === 'TTT_MESSAGE') {
  
    const { messageId, translationId, senderLanguage, data } = payload;
    const { messageId, nativeLanguage, japaneseText, vietnameseText, indonesianText, tagalogText } = payload.data;
    
    // Get user's native language from preferences
    
    const userLanguage = getUserNativeLanguage(); // e.g., 'ja', 'vi', 'id', 'tl'
    updateMessageTranslation(messageId, {
    // Update the message in the UI based on native language
      nativeLanguage: nativeLanguage,
      ja: japaneseText,
      vi: vietnameseText,
      id: indonesianText,
      tl: tagalogText
    }, userLanguage);
  }
};

function updateMessageTranslation(messageId, translations, userLanguage) {
  // Find the message element in the UI
  const messageElement = document.querySelector(`[data-message-id="${messageId}"]`);
  
  
  if (!messageElement) return;
  // If user's language matches the sender language, show original text
  if (userLanguage === translations.nativeLanguage) {
    // User speaks the same language as the message sender
    // Display the original message without translation
    messageElement.classList.remove('has-translation');
    return;
  }
  
  // Get the appropriate translation for user's language
  let translatedText = null;
  switch(userLanguage) {
    case 'ja':
      translatedText = translations.ja;
      break;
    case 'vi':
      translatedText = translations.vi;
      break;
    case 'id':
      translatedText = translations.id;
      break;
    case 'tl':
      translatedText = translations.tl;
      break;
  }
  
  if (translatedText) {
    // Update UI to show translated text
    messageElement.querySelector('.translated-text').textContent = translatedText;
    messageElement.classList.add('has-translation');
  }
}
```

### 5. Error Handling

#### Possible Error Messages
- `"Room ID is required"` - Missing roomId in request
- `"Translation data is required"` - Missing data object
- `"Message ID is required"` - Missing messageId in data
- `"You are not in this room"` - User is not a member of the room
- `"Failed to update translation: [error details]"` - Database or processing error
- `"Invalid translation data format"` - Malformed data structure

### 6. Database Operations

The event uses the `upsert` operation in `MessageTranslationMapper`:
- If translation doesn't exist: Creates new translation record
- If translation exists: Updates only the provided language fields
- Uses `COALESCE` to preserve existing translations when new ones are null

```sql
INSERT INTO message_translations (message_id, japanese_text, vietnamese_text, indonesian_text, tagalog_text)
VALUES (#{messageId}, #{japaneseText}, #{vietnameseText}, #{indonesianText}, #{tagalogText})
ON DUPLICATE KEY UPDATE
    japanese_text = COALESCE(VALUES(japanese_text), japanese_text),
    vietnamese_text = COALESCE(VALUES(vietnamese_text), vietnamese_text),
    indonesian_text = COALESCE(VALUES(indonesian_text), indonesian_text),
    tagalog_text = COALESCE(VALUES(tagalog_text), tagalog_text)
```

### 7. Workflow

1. **Client sends translation**: User submits translation via `TTT_MESSAGE` event
2. **Server validates**: Checks user is in room and data is valid
3. **Database update**: Server upserts translation using `MessageService.createOrUpdateTranslation()`
4. **Broadcast**: Server broadcasts translation update to all room members
5. **UI updates**: Each client receives broadcast and updates message display based on their native language

### 8. Use Cases

#### Partial Translation Update
```json
  "type": "TTT_MESSAGE",
  "roomId": "123",
{
  "messageId": 456,
    "messageId": 456,
    "japaneseText": "こんにちは"
  }
}
```
Only Japanese translation is updated; other languages remain unchanged.

#### Multiple Language Translation
```json
  "type": "TTT_MESSAGE",
  "roomId": "123",
{
  "messageId": 456,
    "messageId": 456,
    "japaneseText": "こんにちは",
    "vietnameseText": "Xin chào"
  }
}
```
Both Japanese and Vietnamese translations are updated simultaneously.

### 9. Security Considerations

- User must be authenticated via JWT token
- User must be a member of the room to submit translations
- messageId must exist and belong to the specified room
- All translations are validated before broadcast

### 10. Files Modified

1. **WebSocketMessagePayload.java**: Added `TTT_MESSAGE` enum value
2. **ChatEventHandler.java**: Added `handleTranslationMessage()` method
3. **ChatWebSocket.java**: Added `TTT_MESSAGE` case handler in message processing

## Testing

### Test Case 1: Send Translation Update
```javascript
const translationUpdate = {
  roomId: '1',
  type: 'TTT_MESSAGE',
  messageId: 10,
    messageId: 10,
    japaneseText: 'テストメッセージ',
    vietnameseText: 'Tin nhắn kiểm tra'
  }
};
websocket.send(JSON.stringify(translationUpdate));
```
### Test Case 2: Verify Broadcast

All room members should receive the translation update with the following structure:
```json
{
  "type": "TTT_MESSAGE",
  "roomId": "1",
  "userId": "789",
  "timestamp": 1699876543210,
  "messageId": 10,
  "translationId": 5,
  "senderLanguage": "ja",
  "data": {
    "japaneseText": "テストメッセージ",
    "vietnameseText": "Tin nhắn kiểm tra"
  }
}
All room members should receive the translation update with the same structure.
### Test Case 3: UI Update

UI should display the translated text according to each user's native language preference.

