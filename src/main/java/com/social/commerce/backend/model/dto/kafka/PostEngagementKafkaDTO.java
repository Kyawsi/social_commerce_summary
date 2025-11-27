package com.social.commerce.backend.model.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.ZonedDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostEngagementKafkaDTO implements Serializable {

    // Post information
    private Long postId;
    private String postType;
    private String engagementType;
    private String ownerName;
    private Long ownerId;
    private String ownerType;
    private String userGuid;
    private String pageGuid;

    private String reactionName;

    // Counts
    private Long photoCount;
    private Long videoCount;

    private Long totalViews;
    private Long totalLikes;
    private Long totalComments;
    private Long totalShares;
    private Long totalReachCounts;
    private Double totalSpentAmount;
    private Double totalEarningAmount;


    private Long reactionDelta;
    private Long commentDelta;
    private Long viewDelta;
    private Long shareDelta;

    // Engagement log counts
    private Long loveReactionCount;
    private Long hahaReactionCount;
    private Long angryReactionCount;
    private Long sadReactionCount;
    private Long totalReaction;

    // Timestamps
    private ZonedDateTime createdOn;

    // Status
    private Boolean status;
}
