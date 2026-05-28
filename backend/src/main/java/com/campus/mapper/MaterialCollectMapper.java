package com.campus.mapper;

import org.apache.ibatis.annotations.*;

@Mapper
public interface MaterialCollectMapper {
    @Update("ALTER TABLE material_collect ADD COLUMN IF NOT EXISTS type VARCHAR(20) DEFAULT 'material'")
    void ensureTypeColumn();

    @Update("UPDATE material_collect SET type = 'material' WHERE type IS NULL OR type = ''")
    void backfillType();

    @Update("CREATE UNIQUE INDEX IF NOT EXISTS uk_user_material_collect_type ON material_collect(user_id, material_id, type)")
    void ensureUniqueIndex();
    
    @Select("SELECT * FROM material_collect WHERE user_id = #{userId} AND material_id = #{materialId} AND (type = #{type} OR type IS NULL OR type = '')")
    Object findByUserAndMaterial(@Param("userId") Long userId, @Param("materialId") Long materialId, @Param("type") String type);
    
    @Insert("INSERT INTO material_collect (user_id, material_id, type) VALUES (#{userId}, #{materialId}, #{type})")
    void insert(@Param("userId") Long userId, @Param("materialId") Long materialId, @Param("type") String type);

    @Select("SELECT material_id AS materialId FROM material_collect WHERE user_id = #{userId} AND (type = #{type} OR type IS NULL OR type = '') ORDER BY id DESC")
    java.util.List<java.util.Map<String, Object>> findByUserId(@Param("userId") Long userId, @Param("type") String type);
    
    @Delete("DELETE FROM material_collect WHERE user_id = #{userId} AND material_id = #{materialId} AND (type = #{type} OR type IS NULL OR type = '')")
    void delete(@Param("userId") Long userId, @Param("materialId") Long materialId, @Param("type") String type);

    @Delete("DELETE FROM material_collect WHERE material_id = #{materialId}")
    void deleteByMaterialId(@Param("materialId") Long materialId);

    @Select("SELECT COUNT(DISTINCT user_id) FROM material_collect WHERE material_id = #{materialId} AND (type = #{type} OR type IS NULL OR type = '')")
    int countByMaterialId(@Param("materialId") Long materialId, @Param("type") String type);

    @Delete("DELETE FROM material_collect WHERE user_id = #{userId}")
    void deleteByUserId(@Param("userId") Long userId);
}
