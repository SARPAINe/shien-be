# WebSocket Flowcharts - Visual Diagrams

This document contains detailed flowcharts for the WebSocket implementation. These can be rendered using Mermaid-compatible viewers.

---

## Table of Contents
1. [Connection Flow](#1-connection-flow)
2. [Authentication & Session Management](#2-authentication--session-management)
3. [Chat Message Flow (with Translation)](#3-chat-message-flow-with-translation)
4. [Translation Update Flow (Part of Message Flow)](#4-translation-update-flow-part-of-message-flow)
5. [Read Receipt Flow](#5-read-receipt-flow)
6. [Error Handling Flow](#6-error-handling-flow)
7. [Component Interaction](#7-component-interaction)

---

## 1. Connection Flow

### Connection Establishment Sequence

```mermaid
sequenceDiagram
    participant Client as Frontend Client
    participant WS as ChatWebSocket
    participant JWT as JwtValidator
    participant SM as SessionManager
    participant RS as RoomService
    participant DB as Database

    Client->>WS: Connect with JWT token
    Note over Client,WS: ws://host/api/v1/chat/ws?token=JWT
    
    WS->>WS: Extract token from query
    WS->>JWT: Validate token
    JWT->>DB: Get stored sessionId
    DB-->>JWT: Return sessionId
    JWT->>JWT: Compare sessionIds
    
    alt Token Invalid
        JWT-->>WS: Validation failed
        WS->>Client: Send ERROR message
        WS->>WS: Close connection
    else Token Valid
        JWT-->>WS: userId + sessionId
        
        WS->>SM: Check existing connection
        alt Existing Connection Found
            SM-->>WS: Connection exists
            WS->>Client: Send error to old client
            WS->>SM: Close old connection
        end
        
        WS->>SM: Register new connection
        SM-->>WS: Connection registered
        
        WS->>RS: Get user's rooms
        RS->>DB: Query room memberships
        DB-->>RS: Return rooms list
        RS-->>WS: User rooms
        
        WS->>SM: Auto-join all rooms
        SM-->>WS: Joined successfully
        
        WS->>Client: Send ROOM_INFO
        Note over Client: Connection ready
    end
```

---

### Connection Lifecycle State Machine

```mermaid
stateDiagram-v2
    [*] --> Disconnected
    
    Disconnected --> Connecting: Client initiates connection
    Connecting --> Authenticating: Connection established
    
    Authenticating --> Connected: JWT valid & session OK
    Authenticating --> Disconnected: Auth failed
    
    Connected --> AutoJoining: Authentication success
    AutoJoining --> Ready: Rooms joined
    AutoJoining --> PartiallyReady: Some rooms failed
    
    Ready --> Processing: Message received
    Processing --> Ready: Message processed
    Processing --> Error: Processing failed
    
    Error --> Ready: Error handled
    Error --> Disconnected: Fatal error
    
    Ready --> Disconnecting: Close requested
    PartiallyReady --> Disconnecting: Close requested
    
    Disconnecting --> Disconnected: Cleanup complete
    Disconnected --> [*]
```

---

## 2. Authentication & Session Management

### JWT Validation Flow

```mermaid
flowchart TD
    Start([Client Connects]) --> Extract[Extract JWT from Query]
    Extract --> ValidJWT{JWT Present?}
    
    ValidJWT -->|No| RejectNoToken[Reject: Missing Token]
    RejectNoToken --> Close1[Close Connection]
    Close1 --> End1([End])
    
    ValidJWT -->|Yes| VerifySignature[Verify JWT Signature]
    VerifySignature --> SignatureValid{Signature Valid?}
    
    SignatureValid -->|No| RejectInvalidToken[Reject: Invalid Token]
    RejectInvalidToken --> Close2[Close Connection]
    Close2 --> End2([End])
    
    SignatureValid -->|Yes| ExtractClaims[Extract userId + sessionId]
    ExtractClaims --> QueryDB[Query Database for sessionId]
    QueryDB --> CompareSession{SessionIds Match?}
    
    CompareSession -->|No| RejectSession[Reject: Session Mismatch]
    RejectSession --> Close3[Close Connection]
    Close3 --> End3([End])
    
    CompareSession -->|Yes| CheckExisting[Check Existing Connection]
    CheckExisting --> ExistingFound{Existing Connection?}
    
    ExistingFound -->|Yes| NotifyOld[Notify Old Client]
    NotifyOld --> CloseOld[Close Old Connection]
    CloseOld --> Register[Register New Connection]
    
    ExistingFound -->|No| Register
    Register --> Success([Auth Success])
```

---

### Session Management Flow

```mermaid
sequenceDiagram
    participant D1 as Device 1
    participant API as Auth API
    participant DB as Database
    participant WS1 as WebSocket 1
    participant WS2 as WebSocket 2
    participant D2 as Device 2

    Note over D1,D2: User logs in on Device 1
    D1->>API: Login Request
    API->>API: Generate sessionId1
    API->>DB: Store sessionId1
    API->>D1: Return JWT with sessionId1
    D1->>WS1: Connect WebSocket with JWT
    WS1->>DB: Verify sessionId1
    DB-->>WS1: Valid
    WS1->>D1: Connected
    Note over D1: Active Session

    Note over D1,D2: User logs in on Device 2
    D2->>API: Login Request
    API->>API: Generate sessionId2
    API->>DB: Update to sessionId2
    Note over DB: sessionId1 overwritten
    API->>D2: Return JWT with sessionId2
    D2->>WS2: Connect WebSocket with JWT
    WS2->>DB: Verify sessionId2
    DB-->>WS2: Valid
    WS2->>WS2: Detect existing connection
    WS2->>WS1: Close old connection
    WS1->>D1: Error: Another device connected
    WS1->>D1: Disconnect
    WS2->>D2: Connected
    Note over D2: Active Session
    Note over D1: Disconnected
```

---

## 3. Chat Message Flow (with Translation)

### Complete Message Send and Translation Flow

```mermaid
flowchart TD
    Start([User Sends Message]) --> HasImages{Has Images?}
    
    HasImages -->|Yes| GetPresigned[Get Presigned URLs from API]
    GetPresigned --> UploadS3[Upload Images to S3]
    UploadS3 --> CollectKeys[Collect Image Keys]
    CollectKeys --> BuildPayload[Build CHAT_MESSAGE Payload]
    
    HasImages -->|No| BuildPayload
    
    BuildPayload --> SendWS[Send CHAT_MESSAGE via WebSocket]
    SendWS --> ServerReceive[Server Receives Message]
    ServerReceive --> ValidateRoom{User in Room?}
    
    ValidateRoom -->|No| SendError[Send ERROR Message]
    SendError --> End1([End])
    
    ValidateRoom -->|Yes| GetLanguage[Get User's Native Language]
    GetLanguage --> SaveDB[Persist Message to DB]
    SaveDB --> AssignSeq[Assign Room Sequence]
    AssignSeq --> HasImageKeys{Has Image Keys?}
    
    HasImageKeys -->|Yes| CreateImages[Create message_images Records]
    CreateImages --> GenPresigned[Generate Presigned URLs]
    GenPresigned --> BuildResponse[Build CHAT_MESSAGE Response]
    
    HasImageKeys -->|No| BuildResponse
    
    BuildResponse --> GetMembers[Get Room Members]
    GetMembers --> BroadcastMsg[Broadcast CHAT_MESSAGE]
    BroadcastMsg --> ForEachMember1[For Each Member]
    ForEachMember1 --> ValidateSession1{Session Valid?}
    
    ValidateSession1 -->|Yes| SendMember1[Send CHAT_MESSAGE]
    ValidateSession1 -->|No| SkipMember1[Skip Member]
    
    SendMember1 --> MoreMembers1{More Members?}
    SkipMember1 --> MoreMembers1
    
    MoreMembers1 -->|Yes| ForEachMember1
    MoreMembers1 -->|No| MessageDelivered[CHAT_MESSAGE Delivered]
    
    MessageDelivered --> WaitTranslation[User/System Provides Translation]
    WaitTranslation --> ReceiveTranslation[Receive TTT_MESSAGE]
    ReceiveTranslation --> ValidateRoomTrans{User in Room?}
    
    ValidateRoomTrans -->|No| SendErrorTrans[Send ERROR]
    SendErrorTrans --> End2([End])
    
    ValidateRoomTrans -->|Yes| GetSenderLang[Get Original Sender's Language]
    GetSenderLang --> UpdateTransDB[Update/Create Translation Record]
    UpdateTransDB --> BuildTransResponse[Build TTT_MESSAGE Response]
    BuildTransResponse --> BroadcastTrans[Broadcast TTT_MESSAGE]
    BroadcastTrans --> ForEachMember2[For Each Member]
    ForEachMember2 --> ValidateSession2{Session Valid?}
    
    ValidateSession2 -->|Yes| SendMember2[Send TTT_MESSAGE]
    ValidateSession2 -->|No| SkipMember2[Skip Member]
    
    SendMember2 --> MoreMembers2{More Members?}
    SkipMember2 --> MoreMembers2
    
    MoreMembers2 -->|Yes| ForEachMember2
    MoreMembers2 -->|No| Complete([Translation Complete])
```

---

### Message and Translation Broadcasting Detail

```mermaid
sequenceDiagram
    participant Sender as Sender Client
    participant WS as ChatWebSocket
    participant EH as ChatEventHandler
    participant MS as MessageService
    participant SM as SessionManager
    participant DB as Database
    participant M1 as Member 1
    participant M2 as Member 2
    participant M3 as Member 3
    participant Translator as Translator Client

    Note over Sender,M3: STEP 1: Send and Broadcast CHAT_MESSAGE
    Sender->>WS: CHAT_MESSAGE
    WS->>EH: handleChatMessage()
    
    EH->>DB: Get sender's language
    DB-->>EH: Language
    
    EH->>MS: createMessage()
    MS->>DB: INSERT message
    DB-->>MS: messageId, roomSeq
    MS-->>EH: MessageDto
    
    opt Has Images
        EH->>DB: INSERT message_images
        EH->>EH: Generate presigned URLs
    end
    
    EH->>EH: Build CHAT_MESSAGE payload
    EH->>SM: Get room members
    SM-->>EH: Member list
    
    par Broadcast CHAT_MESSAGE to all members
        EH->>SM: Get connection for userId1
        SM-->>EH: Connection
        EH->>DB: Verify sessionId
        DB-->>EH: Valid
        EH->>M1: Send CHAT_MESSAGE
    and
        EH->>SM: Get connection for userId2
        SM-->>EH: Connection
        EH->>DB: Verify sessionId
        DB-->>EH: Valid
        EH->>M2: Send CHAT_MESSAGE
    and
        EH->>SM: Get connection for userId3
        SM-->>EH: Connection
        EH->>DB: Verify sessionId
        DB-->>EH: Valid
        EH->>M3: Send CHAT_MESSAGE
    and
        EH->>Sender: Send CHAT_MESSAGE (echo)
    end
    
    Note over M1,M3: All members see original message

    Note over Sender,M3: STEP 2: Provide and Broadcast TTT_MESSAGE
    Translator->>WS: TTT_MESSAGE (translation for messageId)
    WS->>EH: handleTranslationMessage()
    
    EH->>DB: Get sender's language
    DB-->>EH: senderLanguage
    
    EH->>MS: createOrUpdateTranslation()
    MS->>DB: INSERT/UPDATE message_translations
    DB-->>MS: translationId
    MS-->>EH: MessageTranslationDto
    
    EH->>EH: Build TTT_MESSAGE payload
    EH->>SM: Get room members
    SM-->>EH: Member list
    
    par Broadcast TTT_MESSAGE to all members
        EH->>M1: Send TTT_MESSAGE
    and
        EH->>M2: Send TTT_MESSAGE
    and
        EH->>M3: Send TTT_MESSAGE
    and
        EH->>Sender: Send TTT_MESSAGE
    and
        EH->>Translator: Send TTT_MESSAGE
    end
    
    Note over M1,M3: All members receive translation update<br/>UI shows translated text based on user's language
```

---

## 4. Translation Update Flow (Part of Message Flow)

### Translation Submission Detail

```mermaid
flowchart TD
    Start([User Clicks Translate]) --> GetLang[Get User's Language]
    GetLang --> EnterText[User Enters Translation]
    EnterText --> BuildPayload[Build TTT_MESSAGE]
    BuildPayload --> SendWS[Send via WebSocket]
    
    SendWS --> ServerReceive[Server Receives]
    ServerReceive --> ValidateRoom{User in Room?}
    
    ValidateRoom -->|No| SendError[Send ERROR]
    SendError --> End1([End])
    
    ValidateRoom -->|Yes| GetSenderLang[Get Original Sender's Language]
    GetSenderLang --> UpdateDB[Update/Create Translation Record]
    UpdateDB --> BuildResponse[Build Response Payload]
    BuildResponse --> GetMembers[Get Room Members]
    
    GetMembers --> BroadcastLoop[For Each Member]
    BroadcastLoop --> ValidateSession{Session Valid?}
    
    ValidateSession -->|Yes| SendMember[Send TTT_MESSAGE]
    ValidateSession -->|No| SkipMember[Skip Member]
    
    SendMember --> MoreMembers{More Members?}
    SkipMember --> MoreMembers
    
    MoreMembers -->|Yes| BroadcastLoop
    MoreMembers -->|No| AllReceive[All Clients Receive]
    
    AllReceive --> UpdateUI[Update UI with Translation]
    UpdateUI --> End2([Complete])
```

---

### Translation Data Flow

```mermaid
sequenceDiagram
    participant User as User Interface
    participant Client as WebSocket Client
    participant WS as ChatWebSocket
    participant EH as ChatEventHandler
    participant MS as MessageService
    participant DB as Database
    participant Others as Other Room Members

    User->>User: Select message to translate
    User->>User: Enter translation text
    User->>Client: Submit translation
    
    Client->>Client: Build TTT_MESSAGE payload
    Note over Client: {type: TTT_MESSAGE, messageId, data: {japaneseText: "..."}}
    
    Client->>WS: Send TTT_MESSAGE
    WS->>WS: Parse message
    WS->>EH: handleTranslationMessage()
    
    EH->>DB: Get sender's native language
    DB-->>EH: senderLanguage
    
    EH->>MS: createOrUpdateTranslation()
    MS->>DB: Check if translation exists
    
    alt Translation Exists
        MS->>DB: UPDATE message_translations
    else No Translation
        MS->>DB: INSERT message_translations
    end
    
    DB-->>MS: translationId
    MS-->>EH: MessageTranslationDto
    
    EH->>EH: Build broadcast payload
    Note over EH: Include only provided translations
    
    EH->>Others: Broadcast TTT_MESSAGE
    Note over Others: All room members receive update
    
    Others->>Others: Update message UI
    Note over Others: Show translation in user's language
```

---

## 5. Read Receipt Flow

### Message Seen Flow

```mermaid
flowchart TD
    Start([Message Enters Viewport]) --> GetSeq[Get Message roomSeq]
    GetSeq --> BuildPayload[Build MESSAGE_SEEN Payload]
    BuildPayload --> SendWS[Send via WebSocket]
    
    SendWS --> ServerReceive[Server Receives]
    ServerReceive --> ValidateRoom{User in Room?}
    
    ValidateRoom -->|No| SendError[Send ERROR]
    SendError --> End1([End])
    
    ValidateRoom -->|Yes| LoadOffset[Load room_read_offset]
    LoadOffset --> CompareSeq{newSeq > oldSeq?}
    
    CompareSeq -->|No| NoUpdate[No Update Needed]
    NoUpdate --> End2([End])
    
    CompareSeq -->|Yes| UpdateDB[Update last_read_seq]
    UpdateDB --> BuildResponse[Build READ_RECEIPT_UPDATED]
    BuildResponse --> GetMembers[Get Room Members]
    
    GetMembers --> BroadcastLoop[For Each Member]
    BroadcastLoop --> ValidateSession{Session Valid?}
    
    ValidateSession -->|Yes| SendMember[Send to Member]
    ValidateSession -->|No| SkipMember[Skip Member]
    
    SendMember --> MoreMembers{More Members?}
    SkipMember --> MoreMembers
    
    MoreMembers -->|Yes| BroadcastLoop
    MoreMembers -->|No| AllReceive[All Clients Receive]
    
    AllReceive --> UpdateUI[Update Read Indicators]
    UpdateUI --> End3([Complete])
```

---

### Read Receipt Sequence

```mermaid
sequenceDiagram
    participant User as User Browser
    participant Client as WebSocket Client
    participant WS as ChatWebSocket
    participant EH as ChatEventHandler
    participant RR as ReadReceiptService
    participant DB as Database
    participant Others as Other Room Members

    User->>User: Scroll to message
    Note over User: Message enters viewport
    
    User->>Client: Trigger seen event
    Client->>Client: Debounce (500ms)
    
    Client->>WS: MESSAGE_SEEN
    Note over Client,WS: {roomId, messageId, data: {roomSeq}}
    
    WS->>EH: handleMessageSeen()
    
    EH->>RR: updateLastReadSeq()
    RR->>DB: SELECT room_read_offset
    DB-->>RR: {oldSeq: 40}
    
    alt newSeq > oldSeq
        RR->>DB: UPDATE last_read_message_room_seq = 45
        DB-->>RR: Success
        RR-->>EH: {oldSeq: 40, newSeq: 45}
        
        EH->>EH: Build READ_RECEIPT_UPDATED
        EH->>Others: Broadcast to all room members
        
        Others->>Others: Update UI
        Note over Others: Show checkmarks/read indicators
    else newSeq <= oldSeq
        RR-->>EH: null (no update)
        Note over EH: Skip broadcast
    end
```

---

## 6. Error Handling Flow

### Error Processing Flow

```mermaid
flowchart TD
    Start([Error Occurs]) --> ErrorType{Error Type?}
    
    ErrorType -->|Auth Error| InvalidToken[Invalid/Expired Token]
    ErrorType -->|Session Error| SessionMismatch[Session ID Mismatch]
    ErrorType -->|Room Error| NotInRoom[Not in Room]
    ErrorType -->|Message Error| InvalidMessage[Invalid Message Format]
    ErrorType -->|Network Error| ConnectionFailed[Connection Failed]
    
    InvalidToken --> SendError1[Send ERROR Message]
    SendError1 --> CloseConn1[Close Connection]
    CloseConn1 --> End1([End])
    
    SessionMismatch --> SendError2[Send ERROR Message]
    SendError2 --> CloseConn2[Close Connection]
    CloseConn2 --> End2([End])
    
    NotInRoom --> SendError3[Send ERROR Message]
    SendError3 --> KeepOpen1[Keep Connection Open]
    KeepOpen1 --> End3([End])
    
    InvalidMessage --> SendError4[Send ERROR Message]
    SendError4 --> KeepOpen2[Keep Connection Open]
    KeepOpen2 --> End4([End])
    
    ConnectionFailed --> ClientRetry{Retry Possible?}
    ClientRetry -->|Yes| WaitDelay[Wait Delay]
    WaitDelay --> AttemptReconnect[Attempt Reconnect]
    AttemptReconnect --> CheckAttempts{Max Attempts?}
    CheckAttempts -->|No| ClientRetry
    CheckAttempts -->|Yes| GiveUp[Give Up]
    
    ClientRetry -->|No| GiveUp
    GiveUp --> End5([End])
    
    AttemptReconnect --> Success{Reconnected?}
    Success -->|Yes| Restored([Connection Restored])
    Success -->|No| ClientRetry
```

---

### Error Recovery Sequence

```mermaid
sequenceDiagram
    participant Client as Frontend Client
    participant WS as WebSocket Server
    participant Retry as Retry Logic

    Note over Client,WS: Normal operation
    Client->>WS: Send message
    WS-->>Client: Response
    
    Note over Client,WS: Connection drops
    WS--xClient: Connection lost
    
    Client->>Client: Detect disconnection
    Client->>Retry: Start retry logic
    
    loop Retry attempts (max 5)
        Retry->>Retry: Wait delay (3s)
        Retry->>WS: Attempt reconnect
        
        alt Reconnect Success
            WS-->>Retry: Connection established
            Retry->>Client: Connected
            Note over Client: Resume operations
        else Reconnect Failed
            WS--xRetry: Connection failed
            Retry->>Retry: Increment attempt
        end
    end
    
    alt Max Attempts Reached
        Retry->>Client: Give up
        Client->>Client: Show manual reconnect
    end
```

---

## 7. Component Interaction

### Backend Component Architecture

```mermaid
graph TB
    subgraph "WebSocket Layer"
        WS[ChatWebSocket]
        JWT[WebSocketJwtValidator]
    end
    
    subgraph "Session Management"
        SM[ChatRoomSessionManager]
    end
    
    subgraph "Business Logic"
        EH[ChatEventHandler]
    end
    
    subgraph "Services"
        MS[MessageService]
        RS[RoomService]
        RRS[ReadReceiptService]
        US[UserRepository]
    end
    
    subgraph "Database"
        DB[(PostgreSQL)]
    end
    
    WS -->|Validates tokens| JWT
    JWT -->|Queries session| US
    US -->|Reads/Writes| DB
    
    WS -->|Registers connections| SM
    WS -->|Delegates events| EH
    
    EH -->|Broadcasts messages| SM
    EH -->|Creates messages| MS
    EH -->|Gets rooms| RS
    EH -->|Updates receipts| RRS
    
    MS -->|Persists| DB
    RS -->|Queries| DB
    RRS -->|Updates| DB
    
    SM -->|Manages connections| WS
```

---

### Complete Message Flow Architecture

```mermaid
sequenceDiagram
    box Frontend
    participant UI as User Interface
    participant WSC as WebSocket Client
    end
    
    box Backend
    participant WS as ChatWebSocket
    participant SM as SessionManager
    participant EH as EventHandler
    participant MS as MessageService
    participant DB as Database
    end
    
    box Other Clients
    participant OC as Other Clients
    end
    
    UI->>WSC: User sends message
    WSC->>WS: CHAT_MESSAGE
    
    WS->>WS: Validate message type
    WS->>SM: Check user in room
    SM-->>WS: Confirmed
    
    WS->>EH: handleChatMessage()
    EH->>MS: createMessage()
    MS->>DB: INSERT message
    DB-->>MS: messageId, roomSeq
    MS-->>EH: MessageDto
    
    EH->>SM: getRoomMembers()
    SM-->>EH: Member list
    
    loop For each member
        EH->>SM: getClientConnection()
        SM-->>EH: Connection
        EH->>DB: Verify sessionId
        DB-->>EH: Valid
        EH->>OC: Send CHAT_MESSAGE
    end
    
    EH->>WSC: Send CHAT_MESSAGE
    WSC->>UI: Update UI
```

---

### Frontend State Management

```mermaid
stateDiagram-v2
    [*] --> Initializing
    
    Initializing --> Connecting: Connect with JWT
    Connecting --> Connected: Connection established
    Connecting --> ConnectionFailed: Connection failed
    
    ConnectionFailed --> Retrying: Retry logic
    Retrying --> Connecting: Attempt reconnect
    Retrying --> Disconnected: Max retries reached
    
    Connected --> Authenticating: Server validates JWT
    Authenticating --> Authenticated: Auth success
    Authenticating --> Disconnected: Auth failed
    
    Authenticated --> JoiningRooms: Auto-join rooms
    JoiningRooms --> Ready: Rooms joined
    
    Ready --> SendingMessage: User sends message
    SendingMessage --> Ready: Message sent
    
    Ready --> ReceivingMessage: Message received
    ReceivingMessage --> Ready: Message processed
    
    Ready --> SendingTranslation: User sends translation
    SendingTranslation --> Ready: Translation sent
    
    Ready --> ReceivingTranslation: Translation received
    ReceivingTranslation --> Ready: UI updated
    
    Ready --> SendingReceipt: Mark message seen
    SendingReceipt --> Ready: Receipt sent
    
    Ready --> ReceivingReceipt: Receipt received
    ReceivingReceipt --> Ready: UI updated
    
    Ready --> ErrorReceived: Error message
    ErrorReceived --> Ready: Error handled
    
    Ready --> Disconnecting: Close requested
    Disconnecting --> Disconnected: Cleanup complete
    
    Disconnected --> [*]
```

---

### Data Flow: Complete Picture

```mermaid
graph LR
    subgraph "Frontend"
        UI[User Interface]
        WSM[WebSocket Manager]
        MH[Message Handler]
        ST[State Management]
    end
    
    subgraph "Network"
        WSP[WebSocket Protocol]
    end
    
    subgraph "Backend"
        EP[ChatWebSocket Endpoint]
        SM[Session Manager]
        EH[Event Handler]
        SVC[Services]
    end
    
    subgraph "Storage"
        DB[(Database)]
        S3[(S3 Storage)]
    end
    
    UI -->|User actions| WSM
    WSM -->|JSON messages| WSP
    WSP -->|JSON messages| EP
    
    EP -->|Validate & route| SM
    SM -->|Manage sessions| EP
    
    EP -->|Handle events| EH
    EH -->|Business logic| SVC
    SVC -->|Persist data| DB
    SVC -->|Store images| S3
    
    SVC -->|Fetch data| DB
    S3 -->|Presigned URLs| SVC
    
    EH -->|Broadcast| SM
    SM -->|Send to clients| EP
    
    EP -->|JSON messages| WSP
    WSP -->|JSON messages| WSM
    WSM -->|Parse & route| MH
    MH -->|Update state| ST
    ST -->|Re-render| UI
```

---

## Usage

### Rendering These Diagrams

These diagrams use Mermaid syntax and can be rendered in:

1. **GitHub**: Automatically renders in markdown
2. **VS Code**: Use "Markdown Preview Mermaid Support" extension
3. **Online**: https://mermaid.live/
4. **Documentation Tools**: GitBook, Docusaurus, etc.

### Editing

To modify diagrams:
1. Copy the mermaid code block
2. Paste into https://mermaid.live/
3. Edit visually or in code
4. Copy back to this document

---

**Document Version:** 1.0  
**Last Updated:** December 10, 2025  
**Format:** Mermaid Diagrams

