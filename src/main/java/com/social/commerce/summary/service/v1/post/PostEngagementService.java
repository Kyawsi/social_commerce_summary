package com.social.commerce.summary.service.v1.post;

import com.social.commerce.backend.model.dto.kafka.PostEngagementKafkaDTO;
import com.social.commerce.summary.kafka.PostEngagementConsumer;
import com.social.commerce.summary.service.v1.postengagement.DailyPostEngagementLogService;
import com.social.commerce.summary.service.v1.poststatistic.PostStatisticService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class PostEngagementService {

    @Autowired
    DailyPostEngagementLogService postEngagementLogService;

    @Autowired
    PostStatisticService postStaticService;

    @Autowired
    PostEngagementConsumer consumer;

    @Scheduled(fixedDelay = 2000) // 2 seconds
    public void saveDailyPostEngagement() {

        if (consumer.getEngagementMap().isEmpty()) {
            return;
        }

        Map<Long, PostEngagementKafkaDTO> snapshot =
                new HashMap<>(consumer.getEngagementMap());

        consumer.getEngagementMap().clear();

        log.info("[FLUSH START] Flushing {} posts to DB", snapshot.size());

        snapshot.values().forEach(dto -> {
            try {
                postEngagementLogService.save(dto);
                postStaticService.save(dto);
            } catch (Exception e) {
                log.error("[FLUSH ERROR] postId={} dto={}", dto.getPostId(), dto, e);
            }
        });

        log.info("[FLUSH DONE] {} posts written to DB", snapshot.size());
    }
}
