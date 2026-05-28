package com.campus.service;

import com.campus.entity.Comment;
import com.campus.entity.Post;
import com.campus.entity.User;
import com.campus.mapper.CommentMapper;
import com.campus.mapper.CommentLikeMapper;
import com.campus.mapper.PostMapper;
import com.campus.mapper.UserMapper;
import com.campus.utils.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class CommentService {
    private static final Logger log = LoggerFactory.getLogger(CommentService.class);

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private CommentLikeMapper commentLikeMapper;

    @Autowired
    private UserMapper userMapper;

    private void ensureCommentLikeSchema() {
        commentLikeMapper.ensureTable();
        commentLikeMapper.ensureUniqueIndex();
    }

    public Result<?> listByTarget(String targetType, Long targetId, Long userId, String sort) {
        ensureCommentLikeSchema();
        String safeSort = "hot".equalsIgnoreCase(sort) ? "hot" : "time";
        List<Comment> comments = commentMapper.findByTargetWithLikeState(targetType, targetId, userId, safeSort);
        return Result.success(comments);
    }

    public Result<?> listByUser(Long userId) {
        if (userId == null) {
            return Result.error("请先登录");
        }
        List<Comment> comments = commentMapper.findByUserId(userId);
        return Result.success(comments);
    }

    @Transactional
    public Result<?> create(Comment comment) {
        if (comment == null || comment.getUserId() == null) {
            return Result.error("请先登录");
        }
        User commentUser = userMapper.findById(comment.getUserId());
        if (commentUser == null) {
            return Result.error("用户不存在");
        }
        if (commentUser.getStatus() != 1) {
            return Result.error("账号已被禁用");
        }
        if (commentUser.getIsMuted() != null && commentUser.getIsMuted() == 1) {
            return Result.error("账号已被禁言，无法评论");
        }
        comment.setStatus(1);
        comment.setLikeCount(0);
        if (comment.getParentId() == null) {
            comment.setParentId(0L);
        }
        commentMapper.insert(comment);

        if ("post".equals(comment.getTargetType())) {
            postMapper.incrementCommentCount(comment.getTargetId());
        }

        return Result.success("评论成功", comment);
    }

    @Transactional
    public Result<?> delete(Long id, Long userId, String role) {
        if (id == null || userId == null) {
            return Result.error("参数错误");
        }
        Comment root = commentMapper.findById(id);
        if (root == null) {
            return Result.error("评论不存在");
        }
        Long ownerId = root.getUserId();
        if (ownerId == null) {
            return Result.error("评论数据异常，无法删除");
        }
        if (ownerId.longValue() != userId.longValue()) {
            return Result.error("仅可删除自己的评论");
        }
        String targetType = root.getTargetType();
        Long targetId = root.getTargetId();
        List<Comment> all = commentMapper.findByTarget(targetType, targetId);
        Set<Long> toDelete = collectSubtreeIds(root.getId(), all);
        for (Long cid : toDelete) {
            commentLikeMapper.deleteByCommentId(cid);
            commentMapper.deleteById(cid);
        }
        if ("post".equals(targetType) && !toDelete.isEmpty()) {
            postMapper.decrementCommentCountBy(targetId, toDelete.size());
        }
        return Result.success("删除成功");
    }

    /**
     * 包含根 id 与所有子孙评论 id
     */
    private Set<Long> collectSubtreeIds(Long rootId, List<Comment> all) {
        Map<Long, List<Comment>> byParent = new HashMap<>();
        for (Comment c : all) {
            long p = c.getParentId() == null ? 0L : c.getParentId();
            byParent.computeIfAbsent(p, k -> new ArrayList<>()).add(c);
        }
        Set<Long> out = new HashSet<>();
        Deque<Long> q = new ArrayDeque<>();
        q.add(rootId);
        while (!q.isEmpty()) {
            Long cur = q.poll();
            if (!out.add(cur)) {
                continue;
            }
            for (Comment ch : byParent.getOrDefault(cur, new ArrayList<>())) {
                q.add(ch.getId());
            }
        }
        return out;
    }

    @Transactional
    public Result<?> reply(Comment comment) {
        if (comment == null || comment.getUserId() == null) {
            return Result.error("请先登录");
        }
        User replyUser = userMapper.findById(comment.getUserId());
        if (replyUser == null) {
            return Result.error("用户不存在");
        }
        if (replyUser.getStatus() != 1) {
            return Result.error("账号已被禁用");
        }
        if (replyUser.getIsMuted() != null && replyUser.getIsMuted() == 1) {
            return Result.error("账号已被禁言，无法回复");
        }
        if (comment.getParentId() == null || comment.getParentId() == 0) {
            return Result.error("回复的评论不存在");
        }
        Comment parentComment = commentMapper.findById(comment.getParentId());
        if (parentComment == null) {
            return Result.error("回复的评论不存在");
        }
        comment.setTargetType(parentComment.getTargetType());
        comment.setTargetId(parentComment.getTargetId());
        comment.setReplyUserId(parentComment.getUserId());
        comment.setLikeCount(0);
        comment.setStatus(1);
        commentMapper.insert(comment);

        if ("post".equals(comment.getTargetType())) {
            postMapper.incrementCommentCount(comment.getTargetId());
        }

        return Result.success("回复成功");
    }

    @Transactional
    public Result<?> toggleLike(Long commentId, Long userId) {
        if (commentId == null || userId == null) {
            return Result.error("参数错误");
        }
        ensureCommentLikeSchema();
        Comment comment = commentMapper.findById(commentId);
        if (comment == null) {
            return Result.error("评论不存在");
        }
        boolean liked;
        if (commentLikeMapper.exists(userId, commentId) > 0) {
            commentLikeMapper.delete(userId, commentId);
            commentMapper.decrementLikeCount(commentId);
            liked = false;
        } else {
            boolean inserted = false;
            try {
                commentLikeMapper.insert(userId, commentId);
                inserted = true;
            } catch (DuplicateKeyException ex) {
                log.info("duplicate comment like ignored, userId={}, commentId={}", userId, commentId);
            }
            if (inserted) {
                commentMapper.incrementLikeCount(commentId);
            }
            liked = true;
        }
        int likeCount = Math.max(commentLikeMapper.countByCommentId(commentId), 0);
        Map<String, Object> data = new HashMap<>();
        data.put("liked", liked);
        data.put("likeCount", likeCount);
        return Result.success(liked ? "点赞成功" : "取消点赞", data);
    }

    public Integer countAll() {
        return commentMapper.countAll();
    }
}
