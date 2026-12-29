package com.miniwp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.miniwp.entity.Post;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface PostMapper extends BaseMapper<Post> {

    @Update("UPDATE wp_post SET view_count = view_count + 1 WHERE id = #{id}")
    int incrementView(@Param("id") Long id);

    /** delta 可为 +1 / -1，保证评论数不会被减成负数 */
    @Update("UPDATE wp_post SET comment_count = GREATEST(comment_count + #{delta}, 0) WHERE id = #{postId}")
    int changeCommentCount(@Param("postId") Long postId, @Param("delta") int delta);
}
