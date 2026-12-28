package jp.co.scft.shienbe.canned.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.canned.mapper.SystemCannedMapper;
import jp.co.scft.shienbe.canned.model.SystemCannedMessage;

import java.util.List;

@ApplicationScoped
public class SystemCannedRepository implements SystemCannedRepositoryInterface {

    @Inject
    SystemCannedMapper systemCannedMapper;

    @Override
    public List<SystemCannedMessage> findAll() {
        return systemCannedMapper.findAll();
    }

    @Override
    public SystemCannedMessage findById(Long cannedId) {
        return systemCannedMapper.findById(cannedId);
    }
}
