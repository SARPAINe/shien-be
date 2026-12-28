package jp.co.scft.shienbe.room.service;

import jp.co.scft.shienbe.room.model.Room;
import jp.co.scft.shienbe.room.model.RoomInfo;

public interface RoomImageService {
    /**
     * Update room with presigned URL for avatar image if imageKey exists and presigned URL is expired/missing
     *
     * @param room The room to update
     * @return Updated room with presigned URL
     */
    Room updateRoomAvatarPresignedUrl(Room room);

    /**
     * Check if room's presigned URL needs refresh
     *
     * @param room The room to check
     * @return true if refresh is needed, false otherwise
     */
    boolean needsPresignedUrlRefresh(Room room);

    /**
     * Check if room info's presigned URL needs refresh
     *
     * @param roomInfo The room info to check
     * @return true if refresh is needed, false otherwise
     */
    boolean needsPresignedUrlRefresh(RoomInfo roomInfo);

    /**
     * Refresh presigned URL for room avatar
     *
     * @param roomInfo The room info to refresh
     * @return Updated room info with fresh presigned URL
     */
    RoomInfo refreshPresignedUrlForRoom(RoomInfo roomInfo);
}
