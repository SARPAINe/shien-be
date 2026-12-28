# Message Response Format Update

## Overview
Updated the message API response format to include translation data as a nested object instead of a simple string body field.

## Changes Made

### 1. New DTO: MessageBodyDto
**File**: `src/main/java/jp/co/scft/shienbe/message/dto/MessageBodyDto.java`

Created a new DTO to represent the message body with translations:
```java
public record MessageBodyDto(
    String japaneseText,
    String vietnameseText,
    String indonesianText,
    String tagalogText
)
```

### 2. Updated MessageDto
**File**: `src/main/java/jp/co/scft/shienbe/message/dto/MessageDto.java`

- Changed `body` field from `String` to `MessageBodyDto`
- Added `senderLanguage` field

**Before**:
```java
String body
```

**After**:
```java
String senderLanguage,
MessageBodyDto body
```

### 3. Updated Message Model
**File**: `src/main/java/jp/co/scft/shienbe/message/model/Message.java`

- Added `senderLanguage` field with getter and setter

### 4. Updated MessageMapper
**File**: `src/main/java/jp/co/scft/shienbe/message/mapper/MessageMapper.java`

- Updated `INSERT` statement to include `sender_language` column
- Modified `SELECT` queries to join with `message_translations` table
- Changed return type to `Map<String, Object>` for flexible mapping
- Added methods: `findByRoomIdRaw()` and `findByIdRaw()`

### 5. Updated MessageRepository
**File**: `src/main/java/jp/co/scft/shienbe/message/repository/MessageRepository.java`

- Added `mapToMessageDto()` method to convert raw Map data to MessageDto
- Constructs nested `MessageBodyDto` from translation fields
- Properly handles null values for missing translations

### 6. Updated MessageService
**File**: `src/main/java/jp/co/scft/shienbe/message/service/MessageService.java`

- Sets `senderLanguage` field when creating messages

### 7. Updated ChatEventHandler
**File**: `src/main/java/jp/co/scft/shienbe/websocket/ChatEventHandler.java`

- Updated to use `savedMessage.senderLanguage()` instead of fetching separately
- The `body` field now automatically serializes as a JSON object

## New API Response Format

### Previous Format
```json
{
  "messageId": 117,
  "roomId": 56,
  "body": "Apa kabar? Shaharin",
  ...
}
```

### New Format
```json
{
  "messageId": 117,
  "roomId": 56,
  "senderLanguage": "ja",
  "body": {
    "japaneseText": "私のコードは動作すると思います",
    "vietnameseText": "Tôi nghĩ mã của tôi hoạt động",
    "indonesianText": "Kode saya berfungsi, kurasa",
    "tagalogText": "Gumagana ang aking code sa tingin ko"
  },
  ...
}
```

### Null Handling
If a message doesn't have a translation record, the translation fields will be `null`:
```json
{
  "messageId": 118,
  "senderLanguage": "ja",
  "body": {
    "japaneseText": "こんにちは",
    "vietnameseText": null,
    "indonesianText": null,
    "tagalogText": null
  }
}
```

## Database Schema
The implementation uses a LEFT JOIN with the `message_translations` table:
```sql
SELECT 
    m.message_id,
    m.sender_language,
    mt.japanese_text,
    mt.vietnamese_text,
    mt.indonesian_text,
    mt.tagalog_text
    ...
FROM messages m
LEFT JOIN message_translations mt ON m.message_id = mt.message_id
```

## Build Status
✅ Build successful - all changes compile without errors

## Testing Recommendations
1. Test GET `/api/v1/messages/room/{roomId}` endpoint
2. Verify messages with translations show all language fields
3. Verify messages without translations show null for missing languages
4. Test WebSocket CHAT_MESSAGE event broadcasts
5. Test TTT_MESSAGE event with translation updates

