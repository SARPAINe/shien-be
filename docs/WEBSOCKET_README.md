# WebSocket Documentation Suite

Comprehensive documentation for the WebSocket-based real-time chat system.

---

## 📚 Documentation Overview

This directory contains complete documentation for the WebSocket implementation, covering both backend and frontend aspects.

### Available Documents

| Document | Purpose | Best For |
|----------|---------|----------|
| **[WEBSOCKET_WORKFLOW_COMPLETE.md](./WEBSOCKET_WORKFLOW_COMPLETE.md)** | Complete workflow guide with architecture, components, and implementation details | Understanding the full system, implementation reference |
| **[WEBSOCKET_FLOWCHARTS.md](./WEBSOCKET_FLOWCHARTS.md)** | Visual flowcharts and sequence diagrams using Mermaid | Visual learners, architecture overview |
| **[WEBSOCKET_QUICK_REFERENCE.md](./WEBSOCKET_QUICK_REFERENCE.md)** | Quick reference guide with code snippets | Daily development, quick lookups |

---

## 🚀 Quick Start

### For Frontend Developers

1. **Read First:** [WEBSOCKET_QUICK_REFERENCE.md](./WEBSOCKET_QUICK_REFERENCE.md) - Section "Complete Frontend Implementation"
2. **Understand Flow:** [WEBSOCKET_FLOWCHARTS.md](./WEBSOCKET_FLOWCHARTS.md) - "Connection Flow" and "Message Flow"
3. **Deep Dive:** [WEBSOCKET_WORKFLOW_COMPLETE.md](./WEBSOCKET_WORKFLOW_COMPLETE.md) - "Frontend Implementation Guide"

### For Backend Developers

1. **Architecture Overview:** [WEBSOCKET_WORKFLOW_COMPLETE.md](./WEBSOCKET_WORKFLOW_COMPLETE.md) - "Architecture" section
2. **Component Details:** [WEBSOCKET_WORKFLOW_COMPLETE.md](./WEBSOCKET_WORKFLOW_COMPLETE.md) - "Backend Components"
3. **Flow Understanding:** [WEBSOCKET_FLOWCHARTS.md](./WEBSOCKET_FLOWCHARTS.md) - All sequence diagrams

### For New Team Members

1. **Start Here:** [WEBSOCKET_WORKFLOW_COMPLETE.md](./WEBSOCKET_WORKFLOW_COMPLETE.md) - Read "Overview" and "Architecture"
2. **Visual Understanding:** [WEBSOCKET_FLOWCHARTS.md](./WEBSOCKET_FLOWCHARTS.md) - Review all diagrams
3. **Hands-on:** [WEBSOCKET_QUICK_REFERENCE.md](./WEBSOCKET_QUICK_REFERENCE.md) - Try examples in "Testing" section

---

## 🎯 What You'll Learn

### Complete Workflow Documentation
Covers:
- ✅ System architecture and component interactions
- ✅ Connection establishment and lifecycle
- ✅ All message types and their purposes
- ✅ Authentication and security mechanisms
- ✅ Backend components in detail
- ✅ Frontend implementation guide with examples
- ✅ Error handling strategies
- ✅ Best practices and patterns
- ✅ Database schema reference
- ✅ Troubleshooting guide

### Flowcharts Documentation
Includes:
- ✅ Connection establishment sequence diagrams
- ✅ Authentication and session management flows
- ✅ Message sending and broadcasting flows
- ✅ Translation update processes
- ✅ Read receipt handling
- ✅ Error handling and recovery
- ✅ Complete component interaction diagrams
- ✅ State machines

### Quick Reference Guide
Provides:
- ✅ Connection code snippets
- ✅ All message types with examples
- ✅ Complete message handler templates
- ✅ Image upload flow
- ✅ Common patterns and best practices
- ✅ Error handling examples
- ✅ Testing commands
- ✅ Troubleshooting tips

---

## 📖 Document Structure

### WEBSOCKET_WORKFLOW_COMPLETE.md
```
├── Overview
│   ├── Key Features
│   └── System Components
├── Architecture
│   ├── Component Diagram
│   └── Component Responsibilities
├── Connection Flow
│   ├── Establishment
│   ├── Lifecycle Phases
│   └── Disconnection
├── Message Types
│   ├── Overview Table
│   └── Detailed Specifications
├── Backend Components
│   ├── ChatWebSocket
│   ├── ChatRoomSessionManager
│   ├── ChatEventHandler
│   ├── WebSocketJwtValidator
│   └── ReadReceiptService
├── Frontend Implementation Guide
│   ├── Connection Management
│   ├── Message Handling
│   ├── Sending Messages
│   └── Complete Example
├── Flowcharts (Text-based)
├── Security
├── Error Handling
├── Best Practices
└── Troubleshooting
```

### WEBSOCKET_FLOWCHARTS.md
```
├── Connection Flow
│   ├── Sequence Diagram
│   └── State Machine
├── Authentication & Session
│   ├── JWT Validation Flow
│   └── Session Management Sequence
├── Chat Message Flow
│   ├── Complete Flow Diagram
│   └── Broadcasting Sequence
├── Translation Update Flow
│   ├── Submission Flow
│   └── Data Flow Sequence
├── Read Receipt Flow
│   ├── Message Seen Flow
│   └── Receipt Sequence
├── Error Handling Flow
│   ├── Error Processing
│   └── Recovery Sequence
└── Component Interaction
    ├── Backend Architecture
    ├── Message Flow
    ├── Frontend State
    └── Complete Data Flow
```

### WEBSOCKET_QUICK_REFERENCE.md
```
├── Connection (Quick Start)
├── Message Types Quick Reference
├── Send Messages (All Types)
├── Receive Messages (Handlers)
├── Complete Frontend Implementation
├── Image Upload Flow
├── Backend Components Reference
├── Authentication
├── Common Patterns
├── Error Handling
├── Testing
├── Troubleshooting
├── Performance Tips
└── Security Checklist
```

---

## 🔍 Common Use Cases

### "I need to implement WebSocket in frontend"
→ Go to [WEBSOCKET_QUICK_REFERENCE.md](./WEBSOCKET_QUICK_REFERENCE.md) - "Complete Frontend Implementation"

### "I want to understand the architecture"
→ Go to [WEBSOCKET_WORKFLOW_COMPLETE.md](./WEBSOCKET_WORKFLOW_COMPLETE.md) - "Architecture" section

### "I need to see how messages flow through the system"
→ Go to [WEBSOCKET_FLOWCHARTS.md](./WEBSOCKET_FLOWCHARTS.md) - "Chat Message Flow"

### "How do I send a message with images?"
→ Go to [WEBSOCKET_QUICK_REFERENCE.md](./WEBSOCKET_QUICK_REFERENCE.md) - "Image Upload Flow"

### "What happens when a user connects?"
→ Go to [WEBSOCKET_FLOWCHARTS.md](./WEBSOCKET_FLOWCHARTS.md) - "Connection Flow"

### "How does authentication work?"
→ Go to [WEBSOCKET_WORKFLOW_COMPLETE.md](./WEBSOCKET_WORKFLOW_COMPLETE.md) - "Security" section

### "I'm getting an error, what should I do?"
→ Go to [WEBSOCKET_QUICK_REFERENCE.md](./WEBSOCKET_QUICK_REFERENCE.md) - "Troubleshooting"

### "What are the best practices?"
→ Go to [WEBSOCKET_WORKFLOW_COMPLETE.md](./WEBSOCKET_WORKFLOW_COMPLETE.md) - "Best Practices"

---

## 💡 Key Concepts

### Single Active Session
- Only one WebSocket connection per user
- New login closes previous connection
- Enforced via JWT sessionId validation

### Multi-Room Support
- One WebSocket connection per user
- Can join multiple rooms simultaneously
- Messages broadcast only to room members

### Auto-Join Rooms
- Users automatically join their rooms on connection
- Based on database room memberships
- Reduces frontend complexity

### Session Validation
- Every broadcast validates sessionId
- Prevents messages to stale connections
- Ensures security and consistency

### Message Types
- `CHAT_MESSAGE` - Chat messages with optional images
- `TTT_MESSAGE` - Translation updates
- `MESSAGE_SEEN` - Read receipt from client
- `READ_RECEIPT_UPDATED` - Read receipt broadcast
- `ROOM_INFO` - Room information
- `ERROR` - Error notifications

---

## 🛠️ Technology Stack

### Backend
- **Framework:** Quarkus
- **WebSocket:** Quarkus WebSockets Next
- **Authentication:** JWT with HMAC256
- **Database:** PostgreSQL
- **Storage:** AWS S3 (for images)

### Frontend
- **Protocol:** WebSocket API
- **Format:** JSON
- **Authentication:** JWT token in query parameter

---

## 🔐 Security Features

1. **JWT Authentication**
   - Signature validation
   - User ID extraction
   - Session ID verification

2. **Session Management**
   - Single active session per user
   - Database session validation
   - Automatic cleanup of stale connections

3. **Authorization**
   - Room membership validation
   - Message sender verification
   - Image access control via presigned URLs

4. **Data Validation**
   - Input validation on all messages
   - Room ID verification
   - Message type validation

---

## 📊 Message Flow Summary

```
Frontend                Backend                 Database
   │                       │                       │
   ├──► CHAT_MESSAGE ─────►│                       │
   │                       ├──► Validate ─────────►│
   │                       │◄─── User Info ────────┤
   │                       ├──► Save Message ─────►│
   │                       │◄─── MessageDto ───────┤
   │                       ├──► Broadcast          │
   │◄─── Message Received ─┤                       │
   │                       │                       │
   ├──► TTT_MESSAGE ──────►│                       │
   │                       ├──► Update ───────────►│
   │                       │◄─── Translation ──────┤
   │◄─── Translation ──────┤                       │
   │                       │                       │
   ├──► MESSAGE_SEEN ─────►│                       │
   │                       ├──► Update Offset ────►│
   │◄─── READ_RECEIPT ─────┤                       │
```

---

## 🧪 Testing

### Manual Testing
Use browser console with the examples in [WEBSOCKET_QUICK_REFERENCE.md](./WEBSOCKET_QUICK_REFERENCE.md) - "Testing" section.

### Automated Testing
See test files:
- `test-message-seen.html` - Read receipt testing
- `test-s3-upload.html` - Image upload testing

---

## 📝 Related Documentation

### In This Directory
- `WEBSOCKET_MESSAGE_IMAGES_DOCUMENTATION.md` - Image handling details
- `TTT_MESSAGE_EVENT_DOCUMENTATION.md` - Translation system
- `SINGLE_ACTIVE_SESSION_IMPLEMENTATION.md` - Session management
- `S3_API_DOCUMENTATION.md` - Image storage API

### API Documentation
- `API_DOCUMENTATION.md` - REST API reference
- `TRANSLATION_API_DOCUMENTATION.md` - Translation API

### Database
- `COMPLETE_DATABASE_SCHEMA.sql` - Full database schema

---

## 🤝 Contributing

When updating WebSocket implementation:

1. **Update Code** - Make changes to implementation
2. **Update Complete Workflow** - Add details to WEBSOCKET_WORKFLOW_COMPLETE.md
3. **Update Flowcharts** - Add/modify diagrams in WEBSOCKET_FLOWCHARTS.md
4. **Update Quick Reference** - Add examples to WEBSOCKET_QUICK_REFERENCE.md
5. **Test** - Verify changes work as expected
6. **Document** - Update this README if structure changes

---

## 📞 Support

### For Questions
1. Check the relevant documentation first
2. Review the flowcharts for visual understanding
3. Try the examples in Quick Reference
4. Check the troubleshooting sections

### For Issues
1. Check error messages in browser console
2. Verify JWT token validity
3. Check server logs for detailed errors
4. Review the "Troubleshooting" sections

---

## 🔄 Version History

| Version | Date | Changes |
|---------|------|---------|
| 1.0 | 2025-12-10 | Initial comprehensive documentation suite |

---

## 📚 Reading Order Recommendations

### For Quick Implementation
1. WEBSOCKET_QUICK_REFERENCE.md (30 min)
2. WEBSOCKET_FLOWCHARTS.md - relevant sections (20 min)
3. Start coding with examples

### For Deep Understanding
1. WEBSOCKET_WORKFLOW_COMPLETE.md - Full read (2 hours)
2. WEBSOCKET_FLOWCHARTS.md - All diagrams (1 hour)
3. WEBSOCKET_QUICK_REFERENCE.md - For reference

### For Architecture Review
1. WEBSOCKET_WORKFLOW_COMPLETE.md - Architecture section (30 min)
2. WEBSOCKET_FLOWCHARTS.md - Component Interaction (20 min)
3. Review backend components (30 min)

---

## 🎓 Learning Path

```
Day 1: Overview & Connection
├── Read: WEBSOCKET_WORKFLOW_COMPLETE.md (Overview, Connection Flow)
├── View: WEBSOCKET_FLOWCHARTS.md (Connection Flow)
└── Try: Connect from browser console

Day 2: Sending Messages
├── Read: WEBSOCKET_QUICK_REFERENCE.md (Send Messages)
├── View: WEBSOCKET_FLOWCHARTS.md (Chat Message Flow)
└── Try: Send test messages

Day 3: Receiving & Handling
├── Read: WEBSOCKET_WORKFLOW_COMPLETE.md (Frontend Implementation)
├── View: WEBSOCKET_FLOWCHARTS.md (Component Interaction)
└── Try: Implement message handlers

Day 4: Advanced Features
├── Read: Translation & Read Receipts sections
├── View: Translation & Read Receipt flows
└── Try: Implement advanced features

Day 5: Integration & Testing
├── Review: Best Practices
├── Review: Error Handling
└── Try: Full integration testing
```

---

## ✨ Key Takeaways

1. **Single WebSocket, Multiple Rooms** - One connection serves all rooms
2. **Auto-Join on Connect** - Users join rooms automatically
3. **Session Validation** - Every message validates session
4. **JWT + SessionId** - Two-layer authentication
5. **Broadcast Pattern** - Messages sent to all room members
6. **Image Flow** - Upload to S3 first, then send keys
7. **Translation System** - Separate events for updates
8. **Read Receipts** - Track via room sequence numbers

---

**Documentation Suite Version:** 1.0  
**Last Updated:** December 10, 2025  
**Maintained By:** SocioFuture Development Team

---

## 🔗 Quick Links

- [Complete Workflow Documentation](./WEBSOCKET_WORKFLOW_COMPLETE.md)
- [Visual Flowcharts](./WEBSOCKET_FLOWCHARTS.md)
- [Quick Reference Guide](./WEBSOCKET_QUICK_REFERENCE.md)
- [Message Images Documentation](./WEBSOCKET_MESSAGE_IMAGES_DOCUMENTATION.md)
- [Translation Documentation](./TTT_MESSAGE_EVENT_DOCUMENTATION.md)
- [S3 API Documentation](./S3_API_DOCUMENTATION.md)

---

Happy Coding! 🚀

