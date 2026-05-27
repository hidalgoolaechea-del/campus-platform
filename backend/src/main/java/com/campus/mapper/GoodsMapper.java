package com.campus.mapper;

import com.campus.entity.Goods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface GoodsMapper {
    
    Goods findById(@Param("id") Long id);
    
    @Select("SELECT g.*, c.name AS category_name, u.username, u.nickname, u.avatar AS user_avatar " +
            "FROM goods g " +
            "LEFT JOIN category c ON g.category_id = c.id " +
            "LEFT JOIN sys_user u ON g.user_id = u.id " +
            "ORDER BY g.id DESC")
    List<Goods> findAll();
    
    List<Goods> findList(@Param("categoryId") Long categoryId, 
                         @Param("keyword") String keyword, 
                         @Param("status") Integer status,
                         @Param("offset") Integer offset, 
                         @Param("limit") Integer limit);
    
    int countList(@Param("categoryId") Long categoryId, 
                  @Param("keyword") String keyword, 
                  @Param("status") Integer status);
    
    List<Goods> findByUserId(@Param("userId") Long userId);
    
    int insert(Goods goods);
    
    int update(Goods goods);
    
    @Delete("DELETE FROM goods WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    
    @Update("UPDATE goods SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    int incrementViewCount(@Param("id") Long id);
    
    int incrementLikeCount(@Param("id") Long id);
    
    int decrementLikeCount(@Param("id") Long id);
    
    int incrementCollectCount(@Param("id") Long id);
    
    int decrementCollectCount(@Param("id") Long id);

    @Update("UPDATE goods SET like_count = #{count} WHERE id = #{id}")
    int updateLikeCount(@Param("id") Long id, @Param("count") Integer count);

    @Update("UPDATE goods SET collect_count = #{count} WHERE id = #{id}")
    int updateCollectCount(@Param("id") Long id, @Param("count") Integer count);
    
    @Select("SELECT COUNT(*) FROM goods")
    Long countAll();
    
    Long countByStatus(@Param("status") Integer status);

    int updateImages(@Param("id") Long id, @Param("images") String images);

    void delete(Long id);
}
