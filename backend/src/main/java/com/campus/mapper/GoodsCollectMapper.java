package com.campus.mapper;

import com.campus.entity.GoodsCollect;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface GoodsCollectMapper {
    @org.apache.ibatis.annotations.Update("ALTER TABLE goods_collect ADD COLUMN IF NOT EXISTS type VARCHAR(20) DEFAULT 'goods'")
    void ensureTypeColumn();

    @org.apache.ibatis.annotations.Update("UPDATE goods_collect SET type = 'goods' WHERE type IS NULL OR type = ''")
    void backfillType();

    @org.apache.ibatis.annotations.Update("CREATE UNIQUE INDEX IF NOT EXISTS uk_user_goods_collect_type ON goods_collect(user_id, goods_id, type)")
    void ensureUniqueIndex();

    @Select("SELECT id, user_id AS userId, goods_id AS goodsId, type, create_time AS createTime " +
            "FROM goods_collect WHERE user_id = #{userId} AND goods_id = #{goodsId} AND (type = #{type} OR type IS NULL OR type = '') LIMIT 1")
    GoodsCollect findByUserAndGoods(@Param("userId") Long userId, @Param("goodsId") Long goodsId, @Param("type") String type);

    @Select("SELECT id, user_id AS userId, goods_id AS goodsId, type, create_time AS createTime " +
            "FROM goods_collect WHERE user_id = #{userId} AND (type = #{type} OR type IS NULL OR type = '') ORDER BY id DESC")
    List<GoodsCollect> findByUserId(@Param("userId") Long userId, @Param("type") String type);

    @Insert("INSERT INTO goods_collect (user_id, goods_id, type) VALUES (#{userId}, #{goodsId}, #{type})")
    int insert(GoodsCollect goodsCollect);

    @Delete("DELETE FROM goods_collect WHERE user_id = #{userId} AND goods_id = #{goodsId} AND (type = #{type} OR type IS NULL OR type = '')")
    int delete(@Param("userId") Long userId, @Param("goodsId") Long goodsId, @Param("type") String type);

    @Delete("DELETE FROM goods_collect WHERE goods_id = #{goodsId}")
    int deleteByGoodsId(@Param("goodsId") Long goodsId);

    @Select("SELECT COUNT(DISTINCT user_id) FROM goods_collect WHERE goods_id = #{goodsId} AND (type = #{type} OR type IS NULL OR type = '')")
    int countByGoodsId(@Param("goodsId") Long goodsId, @Param("type") String type);
}
