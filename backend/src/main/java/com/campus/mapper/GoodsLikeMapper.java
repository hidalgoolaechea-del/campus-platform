package com.campus.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface GoodsLikeMapper {

    @Update("CREATE TABLE IF NOT EXISTS goods_like (" +
            "id BIGINT PRIMARY KEY AUTO_INCREMENT, " +
            "user_id BIGINT NOT NULL, " +
            "goods_id BIGINT NOT NULL, " +
            "type VARCHAR(20) NOT NULL DEFAULT 'goods', " +
            "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP)")
    void ensureTable();

    @Update("ALTER TABLE goods_like ADD COLUMN IF NOT EXISTS type VARCHAR(20) DEFAULT 'goods'")
    void ensureTypeColumn();

    @Update("UPDATE goods_like SET type = 'goods' WHERE type IS NULL OR type = ''")
    void backfillType();

    @Update("CREATE UNIQUE INDEX IF NOT EXISTS uk_user_goods_like_type ON goods_like(user_id, goods_id, type)")
    void ensureUniqueIndex();

    @Select("SELECT id, user_id AS userId, goods_id AS goodsId, type FROM goods_like WHERE user_id = #{userId} AND goods_id = #{goodsId} AND (type = #{type} OR type IS NULL OR type = '') LIMIT 1")
    Map<String, Object> findByUserAndGoods(@Param("userId") Long userId, @Param("goodsId") Long goodsId, @Param("type") String type);

    @Select("SELECT goods_id AS goodsId FROM goods_like WHERE user_id = #{userId} AND (type = #{type} OR type IS NULL OR type = '') ORDER BY id DESC")
    List<Map<String, Object>> findByUserId(@Param("userId") Long userId, @Param("type") String type);

    @Insert("INSERT INTO goods_like (user_id, goods_id, type) VALUES (#{userId}, #{goodsId}, #{type})")
    int insert(@Param("userId") Long userId, @Param("goodsId") Long goodsId, @Param("type") String type);

    @Delete("DELETE FROM goods_like WHERE user_id = #{userId} AND goods_id = #{goodsId} AND (type = #{type} OR type IS NULL OR type = '')")
    int delete(@Param("userId") Long userId, @Param("goodsId") Long goodsId, @Param("type") String type);

    @Delete("DELETE FROM goods_like WHERE goods_id = #{goodsId}")
    int deleteByGoodsId(@Param("goodsId") Long goodsId);

    @Select("SELECT COUNT(DISTINCT user_id) FROM goods_like WHERE goods_id = #{goodsId} AND (type = #{type} OR type IS NULL OR type = '')")
    int countByGoodsId(@Param("goodsId") Long goodsId, @Param("type") String type);
}
