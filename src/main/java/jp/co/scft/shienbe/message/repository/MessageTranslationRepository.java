package jp.co.scft.shienbe.message.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.message.mapper.MessageTranslationMapper;
import jp.co.scft.shienbe.message.model.MessageTranslation;

@ApplicationScoped
public class MessageTranslationRepository implements MessageTranslationRepositoryInterface {

    @Inject
    MessageTranslationMapper messageTranslationMapper;

    @Override
    public Long create(MessageTranslation messageTranslation) {
        messageTranslationMapper.insert(messageTranslation);
        return messageTranslation.getTranslationId();
    }

    @Override
    public MessageTranslation findByMessageId(Long messageId) {
        return messageTranslationMapper.findByMessageId(messageId);
    }

    @Override
    public int deleteByMessageId(Long messageId) {
        return messageTranslationMapper.deleteByMessageId(messageId);
    }

    @Override
    public Long upsert(MessageTranslation messageTranslation) {
        messageTranslationMapper.upsert(messageTranslation);
        return messageTranslation.getTranslationId();
    }
}
