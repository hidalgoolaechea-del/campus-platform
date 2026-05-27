package com.campus.service;

import com.campus.entity.*;
import com.campus.mapper.*;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class PostService {
    private static final String TYPE_POST = "post";

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PostLikeMapper postLikeMapper;

    @Autowired
    private PostCollectMapper postCollectMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private UserMapper userMapper;

    public Result<?> list(Long categoryId, String keyword, Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<Post> posts = postMapper.findList(categoryId, keyword, offset, pageSize);
        posts.forEach(this::refreshPostCounters);
        Integer total = postMapper.countList(categoryId, keyword);
        Map<String, Object> data = new HashMap<>();
        data.put("list", posts);
        data.put("total", total);
        data.put("page", page);
        data.put("pageSize", pageSize);
        return Result.success(data);
    }

    public Result<?> detail(Long id, Long userId) {
        ensurePostEngagementSchema();
        Post post = postMapper.findById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        postMapper.incrementViewCount(id);
        post.setViewCount((post.getViewCount() == null ? 0 : post.getViewCount()) + 1);
        refreshPostCounters(post);

        if (userId != null) {
            PostLike like = postLikeMapper.findByUserAndPost(userId, id, TYPE_POST);
            PostCollect collect = postCollectMapper.findByUserAndPost(userId, id, TYPE_POST);
            Map<String, Object> data = new HashMap<>();
            data.put("post", post);
            data.put("isLiked", like != null);
            data.put("isCollected", collect != null);
            return Result.success(data);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("post", post);
        data.put("isLiked", false);
        data.put("isCollected", false);
        return Result.success(data);
    }

    public Result<?> hot(Integer limit) {
        List<Post> posts = postMapper.findHot(limit);
        return Result.success(posts);
    }

    public Result<?> listByUser(Long userId) {
        List<Post> posts = postMapper.findByUserId(userId);
        posts.forEach(this::refreshPostCounters);
        return Result.success(posts);
    }

    public Result<?> listLikedByUser(Long userId) {
        ensurePostEngagementSchema();
        List<PostLike> likes = postLikeMapper.findByUserId(userId, TYPE_POST);
        List<Post> posts = new ArrayList<>();
        Set<Long> seenPostIds = new HashSet<>();
        for (PostLike like : likes) {
            if (like.getPostId() == null || !seenPostIds.add(like.getPostId())) {
                continue;
            }
            Post post = postMapper.findById(like.getPostId());
            if (post != null) {
                refreshPostCounters(post);
                posts.add(post);
            }
        }
        return Result.success(posts);
    }

    public Result<?> listCollectedByUser(Long userId) {
        ensurePostEngagementSchema();
        List<PostCollect> collects = postCollectMapper.findByUserId(userId, TYPE_POST);
        List<Post> posts = new ArrayList<>();
        Set<Long> seenPostIds = new HashSet<>();
        for (PostCollect collect : collects) {
            if (collect.getPostId() == null || !seenPostIds.add(collect.getPostId())) {
                continue;
            }
            Post post = postMapper.findById(collect.getPostId());
            if (post != null) {
                refreshPostCounters(post);
                posts.add(post);
            }
        }
        return Result.success(posts);
    }

    @Transactional
    public Result<?> create(Post post) {
        // 检查用户状态
        com.campus.entity.User user = userMapper.findById(post.getUserId());
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (user.getStatus() != 1) {
            return Result.error("账号已被禁用，无法发帖");
        }
        post.setStatus(1);
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setCollectCount(0);
        post.setIsTop(0);
        postMapper.insert(post);
        return Result.success("发布成功", post);
    }

    @Transactional
    public Result<?> update(Post post) {
        Post existPost = postMapper.findById(post.getId());
        if (existPost == null) {
            return Result.error("帖子不存在");
        }
        postMapper.update(post);
        return Result.success("更新成功");
    }

    @Transactional
    public Result<?> updateByUser(Post post, Long userId) {
        Post existPost = postMapper.findById(post.getId());
        if (existPost == null) {
            return Result.error("帖子不存在");
        }
        if (!existPost.getUserId().equals(userId)) {
            return Result.error("无权修改");
        }
        postMapper.update(post);
        return Result.success("更新成功");
    }

    @Transactional
    public Result<?> delete(Long id, Long userId) {
        Post post = postMapper.findById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        if (!post.getUserId().equals(userId)) {
            return Result.error("无权删除");
        }
        postLikeMapper.deleteByPostId(id);
        postCollectMapper.deleteByPostId(id);
        commentMapper.deleteByTarget("post", id);
        postMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @Transactional
    public Result<?> like(Long userId, Long postId) {
        ensurePostEngagementSchema();
        Post post = postMapper.findById(postId);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        PostLike existLike = postLikeMapper.findByUserAndPost(userId, postId, TYPE_POST);
        boolean liked;
        if (existLike != null) {
            postLikeMapper.delete(userId, postId, TYPE_POST);
            liked = false;
        } else {
            postLikeMapper.insert(userId, postId, TYPE_POST);
            liked = true;
        }
        int exactLikeCount = postLikeMapper.countByPostId(postId, TYPE_POST);
        postMapper.updateLikeCount(postId, exactLikeCount);
        Map<String, Object> data = new HashMap<>();
        data.put("liked", liked);
        data.put("likeCount", exactLikeCount);
        return Result.success(liked ? "点赞成功" : "取消点赞", data);
    }

    @Transactional
    public Result<?> collect(Long userId, Long postId) {
        ensurePostEngagementSchema();
        Post post = postMapper.findById(postId);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        PostCollect existCollect = postCollectMapper.findByUserAndPost(userId, postId, TYPE_POST);
        boolean collected;
        if (existCollect != null) {
            postCollectMapper.delete(userId, postId, TYPE_POST);
            collected = false;
        } else {
            postCollectMapper.insert(userId, postId, TYPE_POST);
            collected = true;
        }
        int exactCollectCount = postCollectMapper.countByPostId(postId, TYPE_POST);
        postMapper.updateCollectCount(postId, exactCollectCount);
        Map<String, Object> data = new HashMap<>();
        data.put("collected", collected);
        data.put("collectCount", exactCollectCount);
        return Result.success(collected ? "收藏成功" : "取消收藏", data);
    }

    public Result<?> listAll() {
        List<Post> posts = postMapper.findAll();
        posts.forEach(this::refreshPostCounters);
        return Result.success(posts);
    }

    @Transactional
    public Result<?> updateStatus(Long id, Integer status) {
        postMapper.updateStatus(id, status);
        return Result.success("操作成功");
    }

    @Transactional
    public Result<?> adminDelete(Long id) {
        postLikeMapper.deleteByPostId(id);
        postCollectMapper.deleteByPostId(id);
        commentMapper.deleteByTarget("post", id);
        postMapper.deleteById(id);
        return Result.success("删除成功");
    }

    public Long countAll() {
        return postMapper.countAll();
    }

    public Long countPending() {
        return postMapper.countByStatus(2);
    }

    @Transactional
    public Result<?> batchUpdateImages(Long id, String images) {
        postMapper.updateImages(id, images);
        return Result.success("更新成功");
    }

    private void refreshPostCounters(Post post) {
        ensurePostEngagementSchema();
        if (post == null || post.getId() == null) {
            return;
        }
        post.setLikeCount(postLikeMapper.countByPostId(post.getId(), TYPE_POST));
        post.setCollectCount(postCollectMapper.countByPostId(post.getId(), TYPE_POST));
        post.setCommentCount(commentMapper.countByTarget("post", post.getId()));
    }

    private void ensurePostEngagementSchema() {
        postLikeMapper.ensureTable();
        postLikeMapper.ensureTypeColumn();
        postLikeMapper.backfillType();
        postLikeMapper.ensureUniqueIndex();
        postCollectMapper.ensureTable();
        postCollectMapper.ensureTypeColumn();
        postCollectMapper.backfillType();
        postCollectMapper.ensureUniqueIndex();
    }
}
