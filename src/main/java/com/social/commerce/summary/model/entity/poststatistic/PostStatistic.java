package com.social.commerce.summary.model.entity.poststatistic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.ZonedDateTime;

@Entity
@Table(name = "post_statistic")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostStatistic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "post_id",nullable = false)
    private Long postId;

    @Column(name = "owner_id",nullable = false)
    private Long ownerId;

    @Column(name = "owner_type",nullable = false)
    private String ownerType;

    @Column(name = "owner_name",nullable = false)
    private String ownerName;

    @Column(name = "photos_count")
    private Long photoCount;

    @Column(name = "videos_count")
    private Long videoCount;

    @Column(name = "total_views")
    private Long totalView;

    @Column(name = "total_reactions")
    private Long totalReaction;

    @Column(name = "total_shares")
    private Long totalShare;

    @Column(name = "total_comments")
    private Long totalComment;

    @Column(name = "total_reachs")
    private Long reachCount;

    @Column(name = "total_spent_amount")
    private Double totalSpentAmount;

    @Column(name = "total_earning")
    private Double totalEarning;

    @Column(name = "created_on")
    private ZonedDateTime createdOn;

    @Column(name = "type")
    private String type;

    @Column(name = "status", columnDefinition = "TINYINT")
    private Boolean status;
}
