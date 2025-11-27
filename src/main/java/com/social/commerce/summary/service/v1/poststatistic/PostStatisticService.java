package com.social.commerce.summary.service.v1.poststatistic;

import com.social.commerce.backend.model.dto.kafka.PostEngagementKafkaDTO;
import com.social.commerce.summary.repository.poststatistic.PostStatisticRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PostStatisticService {

    private final PostStatisticRepository postStaticRepository;


    public void save(PostEngagementKafkaDTO dto) {
        try {
            postStaticRepository.insertForPostStatistic(
                    dto.getPostId(),
                    safe(dto.getTotalViews()),
                    dto.getOwnerId(),
                    dto.getOwnerType(),
                    dto.getOwnerName(),
                    safe(dto.getPhotoCount()),
                    safe(dto.getVideoCount()),
                    aDouble(dto.getTotalSpentAmount()),
                    aDouble(dto.getTotalEarningAmount()),
                    safe(dto.getTotalReachCounts()),
                    dto.getCreatedOn(),
                    dto.getPostType(),
                    dto.getStatus());
        }catch (DataIntegrityViolationException e){

            postStaticRepository.updateForPostStatistic(
                    dto.getPostId(),
                    safe(dto.getTotalViews()),
                    safe(dto.getPhotoCount()),
                    safe(dto.getVideoCount()),
                    aDouble(dto.getTotalSpentAmount()),
                    aDouble(dto.getTotalEarningAmount()),
                    safe(dto.getTotalReachCounts()),
                    dto.getStatus(),
                    safe(dto.getTotalComments()),
                    safe(dto.getTotalShares()),
                    safe(dto.getTotalReaction())
            );
        }
    }

    private long safe(Long value) {
        return value != null ? value : 0;
    }

    private Double aDouble(Double value){
        return value != null ? value : 0;
    }
}
