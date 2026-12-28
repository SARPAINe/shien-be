package jp.co.scft.shienbe.reviewtext.mapper;

import jp.co.scft.shienbe.reviewtext.dto.ReviewStatsDto;
//import jp.co.scft.shienbe.reviewtext.dto.ReviewTextDetailDto;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextListDto;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextListResponse;
import jp.co.scft.shienbe.reviewtext.dto.ViewOriginalDto;
import jp.co.scft.shienbe.reviewtext.dto.ViewOriginalResponse;
import jp.co.scft.shienbe.reviewtext.model.ReviewText;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ReviewTextMapper {

    @Insert("""
        INSERT INTO review_texts (message_id, user_id, review_text, status)
        VALUES (#{messageId}, #{userId}, #{reviewText}, #{status})
    """)
    @Options(useGeneratedKeys = true, keyProperty = "reviewId", keyColumn = "review_id")
    void insert(ReviewText reviewText);

    @Select("""
        SELECT review_id, message_id, user_id, review_text, status, registered_at, updated_at
        FROM review_texts
        WHERE review_id = #{reviewId}
    """)
    ReviewText findById(Long reviewId);

    @Select("""
        SELECT COUNT(*) 
        FROM review_texts 
        WHERE user_id = #{userId}
    """)
    Long countByUserId(Long userId);

    @Select("""
        SELECT review_id, message_id, user_id, review_text, status, registered_at, updated_at
        FROM review_texts
        WHERE message_id = #{messageId} AND user_id = #{userId}
    """)
    ReviewText findByMessageIdAndUserId(Long messageId, Long userId);

    @Select("""
        SELECT 
            rt.review_id AS reviewId,
            rt.status AS status,
            rt.updated_at AS updatedAt,
            rt.review_text AS reviewText,
            m.sender_user_id AS messageSenderId,
            CONCAT(u.first_name, ' ', u.last_name) AS messageSenderName,
            r.room_name AS roomName,
            m.created_at AS messageCreatedAt,
            m.room_id AS roomId,
            m.room_seq AS roomSeq,
            m.message_id AS messageId,
            r.last_room_seq AS lastRoomSeq
        FROM review_texts rt
        INNER JOIN messages m ON rt.message_id = m.message_id
        INNER JOIN rooms r ON m.room_id = r.room_id
        INNER JOIN users u ON m.sender_user_id = u.user_id
        WHERE rt.user_id = #{userId}
        ORDER BY rt.updated_at DESC
        LIMIT #{limit} OFFSET #{offset}
    """)
    List<ReviewTextListDto> findByUserIdWithPagination(Long userId, int limit, int offset);

    @Select("""
        SELECT 
            rt.review_id AS reviewId,
            rt.status AS status,
            rt.updated_at AS updatedAt,
            rt.review_text AS reviewText,
            m.sender_user_id AS messageSenderId,
            CONCAT(u.first_name, ' ', u.last_name) AS messageSenderName,
            r.room_name AS roomName,
            m.created_at AS messageCreatedAt,
            m.room_id AS roomId,
            m.room_seq AS roomSeq,
            m.message_id AS messageId,
            r.last_room_seq AS lastRoomSeq
        FROM review_texts rt
        INNER JOIN messages m ON rt.message_id = m.message_id
        INNER JOIN rooms r ON m.room_id = r.room_id
        INNER JOIN users u ON m.sender_user_id = u.user_id
        WHERE rt.user_id = #{userId} AND rt.status = #{status}
        ORDER BY rt.updated_at ${sortOrder}
        LIMIT #{limit} OFFSET #{offset}
    """)
    List<ReviewTextListDto> findByUserIdAndStatusWithPagination(Long userId, String status, int limit, int offset, String sortOrder);

    @Update("""
        UPDATE review_texts
        SET status = #{status}, updated_at = (UTC_TIMESTAMP(6))
        WHERE review_id = #{reviewId}
    """)
    int updateStatus(Long reviewId, String status);

    @Select("""
        SELECT
            m.room_id AS roomId,
            m.room_seq AS roomSeq,
            m.message_id AS messageId,
            r.last_room_seq AS lastRoomSeq
        FROM review_texts rt
        INNER JOIN messages m ON rt.message_id = m.message_id
        INNER JOIN rooms r ON m.room_id = r.room_id
        WHERE rt.review_id = #{reviewId}
    """)
    ViewOriginalDto findOriginalMessageByReviewId(Long reviewId);

    @Select("""
        SELECT
            COUNT(*) AS totalReviews,
            SUM(CASE WHEN status = 'memorized' THEN 1 ELSE 0 END) AS memorizedCount,
            SUM(CASE WHEN status = 'unmemorized' THEN 1 ELSE 0 END) AS unmemorizedCount,
            MAX(updated_at) AS latestReviewDate
        FROM review_texts
        WHERE user_id = #{userId}
    """)
    ReviewStatsDto getStatsByUserId(Long userId);

    @Select("""
        SELECT review_id
        FROM review_texts
        WHERE user_id = #{userId} 
          AND review_id < #{currentReviewId}
        ORDER BY review_id DESC
        LIMIT 1
    """)
    Long findPreviousReviewId(Long userId, Long currentReviewId);

    @Select("""
        SELECT review_id
        FROM review_texts
        WHERE user_id = #{userId} 
          AND review_id > #{currentReviewId}
        ORDER BY review_id ASC
        LIMIT 1
    """)
    Long findNextReviewId(Long userId, Long currentReviewId);

    // Filter methods - old to new (ASC by review_id which correlates with registered_at)
    @Select("""
        SELECT review_id
        FROM review_texts
        WHERE user_id = #{userId}
        ORDER BY review_id ASC
    """)
    List<Long> findAllReviewIdsOldToNew(Long userId);

    @Select("""
        SELECT review_id
        FROM review_texts
        WHERE user_id = #{userId} AND status = #{status}
        ORDER BY review_id ASC
    """)
    List<Long> findReviewIdsByStatusOldToNew(Long userId, String status);

    // Filter methods - new to old (DESC by review_id)
    @Select("""
        SELECT review_id
        FROM review_texts
        WHERE user_id = #{userId}
        ORDER BY review_id DESC
    """)
    List<Long> findAllReviewIdsNewToOld(Long userId);

    @Select("""
        SELECT review_id
        FROM review_texts
        WHERE user_id = #{userId} AND status = #{status}
        ORDER BY review_id DESC
    """)
    List<Long> findReviewIdsByStatusNewToOld(Long userId, String status);

    // Filter methods - random (using RAND())
    @Select("""
        SELECT review_id
        FROM review_texts
        WHERE user_id = #{userId}
        ORDER BY RAND()
    """)
    List<Long> findAllReviewIdsRandom(Long userId);

    @Select("""
        SELECT review_id
        FROM review_texts
        WHERE user_id = #{userId} AND status = #{status}
        ORDER BY RAND()
    """)
    List<Long> findReviewIdsByStatusRandom(Long userId, String status);

    @Select("""
        <script>
        SELECT 
            rt.review_id AS reviewId,
            rt.status AS status,
            rt.updated_at AS updatedAt,
            rt.review_text AS reviewText,
            m.sender_user_id AS messageSenderId,
            CONCAT(u.first_name, ' ', u.last_name) AS messageSenderName,
            r.room_name AS roomName,
            m.created_at AS messageCreatedAt,
            m.room_id AS roomId,
            m.room_seq AS roomSeq,
            m.message_id AS messageId,
            r.last_room_seq AS lastRoomSeq
        FROM review_texts rt
        INNER JOIN messages m ON rt.message_id = m.message_id
        INNER JOIN rooms r ON m.room_id = r.room_id
        INNER JOIN users u ON m.sender_user_id = u.user_id
        WHERE rt.review_id IN
        <foreach item="id" collection="reviewIds" open="(" separator="," close=")">
            #{id}
        </foreach>
        ORDER BY FIELD(rt.review_id, 
        <foreach item="id" collection="reviewIds" separator=",">
            #{id}
        </foreach>
        )
        </script>
    """)
    List<ReviewTextListDto> findByReviewIds(@Param("reviewIds") List<Long> reviewIds);
}
