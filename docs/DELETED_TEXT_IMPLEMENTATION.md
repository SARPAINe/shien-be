# Deleted Text Implementation

## Overview
This document describes the implementation of the `deleted_text` field for the messages table, which allows the UI to display a custom message when a message has been deleted.

## Database Changes

### Migration Script: V13__Add_deleted_text_to_messages.sql
- **Location**: `src/main/resources/db/migration/V13__Add_deleted_text_to_messages.sql`
- **Changes**:
  - Added `deleted_text` column (VARCHAR(255), nullable)
  - Added constraint: `deleted_text` cannot be NULL when `is_deleted = 1`
  - Updated existing deleted messages with default text: "User {userId} deleted the message"

## API Changes

### GET /api/v1/messages/room/:roomId
**Response Changes**:
- Now includes deleted messages in the response
- New field: `deletedText` (string, nullable)
- When `isDeleted = 1`, the `deletedText` field will contain the deletion message
- When `isDeleted = 0`, the `deletedText` field will be `null`

**Example Response**:
```json
{
  "status": "success",
  "data": [
    {
      "messageId": 123,
      "roomId": 1,
      "roomSeq": 5,
      "senderUserId": 10,
      "firstName": "John",
      "lastName": "Doe",
      "avatarUrl": "https://...",
      "messageSeen": 2,
      "senderLanguage": "ja",
      "body": {
        "japaneseText": null,
        "vietnameseText": null,
        "indonesianText": null,
        "tagalogText": null
      },
      "metadata": null,
      "isDeleted": 1,
      "deletedText": "User 10 deleted the message",
      "createdAt": "2024-01-15T10:30:00Z",
      "images": []
    }
  ]
}
```

## Code Changes

### Models Updated
1. **Message.java**
   - Added `deletedText` field
   - Added getter/setter methods

2. **MessageInfo.java**
   - Added `deletedText` field
   - Updated constructor to include `deletedText`
   - Added getter/setter methods

3. **MessageDto.java**
   - Added `deletedText` field to record
   - Updated `fromMessageInfo` method to include `deletedText`

### Repository Layer
1. **MessageMapper.java**
   - Updated `findByRoomIdRaw` SQL to:
     - Include `deleted_text` in SELECT clause
     - **Removed** `is_deleted = 0` filter (now returns deleted messages)
   - Updated `findByIdRaw` SQL to include `deleted_text`
   - Updated `softDelete` to set both `is_deleted = 1` and `deleted_text`

2. **MessageRepositoryInterface.java**
   - Updated `softDelete` signature to include `deletedText` parameter

3. **MessageRepository.java**
   - Updated `softDelete` implementation to pass `deletedText`
   - Updated `mapToMessageDto` to include `deletedText` field

### Service Layer
1. **MessageService.java**
   - Updated `deleteMessage` method to generate and pass `deletedText`
   - Format: `"User {userId} deleted the message"`
   - Updated `getMessagesByRoomId` to include `deletedText` when creating DTOs

## Database Constraint

The database enforces the following constraint:
- If `is_deleted = 0`, then `deleted_text` must be `NULL`
- If `is_deleted = 1`, then `deleted_text` must NOT be `NULL`

This ensures data integrity and prevents inconsistent states.

## UI Implementation Notes

The UI should:
1. Check the `isDeleted` field in the message response
2. If `isDeleted === 1`, display the `deletedText` instead of the message body
3. Optionally style deleted messages differently (e.g., italicized, grayed out)
4. Hide message images and translation options for deleted messages

**Example UI Logic**:
```javascript
if (message.isDeleted === 1) {
  return <div className="deleted-message">{message.deletedText}</div>;
} else {
  return <div className="message">{message.body[userLanguage]}</div>;
}
```

## Migration Steps

To apply these changes:
1. The migration script will run automatically on next application startup
2. Existing deleted messages will be updated with the default text
3. Future deletions will include the custom deleted text

## Testing

Test scenarios:
1. Delete a message and verify it appears with `deletedText` in the API response
2. Verify existing deleted messages show the default text
3. Verify non-deleted messages have `deletedText = null`
4. Verify the database constraint prevents invalid states

## Rollback

If rollback is needed, create a new migration to:
1. Drop the constraint: `ALTER TABLE messages DROP CONSTRAINT chk_deleted_text_required`
2. Drop the column: `ALTER TABLE messages DROP COLUMN deleted_text`

