UPDATE messages m
JOIN users u ON m.sender_user_id = u.user_id
SET m.deleted_text = CONCAT(u.first_name, ' ', u.last_name, ' がメッセージを削除しました')
WHERE m.is_deleted = 1;

