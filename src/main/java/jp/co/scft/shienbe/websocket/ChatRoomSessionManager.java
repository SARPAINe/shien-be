package jp.co.scft.shienbe.websocket;

import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages WebSocket sessions for multi-room chat
 * Each user has one global connection but can join multiple rooms
 * Enforces single active session per user using session ID
 */
@ApplicationScoped
public class ChatRoomSessionManager {
    
    @Inject
    Logger logger;
    
    // Map: userId -> ClientConnection (contains sessionId and WebSocketConnection)
    private final Map<String, ClientConnection> userConnections = new ConcurrentHashMap<>();

    // Map: roomId -> Set<userId>
    private final Map<String, Set<String>> roomMembers = new ConcurrentHashMap<>();
    
    // Map: userId -> Set<roomId> (rooms the user has joined)
    private final Map<String, Set<String>> userRooms = new ConcurrentHashMap<>();
    
    /**
     * Record to hold client connection with session ID
     */
    public record ClientConnection(String sessionId, WebSocketConnection socket) {}

    /**
     * Register a user's WebSocket connection with session ID
     */
    public void registerConnection(String userId, String sessionId, WebSocketConnection connection) {
        ClientConnection clientConnection = new ClientConnection(sessionId, connection);
        userConnections.put(userId, clientConnection);
        // Initialize user's room set if not present
        userRooms.putIfAbsent(userId, ConcurrentHashMap.newKeySet());
        logger.infof("User %s connected with session %s", userId, sessionId);
    }
    
    /**
     * Remove a user's WebSocket connection
     */
    public void removeConnection(String userId) {
        userConnections.remove(userId);
        // Remove user from all rooms
        Set<String> rooms = userRooms.remove(userId);
        if (rooms != null) {
            for (String roomId : rooms) {
                Set<String> members = roomMembers.get(roomId);
                if (members != null) {
                    members.remove(userId);
                    if (members.isEmpty()) {
                        roomMembers.remove(roomId);
                    }
                }
            }
        }
        logger.infof("User %s disconnected", userId);
    }
    
    /**
     * Add a user to a specific room
     */
    public boolean joinRoom(String userId, String roomId) {
        if (!userConnections.containsKey(userId)) {
            logger.warnf("User %s not connected", userId);
            return false;
        }
        
        roomMembers.computeIfAbsent(roomId, k -> ConcurrentHashMap.newKeySet()).add(userId);
        userRooms.get(userId).add(roomId);
        return true;
    }
    
    /**
     * Remove a user from a specific room
     */
    public boolean leaveRoom(String userId, String roomId) {
        Set<String> members = roomMembers.get(roomId);
        if (members != null) {
            members.remove(userId);
            if (members.isEmpty()) {
                roomMembers.remove(roomId);
            }
        }
        
        Set<String> rooms = userRooms.get(userId);
        if (rooms != null) {
            rooms.remove(roomId);
        }
        
//        logger.infof("User %s left room %s", userId, roomId);
        return true;
    }
    
    /**
     * Get all users in a specific room
     */
    public Set<String> getRoomMembers(String roomId) {
        return roomMembers.getOrDefault(roomId, Collections.emptySet());
    }
    
    /**
     * Get all rooms a user has joined
     */
    public Set<String> getUserRooms(String userId) {
        return userRooms.getOrDefault(userId, Collections.emptySet());
    }
    
    /**
     * Get a user's WebSocket connection (legacy method)
     */
    public Optional<WebSocketConnection> getConnection(String userId) {
        return Optional.ofNullable(userConnections.get(userId))
                .map(ClientConnection::socket);
    }

    /**
     * Get a user's client connection (with session ID)
     */
    public Optional<ClientConnection> getClientConnection(String userId) {
        return Optional.ofNullable(userConnections.get(userId));
    }

    /**
     * Check if a user is in a specific room
     */
    public boolean isUserInRoom(String userId, String roomId) {
        Set<String> members = roomMembers.get(roomId);
        return members != null && members.contains(userId);
    }
    
    /**
     * Get all active connections
     */
    public Collection<WebSocketConnection> getAllConnections() {
        return userConnections.values().stream()
                .map(ClientConnection::socket)
                .toList();
    }
    
    /**
     * Get count of users in a room
     */
    public int getRoomMemberCount(String roomId) {
        Set<String> members = roomMembers.get(roomId);
        return members != null ? members.size() : 0;
    }
    
    /**
     * Get all active room IDs
     */
    public Set<String> getAllRoomIds() {
        return roomMembers.keySet();
    }
}

