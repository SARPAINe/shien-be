package jp.co.scft.shienbe.room.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jp.co.scft.shienbe.room.model.Room;
import jp.co.scft.shienbe.room.model.RoomInfo;
import jp.co.scft.shienbe.room.repository.RoomRepositoryInterface;
import jp.co.scft.shienbe.s3.config.S3Config;
import jp.co.scft.shienbe.s3.service.S3Service;
import org.jboss.logging.Logger;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@ApplicationScoped
public class RoomImageServiceImpl implements RoomImageService {

    private static final Logger LOG = Logger.getLogger(RoomImageServiceImpl.class);

    @Inject
    RoomRepositoryInterface roomRepository;

    @Inject
    S3Service s3Service;

    @Inject
    S3Config s3Config;

    @Override
    public Room updateRoomAvatarPresignedUrl(Room room) {
        if (room == null || room.getImageKey() == null || room.getImageKey().trim().isEmpty()) {
            return room;
        }

        // Check if presigned URL is expired or missing
        boolean needsUpdate = room.getPresignedUrl() == null ||
                room.getPresignedUrlExpiresAt() == null ||
                room.getPresignedUrlExpiresAt().isBefore(LocalDateTime.ofInstant(Instant.now(), ZoneOffset.UTC));

        if (needsUpdate) {
            try {
                String presignedUrl = s3Service.generatePresignedUrl(room.getImageKey());
                room.setPresignedUrl(presignedUrl);
                
                // Set expiration time
                Integer expirationMinutes = s3Config.getPresignedUrlExpirationMinutes();
                LocalDateTime expiresAt = LocalDateTime.ofInstant(Instant.now(), ZoneOffset.UTC).plusMinutes(expirationMinutes);
                room.setPresignedUrlExpiresAt(expiresAt);

                // Update in database
                roomRepository.updateRoom(room);

                LOG.infof("Updated presigned URL for room %d", room.getRoomId());
            } catch (Exception e) {
                LOG.errorf(e, "Failed to generate presigned URL for room %d", room.getRoomId());
            }
        }

        return room;
    }

    @Override
    public boolean needsPresignedUrlRefresh(Room room) {
        if (room == null || room.getImageKey() == null || room.getImageKey().trim().isEmpty()) {
            return false;
        }

        // If presigned URL expiry is null, it needs refresh
        if (room.getPresignedUrlExpiresAt() == null) {
            return true;
        }

        // Refresh before expiry (buffer time from config)
        Integer bufferMinutes = s3Config.getPresignedUrlRefreshBufferMinutes();
        LocalDateTime refreshThreshold = LocalDateTime.ofInstant(Instant.now(), ZoneOffset.UTC).plusMinutes(bufferMinutes);
        
        // If the URL expires within the buffer time (or already expired), refresh it
        return room.getPresignedUrlExpiresAt().isBefore(refreshThreshold);
    }

    @Override
    public boolean needsPresignedUrlRefresh(RoomInfo roomInfo) {
        if (roomInfo == null || roomInfo.getPresignedUrl() == null || roomInfo.getPresignedUrl().trim().isEmpty()) {
            return false;
        }

        // If presigned URL expiry is null, it needs refresh
        if (roomInfo.getPresignedUrlExpiresAt() == null) {
            return true;
        }

        // Refresh before expiry (buffer time from config)
        Integer bufferMinutes = s3Config.getPresignedUrlRefreshBufferMinutes();
        LocalDateTime refreshThreshold = LocalDateTime.ofInstant(Instant.now(), ZoneOffset.UTC).plusMinutes(bufferMinutes);
        // If the URL expires within the buffer time (or already expired), refresh it
        return roomInfo.getPresignedUrlExpiresAt().isBefore(refreshThreshold);
    }

    @Override
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public RoomInfo refreshPresignedUrlForRoom(RoomInfo roomInfo) {
        if (roomInfo == null || roomInfo.getRoomId() == null) {
            return roomInfo;
        }

        try {
            // Fetch the full Room entity
            Room room = roomRepository.findById(roomInfo.getRoomId());
            if (room != null && room.getImageKey() != null && !room.getImageKey().trim().isEmpty()) {
                // Check if refresh is actually needed
                if (needsPresignedUrlRefresh(room)) {
                    // Generate new presigned URL
                    Integer expirationMinutes = s3Config.getPresignedUrlExpirationMinutes();
                    String presignedUrl = s3Service.generatePresignedUrl(room.getImageKey());
                    LocalDateTime expiresAt = LocalDateTime.ofInstant(Instant.now(), ZoneOffset.UTC).plusMinutes(expirationMinutes);

                    // Update room entity
                    room.setPresignedUrl(presignedUrl);
                    room.setPresignedUrlExpiresAt(expiresAt);

                    // Update in database
                    roomRepository.updateRoom(room);

                    // Update the RoomInfo object with refreshed URL and expiration
                    roomInfo.setPresignedUrl(presignedUrl);
                    roomInfo.setPresignedUrlExpiresAt(expiresAt);

                    LOG.infof("Refreshed presigned URL for room: roomId=%d", room.getRoomId());
                }
            }
        } catch (Exception e) {
            LOG.errorf(e, "Failed to refresh presigned URL for room: roomId=%d", roomInfo.getRoomId());
        }
        return roomInfo;
    }
}
