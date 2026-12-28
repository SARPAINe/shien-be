package jp.co.scft.shienbe.message.dto;

import jp.co.scft.shienbe.message.model.MemberLastReadMessageSeq;

public record RoomMemberReadStatusResponse(
        Long userId,
        String fullName,
        String avatarUrl,
        Boolean isRead
) {

    public static RoomMemberReadStatusResponse from(MemberLastReadMessageSeq member, Long messageRoomSeq) {
        return new RoomMemberReadStatusResponse(
                member.getUserId(),
                member.getFullName(),
                member.getAvatarUrl(),
                member.getLastReadMessageRoomSeq() >= messageRoomSeq
        );
    }
}
