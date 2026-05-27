package com.campus.service;

import com.campus.entity.User;
import com.campus.mapper.*;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private MaterialMapper materialMapper;

    public Result<?> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("userCount", userMapper.countAll());
        statistics.put("postCount", postMapper.countAll());
        statistics.put("goodsCount", goodsMapper.countAll());
        statistics.put("commentCount", commentMapper.countAll());
        statistics.put("materialCount", materialMapper.countAll());
        return Result.success(statistics);
    }

    public Result<?> getAllUsers() {
        List<User> users = userMapper.findAll();
        users.forEach(user -> user.setPassword(null));
        return Result.success(users);
    }

    @Transactional
    public Result<?> updateUser(Long operatorUserId, Long id, User user) {
        if (operatorUserId != null && operatorUserId.equals(id)) {
            return Result.error("管理员不能编辑自己");
        }
        if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
            return Result.error("管理员不能修改用户密码");
        }
        User existUser = userMapper.findById(id);
        if (existUser == null) {
            return Result.error("用户不存在");
        }
        if (user.getNickname() != null) {
            existUser.setNickname(user.getNickname());
        }
        if (user.getEmail() != null) {
            existUser.setEmail(user.getEmail());
        }
        if (user.getPhone() != null) {
            existUser.setPhone(user.getPhone());
        }
        if (user.getRole() != null) {
            existUser.setRole(user.getRole());
        }
        if (user.getStatus() != null) {
            existUser.setStatus(user.getStatus());
        }
        if (user.getIsMuted() != null) {
            existUser.setIsMuted(user.getIsMuted());
        }
        userMapper.update(existUser);
        return Result.success("更新成功");
    }

    @Transactional
    public Result<?> updateUserMuted(Long id, Integer isMuted) {
        User user = userMapper.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        userMapper.updateMuted(id, isMuted);
        return Result.success("操作成功");
    }

    @Transactional
    public Result<?> deleteUser(Long id) {
        userMapper.deleteById(id);
        return Result.success("删除成功");
    }

    public Result<?> getAdminPostList() {
        return Result.success(postMapper.findAll());
    }

    @Transactional
    public Result<?> updatePostStatus(Long id, Integer status) {
        postMapper.updateStatus(id, status);
        return Result.success("操作成功");
    }

    @Transactional
    public Result<?> adminDeletePost(Long id) {
        postMapper.deleteById(id);
        return Result.success("删除成功");
    }

    public Result<?> getAdminGoodsList() {
        return Result.success(goodsMapper.findAll());
    }

    @Transactional
    public Result<?> updateGoodsStatus(Long id, Integer status) {
        goodsMapper.updateStatus(id, status);
        return Result.success("操作成功");
    }

    @Transactional
    public Result<?> adminDeleteGoods(Long id) {
        goodsMapper.deleteById(id);
        return Result.success("删除成功");
    }

    public Result<?> getAdminMaterialList() {
        return Result.success(materialMapper.findAll());
    }

    @Transactional
    public Result<?> updateMaterialStatus(Long id, Integer status) {
        materialMapper.updateStatus(id, status);
        return Result.success("操作成功");
    }

    @Transactional
    public Result<?> adminDeleteMaterial(Long id) {
        materialMapper.deleteById(id);
        return Result.success("删除成功");
    }

    public Result<?> getAdminCommentList() {
        return Result.success(commentMapper.findAllForAdmin());
    }

    @Transactional
    public Result<?> adminDeleteComment(Long id) {
        commentMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @Transactional
    public Result<?> batchUpdatePostImages(Long id, Long id2, String images) {
        if (images != null && !images.isEmpty()) {
            postMapper.updateImages(id, images);
        }
        return Result.success("批量更新成功");
    }

    @Transactional
    public Result<?> batchUpdateGoodsImages(Long id, Long id2, String images) {
        if (images != null && !images.isEmpty()) {
            goodsMapper.updateImages(id, images);
        }
        return Result.success("批量更新成功");
    }
}
