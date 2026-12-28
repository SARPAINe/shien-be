package jp.co.scft.shienbe.canned.repository;

import jp.co.scft.shienbe.canned.model.SystemCannedMessage;

import java.util.List;

public interface SystemCannedRepositoryInterface {
    List<SystemCannedMessage> findAll();
    SystemCannedMessage findById(Long cannedId);
}
