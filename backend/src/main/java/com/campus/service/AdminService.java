package com.campus.service;

import com.campus.entity.User;
import com.campus.entity.ActivitySignup;
import com.campus.mapper.*;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class AdminService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PostLikeMapper postLikeMapper;

    @Autowired
    private PostCollectMapper postCollectMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private GoodsLikeMapper goodsLikeMapper;

    @Autowired
    private GoodsCollectMapper goodsCollectMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private CommentLikeMapper commentLikeMapper;

    @Autowired
    private MaterialMapper materialMapper;

    @Autowired
    private MaterialLikeMapper materialLikeMapper;

    @Autowired
    private MaterialCollectMapper materialCollectMapper;

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private FollowMapper followMapper;

    @Autowired
    private StudyRecordMapper studyRecordMapper;

    @Autowired
    private StudyClockMapper studyClockMapper;

    @Autowired
    private StudyTaskMapper studyTaskMapper;

    @Autowired
    private UserCareerReportMapper userCareerReportMapper;

    @Autowired
    private CampusActivityMapper campusActivityMapper;

    @Autowired
    private ActivitySignupMapper activitySignupMapper;

    // ===== 仪表盘 =====

    public Result<?> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("userCount", userMapper.countAll());
        statistics.put("postCount", postMapper.countAll());
        statistics.put("goodsCount", goodsMapper.countAll());
        statistics.put("commentCount", commentMapper.countAll());
        statistics.put("materialCount", materialMapper.countAll());

        int activityCount = campusActivityMapper.countAll();
        int signupCount = activitySignupMapper.countAllJoined();
        int totalParticipants = campusActivityMapper.sumParticipants();
        int upcomingCount = campusActivityMapper.countByStatus("upcoming");
        int ongoingCount = campusActivityMapper.countByStatus("ongoing");
        int endedCount = campusActivityMapper.countByStatus("ended");
        int totalViews = campusActivityMapper.sumViewCount();

        statistics.put("activityCount", activityCount);
        statistics.put("activitySignupCount", signupCount);
        statistics.put("activityUpcomingCount", upcomingCount);
        statistics.put("activityOngoingCount", ongoingCount);
        statistics.put("activityEndedCount", endedCount);
        statistics.put("activityTotalViews", totalViews);
        statistics.put("upcomingCount", upcomingCount);
        statistics.put("ongoingCount", ongoingCount);
        statistics.put("endedCount", endedCount);
        statistics.put("totalParticipants", totalParticipants);
        statistics.put("totalViews", totalViews);
        statistics.put("avgParticipants", activityCount > 0 ? Math.round(totalParticipants * 1.0 / activityCount) : 0);
        statistics.put("statusDistribution", normalizeDistribution(campusActivityMapper.groupByStatus(), "未知状态"));
        statistics.put("categoryDistribution", normalizeDistribution(campusActivityMapper.groupByCategory(), "未分类"));
        statistics.put("typeDistribution", normalizeDistribution(campusActivityMapper.groupByType(), "未知类型"));
        statistics.put("activityTrend", fillLast7Days(campusActivityMapper.countCreatedByDayLast7Days()));
        statistics.put("signupTrend", fillLast7Days(activitySignupMapper.countSignupsByDayLast7Days()));
        statistics.put("topActivities", normalizeTopActivities(campusActivityMapper.findTopByParticipants(5)));

        List<Map<String, Object>> contentDistribution = new ArrayList<>();
        contentDistribution.add(distributionItem("帖子", postMapper.countAll()));
        contentDistribution.add(distributionItem("商品", goodsMapper.countAll()));
        contentDistribution.add(distributionItem("学习资料", materialMapper.countAll()));
        contentDistribution.add(distributionItem("评论", commentMapper.countAll()));
        contentDistribution.add(distributionItem("活动", activityCount));
        statistics.put("contentDistribution", contentDistribution);

        return Result.success(statistics);
    }

    public Result<?> getDashboardAnalytics() {
        return getStatistics();
    }

    private Map<String, Object> distributionItem(String name, Number value) {
        Map<String, Object> item = new HashMap<>();
        item.put("name", name);
        item.put("value", value != null ? value.intValue() : 0);
        return item;
    }

    private List<Map<String, Object>> normalizeTopActivities(List<Map<String, Object>> rows) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (rows == null) {
            return result;
        }
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", getMapValue(row, "id", "ID"));
            item.put("title", getMapValue(row, "title", "TITLE"));
            item.put("currentParticipants", toInt(getMapValue(row, "currentParticipants", "CURRENTPARTICIPANTS")));
            item.put("viewCount", toInt(getMapValue(row, "viewCount", "VIEWCOUNT")));
            result.add(item);
        }
        return result;
    }

    private Object getMapValue(Map<String, Object> row, String... keys) {
        for (String key : keys) {
            if (row.containsKey(key) && row.get(key) != null) {
                return row.get(key);
            }
        }
        return null;
    }

    private int toInt(Object value) {
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    private List<Map<String, Object>> normalizeDistribution(List<Map<String, Object>> rows, String emptyLabel) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (rows == null) {
            return result;
        }
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new HashMap<>();
            Object name = row.get("NAME") != null ? row.get("NAME") : row.get("name");
            Object value = row.get("VALUE") != null ? row.get("VALUE") : row.get("value");
            String label = name == null || String.valueOf(name).trim().isEmpty() ? emptyLabel : String.valueOf(name);
            item.put("name", label);
            item.put("value", value instanceof Number ? ((Number) value).intValue() : 0);
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> fillLast7Days(List<Map<String, Object>> rows) {
        Map<String, Integer> countMap = new HashMap<>();
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                Object date = row.get("DATE") != null ? row.get("DATE") : row.get("date");
                Object count = row.get("COUNT") != null ? row.get("COUNT") : row.get("count");
                if (date != null) {
                    countMap.put(String.valueOf(date), count instanceof Number ? ((Number) count).intValue() : 0);
                }
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            String date = today.minusDays(i).format(formatter);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("date", date);
            item.put("count", countMap.getOrDefault(date, 0));
            result.add(item);
        }
        return result;
    }

    // ===== 用户管理 =====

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
    public Result<?> updateUserStatus(Long id, Integer status) {
        User user = userMapper.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        userMapper.updateStatus(id, status);
        return Result.success("操作成功");
    }

    @Transactional
    public Result<?> deleteUser(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 删除该用户的评论点赞
        commentLikeMapper.deleteByUserId(id);
        // 删除该用户的评论（及其子评论）
        List<Long> commentIds = commentMapper.findIdsByUserId(id);
        for (Long cid : commentIds) {
            commentLikeMapper.deleteByCommentId(cid);
            commentMapper.deleteById(cid);
        }
        commentMapper.deleteByUserId(id);
        // 删除帖子相关的点赞、收藏、评论
        List<Long> postIds = postMapper.findIdsByUserId(id);
        for (Long pid : postIds) {
            postLikeMapper.deleteByPostId(pid);
            postCollectMapper.deleteByPostId(pid);
            commentMapper.deleteByTarget("post", pid);
        }
        postMapper.deleteByUserId(id);
        // 删除商品相关的点赞、收藏
        List<Long> goodsIds = goodsMapper.findIdsByUserId(id);
        for (Long gid : goodsIds) {
            goodsLikeMapper.deleteByGoodsId(gid);
            goodsCollectMapper.deleteByGoodsId(gid);
        }
        goodsMapper.deleteByUserId(id);
        // 删除资料相关的点赞、收藏
        materialLikeMapper.deleteByUserId(id);
        materialCollectMapper.deleteByUserId(id);
        materialMapper.deleteByUserId(id);
        // 删除关注关系
        followMapper.deleteByUserId(id);
        // 删除消息
        messageMapper.deleteByUserId(id);
        // 删除学习记录
        studyRecordMapper.deleteByUserId(id);
        studyClockMapper.deleteByUserId(id);
        studyTaskMapper.deleteByUserId(id);
        // 删除职业报告
        userCareerReportMapper.deleteByUserId(id);
        // 删除用户
        userMapper.deleteById(id);
        return Result.success("删除成功");
    }

    // ===== 帖子管理 =====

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
        postLikeMapper.deleteByPostId(id);
        postCollectMapper.deleteByPostId(id);
        commentMapper.deleteByTarget("post", id);
        postMapper.deleteById(id);
        return Result.success("删除成功");
    }

    // ===== 商品管理 =====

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
        goodsLikeMapper.deleteByGoodsId(id);
        goodsCollectMapper.deleteByGoodsId(id);
        goodsMapper.deleteById(id);
        return Result.success("删除成功");
    }

    // ===== 资料管理 =====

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
        materialLikeMapper.deleteByMaterialId(id);
        materialCollectMapper.deleteByMaterialId(id);
        materialMapper.deleteById(id);
        return Result.success("删除成功");
    }

    // ===== 评论管理 =====

    public Result<?> getAdminCommentList() {
        return Result.success(commentMapper.findAllForAdmin());
    }

    @Transactional
    public Result<?> adminDeleteComment(Long id) {
        commentLikeMapper.deleteByCommentId(id);
        commentMapper.deleteById(id);
        return Result.success("删除成功");
    }

    // ===== 图片更新 =====

    @Transactional
    public Result<?> batchUpdatePostImages(Long id, String images) {
        if (images != null && !images.isEmpty()) {
            postMapper.updateImages(id, images);
        }
        return Result.success("批量更新成功");
    }

    @Transactional
    public Result<?> batchUpdateGoodsImages(Long id, String images) {
        if (images != null && !images.isEmpty()) {
            goodsMapper.updateImages(id, images);
        }
        return Result.success("批量更新成功");
    }

    // ===== 活动管理 =====

    public Result<?> getAdminActivityList() {
        return Result.success(campusActivityMapper.findAllForAdmin());
    }

    @Transactional
    public Result<?> adminDeleteActivity(Long id) {
        activitySignupMapper.deleteByActivityId(id);
        campusActivityMapper.deleteById(id);
        return Result.success("删除成功");
    }

    public Result<?> getAdminActivitySignups() {
        return Result.success(activitySignupMapper.findAllForAdmin());
    }

    @Transactional
    public Result<?> adminDeleteActivitySignup(Long id) {
        ActivitySignup signup = activitySignupMapper.findById(id);
        if (signup == null || !"joined".equals(signup.getStatus())) {
            return Result.error("报名记录不存在");
        }
        activitySignupMapper.deleteById(id);
        campusActivityMapper.decrementParticipants(signup.getActivityId());
        return Result.success("删除成功");
    }
}
