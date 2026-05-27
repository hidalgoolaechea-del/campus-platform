-- H2 数据库初始化数据
-- 校园智友-智慧校园综合服务平台

-- 插入用户数据
INSERT INTO sys_user (username, password, nickname, avatar, email, phone, role) VALUES
('zhangsan', '123456', '张三', 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhangsan', 'zhangsan@campus.edu', '13800138001', 'user'),
('admin', 'admin123456', '超级管理员', 'https://api.dicebear.com/7.x/avataaars/svg?seed=admin', 'admin@campus.edu', '13800138000', 'admin'),
('lisi', '123456', '李四', 'https://api.dicebear.com/7.x/avataaars/svg?seed=lisi', 'lisi@campus.edu', '13800138002', 'user'),
('wangwu', '123456', '王五', 'https://api.dicebear.com/7.x/avataaars/svg?seed=wangwu', 'wangwu@campus.edu', '13800138003', 'user'),
('zhaoliu', '123456', '赵六', 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhaoliu', 'zhaoliu@campus.edu', '13800138004', 'user'),
('sunqi', '123456', '孙七', 'https://api.dicebear.com/7.x/avataaars/svg?seed=sunqi', 'sunqi@campus.edu', '13800138005', 'user');

-- 插入帖子分类
INSERT INTO category (name, description, type, icon, sort) VALUES
('校园闲聊', '分享校园内的有趣故事和日常', 'post', 'chat', 1),
('求助答疑', '学习和生活问题的求助与解答', 'post', 'help', 2),
('活动组队', '校园活动的组织和组队', 'post', 'team', 3),
('失物招领', '遗失物品的寻找和招领', 'post', 'found', 4),
('经验分享', '学习和生活经验的分享', 'post', 'share', 5),
('其他', '其他话题', 'post', 'more', 6);

-- 插入商品分类
INSERT INTO category (name, description, type, icon, sort) VALUES
('数码电子', '手机、电脑、平板等数码产品', 'goods', 'phone', 1),
('教材书籍', '教材、参考书、小说等', 'goods', 'book', 2),
('生活日用', '日用品、收纳、装饰等', 'goods', 'home', 3),
('服饰穿搭', '衣服、鞋子、配件等', 'goods', 'shirt', 4),
('运动文娱', '运动器材、乐器、娱乐用品等', 'goods', 'sports', 5),
('其他', '其他类别', 'goods', 'more', 6);

-- 插入资料分类
INSERT INTO category (name, description, type, icon, sort) VALUES
('编程资料', '编程相关学习资料', 'material', 'code', 1),
('考研资料', '考研复习资料', 'material', 'graduate', 2),
('四六级资料', '英语四六级备考资料', 'material', 'english', 3),
('专业课资料', '各专业课程资料', 'material', 'book', 4),
('其他资料', '其他学习资料', 'material', 'file', 5);

-- 插入学习资料数据
INSERT INTO material (user_id, category_id, title, description, file_url, file_type, file_size, view_count, download_count, like_count, collect_count, status) VALUES
(1, 1, 'Java基础教程', 'Java编程语言的基础教程，适合初学者', 'https://example.com/java-tutorial.pdf', 'pdf', 10485760, 100, 50, 20, 10, '1'),
(2, 1, 'Python编程入门', 'Python语言的入门教程，包含基础语法和实例', 'https://example.com/python-intro.pdf', 'pdf', 8388608, 150, 75, 30, 15, '1'),
(3, 2, '考研数学复习资料', '考研数学的复习资料，包含历年真题和解析', 'https://example.com/math-review.docx', 'docx', 5242880, 200, 100, 40, 20, '1'),
(4, 3, '英语四级词汇', '英语四级考试的词汇汇总，包含释义和例句', 'https://example.com/english-vocab.pptx', 'pptx', 7340032, 120, 60, 25, 12, '1'),
(5, 4, '操作系统原理', '操作系统的基本原理和概念，适合计算机专业学生', 'https://example.com/os-principles.pdf', 'pdf', 9437184, 80, 40, 15, 8, '1');

-- 插入帖子数据
INSERT INTO post (user_id, category_id, title, content, view_count, like_count, comment_count, collect_count, status, is_top) VALUES
(1, 1, '校园生活分享', '今天是开学第一天，感觉校园生活很精彩！', 120, 35, 15, 8, 1, 0),
(2, 2, '求助：高数题不会做', '这道高数题太难了，有没有学霸能帮我解答一下？', 85, 20, 12, 5, 1, 0),
(3, 3, '周末篮球活动组队', '周末想去打篮球，有没有志同道合的朋友一起？', 150, 45, 25, 18, 1, 0),
(4, 4, '失物招领：捡到学生证', '在图书馆捡到一张学生证，失主请联系我', 200, 30, 10, 6, 1, 0),
(5, 5, '考研经验分享', '分享一下我去年考研的经验，希望对大家有帮助', 300, 80, 40, 30, 1, 0);

-- 插入商品数据
INSERT INTO goods (user_id, category_id, title, description, price, original_price, item_condition, location, contact, view_count, like_count, collect_count, status) VALUES
(1, 1, 'MacBook Pro 2021', '自用MacBook Pro，几乎全新，配置16G+512G', 12000, 14999, '几乎全新', '图书馆门口', '13800138001', 80, 25, 15, 1),
(2, 2, '高等数学同济版', '几乎全新的高等数学教材，适合大一新生', 20, 55, '几乎全新', '食堂门口', '13800138002', 150, 30, 18, 1),
(3, 3, '宿舍收纳神器', '全新的宿舍收纳箱，四个一套，便宜出', 50, 80, '全新', '宿舍楼下', '13800138003', 100, 40, 20, 1),
(4, 4, '篮球鞋转让', '42码耐克篮球鞋，只穿过几次，几乎全新', 300, 599, '几乎全新', '体育馆门口', '13800138004', 200, 55, 25, 1),
(5, 5, '吉他转让', '雅马哈F310吉他，使用一年，保养良好', 600, 899, '九成新', '艺术楼门口', '13800138005', 120, 35, 16, 1);