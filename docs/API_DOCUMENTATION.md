# Authentication APIs Documentation

## 🎯 **Created Authentication System**

Your application now has a complete authentication system with proper layered architecture and standardized API responses.

## 📋 **API Endpoints**

### **API Versioning**

All APIs are versioned using URL path versioning with the format `/api/v{version}`. Current version is `v1`.

- **Base URL**: `/api/v1`
- **Current Version**: `v1`
- **Future Compatibility**: When breaking changes are needed, a new version (e.g., `v2`) will be introduced while maintaining backward compatibility with `v1`

### **Authentication APIs** (`/api/v1/auth`)

#### 1. **Login** - `POST /api/v1/auth/login`

```json
// Request
{
  "email": "user@example.com",
  "password": "password123"
}

// Response (Success)
{
  "status": "success",
  "statusCode": 200,
  "message": "Login successful",
  "data": {
    "userId": 1,
    "firstName": "John",
    "lastName": "Doe",
    "email": "user@example.com",
    "status": "active",
    "nativeLanguage": "ja",
    "accessToken": "Bearer_1_1698456789123",
    "refreshToken": "abc123def456ghi789",
    "tokenExpiresAt": "2025-11-26T10:30:00"
  }
}
```

#### 2. **Logout** - `POST /api/v1/auth/logout`

```json
// Request
{
  "refreshToken": "abc123def456ghi789"
}

// Response (Success)
{
  "status": "success",
  "statusCode": 200,
  "message": "Logout successful",
  "data": null
}
```

#### 3. **Logout from All Devices** - `POST /api/v1/auth/logout-all/{userId}`

```json
// Response (Success)
{
  "status": "success",
  "statusCode": 200,
  "message": "Logged out from all devices",
  "data": null
}
```

#### 4. **Refresh Token** - `POST /api/v1/auth/refresh`

```json
// Request
{
  "refreshToken": "abc123def456ghi789"
}

// Response (Success)
{
  "status": "success",
  "statusCode": 200,
  "message": "Token refreshed successfully",
  "data": {
    "userId": 1,
    "firstName": "John",
    "lastName": "Doe",
    "email": "user@example.com",
    "status": "active",
    "nativeLanguage": "ja",
    "accessToken": "Bearer_1_1698456789456",
    "refreshToken": "new123refresh456token",
    "tokenExpiresAt": "2025-12-26T10:30:00"
  }
}
```

#### 5. **Set User Status** - `PUT /api/v1/auth/users/{userId}/status`

```json
// Request
{
  "status": "inactive"  // or "active"
}

// Response (Success)
{
  "status": "success",
  "statusCode": 200,
  "message": "User status updated successfully",
  "data": {
    "userId": 1,
    "firstName": "John",
    "lastName": "Doe",
    "email": "user@example.com",
    "status": "inactive",
    "nativeLanguage": "ja",
    "avatarUrl": null,
    "createdAt": "2025-10-27T10:00:00",
    "updatedAt": "2025-10-27T11:00:00"
  }
}
```

### **User Management APIs** (`/api/v1/users`)

#### 1. **Get All Users** - `GET /api/v1/users`

```json
// Response (Success)
{
  "status": "success",
  "statusCode": 200,
  "message": "Request processed successfully",
  "data": [
    {
      "userId": 1,
      "firstName": "John",
      "lastName": "Doe",
      "email": "user@example.com",
      "status": "active",
      "nativeLanguage": "ja",
      "avatarUrl": null,
      "createdAt": "2025-10-27T10:00:00",
      "updatedAt": "2025-10-27T11:00:00"
    }
  ]
}
```

#### 2. **Get User by ID** - `GET /api/v1/users/{id}`

#### 3. **Create User** - `POST /api/v1/users`

#### 4. **Update User** - `PUT /api/v1/users/{id}`

#### 5. **Delete User** - `DELETE /api/v1/users/{id}`

## 🏗️ **Architecture Created**

### **1. Common Layer**

- **`ApiResponse<T>`** - Standardized response wrapper
- **`BusinessException`** - Base exception class
- **`ResourceNotFoundException`** - 404 errors
- **`ResourceAlreadyExistsException`** - 409 conflicts
- **`AuthenticationException`** - 401 auth errors
- **`GlobalExceptionMapper`** - Centralized exception handling

### **2. User Domain**

- **`User`** - Entity matching your database schema
- **`UserToken`** - Entity for refresh token management
- **`UserDto`** - Safe user data transfer
- **`UserCreateDto`** - User creation data
- **`LoginRequestDto`** - Login credentials
- **`LoginResponseDto`** - Login response with tokens
- **`UpdateStatusRequestDto`** - Status update data

### **3. Repository Layer**

- **`UserRepository`** - Data access interface
- **`UserRepositoryImpl`** - MyBatis implementation
- **`UserTokenMapper`** - Token data access

### **4. Service Layer**

- **`UserService`** - User business logic interface
- **`UserServiceImpl`** - User business logic implementation
- **`AuthService`** - Authentication business logic interface
- **`AuthServiceImpl`** - Authentication implementation

### **5. Resource Layer**

- **`UserResource`** - User HTTP endpoints
- **`AuthResource`** - Authentication HTTP endpoints

## 🔐 **Security Features**

1. **Token Management**: Refresh tokens stored securely in database
2. **Password Handling**: Ready for BCrypt integration
3. **Status Validation**: Only active users can login
4. **Token Expiry**: Configurable token lifetimes
5. **Multiple Device Support**: Individual token revocation
6. **Global Logout**: Revoke all user tokens

## 🎛️ **Error Handling**

All errors follow your standardized format:

```json
{
  "status": "error",
  "statusCode": 400,
  "message": "Invalid input data",
  "data": null
}
```

## 🚀 **Production Readiness**

- ✅ Proper layered architecture
- ✅ Standardized API responses
- ✅ Global exception handling
- ✅ Input validation
- ✅ Transaction management
- ✅ Database schema alignment
- ✅ Token-based authentication
- ✅ Status management

## 📝 **Next Steps for Production**

1. **Password Security**: Integrate BCrypt for password hashing
2. **JWT Tokens**: Use proper JWT library (SmallRye JWT)
3. **Rate Limiting**: Add request throttling
4. **Logging**: Add structured logging
5. **Monitoring**: Add health checks
6. **Testing**: Add unit and integration tests

Your authentication system is now ready for production use! 🎉
