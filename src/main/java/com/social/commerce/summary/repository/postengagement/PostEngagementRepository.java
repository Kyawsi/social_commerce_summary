package com.social.commerce.summary.repository.postengagement;

import com.social.commerce.summary.model.entity.postengagement.DailyPostEngagementLog;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import javax.transaction.Transactional;
import java.time.ZonedDateTime;

public interface PostEngagementRepository extends CrudRepository<DailyPostEngagementLog,Long> {

    @Modifying
    @Transactional
    @Query(value = """
             INSERT INTO daily_post_engagement_log (
                        post_id,
                        view_count,
                        love_reaction_count,
                        haha_reaction_count,
                        sad_reaction_count,
                        angry_reaction_count,
                        total_reaction,
                        share_count,
                        comment_count,
                        reach_count,
                        created_on,
                        updated_on,
                        type,
                        status,
                        recorded_at
                    )
                    VALUES (
                        :postId,
                        :views,
                        :love,
                        :haha,
                        :sad,
                        :angry,
                        :totalReaction,
                        :shares,
                        :comments,
                        :reach,
                        :createdOn,
                        NOW(),
                        :type,
                        :status,
                        CURDATE()
                    ) AS new
             ON DUPLICATE KEY UPDATE
                 daily_post_engagement_log.view_count =
                     daily_post_engagement_log.view_count + new.view_count,
                 daily_post_engagement_log.love_reaction_count =
                     daily_post_engagement_log.love_reaction_count + new.love_reaction_count,
                 daily_post_engagement_log.haha_reaction_count =
                     daily_post_engagement_log.haha_reaction_count + new.haha_reaction_count,
                 daily_post_engagement_log.sad_reaction_count =
                     daily_post_engagement_log.sad_reaction_count + new.sad_reaction_count,
                 daily_post_engagement_log.angry_reaction_count =
                     daily_post_engagement_log.angry_reaction_count + new.angry_reaction_count,
                 daily_post_engagement_log.share_count =
                     daily_post_engagement_log.share_count + new.share_count,
                 daily_post_engagement_log.comment_count =
                     daily_post_engagement_log.comment_count + new.comment_count,
                 daily_post_engagement_log.reach_count =
                     daily_post_engagement_log.reach_count + new.reach_count,
                 daily_post_engagement_log.total_reaction =
                     daily_post_engagement_log.total_reaction
                     + new.love_reaction_count
                     + new.haha_reaction_count
                     + new.sad_reaction_count
                     + new.angry_reaction_count,
                 daily_post_engagement_log.updated_on = NOW(),
                 daily_post_engagement_log.status = new.status
            """,nativeQuery = true)
    void insertOrUpdateForDailyEngagement(
            @Param("postId") Long postId,
            @Param("views") Long views,
            @Param("love") Long love,
            @Param("haha") Long haha,
            @Param("sad") Long sad,
            @Param("angry") Long angry,
            @Param("totalReaction") Long totalReaction,
            @Param("shares") Long shares,
            @Param("comments") Long comments,
            @Param("reach") Long reach,
            @Param("createdOn") ZonedDateTime createdOn,
            @Param("type") String type,
            @Param("status") Boolean status
    );

    
}
