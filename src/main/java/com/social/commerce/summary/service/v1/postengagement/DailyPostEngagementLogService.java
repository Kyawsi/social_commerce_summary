package com.social.commerce.summary.service.v1.postengagement;

import com.social.commerce.backend.model.dto.kafka.PostEngagementKafkaDTO;
import com.social.commerce.summary.repository.postengagement.PostEngagementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DailyPostEngagementLogService {

    private final PostEngagementRepository engagementRepository;

    public void save(PostEngagementKafkaDTO dto) {
        engagementRepository.insertOrUpdateForDailyEngagement(
                dto.getPostId(),
                safe(dto.getTotalViews()),
                safe(dto.getLoveReactionCount()),
                safe(dto.getHahaReactionCount()),
                safe(dto.getSadReactionCount()),
                safe(dto.getAngryReactionCount()),
                safe(dto.getTotalReaction()),
                safe(dto.getTotalShares()),
                safe(dto.getTotalComments()),
                safe(dto.getTotalReachCounts()),
                dto.getCreatedOn(),
                dto.getPostType(),
                dto.getStatus());
    }

    private long safe(Long value) {
        return value != null ? value : 0;
    }
}
