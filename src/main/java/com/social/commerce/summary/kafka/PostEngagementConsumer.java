package com.social.commerce.summary.kafka;

import com.social.commerce.backend.model.dto.kafka.PostEngagementKafkaDTO;
import com.social.commerce.summary.common.enumeration.EngagementAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

@Service
@Component
public class PostEngagementConsumer {

    private static final Logger log = LoggerFactory.getLogger(PostEngagementConsumer.class);

    //    use concurrentHashMap for collection
    private final ConcurrentHashMap<Long, PostEngagementKafkaDTO> engagementMap = new ConcurrentHashMap<>();

    //    post create and post engagement consumer

    @KafkaListener(topics = "devsocial-commerce-post-create", groupId = "devmy-day-group")
    public void listen(PostEngagementKafkaDTO dto) {

        initCache(dto);

        if (hasNoEngagementDelta(dto)) return;

        EngagementAction action = EngagementAction.from(dto.getEngagementType());

        if (action == null) {
            log.warn("[UNKNOWN ENGAGEMENT TYPE] postId={}, type={}", dto.getPostId(), dto.getEngagementType());
            return;
        }

        switch (action) {
            case REACTION -> handleReaction(dto);
            case COMMENT -> handleComment(dto);
            case VIEW -> handleView(dto);
            case SHARE -> handleShare(dto);
        }

    }

    private void initCache(PostEngagementKafkaDTO dto) {
        Long postId = dto.getPostId();

        engagementMap.computeIfAbsent(postId, id -> {
            log.info("[CACHE INIT] Social Post cached | postId={}, ownerId={}, ownerType={}, type={}, photos={}, videos={}",
                    postId,
                    dto.getOwnerId(),
                    dto.getOwnerType(),
                    dto.getPostType(),
                    dto.getPhotoCount(),
                    dto.getVideoCount());
            return dto;
        });
    }


    private boolean hasNoEngagementDelta(PostEngagementKafkaDTO dto) {
        boolean noDelta = dto.getReactionDelta() == null
                && dto.getCommentDelta() == null
                && dto.getViewDelta() == null
                && dto.getShareDelta() == null;

        if (noDelta) {
            log.info("[NO ENGAGEMENT DELTA] postId={}, dto={}", dto.getPostId(), dto);
        }

        return noDelta;
    }


//    reaction update

    private void handleReaction(PostEngagementKafkaDTO dto) {

        Long delta = dto.getReactionDelta();

        if (delta == null || delta == 0) {
            log.warn("[REACTION EVENT IGNORED] postId={} | delta={} (null or zero)",
                    dto.getPostId(), delta);
            return;
        }

        log.info("[REACTION EVENT] postId={} | reaction={} | delta={}",
                dto.getPostId(),
                dto.getReactionName(),
                delta);

        updateReaction(dto.getPostId(), dto.getReactionName(), delta);
    }

    public void updateReaction(Long postId, String reactionName, long delta) {
        engagementMap.compute(postId, (key, dto) -> {
            if (dto == null) {
                log.warn("[CACHE MISS] Cannot update reaction. Post not cached: {}", postId);
                return null;
            }

            if (reactionName == null) {
                log.warn("[REACTION NAME NULL] postId={}", postId);
                return dto;
            }

            String reaction = reactionName.toLowerCase();

            BiConsumer<PostEngagementKafkaDTO, Long> updater = REACTION_UPDATERS.get(reaction);

            if (updater == null) {
                log.warn("[UNKNOWN REACTION TYPE] postId={}, reaction={}", postId, reaction);
                return dto;
            }

            updater.accept(dto, delta);

            long total = safe(dto.getLoveReactionCount())
                    + safe(dto.getHahaReactionCount())
                    + safe(dto.getAngryReactionCount())
                    + safe(dto.getSadReactionCount());

            dto.setTotalReaction(total);
            dto.setTotalLikes(safe(dto.getLoveReactionCount()));

            log.info("[REACTION UPDATE DONE] postId={}, totalLikes={}, totalReactions={}",
                    postId, dto.getTotalLikes(), dto.getTotalReaction());

            return dto;
        });

    }

    //    Use BiConsumer instead of switch case research from gpt
    private static final Map<String, BiConsumer<PostEngagementKafkaDTO, Long>> REACTION_UPDATERS = Map.of(
            "love", (dto, delta) -> dto.setLoveReactionCount(safe(dto.getLoveReactionCount()) + delta),
            "haha", (dto, delta) -> dto.setHahaReactionCount(safe(dto.getHahaReactionCount()) + delta),
            "angry", (dto, delta) -> dto.setAngryReactionCount(safe(dto.getAngryReactionCount()) + delta),
            "sad", (dto, delta) -> dto.setSadReactionCount(safe(dto.getSadReactionCount()) + delta)
    );

    //comment

    private void handleComment(PostEngagementKafkaDTO dto) {

        Long delta = dto.getCommentDelta();

        if (delta == null || delta == 0) {
            log.warn("[COMMENT EVENT IGNORED] postId={} | delta={} (null or zero)",
                    dto.getPostId(), delta);
            return;
        }

        log.info("[COMMENT EVENT] postId={} | delta={}",
                dto.getPostId(),
                delta);

        updateComment(dto.getPostId(), delta);
    }


    public void updateComment(Long postId, long delta) {

        engagementMap.compute(postId, (key, dto) -> {

            if (dto == null) {
                log.warn("[CACHE MISS] Cannot update comment. Post not cached: {}", postId);
                return null;
            }

            long newCount = safe(dto.getTotalComments()) + delta;

            dto.setTotalComments(newCount);


            log.info("[COMMENT UPDATE DONE] postId={}, comments={}",
                    postId, dto.getTotalComments());

            return dto;
        });
    }

//    View

    private void handleView(PostEngagementKafkaDTO dto) {

        Long delta = dto.getViewDelta();

        if (delta == null || delta == 0) {
            log.warn("[VIEW EVENT IGNORED] postId={} | delta={}", dto.getPostId(), delta);
            return;
        }

        log.info("[VIEW EVENT] postId={} | delta={}", dto.getPostId(), delta);

        updateView(dto.getPostId(), delta);
    }


    public void updateView(Long postId, long delta) {
        engagementMap.compute(postId, (key, dto) -> {
            if (dto == null) {
                log.warn("[CACHE MISS] Cannot update view. Post not cached: {}", postId);
                return null;
            }

            long newCount = safe(dto.getTotalViews()) + delta;
            dto.setTotalViews(newCount);

            log.info("[VIEW UPDATE DONE] postId={}, totalViews={}", postId, dto.getTotalViews());
            return dto;
        });
    }

//    share

    private void handleShare(PostEngagementKafkaDTO dto) {

        Long delta = dto.getShareDelta();

        if (delta == null || delta == 0) {
            log.warn("[SHARE EVENT IGNORED] postId={} | delta={}", dto.getPostId(), delta);
            return;
        }

        log.info("[SHARE EVENT] postId={} | delta={}", dto.getPostId(), delta);

        updateShare(dto.getPostId(), delta);
    }

    public void updateShare(Long postId, long delta) {
        engagementMap.compute(postId, (key, dto) -> {
            if (dto == null) {
                log.warn("[CACHE MISS] Cannot update share. Post not cached: {}", postId);
                return null;
            }

            long newCount = safe(dto.getTotalShares()) + delta;
            dto.setTotalShares(newCount);

            log.info(
                    "[SHARE UPDATE DONE] postId={}, ownerId={}, ownerType={}, totalShares={}, type={}, userGuid={}, pageGuid={}",
                    postId,
                    dto.getOwnerId(),
                    dto.getOwnerType(),
                    dto.getTotalShares(),
                    dto.getPostType(),
                    dto.getUserGuid(),
                    dto.getPageGuid()
            );
            return dto;
        });
    }

    //    helper method
    private static long safe(Long v) {
        return v == null ? 0 : v;
    }

    public ConcurrentHashMap<Long, PostEngagementKafkaDTO> getEngagementMap() {
        return engagementMap;
    }

}
