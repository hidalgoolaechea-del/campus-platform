package com.campus.service;

import com.campus.entity.*;
import com.campus.mapper.*;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class GoodsService {
    private static final String TYPE_GOODS = "goods";
    
    @Autowired
    private GoodsMapper goodsMapper;
    
    @Autowired
    private GoodsCollectMapper goodsCollectMapper;

    @Autowired
    private GoodsLikeMapper goodsLikeMapper;

    @Autowired
    private CommentMapper commentMapper;
    
    public Result<?> list(Long categoryId, String keyword, Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<Goods> goodsList = goodsMapper.findList(categoryId, keyword, null, offset, pageSize);
        goodsList.forEach(this::refreshGoodsCounters);
        Integer total = goodsMapper.countList(categoryId, keyword, null);
        Map<String, Object> data = new HashMap<>();
        data.put("list", goodsList);
        data.put("total", total);
        data.put("page", page);
        data.put("pageSize", pageSize);
        return Result.success(data);
    }
    
    public Result<?> detail(Long id, Long userId) {
        ensureGoodsEngagementSchema();
        Goods goods = goodsMapper.findById(id);
        if (goods == null) {
            return Result.error("商品不存在");
        }
        goodsMapper.incrementViewCount(id);
        goods.setViewCount((goods.getViewCount() == null ? 0 : goods.getViewCount()) + 1);
        refreshGoodsCounters(goods);
        
        if (userId != null) {
            GoodsCollect collect = goodsCollectMapper.findByUserAndGoods(userId, id, TYPE_GOODS);
            boolean liked = goodsLikeMapper.findByUserAndGoods(userId, id, TYPE_GOODS) != null;
            Map<String, Object> data = new HashMap<>();
            data.put("goods", goods);
            data.put("isCollected", collect != null);
            data.put("isLiked", liked);
            return Result.success(data);
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("goods", goods);
        data.put("isCollected", false);
        data.put("isLiked", false);
        return Result.success(data);
    }
    
    public Result<?> listByUser(Long userId) {
        List<Goods> goodsList = goodsMapper.findByUserId(userId);
        goodsList.forEach(this::refreshGoodsCounters);
        return Result.success(goodsList);
    }

    public Result<?> listCollectedByUser(Long userId) {
        ensureGoodsEngagementSchema();
        List<GoodsCollect> collects = goodsCollectMapper.findByUserId(userId, TYPE_GOODS);
        List<Goods> goodsList = new ArrayList<>();
        Set<Long> seenGoodsIds = new HashSet<>();
        for (GoodsCollect collect : collects) {
            if (collect.getGoodsId() == null || !seenGoodsIds.add(collect.getGoodsId())) {
                continue;
            }
            Goods goods = goodsMapper.findById(collect.getGoodsId());
            if (goods != null) {
                refreshGoodsCounters(goods);
                goodsList.add(goods);
            }
        }
        return Result.success(goodsList);
    }

    public Result<?> listLikedByUser(Long userId) {
        ensureGoodsEngagementSchema();
        List<Map<String, Object>> likes = goodsLikeMapper.findByUserId(userId, TYPE_GOODS);
        List<Goods> goodsList = new ArrayList<>();
        Set<Long> seenGoodsIds = new HashSet<>();
        for (Map<String, Object> row : likes) {
            Object goodsIdObj = row == null ? null : row.get("goodsId");
            if (goodsIdObj == null) {
                continue;
            }
            Long goodsId = Long.valueOf(String.valueOf(goodsIdObj));
            if (!seenGoodsIds.add(goodsId)) {
                continue;
            }
            Goods goods = goodsMapper.findById(goodsId);
            if (goods != null) {
                refreshGoodsCounters(goods);
                goodsList.add(goods);
            }
        }
        return Result.success(goodsList);
    }
    
    @Transactional
    public Result<?> create(Goods goods) {
        goods.setStatus(1);
        goods.setViewCount(0);
        goods.setLikeCount(0);
        goods.setCollectCount(0);
        goodsMapper.insert(goods);
        return Result.success("发布成功", goods);
    }
    
    @Transactional
    public Result<?> update(Goods goods) {
        Goods existGoods = goodsMapper.findById(goods.getId());
        if (existGoods == null) {
            return Result.error("商品不存在");
        }
        goodsMapper.update(goods);
        return Result.success("更新成功");
    }
    
    @Transactional
    public Result<?> updateByUser(Goods goods, Long userId) {
        Goods existGoods = goodsMapper.findById(goods.getId());
        if (existGoods == null) {
            return Result.error("商品不存在");
        }
        if (!existGoods.getUserId().equals(userId)) {
            return Result.error("无权修改");
        }
        goodsMapper.update(goods);
        return Result.success("更新成功");
    }
    
    @Transactional
    public Result<?> delete(Long id, Long userId) {
        ensureGoodsEngagementSchema();
        Goods goods = goodsMapper.findById(id);
        if (goods == null) {
            return Result.error("商品不存在");
        }
        if (!goods.getUserId().equals(userId)) {
            return Result.error("无权删除");
        }
        goodsLikeMapper.deleteByGoodsId(id);
        goodsCollectMapper.deleteByGoodsId(id);
        commentMapper.deleteByTarget("goods", id);
        goodsMapper.deleteById(id);
        return Result.success("删除成功");
    }
    
    @Transactional
    public Result<?> collect(Long userId, Long goodsId) {
        ensureGoodsEngagementSchema();
        Goods goods = goodsMapper.findById(goodsId);
        if (goods == null) {
            return Result.error("商品不存在");
        }
        GoodsCollect existCollect = goodsCollectMapper.findByUserAndGoods(userId, goodsId, TYPE_GOODS);
        boolean collected;
        if (existCollect != null) {
            goodsCollectMapper.delete(userId, goodsId, TYPE_GOODS);
            collected = false;
        } else {
            GoodsCollect collect = new GoodsCollect();
            collect.setUserId(userId);
            collect.setGoodsId(goodsId);
            collect.setType(TYPE_GOODS);
            goodsCollectMapper.insert(collect);
            collected = true;
        }
        int exactCollectCount = goodsCollectMapper.countByGoodsId(goodsId, TYPE_GOODS);
        goodsMapper.updateCollectCount(goodsId, exactCollectCount);
        Map<String, Object> data = new HashMap<>();
        data.put("collected", collected);
        data.put("collectCount", exactCollectCount);
        return Result.success(collected ? "收藏成功" : "取消收藏", data);
    }

    @Transactional
    public Result<?> like(Long userId, Long goodsId) {
        ensureGoodsEngagementSchema();
        Goods goods = goodsMapper.findById(goodsId);
        if (goods == null) {
            return Result.error("商品不存在");
        }
        boolean liked;
        if (goodsLikeMapper.findByUserAndGoods(userId, goodsId, TYPE_GOODS) != null) {
            goodsLikeMapper.delete(userId, goodsId, TYPE_GOODS);
            liked = false;
        } else {
            goodsLikeMapper.insert(userId, goodsId, TYPE_GOODS);
            liked = true;
        }
        int exactLikeCount = goodsLikeMapper.countByGoodsId(goodsId, TYPE_GOODS);
        goodsMapper.updateLikeCount(goodsId, exactLikeCount);
        Map<String, Object> data = new HashMap<>();
        data.put("liked", liked);
        data.put("likeCount", exactLikeCount);
        return Result.success(liked ? "点赞成功" : "取消点赞", data);
    }
    
    public Result<?> listAll() {
        List<Goods> goodsList = goodsMapper.findAll();
        goodsList.forEach(this::refreshGoodsCounters);
        return Result.success(goodsList);
    }
    
    @Transactional
    public Result<?> updateStatus(Long id, Integer status) {
        goodsMapper.updateStatus(id, status);
        return Result.success("操作成功");
    }
    
    @Transactional
    public Result<?> adminDelete(Long id) {
        ensureGoodsEngagementSchema();
        goodsLikeMapper.deleteByGoodsId(id);
        goodsCollectMapper.deleteByGoodsId(id);
        commentMapper.deleteByTarget("goods", id);
        goodsMapper.deleteById(id);
        return Result.success("删除成功");
    }
    
    public Long countAll() {
        return goodsMapper.countAll();
    }
    
    public Long countPending() {
        return goodsMapper.countByStatus(3);
    }

    private void refreshGoodsCounters(Goods goods) {
        ensureGoodsEngagementSchema();
        if (goods == null || goods.getId() == null) {
            return;
        }
        goods.setCollectCount(goodsCollectMapper.countByGoodsId(goods.getId(), TYPE_GOODS));
        goods.setLikeCount(goodsLikeMapper.countByGoodsId(goods.getId(), TYPE_GOODS));
    }

    private void ensureGoodsEngagementSchema() {
        goodsLikeMapper.ensureTable();
        goodsLikeMapper.ensureTypeColumn();
        goodsLikeMapper.backfillType();
        goodsLikeMapper.ensureUniqueIndex();
        goodsCollectMapper.ensureTypeColumn();
        goodsCollectMapper.backfillType();
        goodsCollectMapper.ensureUniqueIndex();
    }
}
