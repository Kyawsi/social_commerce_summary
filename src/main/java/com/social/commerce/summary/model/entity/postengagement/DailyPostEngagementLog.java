package com.social.commerce.summary.model.entity.postengagement;

import lombok.*;

import javax.persistence.*;
import java.time.ZonedDateTime;
import java.util.Date;

@Entity
@Table(name = "daily_post_engagement_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailyPostEngagementLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "post_id",nullable = false)
    private Long postId;

    @Column(name = "view_count")
    private Long viewCount;

    @Column(name = "love_reaction_count")
    private Long loveReactionCount;

    @Column(name = "haha_reaction_count")
    private Long hahaReactionCount;

    @Column(name = "sad_reaction_count")
    private Long sadReactionCount;

    @Column(name = "angry_reaction_count")
    private Long angryReactionCount;

    @Column(name = "total_reaction")
    private Long totalReaction;

    @Column(name = "share_count")
    private Long shareCount;

    @Column(name = "comment_count")
    private Long commentCount;

    @Column(name = "reach_count")
    private Long reachCount;

    @Column(name = "created_on")
    private ZonedDateTime createdOn;

    @Column(name = "updated_on")
    private ZonedDateTime updatedOn;

    @Column(name = "type")
    private String type;

    @Column(name = "status", columnDefinition = "TINYINT")
    private Boolean status;

    @Column(name = "recorded_at")
    private Date recordedAt;
}
