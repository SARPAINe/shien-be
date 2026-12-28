package jp.co.scft.shienbe.room.dto;

import jp.co.scft.shienbe.user.User;

public record RoomMemberResponse(
        Long userId,
        String firstName,
        String lastName,
        String fullName,
        String romanizedName,
        String avatarUrl
) {
    public static RoomMemberResponse from(User user) {
        return new RoomMemberResponse(
                user.getUserId(),
                user.getFirstName(),
                user.getLastName(),
                user.getFirstName() + " " + user.getLastName(),
                user.getRomanizedName(),
                user.getAvatarUrl()
        );
    }
}
