package com.social.commerce.summary.repository.poststatistic;
import com.social.commerce.summary.model.entity.poststatistic.PostStatistic;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import javax.transaction.Transactional;
import java.time.ZonedDateTime;

public interface PostStatisticRepository extends CrudRepository<PostStatistic,Long> {

    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO post_statistic (
                post_id,
                owner_id,
                owner_type,
                owner_name,
                photos_count,
                videos_count,
                total_views,
                total_comments,
                total_shares,
                total_reactions,
                total_spent_amount,
                total_reachs,
                total_earning,
                created_on,
                status,
                type
            )
            SELECT
                p.post_id,
                :ownerId,
                :ownerType,
                :ownerName,
                :photo,
                :video,
                :views,
                COALESCE(pc.comment_count,0),
                COALESCE(ps.share_count,0),
                COALESCE(pr.reaction_count,0),
                :spent,
                :reach,
                :earning,
                :createdOn,
                :status,
                :type
            FROM (SELECT :postId AS post_id) AS p
            LEFT JOIN (
                SELECT
                    pc.post_id,
                    COUNT(DISTINCT pc.id)
                    + COUNT(DISTINCT pr.id)
                    + COUNT(DISTINCT pr1.id) AS comment_count
                FROM post_comment pc
                LEFT JOIN post_reply pr ON pr.post_comment_id = pc.id AND pr.status = TRUE
            	LEFT JOIN post_reply pr1 ON pr.id = pr1.parent AND pr1.status = TRUE
                WHERE pc.deletable = TRUE
                GROUP BY pc.post_id
            ) AS pc ON pc.post_id = p.post_id
            LEFT JOIN (
                SELECT p.share_post_id, COUNT(p.id) AS share_count
                FROM post p
                WHERE p.status = true
                GROUP BY p.share_post_id
            ) AS ps ON ps.share_post_id = p.post_id
            LEFT JOIN (
                SELECT pr.post_id, COUNT(pr.id) AS reaction_count
                FROM post_reaction pr
                WHERE pr.status = true
                GROUP BY pr.post_id
            ) AS pr ON pr.post_id = p.post_id
            
            """,nativeQuery = true)
    void insertForPostStatistic(
            @Param("postId") Long postId,
            @Param("views") Long views,
            @Param("ownerId") Long ownerId,
            @Param("ownerType") String ownerType,
            @Param("ownerName") String ownerName,
            @Param("photo") Long photo,
            @Param("video") Long video,
            @Param("spent") Double spent,
            @Param("earning") Double earning,
            @Param("reach") Long reach,
            @Param("createdOn") ZonedDateTime createdOn,
            @Param("type") String type,
            @Param("status") Boolean status);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE post_statistic SET
                photos_count = photos_count + :photo,
                videos_count = videos_count + :video,
                total_views = total_views + :views,
                total_comments = total_comments + :comment,
                total_shares = total_shares + :share,
                total_reactions = total_reactions + :reaction,
                total_spent_amount = total_spent_amount + :spent,
                total_reachs = total_reachs + :reach,
                total_earning = total_earning + :earning,
                status = :status
            WHERE post_id = :postId
            """,nativeQuery = true)
    void updateForPostStatistic(
            @Param("postId") Long postId,
            @Param("views") Long views,
            @Param("photo") Long photo,
            @Param("video") Long video,
            @Param("spent") Double spent,
            @Param("earning") Double earning,
            @Param("reach") Long reach,
            @Param("status") Boolean status,
            @Param("comment") Long comment,
            @Param("share") Long share,
            @Param("reaction") Long reaction
    );
}
