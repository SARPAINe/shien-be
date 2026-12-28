package jp.co.scft.shienbe.message.repository;

import jp.co.scft.shienbe.message.model.MessageTranslation;

public interface MessageTranslationRepositoryInterface {

    /**
     * Insert a new message translation
     * @param messageTranslation MessageTranslation to insert
     * @return Generated translation ID
     */
    Long create(MessageTranslation messageTranslation);

    /**
     * Find a message translation by message ID
     * @param messageId Message ID
     * @return MessageTranslation or null if not found
     */
    MessageTranslation findByMessageId(Long messageId);

    /**
     * Delete a message translation by message ID
     * @param messageId Message ID
     * @return Number of rows affected
     */
    int deleteByMessageId(Long messageId);

    /**
     * Insert or update a message translation (upsert)
     * Only updates the fields that are not null in the translation object
     * @param messageTranslation MessageTranslation to insert or update
     * @return Generated or existing translation ID
     */
    Long upsert(MessageTranslation messageTranslation);
}