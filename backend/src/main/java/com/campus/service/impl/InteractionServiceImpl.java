package com.campus.service.impl;

import com.campus.mapper.*;
import com.campus.service.InteractionService;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class InteractionServiceImpl implements InteractionService {

    @Autowired
    private PostMapper postMapper;
    @Autowired
    private GoodsMapper goodsMapper;
    @Autowired
    private MaterialMapper materialMapper;
    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private FollowMapper followMapper;

    @Override
    public Result<?> getSummary(Long userId) {
        Map<String, Object> summary = new HashMap<>();
        summary.put("likeCount", countLikesOnMyContent(userId));
        summary.put("replyCount", countRepliesOnMyContent(userId));
        summary.put("followerCount", followMapper.countFollowers(userId));
        return Result.success(summary);
    }

    @Override
    public Result<?> getLikes(Long userId, Integer page, Integer pageSize) {
        int offset = (page - 1) * pageSize;
        List<Map<String, Object>> list = new ArrayList<>();

        // Likes on my posts
        List<Map<String, Object>> postLikes = postMapper.findLikesOnMyPosts(userId, offset, pageSize);
        if (postLikes != null) {
            for (Map<String, Object> row : postLikes) {
                row.put("interactionType", "like_post");
                row.put("targetType", "post");
            }
            list.addAll(postLikes);
        }

        // Likes on my goods
        List<Map<String, Object>> goodsLikes = goodsMapper.findLikesOnMyGoods(userId, offset, pageSize);
        if (goodsLikes != null) {
            for (Map<String, Object> row : goodsLikes) {
                row.put("interactionType", "like_goods");
                row.put("targetType", "goods");
            }
            list.addAll(goodsLikes);
        }

        // Likes on my materials
        List<Map<String, Object>> materialLikes = materialMapper.findLikesOnMyMaterials(userId, offset, pageSize);
        if (materialLikes != null) {
            for (Map<String, Object> row : materialLikes) {
                row.put("interactionType", "like_material");
                row.put("targetType", "material");
            }
            list.addAll(materialLikes);
        }

        // Sort by createTime desc
        list.sort((a, b) -> {
            Object ta = a.get("createTime");
            Object tb = b.get("createTime");
            if (ta == null && tb == null) return 0;
            if (ta == null) return 1;
            if (tb == null) return -1;
            return String.valueOf(tb).compareTo(String.valueOf(ta));
        });

        // Manual pagination after merging
        int total = list.size();
        int fromIndex = Math.min(offset, total);
        int toIndex = Math.min(offset + pageSize, total);
        List<Map<String, Object>> paged = list.subList(fromIndex, toIndex);

        Map<String, Object> data = new HashMap<>();
        data.put("list", paged);
        data.put("total", total);
        return Result.success(data);
    }

    @Override
    public Result<?> getReplies(Long userId, Integer page, Integer pageSize) {
        int offset = (page - 1) * pageSize;
        List<Map<String, Object>> list = new ArrayList<>();

        // Comments on my posts (excluding self-comments)
        List<Map<String, Object>> postComments = commentMapper.findCommentsOnMyPosts(userId, offset, pageSize);
        if (postComments != null) {
            for (Map<String, Object> row : postComments) {
                row.put("interactionType", "comment_post");
                row.put("targetType", "post");
            }
            list.addAll(postComments);
        }

        // Comments on my goods
        List<Map<String, Object>> goodsComments = commentMapper.findCommentsOnMyGoods(userId, offset, pageSize);
        if (goodsComments != null) {
            for (Map<String, Object> row : goodsComments) {
                row.put("interactionType", "comment_goods");
                row.put("targetType", "goods");
            }
            list.addAll(goodsComments);
        }

        // Comments on my materials
        List<Map<String, Object>> materialComments = commentMapper.findCommentsOnMyMaterials(userId, offset, pageSize);
        if (materialComments != null) {
            for (Map<String, Object> row : materialComments) {
                row.put("interactionType", "comment_material");
                row.put("targetType", "material");
            }
            list.addAll(materialComments);
        }

        list.sort((a, b) -> {
            Object ta = a.get("createTime");
            Object tb = b.get("createTime");
            if (ta == null && tb == null) return 0;
            if (ta == null) return 1;
            if (tb == null) return -1;
            return String.valueOf(tb).compareTo(String.valueOf(ta));
        });

        int total = list.size();
        int fromIndex = Math.min(offset, total);
        int toIndex = Math.min(offset + pageSize, total);
        List<Map<String, Object>> paged = list.subList(fromIndex, toIndex);

        Map<String, Object> data = new HashMap<>();
        data.put("list", paged);
        data.put("total", total);
        return Result.success(data);
    }

    @Override
    public Result<?> getFollowers(Long userId, Integer page, Integer pageSize) {
        int offset = (page - 1) * pageSize;
        List<Map<String, Object>> followers = followMapper.findFollowersWithPagination(userId, offset, pageSize);
        if (followers != null) {
            for (Map<String, Object> row : followers) {
                row.put("interactionType", "follow");
            }
        }
        int total = followMapper.countFollowers(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("list", followers);
        data.put("total", total);
        return Result.success(data);
    }

    private int countLikesOnMyContent(Long userId) {
        int count = 0;
        Integer c = postMapper.countLikesOnMyPosts(userId);
        if (c != null) count += c;
        c = goodsMapper.countLikesOnMyGoods(userId);
        if (c != null) count += c;
        c = materialMapper.countLikesOnMyMaterials(userId);
        if (c != null) count += c;
        return count;
    }

    private int countRepliesOnMyContent(Long userId) {
        int count = 0;
        Integer c = commentMapper.countCommentsOnMyPosts(userId);
        if (c != null) count += c;
        c = commentMapper.countCommentsOnMyGoods(userId);
        if (c != null) count += c;
        c = commentMapper.countCommentsOnMyMaterials(userId);
        if (c != null) count += c;
        return count;
    }
}
