-- ===============================
-- Populate Room Read Offsets
-- ===============================
-- This migration populates room_read_offsets for all users with their joined rooms
-- Setting last_read_message_room_seq to the current last_room_seq of each room

INSERT INTO room_read_offsets (user_id, room_id, last_read_message_room_seq, last_read_at)
SELECT
    rm.user_id,
    rm.room_id,
    r.last_room_seq,
    CURRENT_TIMESTAMP(6)
FROM room_members rm
INNER JOIN rooms r ON rm.room_id = r.room_id
WHERE NOT EXISTS (
    SELECT 1
    FROM room_read_offsets rro
    WHERE rro.user_id = rm.user_id
    AND rro.room_id = rm.room_id
);

