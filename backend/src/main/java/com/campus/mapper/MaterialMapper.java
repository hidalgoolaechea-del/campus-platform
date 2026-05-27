package com.campus.mapper;

import com.campus.entity.Material;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MaterialMapper {

    void insert(Material material);

    @Update("UPDATE material SET title = #{title}, description = #{description}, category_id = #{categoryId}, cover_image = #{coverImage} WHERE id = #{id}")
    void update(Material material);

    @Delete("DELETE FROM material WHERE id = #{id}")
    void deleteById(Long id);

    Material findById(Long id);

    @Select("SELECT * FROM material WHERE user_id = #{userId}")
    List<Material> findByUserId(Long userId);

    @Select("SELECT * FROM material ORDER BY id DESC")
    List<Material> findAll();

    List<Material> findList(@Param("categoryId") Long categoryId, @Param("keyword") String keyword,
                           @Param("fileType") String fileType, @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    Integer countList(@Param("categoryId") Long categoryId, @Param("keyword") String keyword, @Param("fileType") String fileType);

    @Select("SELECT COUNT(*) FROM material")
    Long countAll();

    @Update("UPDATE material SET download_count = download_count + 1 WHERE id = #{id}")
    void incrementDownloadCount(Long id);

    @Update("UPDATE material SET like_count = like_count + 1 WHERE id = #{id}")
    void incrementLikeCount(Long id);

    @Update("UPDATE material SET like_count = CASE WHEN like_count > 0 THEN like_count - 1 ELSE 0 END WHERE id = #{id}")
    void decrementLikeCount(Long id);

    @Update("UPDATE material SET collect_count = collect_count + 1 WHERE id = #{id}")
    void incrementCollectCount(Long id);

    @Update("UPDATE material SET collect_count = CASE WHEN collect_count > 0 THEN collect_count - 1 ELSE 0 END WHERE id = #{id}")
    void decrementCollectCount(Long id);

    @Update("UPDATE material SET like_count = #{count} WHERE id = #{id}")
    void updateLikeCount(@Param("id") Long id, @Param("count") Integer count);

    @Update("UPDATE material SET collect_count = #{count} WHERE id = #{id}")
    void updateCollectCount(@Param("id") Long id, @Param("count") Integer count);

    @Update("UPDATE material SET status = #{status} WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("ALTER TABLE material ADD COLUMN IF NOT EXISTS filename VARCHAR(255)")
    void ensureFilenameColumn();

    @Update("CREATE TABLE IF NOT EXISTS material (" +
            "id BIGINT PRIMARY KEY AUTO_INCREMENT, " +
            "user_id BIGINT NOT NULL, " +
            "category_id BIGINT, " +
            "title VARCHAR(100) NOT NULL, " +
            "description TEXT, " +
            "file_url VARCHAR(255), " +
            "file_type VARCHAR(50), " +
            "file_size BIGINT, " +
            "view_count INT DEFAULT 0, " +
            "download_count INT DEFAULT 0, " +
            "like_count INT DEFAULT 0, " +
            "collect_count INT DEFAULT 0, " +
            "status VARCHAR(10) DEFAULT '1', " +
            "filename VARCHAR(255), " +
            "cover_image VARCHAR(500), " +
            "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")")
    void ensureMaterialTableExists();

    @Update("ALTER TABLE material ADD COLUMN IF NOT EXISTS cover_image VARCHAR(500)")
    void ensureCoverImageColumn();
}
