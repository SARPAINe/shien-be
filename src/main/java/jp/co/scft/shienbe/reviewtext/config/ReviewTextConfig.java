package jp.co.scft.shienbe.reviewtext.config;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class ReviewTextConfig {

    @ConfigProperty(name = "review.text.default-limit")
    Integer defaultLimit;

    @ConfigProperty(name = "review.text.memorized-or-unmemorized-limit")
    Integer memorizedOrUnmemorizedLimit;

    @ConfigProperty(name = "review.text.default-offset")
    Integer defaultOffset;

    @ConfigProperty(name = "review.text.max-limit")
    Integer maxLimit;

    @ConfigProperty(name = "review.text.max-user-limit")
    Integer maxUserLimit;

    @ConfigProperty(name = "room.message.history.limit")
    Integer roomMessageHistoryLimit;

    public Integer getDefaultLimit() {
        return defaultLimit;
    }

    public Integer getMemorizedOrUnmemorizedLimit() {
        return memorizedOrUnmemorizedLimit;
    }

    public Integer getDefaultOffset() {
        return defaultOffset;
    }

    public Integer getMaxLimit() {
        return maxLimit;
    }

    public Integer getMaxUserLimit() {
        return maxUserLimit;
    }

    public Integer getRoomMessageHistoryLimit() {
        return roomMessageHistoryLimit;
    }
}
