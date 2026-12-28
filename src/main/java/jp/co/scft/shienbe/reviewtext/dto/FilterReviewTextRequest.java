package jp.co.scft.shienbe.reviewtext.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;

public record FilterReviewTextRequest(
        String displaySequence,  // "old_to_new", "new_to_old", "random"
        String group             // "memorized", "unmemorized", "all"
) {
    public FilterReviewTextRequest {
        // Validate displaySequence
        if (displaySequence == null || displaySequence.trim().isEmpty()) {
            throw new ValidationException("Display sequence cannot be empty");
        }
        if (!displaySequence.equals("old_to_new") && 
            !displaySequence.equals("new_to_old") && 
            !displaySequence.equals("random")) {
            throw new ValidationException("Invalid display sequence. Must be 'old_to_new', 'new_to_old', or 'random'");
        }

        // Validate group
        if (group == null || group.trim().isEmpty()) {
            throw new ValidationException("Group cannot be empty");
        }
        if (!group.equals("memorized") && 
            !group.equals("unmemorized") && 
            !group.equals("all")) {
            throw new ValidationException("Invalid group. Must be 'memorized', 'unmemorized', or 'all'");
        }
    }
}
