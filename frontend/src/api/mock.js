// Mock数据，用于模拟后端API响应

// 模拟学习记录数据
let mockRecords = JSON.parse(localStorage.getItem('mockRecords')) || [
  // 小明的学习记录
  { id: 1, userId: 1, username: 'xiaoming', nickname: '小明同学', userAvatar: '/images/avatar-1.svg', type: '编程', startTime: '2026-04-15T10:00:00', endTime: '2026-04-15T11:30:00', duration: 90 },
  { id: 2, userId: 1, username: 'xiaoming', nickname: '小明同学', userAvatar: '/images/avatar-1.svg', type: '英语', startTime: '2026-04-16T09:00:00', endTime: '2026-04-16T10:20:00', duration: 80 },
  { id: 3, userId: 1, username: 'xiaoming', nickname: '小明同学', userAvatar: '/images/avatar-1.svg', type: '编程', startTime: '2026-04-17T14:00:00', endTime: '2026-04-17T16:30:00', duration: 150 },
  { id: 4, userId: 1, username: 'xiaoming', nickname: '小明同学', userAvatar: '/images/avatar-1.svg', type: '数学', startTime: '2026-04-18T16:00:00', endTime: '2026-04-18T17:10:00', duration: 70 },
  { id: 5, userId: 1, username: 'xiaoming', nickname: '小明同学', userAvatar: '/images/avatar-1.svg', type: '英语', startTime: '2026-04-19T08:00:00', endTime: '2026-04-19T09:00:00', duration: 60 },
  { id: 6, userId: 1, username: 'xiaoming', nickname: '小明同学', userAvatar: '/images/avatar-1.svg', type: '编程', startTime: '2026-04-20T19:00:00', endTime: '2026-04-20T20:10:00', duration: 70 },
  { id: 7, userId: 1, username: 'xiaoming', nickname: '小明同学', userAvatar: '/images/avatar-1.svg', type: '数学', startTime: '2026-04-21T11:00:00', endTime: '2026-04-21T12:30:00', duration: 90 },
  // 小李的学习记录
  { id: 8, userId: 2, username: 'lixueba', nickname: '学霸小李', userAvatar: '/images/avatar-2.svg', type: '数学', startTime: '2026-04-15T08:00:00', endTime: '2026-04-15T10:00:00', duration: 120 },
  { id: 9, userId: 2, username: 'lixueba', nickname: '学霸小李', userAvatar: '/images/avatar-2.svg', type: '英语', startTime: '2026-04-16T14:00:00', endTime: '2026-04-16T15:30:00', duration: 90 },
  { id: 10, userId: 2, username: 'lixueba', nickname: '学霸小李', userAvatar: '/images/avatar-2.svg', type: '数学', startTime: '2026-04-17T09:00:00', endTime: '2026-04-17T11:00:00', duration: 120 },
  { id: 11, userId: 2, username: 'lixueba', nickname: '学霸小李', userAvatar: '/images/avatar-2.svg', type: '编程', startTime: '2026-04-18T10:00:00', endTime: '2026-04-18T12:30:00', duration: 150 },
  { id: 12, userId: 2, username: 'lixueba', nickname: '学霸小李', userAvatar: '/images/avatar-2.svg', type: '英语', startTime: '2026-04-19T15:00:00', endTime: '2026-04-19T16:30:00', duration: 90 },
  { id: 13, userId: 2, username: 'lixueba', nickname: '学霸小李', userAvatar: '/images/avatar-2.svg', type: '数学', startTime: '2026-04-20T08:00:00', endTime: '2026-04-20T10:00:00', duration: 120 },
  { id: 14, userId: 2, username: 'lixueba', nickname: '学霸小李', userAvatar: '/images/avatar-2.svg', type: '编程', startTime: '2026-04-21T14:00:00', endTime: '2026-04-21T16:00:00', duration: 120 }
];
let recordIdCounter = mockRecords.length > 0 ? Math.max(...mockRecords.map(r => r.id)) + 1 : 1;

// 模拟打卡记录数据
let mockClocks = JSON.parse(localStorage.getItem('mockClocks')) || [
  // 小明的打卡记录
  { id: 1, userId: 1, username: 'xiaoming', nickname: '小明同学', clockTime: '2026-04-15T07:30:00' },
  { id: 2, userId: 1, username: 'xiaoming', nickname: '小明同学', clockTime: '2026-04-16T07:45:00' },
  { id: 3, userId: 1, username: 'xiaoming', nickname: '小明同学', clockTime: '2026-04-17T07:35:00' },
  { id: 4, userId: 1, username: 'xiaoming', nickname: '小明同学', clockTime: '2026-04-18T07:50:00' },
  { id: 5, userId: 1, username: 'xiaoming', nickname: '小明同学', clockTime: '2026-04-19T07:40:00' },
  { id: 6, userId: 1, username: 'xiaoming', nickname: '小明同学', clockTime: '2026-04-20T07:30:00' },
  { id: 7, userId: 1, username: 'xiaoming', nickname: '小明同学', clockTime: '2026-04-21T07:25:00' },
  // 小李的打卡记录
  { id: 8, userId: 2, username: 'lixueba', nickname: '学霸小李', clockTime: '2026-04-15T06:30:00' },
  { id: 9, userId: 2, username: 'lixueba', nickname: '学霸小李', clockTime: '2026-04-16T06:45:00' },
  { id: 10, userId: 2, username: 'lixueba', nickname: '学霸小李', clockTime: '2026-04-17T06:35:00' },
  { id: 11, userId: 2, username: 'lixueba', nickname: '学霸小李', clockTime: '2026-04-18T06:50:00' },
  { id: 12, userId: 2, username: 'lixueba', nickname: '学霸小李', clockTime: '2026-04-19T06:40:00' },
  { id: 13, userId: 2, username: 'lixueba', nickname: '学霸小李', clockTime: '2026-04-20T06:30:00' },
  { id: 14, userId: 2, username: 'lixueba', nickname: '学霸小李', clockTime: '2026-04-21T06:25:00' }
];
let clockIdCounter = mockClocks.length > 0 ? Math.max(...mockClocks.map(c => c.id)) + 1 : 1;

// 模拟点赞数据
let mockLikes = JSON.parse(localStorage.getItem('mockLikes')) || [];

// 模拟收藏数据
let mockCollects = JSON.parse(localStorage.getItem('mockCollects')) || [];

// 模拟评论数据
let mockComments = JSON.parse(localStorage.getItem('mockComments')) || [];
let commentIdCounter = mockComments.length > 0 ? Math.max(...mockComments.map(c => c.id)) + 1 : 1;

// 从localStorage加载ID计数器
let messageIdCounter = parseInt(localStorage.getItem('messageIdCounter')) || 1;
let conversationIdCounter = parseInt(localStorage.getItem('conversationIdCounter')) || 1;

// 模拟私信会话数据
let mockConversations = JSON.parse(localStorage.getItem('mockConversations')) || [
  {
    id: 1,
    user1Id: 6, // 管理员
    user2Id: 1, // 小明
    lastMessage: '你好，小明同学！',
    lastMessageTime: new Date('2026-04-21T10:00:00'),
    unreadCount: 0
  },
  {
    id: 2,
    user1Id: 6, // 管理员
    user2Id: 2, // 小李
    lastMessage: '学霸小李，最近学习怎么样？',
    lastMessageTime: new Date('2026-04-21T09:30:00'),
    unreadCount: 0
  },
  {
    id: 3,
    user1Id: 6, // 管理员
    user2Id: 3, // 校园记者
    lastMessage: '校园记者，最近有什么新闻吗？',
    lastMessageTime: new Date('2026-04-21T09:00:00'),
    unreadCount: 0
  },
  // 小明和小李的会话
  {
    id: 4,
    user1Id: 1, // 小明
    user2Id: 2, // 小李
    lastMessage: '在吗？',
    lastMessageTime: new Date('2026-04-21T11:00:00'),
    unreadCount: 0
  },
  // 小明和校园记者的会话
  {
    id: 5,
    user1Id: 1, // 小明
    user2Id: 3, // 校园记者
    lastMessage: '最近有什么新闻吗？',
    lastMessageTime: new Date('2026-04-21T12:00:00'),
    unreadCount: 0
  }
];

// 确保conversationIdCounter正确初始化
if (mockConversations.length > 0) {
  const maxId = Math.max(...mockConversations.map(c => c.id));
  if (maxId >= conversationIdCounter) {
    conversationIdCounter = maxId + 1;
  }
}

// 保存初始会话数据到localStorage
if (!localStorage.getItem('mockConversations')) {
  localStorage.setItem('mockConversations', JSON.stringify(mockConversations));
  localStorage.setItem('conversationIdCounter', conversationIdCounter.toString());
}

// 模拟私信消息数据
let mockMessages = JSON.parse(localStorage.getItem('mockMessages')) || [
  // 管理员和小明的聊天
  {
    id: 1,
    senderId: 6, // 管理员
    receiverId: 1, // 小明
    content: '你好，小明同学！',
    senderAvatar: '/images/avatar-admin.svg',
    createTime: new Date('2026-04-21T10:00:00'),
    isRead: true
  },
  {
    id: 2,
    senderId: 1, // 小明
    receiverId: 6, // 管理员
    content: '管理员好！有什么事吗？',
    senderAvatar: '/images/avatar-1.svg',
    createTime: new Date('2026-04-21T10:01:00'),
    isRead: true
  },
  // 管理员和小李的聊天
  {
    id: 3,
    senderId: 6, // 管理员
    receiverId: 2, // 小李
    content: '学霸小李，最近学习怎么样？',
    senderAvatar: '/images/avatar-admin.svg',
    createTime: new Date('2026-04-21T09:30:00'),
    isRead: true
  },
  {
    id: 4,
    senderId: 2, // 小李
    receiverId: 6, // 管理员
    content: '学习还可以，谢谢关心！',
    senderAvatar: '/images/avatar-2.svg',
    createTime: new Date('2026-04-21T09:31:00'),
    isRead: true
  },
  // 管理员和校园记者的聊天
  {
    id: 5,
    senderId: 6, // 管理员
    receiverId: 3, // 校园记者
    content: '校园记者，最近有什么新闻吗？',
    senderAvatar: '/images/avatar-admin.svg',
    createTime: new Date('2026-04-21T09:00:00'),
    isRead: true
  },
  {
    id: 6,
    senderId: 3, // 校园记者
    receiverId: 6, // 管理员
    content: '最近学校要举办摄影大赛，我正在准备报道！',
    senderAvatar: '/images/avatar-3.svg',
    createTime: new Date('2026-04-21T09:01:00'),
    isRead: true
  },
  // 小明和小李的聊天
  {
    id: 7,
    senderId: 1, // 小明
    receiverId: 2, // 小李
    content: '在吗？',
    senderAvatar: '/images/avatar-1.svg',
    createTime: new Date('2026-04-21T11:00:00'),
    isRead: true
  },
  {
    id: 8,
    senderId: 2, // 小李
    receiverId: 1, // 小明
    content: '在的，有什么事吗？',
    senderAvatar: '/images/avatar-2.svg',
    createTime: new Date('2026-04-21T11:01:00'),
    isRead: true
  },
  // 小明和校园记者的聊天
  {
    id: 9,
    senderId: 1, // 小明
    receiverId: 3, // 校园记者
    content: '最近有什么新闻吗？',
    senderAvatar: '/images/avatar-1.svg',
    createTime: new Date('2026-04-21T12:00:00'),
    isRead: true
  },
  {
    id: 10,
    senderId: 3, // 校园记者
    receiverId: 1, // 小明
    content: '有啊，学校要举办摄影大赛，你要不要参加？',
    senderAvatar: '/images/avatar-3.svg',
    createTime: new Date('2026-04-21T12:01:00'),
    isRead: true
  }
];

// 确保messageIdCounter正确初始化
if (mockMessages.length > 0) {
  const maxId = Math.max(...mockMessages.map(m => m.id));
  if (maxId >= messageIdCounter) {
    messageIdCounter = maxId + 1;
  }
}

// 保存初始消息数据到localStorage
if (!localStorage.getItem('mockMessages')) {
  localStorage.setItem('mockMessages', JSON.stringify(mockMessages));
  localStorage.setItem('messageIdCounter', messageIdCounter.toString());
}

// 模拟关注数据
let mockFollows = JSON.parse(localStorage.getItem('mockFollows')) || [
  { followerId: 1, followingId: 2 }, // 小明关注小李
  { followerId: 2, followingId: 1 }, // 小李关注小明（互相关注，是好友）
  { followerId: 1, followingId: 3 }, // 小明关注校园记者
  { followerId: 1, followingId: 4 }, // 小明关注数码达人
  { followerId: 3, followingId: 1 }, // 校园记者关注小明（互相关注，是好友）
  { followerId: 6, followingId: 1 }, // 管理员关注小明
  { followerId: 6, followingId: 2 }, // 管理员关注小李
  { followerId: 6, followingId: 3 }, // 管理员关注校园记者
  { followerId: 1, followingId: 6 }, // 小明关注管理员（互相关注，是好友）
  { followerId: 2, followingId: 6 }, // 小李关注管理员（互相关注，是好友）
];

// 保存初始关注数据到localStorage
if (!localStorage.getItem('mockFollows')) {
  localStorage.setItem('mockFollows', JSON.stringify(mockFollows));
}

// 保存初始学习记录和打卡记录到localStorage
if (!localStorage.getItem('mockRecords')) {
  localStorage.setItem('mockRecords', JSON.stringify(mockRecords));
  localStorage.setItem('recordIdCounter', recordIdCounter.toString());
}

if (!localStorage.getItem('mockClocks')) {
  localStorage.setItem('mockClocks', JSON.stringify(mockClocks));
  localStorage.setItem('clockIdCounter', clockIdCounter.toString());
}

// 模拟帖子数据
const mockPosts = JSON.parse(localStorage.getItem('mockPosts')) || [];
let postIdCounter = mockPosts.length > 0 ? Math.max(...mockPosts.map(p => p.id)) + 1 : 1;

// 模拟商品数据
const mockGoods = JSON.parse(localStorage.getItem('mockGoods')) || [];
let goodsIdCounter = mockGoods.length > 0 ? Math.max(...mockGoods.map(g => g.id)) + 1 : 1;

// 模拟学习资料数据
const mockMaterials = JSON.parse(localStorage.getItem('mockMaterials')) || [];
let materialIdCounter = mockMaterials.length > 0 ? Math.max(...mockMaterials.map(m => m.id)) + 1 : 1;

// 保存初始帖子、商品和学习资料数据到localStorage
if (!localStorage.getItem('mockPosts')) {
  localStorage.setItem('mockPosts', JSON.stringify(mockPosts));
  localStorage.setItem('postIdCounter', postIdCounter.toString());
}

if (!localStorage.getItem('mockGoods')) {
  localStorage.setItem('mockGoods', JSON.stringify(mockGoods));
  localStorage.setItem('goodsIdCounter', goodsIdCounter.toString());
}

if (!localStorage.getItem('mockMaterials')) {
  localStorage.setItem('mockMaterials', JSON.stringify(mockMaterials));
  localStorage.setItem('materialIdCounter', materialIdCounter.toString());
}

// 从localStorage加载用户数据
const mockUsersData = JSON.parse(localStorage.getItem('mockUsersData')) || {
  1: {
    id: 1,
    username: 'xiaoming',
    nickname: '小明同学',
    avatar: '/images/avatar-1.svg',
    email: 'xiaoming@example.com',
    phone: '13800138001',
    role: 'user',
    isMuted: false
  },
  2: {
    id: 2,
    username: 'lixueba',
    nickname: '学霸小李',
    avatar: '/images/avatar-2.svg',
    email: 'lixueba@example.com',
    phone: '13800138002',
    role: 'user',
    isMuted: false
  },
  3: {
    id: 3,
    username: 'campusreporter',
    nickname: '校园记者',
    avatar: '/images/avatar-3.svg',
    email: 'campusreporter@example.com',
    phone: '13800138003',
    role: 'user',
    isMuted: false
  },
  4: {
    id: 4,
    username: 'techmaster',
    nickname: '数码达人',
    avatar: '/images/avatar-4.svg',
    email: 'techmaster@example.com',
    phone: '13800138004',
    role: 'user',
    isMuted: false
  },
  5: {
    id: 5,
    username: 'secondhand',
    nickname: '二手小能手',
    avatar: '/images/avatar-5.svg',
    email: 'secondhand@example.com',
    phone: '13800138005',
    role: 'user',
    isMuted: false
  },
  6: {
    id: 6,
    username: 'admin',
    nickname: '超级管理员',
    avatar: '/images/avatar-admin.svg',
    email: 'admin@example.com',
    phone: '13800138006',
    role: 'admin',
    isMuted: false
  }
};

// 保存初始用户数据到localStorage
if (!localStorage.getItem('mockUsersData')) {
  localStorage.setItem('mockUsersData', JSON.stringify(mockUsersData));
}

// 保存初始学习记录数据到localStorage
if (!localStorage.getItem('mockRecords')) {
  localStorage.setItem('mockRecords', JSON.stringify(mockRecords));
  localStorage.setItem('recordIdCounter', recordIdCounter.toString());
}

// 保存初始打卡记录数据到localStorage
if (!localStorage.getItem('mockClocks')) {
  localStorage.setItem('mockClocks', JSON.stringify(mockClocks));
  localStorage.setItem('clockIdCounter', clockIdCounter.toString());
}

// 初始化真实数据（如果为空）
const initializeRealData = () => {
  if (mockPosts.length > 0 || mockGoods.length > 0 || mockMaterials.length > 0) {
    return;
  }

  const realPosts = [
    { id: 1, userId: 1, username: 'xiaoming', nickname: '小明同学', userAvatar: '/images/avatar-1.svg', categoryId: 1, categoryName: '学习交流', title: 'Java并发编程入门指南，分享我的学习笔记', content: '最近在学习Java并发编程，整理了一份详细的学习笔记。包括synchronized关键字的用法、volatile的内存语义、Lock接口的使用等。希望对正在学习并发编程的同学们有帮助！', images: ['/images/post-java.svg'], viewCount: 156, likeCount: 23, commentCount: 5, createTime: new Date('2026-04-18T10:30:00') },
    { id: 2, userId: 2, username: 'lixueba', nickname: '学霸小李', userAvatar: '/images/avatar-2.svg', categoryId: 1, categoryName: '学习交流', title: 'Python数据分析入门，从零开始学习Pandas', content: '作为一只数据分析小白，最近开始学习Python的Pandas库。从Series和DataFrame开始，一步步学习数据清洗、筛选、聚合等操作。强烈推荐新手从官方教程开始！', images: ['/images/post-python.svg'], viewCount: 203, likeCount: 31, commentCount: 8, createTime: new Date('2026-04-17T14:20:00') },
    { id: 3, userId: 3, username: 'campusreporter', nickname: '校园记者', userAvatar: '/images/avatar-3.svg', categoryId: 3, categoryName: '活动通知', title: '校园摄影大赛开始啦！丰厚奖品等你拿', content: '为丰富校园文化生活，展现校园之美，学校决定举办第七届校园摄影大赛！一等奖可获得拍立得相机一台，欢迎大家踊跃投稿，截止日期5月15日。', images: ['/images/post-camera.svg'], viewCount: 428, likeCount: 67, commentCount: 23, createTime: new Date('2026-04-16T09:00:00') },
    { id: 4, userId: 1, username: 'xiaoming', nickname: '小明同学', userAvatar: '/images/avatar-1.svg', categoryId: 2, categoryName: '生活分享', title: '宿舍生存指南：如何和室友和谐相处', content: '大学四年，室友是最亲近的人。分享几点和室友相处的经验：保持卫生、尊重隐私、学会沟通、有矛盾及时解决。希望学弟学妹们都能收获珍贵的室友情！', images: ['/images/post-dorm.svg'], viewCount: 312, likeCount: 45, commentCount: 12, createTime: new Date('2026-04-15T20:15:00') },
    { id: 5, userId: 4, username: 'techmaster', nickname: '数码达人', userAvatar: '/images/avatar-4.svg', categoryId: 2, categoryName: '生活分享', title: '2026年最值得入手的数码好物清单', content: '作为一名数码爱好者，今天来分享今年最值得入手的几款产品：降噪耳机、机械键盘、便携显示器、智能手表。每款都是精挑细选，性价比极高！', images: ['/images/post-tech.svg'], viewCount: 567, likeCount: 89, commentCount: 34, createTime: new Date('2026-04-14T16:45:00') },
    { id: 6, userId: 2, username: 'lixueba', nickname: '学霸小李', userAvatar: '/images/avatar-2.svg', categoryId: 4, categoryName: '问题求助', title: '期末复习时间紧张，求高效复习方法', content: '期末考试月来了，课业压力突然变大。每天复习时间有限，想请教各位学霸，有什么高效的复习方法可以分享吗？时间管理和记忆技巧都可以，谢谢！', images: ['/images/post-study.svg'], viewCount: 189, likeCount: 28, commentCount: 15, createTime: new Date('2026-04-13T11:30:00') },
    { id: 7, userId: 5, username: 'secondhand', nickname: '二手小能手', userAvatar: '/images/avatar-5.svg', categoryId: 3, categoryName: '活动通知', title: '毕业季跳蚤市场招募摊主，免费报名', content: '又是一年毕业季！学校将在4月底举办毕业跳蚤市场，现面向全校招募摊主。免费报名、提供桌椅，毕业生们赶紧来，把闲置物品传递给学弟学妹吧！', images: ['/images/post-market.svg'], viewCount: 345, likeCount: 52, commentCount: 19, createTime: new Date('2026-04-12T08:20:00') },
    { id: 8, userId: 3, username: 'campusreporter', nickname: '校园记者', userAvatar: '/images/avatar-3.svg', categoryId: 2, categoryName: '生活分享', title: '大学食堂隐藏美食大公开，建议收藏', content: '吃在大学！这学期把食堂吃了个遍，发现了几个超好吃的隐藏美食：二楼的红烧牛肉面、三楼的麻辣香锅、还有清真食堂的羊肉串，价格实惠味道一绝！', images: ['/images/post-food.svg'], viewCount: 623, likeCount: 98, commentCount: 42, createTime: new Date('2026-04-11T12:00:00') },
    { id: 9, userId: 4, username: 'techmaster', nickname: '数码达人', userAvatar: '/images/avatar-4.svg', categoryId: 1, categoryName: '学习交流', title: 'VS Code必备插件推荐，提升编码效率', content: '使用VS Code两年了，整理了一份必装插件清单：GitLens、Prettier、ESLint、Live Share、Paste JSON as Code等。安装这些插件后，编码效率提升明显！', images: ['/images/post-vscode.svg'], viewCount: 287, likeCount: 41, commentCount: 16, createTime: new Date('2026-04-10T15:30:00') },
    { id: 10, userId: 5, username: 'secondhand', nickname: '二手小能手', userAvatar: '/images/avatar-5.svg', categoryId: 3, categoryName: '活动通知', title: '校园篮球赛即将开赛，诚招志愿者', content: '校篮球赛将于5月初举行，现招募20名志愿者。负责计时计分、场地布置、后勤保障等工作。报名可获得志愿者证书和精美礼品，感兴趣的快来！', images: ['/images/post-basketball.svg'], viewCount: 198, likeCount: 33, commentCount: 9, createTime: new Date('2026-04-09T17:45:00') }
  ];

  const realGoods = [
    { id: 1, userId: 1, username: 'xiaoming', nickname: '小明同学', userAvatar: '/images/avatar-1.svg', categoryId: 2, categoryName: '书籍资料', title: '考研数学复习资料全套，95新', content: '考研数学复习资料，包括高数、线代、概率论全套教材和习题集。教材有少量笔记，习题集几乎全新。原价300+元，现价120元出。', price: 120, itemCondition: 2, images: ['/images/goods-book.svg'], viewCount: 89, collectCount: 15, createTime: new Date('2026-04-17T10:00:00') },
    { id: 2, userId: 2, username: 'lixueba', nickname: '学霸小李', userAvatar: '/images/avatar-2.svg', categoryId: 1, categoryName: '数码产品', title: 'AirPods Pro 2代，9成新', content: '苹果AirPods Pro 2代，充电盒有轻微划痕，耳机无任何问题。附送原装充电线。官方在保到年底。现价980元出，可小刀。', price: 980, itemCondition: 3, images: ['/images/goods-airpods.svg'], viewCount: 156, collectCount: 28, createTime: new Date('2026-04-16T14:30:00') },
    { id: 3, userId: 3, username: 'campusreporter', nickname: '校园记者', userAvatar: '/images/avatar-3.svg', categoryId: 3, categoryName: '生活用品', title: '宿舍小型冰箱，制冰制冷两用', content: '宿舍用小型冰箱，30L容量，制冰制冷两用。大三买的，现在毕业季出。制冷效果很好，适合宿舍用。150元自提。', price: 150, itemCondition: 2, images: ['/images/goods-fridge.svg'], viewCount: 67, collectCount: 12, createTime: new Date('2026-04-15T09:15:00') },
    { id: 4, userId: 4, username: 'techmaster', nickname: '数码达人', userAvatar: '/images/avatar-4.svg', categoryId: 1, categoryName: '数码产品', title: '机械键盘ikbc C87，青轴', content: 'ikbc C87机械键盘，青轴，保养很好，键帽无油光。原装红轴可加钱换。毕业出，280元。送拔键器。', price: 280, itemCondition: 3, images: ['/images/goods-keyboard.svg'], viewCount: 134, collectCount: 22, createTime: new Date('2026-04-14T16:20:00') },
    { id: 5, userId: 5, username: 'secondhand', nickname: '二手小能手', userAvatar: '/images/avatar-5.svg', categoryId: 2, categoryName: '书籍资料', title: 'Python编程入门书籍，适合零基础', content: '《Python编程：从入门到实践》第二版，全新未拆封。买多了出一本，60元。同城可送货上门。', price: 60, itemCondition: 4, images: ['/images/goods-pythonbook.svg'], viewCount: 45, collectCount: 8, createTime: new Date('2026-04-13T11:45:00') },
    { id: 6, userId: 1, username: 'xiaoming', nickname: '小明同学', userAvatar: '/images/avatar-1.svg', categoryId: 4, categoryName: '运动装备', title: '羽毛球拍李宁N90，四把打包出', content: '李宁N90羽毛球拍四把，本人球友聚会购入，现在球友不玩了打包出。送专业羽线包和手胶。800元全套。', price: 800, itemCondition: 3, images: ['/images/goods-badminton.svg'], viewCount: 78, collectCount: 14, createTime: new Date('2026-04-12T13:00:00') },
    { id: 7, userId: 2, username: 'lixueba', nickname: '学霸小李', userAvatar: '/images/avatar-2.svg', categoryId: 2, categoryName: '书籍资料', title: 'acca教材全套，含课程视频', content: 'ACCA教材全套P1-P7，加课程视频。考完出，教材有笔记。一次性打包1500元，不分拆。可提供学习群。', price: 1500, itemCondition: 2, images: ['/images/goods-acca.svg'], viewCount: 56, collectCount: 9, createTime: new Date('2026-04-11T15:30:00') },
    { id: 8, userId: 3, username: 'campusreporter', nickname: '校园记者', userAvatar: '/images/avatar-3.svg', categoryId: 1, categoryName: '数码产品', title: '罗技G502鼠标，99新，线材齐全', content: '罗技G502 HERO游戏鼠标，99新，一直用保护垫。送原装线材和配重块。280元出，诚心可聊。', price: 280, itemCondition: 4, images: ['/images/goods-mouse.svg'], viewCount: 112, collectCount: 19, createTime: new Date('2026-04-10T10:15:00') },
    { id: 9, userId: 4, username: 'techmaster', nickname: '数码达人', userAvatar: '/images/avatar-4.svg', categoryId: 3, categoryName: '生活用品', title: '台灯+收纳架+床上桌打包出', content: '毕业出清：LED台灯1个、床上收纳架1个、床上小桌1个。打包100元，单出台灯50、架子30、桌子40。打包可送货上门。', price: 100, itemCondition: 2, images: ['/images/goods-desk.svg'], viewCount: 93, collectCount: 17, createTime: new Date('2026-04-09T09:00:00') },
    { id: 10, userId: 5, username: 'secondhand', nickname: '二手小能手', userAvatar: '/images/avatar-5.svg', categoryId: 4, categoryName: '运动装备', title: '瑜伽垫+哑铃套装，家用健身必备', content: '家用健身套装：瑜伽垫（183*61*0.6cm）、哑铃一对（2.5kg*2）、弹力带套装。买来没用几次，150元打包出。', price: 150, itemCondition: 3, images: ['/images/goods-yoga.svg'], viewCount: 67, collectCount: 11, createTime: new Date('2026-04-08T14:00:00') }
  ];

  const realMaterials = [
    { id: 1, userId: 1, username: 'xiaoming', nickname: '小明同学', userAvatar: '/images/avatar-1.svg', title: 'Java核心技术卷完整笔记PDF', description: '整理了《Java核心技术卷》的完整读书笔记，包含全部12章重点内容，适合面试复习和初学者入门。', fileUrl: '/images/material-java.svg', fileType: 'PDF', fileSize: '15.6MB', downloadCount: 234, likeCount: 56, viewCount: 567, createTime: new Date('2026-04-18T08:00:00') },
    { id: 2, userId: 2, username: 'lixueba', nickname: '学霸小李', userAvatar: '/images/avatar-2.svg', title: '高等数学期末复习重点精华版', description: '高数期末复习重点精华版，涵盖极限、导数、积分、微分方程等重点章节的公式和典型例题。', fileUrl: '/images/material-math.svg', fileType: 'PDF', fileSize: '8.3MB', downloadCount: 456, likeCount: 89, viewCount: 892, createTime: new Date('2026-04-17T10:30:00') },
    { id: 3, userId: 3, username: 'campusreporter', nickname: '校园记者', userAvatar: '/images/avatar-3.svg', title: 'Python爬虫实战项目完整源码', description: '包含多个实战爬虫项目源码：豆瓣电影、知乎问答、淘宝商品等，配详细注释和视频讲解。', fileUrl: '/images/material-python.svg', fileType: 'ZIP', fileSize: '45.2MB', downloadCount: 178, likeCount: 45, viewCount: 423, createTime: new Date('2026-04-16T14:00:00') },
    { id: 4, userId: 4, username: 'techmaster', nickname: '数码达人', userAvatar: '/images/avatar-4.svg', title: '计算机组成原理课件完整版', description: '计算机组成原理完整课件，PPT格式，包含CPU、内存、I/O等章节，适合期末复习。', fileUrl: '/images/material-computer.svg', fileType: 'PPT', fileSize: '22.8MB', downloadCount: 312, likeCount: 67, viewCount: 678, createTime: new Date('2026-04-15T09:15:00') },
    { id: 5, userId: 5, username: 'secondhand', nickname: '二手小能手', userAvatar: '/images/avatar-5.svg', title: '英语四六级高频词汇词根词缀记忆法', description: '四六级高频词汇总结，按词根词缀分类，配例句和联想记忆法。背单词神器，效率提升3倍！', fileUrl: '/images/material-english.svg', fileType: 'PDF', fileSize: '5.7MB', downloadCount: 523, likeCount: 98, viewCount: 1023, createTime: new Date('2026-04-14T16:45:00') },
    { id: 6, userId: 1, username: 'xiaoming', nickname: '小明同学', userAvatar: '/images/avatar-1.svg', title: '数据结构与算法面试核心知识点', description: '互联网大厂数据结构与算法面试核心知识点总结，包含常见题型和解题思路，适合求职准备。', fileUrl: '/images/material-algorithm.svg', fileType: 'PDF', fileSize: '12.1MB', downloadCount: 289, likeCount: 72, viewCount: 645, createTime: new Date('2026-04-13T11:30:00') }
  ];

  // 将真实数据添加到mock数据中
  mockPosts.push(...realPosts);
  mockGoods.push(...realGoods);
  mockMaterials.push(...realMaterials);
};

// 初始化数据
initializeRealData();

// ============ 用户相关 ============

export const login = async (username, password) => {
  // 模拟登录逻辑
  const user = Object.values(mockUsersData).find(u => u.username === username);
  // 管理员密码为admin123456，普通用户密码为123456
  const correctPassword = user && user.role === 'admin' ? 'admin123456' : '123456';
  if (user && password === correctPassword) {
    localStorage.setItem('currentUser', JSON.stringify(user));
    return { code: 200, message: '登录成功', data: user };
  }
  return { code: 401, message: '用户名或密码错误' };
};

export const register = async (data) => {
  const newId = Object.keys(mockUsersData).length + 1;
  const newUser = {
    id: newId,
    ...data,
    role: 'user',
    isMuted: false
  };
  mockUsersData[newId] = newUser;
  return { code: 200, message: '注册成功', data: newUser };
};

export const logout = async () => {
  localStorage.removeItem('currentUser');
  return { code: 200, message: '退出成功' };
};

export const getCurrentUser = () => {
  // 优先从userInfo获取（前端Pinia store使用的键）
  const userStr = localStorage.getItem('userInfo') || localStorage.getItem('currentUser');
  return userStr ? JSON.parse(userStr) : null;
};

// ============ 帖子相关 ============

export const getPostList = async (params) => {
  let filteredPosts = [...mockPosts];
  
  if (params.categoryId) {
    filteredPosts = filteredPosts.filter(post => post.categoryId === params.categoryId);
  }
  
  if (params.keyword) {
    const keyword = params.keyword.toLowerCase();
    filteredPosts = filteredPosts.filter(post => 
      post.title.toLowerCase().includes(keyword) || 
      post.content.toLowerCase().includes(keyword)
    );
  }
  
  return { code: 200, message: '获取成功', data: { list: filteredPosts, total: filteredPosts.length } };
};

export const getPostDetail = async (id) => {
  const currentUser = getCurrentUser();
  const post = mockPosts.find(p => p.id === parseInt(id));
  if (post) {
    // 增加浏览量
    post.viewCount++;
    
    // 确保收藏数量正确显示
    if (!post.collectCount) {
      post.collectCount = 0;
    }
    
    // 检查当前用户是否点赞和收藏
    if (currentUser) {
      post.isLiked = mockLikes.some(like => 
        like.userId === currentUser.id && like.targetType === 'post' && like.targetId === parseInt(id)
      );
      post.isCollected = mockCollects.some(collect => 
        collect.userId === currentUser.id && collect.targetType === 'post' && collect.targetId === parseInt(id)
      );
    } else {
      post.isLiked = false;
      post.isCollected = false;
    }
    
    return { code: 200, message: '获取成功', data: post };
  }
  return { code: 404, message: '帖子不存在' };
};

export const createPost = async (data) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const newPost = {
    id: mockPosts.length + 1,
    ...data,
    userId: currentUser.id,
    username: currentUser.username,
    nickname: currentUser.nickname,
    userAvatar: currentUser.avatar,
    viewCount: 0,
    likeCount: 0,
    commentCount: 0,
    createTime: new Date()
  };

  if (data.images && typeof data.images === 'string') {
    // 检查是否包含data URL，如果包含则不分割
    if (data.images.includes('data:image/')) {
      newPost.images = [data.images];
    } else {
      newPost.images = data.images.split(',').filter(Boolean);
    }
  } else if (Array.isArray(data.images)) {
    newPost.images = data.images;
  } else {
    newPost.images = ['/images/post-placeholder.svg'];
  }

  mockPosts.unshift(newPost);
  // 保存到localStorage
  localStorage.setItem('mockPosts', JSON.stringify(mockPosts));
  postIdCounter = Math.max(...mockPosts.map(p => p.id)) + 1;
  localStorage.setItem('postIdCounter', postIdCounter.toString());
  return { code: 200, message: '发布成功', data: newPost };
};

// ============ 商品相关 ============

export const getGoodsList = async (params) => {
  let filteredGoods = [...mockGoods];
  
  if (params.categoryId) {
    filteredGoods = filteredGoods.filter(goods => goods.categoryId === params.categoryId);
  }
  
  if (params.keyword) {
    const keyword = params.keyword.toLowerCase();
    filteredGoods = filteredGoods.filter(goods => 
      goods.title.toLowerCase().includes(keyword) || 
      goods.content.toLowerCase().includes(keyword)
    );
  }
  
  return { code: 200, message: '获取成功', data: { list: filteredGoods, total: filteredGoods.length } };
};

export const getGoodsDetail = async (id) => {
  const currentUser = getCurrentUser();
  const goods = mockGoods.find(g => g.id === parseInt(id));
  if (goods) {
    // 增加浏览量
    goods.viewCount++;
    
    // 确保收藏数量正确显示
    if (!goods.collectCount) {
      goods.collectCount = 0;
    }
    
    // 检查当前用户是否点赞和收藏
    if (currentUser) {
      goods.isLiked = mockLikes.some(like => 
        like.userId === currentUser.id && like.targetType === 'goods' && like.targetId === parseInt(id)
      );
      goods.isCollected = mockCollects.some(collect => 
        collect.userId === currentUser.id && collect.targetType === 'goods' && collect.targetId === parseInt(id)
      );
    } else {
      goods.isLiked = false;
      goods.isCollected = false;
    }
    
    return { code: 200, message: '获取成功', data: goods };
  }
  return { code: 404, message: '商品不存在' };
};

export const createGoods = async (data) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const newGoods = {
    id: mockGoods.length + 1,
    ...data,
    userId: currentUser.id,
    username: currentUser.username,
    nickname: currentUser.nickname,
    userAvatar: currentUser.avatar,
    viewCount: 0,
    collectCount: 0,
    status: 1,
    createTime: new Date()
  };

  if (data.images && typeof data.images === 'string') {
    // 检查是否包含data URL，如果包含则不分割
    if (data.images.includes('data:image/')) {
      newGoods.images = [data.images];
    } else {
      newGoods.images = data.images.split(',').filter(Boolean);
    }
  } else if (Array.isArray(data.images)) {
    newGoods.images = data.images;
  } else {
    newGoods.images = ['/images/goods-placeholder.svg'];
  }

  mockGoods.unshift(newGoods);
  // 保存到localStorage
  localStorage.setItem('mockGoods', JSON.stringify(mockGoods));
  goodsIdCounter = Math.max(...mockGoods.map(g => g.id)) + 1;
  localStorage.setItem('goodsIdCounter', goodsIdCounter.toString());
  return { code: 200, message: '发布成功', data: newGoods };
};

// ============ 文件上传相关 ============

export const uploadFile = async (file) => {
  const timestamp = Date.now();
  const url = `/images/post-placeholder.svg?t=${timestamp}`;
  return { code: 200, message: '上传成功', data: { url } };
};

export const uploadFiles = async (files) => {
  const urls = Array.from(files).map((file, index) => {
    // 使用FileReader来读取文件内容
    return new Promise((resolve) => {
      const reader = new FileReader();
      reader.onload = (e) => {
        // 直接返回data URL，这样前端就可以直接使用
        const url = e.target.result;
        resolve({
          name: file.name,
          url: url
        });
      };
      reader.readAsDataURL(file);
    });
  });
  
  const resolvedUrls = await Promise.all(urls);
  return { code: 200, message: '上传成功', data: resolvedUrls };
};

export const uploadMaterialFile = async (file) => {
  // 使用FileReader API读取文件内容并生成data URL
  return new Promise((resolve) => {
    const fileTypes = {
      'application/pdf': 'pdf',
      'application/msword': 'doc',
      'application/vnd.openxmlformats-officedocument.wordprocessingml.document': 'docx',
      'application/vnd.ms-powerpoint': 'ppt',
      'application/vnd.openxmlformats-officedocument.presentationml.presentation': 'pptx',
      'image/jpeg': 'jpg',
      'image/png': 'png',
      'image/gif': 'gif'
    };
    
    const fileType = fileTypes[file.type] || 'file';
    
    const reader = new FileReader();
    reader.onload = (e) => {
      // 直接返回data URL，这样前端就可以直接使用
      const url = e.target.result;
      resolve({
        code: 200, 
        message: '上传成功', 
        data: {
          filename: file.name,
          fileUrl: url,
          fileType: fileType,
          fileSize: file.size
        }
      });
    };
    reader.readAsDataURL(file);
  });
};

// ============ 学习资料相关 ============

export const getMaterialList = async (params) => {
  let filteredMaterials = [...mockMaterials];
  
  if (params.keyword) {
    const keyword = params.keyword.toLowerCase();
    filteredMaterials = filteredMaterials.filter(material => 
      material.title.toLowerCase().includes(keyword) || 
      material.description.toLowerCase().includes(keyword)
    );
  }
  
  if (params.fileType) {
    filteredMaterials = filteredMaterials.filter(material => material.fileType === params.fileType);
  }
  
  return { code: 200, message: '获取成功', data: { list: filteredMaterials, total: filteredMaterials.length } };
};

export const getMaterialDetail = async (id) => {
  const currentUser = getCurrentUser();
  const material = mockMaterials.find(m => m.id === parseInt(id));
  if (material) {
    // 增加浏览量
    material.viewCount = (material.viewCount || 0) + 1;
    
    // 确保所有必要字段都有值
    material.filename = material.filename || '未知文件';
    material.fileType = material.fileType || 'unknown';
    material.fileSize = material.fileSize || 0;
    material.fileUrl = material.fileUrl || '';
    material.downloadCount = material.downloadCount || 0;
    material.likeCount = material.likeCount || 0;
    material.commentCount = material.commentCount || 0;
    material.collectCount = material.collectCount || 0;
    material.createTime = material.createTime || new Date();
    material.nickname = material.nickname || material.username || '未知用户';
    material.userAvatar = material.userAvatar || '/images/avatar-placeholder.svg';
    
    // 检查当前用户是否点赞和收藏
    if (currentUser) {
      material.isLiked = mockLikes.some(like => 
        like.userId === currentUser.id && like.targetType === 'material' && like.targetId === parseInt(id)
      );
      material.isCollected = mockCollects.some(collect => 
        collect.userId === currentUser.id && collect.targetType === 'material' && collect.targetId === parseInt(id)
      );
    } else {
      material.isLiked = false;
      material.isCollected = false;
    }
    
    // 保存到localStorage
    localStorage.setItem('mockMaterials', JSON.stringify(mockMaterials));
    
    return { code: 200, message: '获取成功', data: material };
  }
  return { code: 404, message: '资料不存在' };
};

export const createMaterial = async (data) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const newMaterial = {
    id: mockMaterials.length + 1,
    ...data,
    userId: currentUser.id,
    username: currentUser.username,
    nickname: currentUser.nickname,
    userAvatar: currentUser.avatar,
    downloadCount: 0,
    likeCount: 0,
    viewCount: 0,
    createTime: new Date()
  };

  mockMaterials.unshift(newMaterial);
  // 保存到localStorage
  localStorage.setItem('mockMaterials', JSON.stringify(mockMaterials));
  materialIdCounter = Math.max(...mockMaterials.map(m => m.id)) + 1;
  localStorage.setItem('materialIdCounter', materialIdCounter.toString());
  return { code: 200, message: '发布成功', data: newMaterial };
};

// ============ 分类相关 ============

export const getCategoryList = async (type) => {
  const categories = {
    post: [
      { id: 1, name: '学习交流', icon: 'el-icon-reading' },
      { id: 2, name: '生活分享', icon: 'el-icon-s-home' },
      { id: 3, name: '活动通知', icon: 'el-icon-s-promotion' },
      { id: 4, name: '问题求助', icon: 'el-icon-question' }
    ],
    goods: [
      { id: 1, name: '数码产品', icon: 'el-icon-mobile-phone' },
      { id: 2, name: '书籍资料', icon: 'el-icon-notebook-2' },
      { id: 3, name: '生活用品', icon: 'el-icon-shopping-cart-full' },
      { id: 4, name: '运动装备', icon: 'el-icon-basketball' }
    ]
  };
  
  return { code: 200, message: '获取成功', data: categories[type] || [] };
};

// ============ 其他功能 ============

export const likePost = async (postId) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const post = mockPosts.find(p => p.id === parseInt(postId));
  if (post) {
    // 检查是否已经点赞
    const existingLike = mockLikes.find(like => 
      like.userId === currentUser.id && like.targetType === 'post' && like.targetId === parseInt(postId)
    );
    
    if (!existingLike) {
      // 添加点赞记录
      mockLikes.push({
        userId: currentUser.id,
        targetType: 'post',
        targetId: parseInt(postId),
        createTime: new Date()
      });
      
      // 增加点赞计数
      post.likeCount++;
      
      // 保存到localStorage
      localStorage.setItem('mockLikes', JSON.stringify(mockLikes));
    }
    
    return { code: 200, message: '点赞成功', data: { likeCount: post.likeCount } };
  }
  return { code: 404, message: '帖子不存在' };
};

export const unlikePost = async (postId) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const post = mockPosts.find(p => p.id === parseInt(postId));
  if (post) {
    // 查找点赞记录
    const index = mockLikes.findIndex(like => 
      like.userId === currentUser.id && like.targetType === 'post' && like.targetId === parseInt(postId)
    );
    
    if (index !== -1) {
      // 删除点赞记录
      mockLikes.splice(index, 1);
      
      // 减少点赞计数
      if (post.likeCount > 0) {
        post.likeCount--;
      }
      
      // 保存到localStorage
      localStorage.setItem('mockLikes', JSON.stringify(mockLikes));
    }
    
    return { code: 200, message: '取消点赞成功', data: { likeCount: post.likeCount } };
  }
  return { code: 404, message: '帖子不存在' };
};

export const likeGoods = async (goodsId) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const goods = mockGoods.find(g => g.id === parseInt(goodsId));
  if (goods) {
    // 检查是否已经点赞
    const existingLike = mockLikes.find(like => 
      like.userId === currentUser.id && like.targetType === 'goods' && like.targetId === parseInt(goodsId)
    );
    
    if (!existingLike) {
      // 添加点赞记录
      mockLikes.push({
        userId: currentUser.id,
        targetType: 'goods',
        targetId: parseInt(goodsId),
        createTime: new Date()
      });
      
      // 增加点赞计数
      if (goods.likeCount) {
        goods.likeCount++;
      } else {
        goods.likeCount = 1;
      }
      
      // 保存到localStorage
      localStorage.setItem('mockLikes', JSON.stringify(mockLikes));
    }
    
    return { code: 200, message: '点赞成功' };
  }
  return { code: 404, message: '商品不存在' };
};

export const unlikeGoods = async (goodsId) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const goods = mockGoods.find(g => g.id === parseInt(goodsId));
  if (goods) {
    // 查找点赞记录
    const index = mockLikes.findIndex(like => 
      like.userId === currentUser.id && like.targetType === 'goods' && like.targetId === parseInt(goodsId)
    );
    
    if (index !== -1) {
      // 删除点赞记录
      mockLikes.splice(index, 1);
      
      // 减少点赞计数
      if (goods.likeCount > 0) {
        goods.likeCount--;
      }
      
      // 保存到localStorage
      localStorage.setItem('mockLikes', JSON.stringify(mockLikes));
    }
    
    return { code: 200, message: '取消点赞成功' };
  }
  return { code: 404, message: '商品不存在' };
};

export const collectGoods = async (goodsId) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const goods = mockGoods.find(g => g.id === parseInt(goodsId));
  if (goods) {
    // 检查是否已经收藏
    const existingCollect = mockCollects.find(collect => 
      collect.userId === currentUser.id && collect.targetType === 'goods' && collect.targetId === parseInt(goodsId)
    );
    
    if (!existingCollect) {
      // 添加收藏记录
      mockCollects.push({
        id: mockCollects.length + 1,
        userId: currentUser.id,
        targetType: 'goods',
        targetId: parseInt(goodsId),
        createTime: new Date()
      });
      
      // 增加收藏计数
      if (goods.collectCount) {
        goods.collectCount++;
      } else {
        goods.collectCount = 1;
      }
      
      // 保存到localStorage
      localStorage.setItem('mockCollects', JSON.stringify(mockCollects));
    }
    
    return { code: 200, message: '收藏成功' };
  }
  return { code: 404, message: '商品不存在' };
};

export const uncollectGoods = async (goodsId) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const goods = mockGoods.find(g => g.id === parseInt(goodsId));
  if (goods) {
    // 查找收藏记录
    const index = mockCollects.findIndex(collect => 
      collect.userId === currentUser.id && collect.targetType === 'goods' && collect.targetId === parseInt(goodsId)
    );
    
    if (index !== -1) {
      // 删除收藏记录
      mockCollects.splice(index, 1);
      
      // 减少收藏计数
      if (goods.collectCount > 0) {
        goods.collectCount--;
      }
      
      // 保存到localStorage
      localStorage.setItem('mockCollects', JSON.stringify(mockCollects));
    }
    
    return { code: 200, message: '取消收藏成功' };
  }
  return { code: 404, message: '商品不存在' };
};

export const getHotPosts = async (limit = 5) => {
  const sorted = [...mockPosts].sort((a, b) => b.viewCount - a.viewCount);
  return { code: 200, message: '获取成功', data: sorted.slice(0, limit) };
};

// ============ 学习相关 ============

export const getClockInfo = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  let latestMockClocks = [];
  try {
    const storedClocks = localStorage.getItem('mockClocks');
    latestMockClocks = storedClocks ? JSON.parse(storedClocks) : [];
    if (!Array.isArray(latestMockClocks)) {
      latestMockClocks = [];
    }
  } catch (e) {
    console.error('解析mockClocks失败:', e);
    latestMockClocks = [];
  }
  const userClocks = latestMockClocks.filter(clock => clock.userId === currentUser.id)
    .sort((a, b) => new Date(b.clockTime) - new Date(a.clockTime));
  
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const todayClock = userClocks.find(clock => {
    const clockDate = new Date(clock.clockTime);
    clockDate.setHours(0, 0, 0, 0);
    return clockDate.getTime() === today.getTime();
  });
  
  // 计算连续打卡天数
  let continuousDays = 0;
  let checkDate = new Date(today);
  
  // 如果今天没打卡，从昨天开始检查
  if (!todayClock) {
    checkDate.setDate(checkDate.getDate() - 1);
  }
  
  while (true) {
    const checkDateStr = checkDate.toDateString();
    const hasClock = userClocks.some(clock => 
      new Date(clock.clockTime).toDateString() === checkDateStr
    );
    
    if (hasClock) {
      continuousDays++;
      checkDate.setDate(checkDate.getDate() - 1);
    } else {
      break;
    }
  }
  
  // 计算今日学习时长（从学习记录中获取）
  let latestMockRecords = [];
  try {
    const storedRecords = localStorage.getItem('mockRecords');
    latestMockRecords = storedRecords ? JSON.parse(storedRecords) : [];
    if (!Array.isArray(latestMockRecords)) {
      latestMockRecords = [];
    }
  } catch (e) {
    console.error('解析mockRecords失败:', e);
    latestMockRecords = [];
  }
  const userRecords = latestMockRecords.filter(record => record.userId === currentUser.id);
  const todayDuration = userRecords
    .filter(record => new Date(record.startTime).toDateString() === today.toDateString())
    .reduce((sum, record) => sum + record.duration, 0);
  
  // 准备打卡历史记录
  const clockHistory = userClocks.map(clock => {
    const clockDate = new Date(clock.clockTime);
    clockDate.setHours(0, 0, 0, 0);
    const dayRecords = userRecords.filter(record => {
      const recordDate = new Date(record.startTime);
      recordDate.setHours(0, 0, 0, 0);
      return recordDate.getTime() === clockDate.getTime();
    });
    const totalDuration = dayRecords.reduce((sum, record) => sum + record.duration, 0);
    
    return {
      id: clock.id,
      clockDate: clock.clockTime,
      totalDuration
    };
  });
  
  return { 
    code: 200, 
    message: '获取成功', 
    data: {
      isClocked: !!todayClock,
      continuousDays,
      todayDuration,
      clockHistory
    }
  };
};

export const getStudyStats = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  // 从localStorage重新加载最新的学习记录数据
  let latestMockRecords = [];
  try {
    const storedRecords = localStorage.getItem('mockRecords');
    latestMockRecords = storedRecords ? JSON.parse(storedRecords) : [];
    if (!Array.isArray(latestMockRecords)) {
      latestMockRecords = [];
    }
  } catch (e) {
    console.error('解析mockRecords失败:', e);
    latestMockRecords = [];
  }
  const userRecords = latestMockRecords.filter(record => record.userId === currentUser.id);
  const totalStudyTime = userRecords.reduce((sum, record) => sum + record.duration, 0);
  
  // 计算今日学习时长
  const today = new Date().toDateString();
  const todayDuration = userRecords
    .filter(record => new Date(record.startTime).toDateString() === today)
    .reduce((sum, record) => sum + record.duration, 0);
  
  // 计算本周学习时长
  const startOfWeek = new Date();
  startOfWeek.setDate(startOfWeek.getDate() - startOfWeek.getDay());
  startOfWeek.setHours(0, 0, 0, 0);
  const weekDuration = userRecords
    .filter(record => new Date(record.startTime) >= startOfWeek)
    .reduce((sum, record) => sum + record.duration, 0);
  
  // 计算本月学习时长
  const startOfMonth = new Date();
  startOfMonth.setDate(1);
  startOfMonth.setHours(0, 0, 0, 0);
  const monthDuration = userRecords
    .filter(record => new Date(record.startTime) >= startOfMonth)
    .reduce((sum, record) => sum + record.duration, 0);
  
  // 生成近7天的真实数据
  const generateDailyData = (days) => {
    const data = [];
    for (let i = days - 1; i >= 0; i--) {
      const date = new Date();
      date.setDate(date.getDate() - i);
      const dateStr = date.toDateString();
      const dayDuration = userRecords
        .filter(record => new Date(record.startTime).toDateString() === dateStr)
        .reduce((sum, record) => sum + record.duration, 0);
      data.push({
        date: date.toISOString().split('T')[0],
        duration: dayDuration
      });
    }
    return data;
  };
  
  // 计算学习类型分布
  const typeStats = {};
  userRecords.forEach(record => {
    // 兼容两种字段名：type（手动添加的记录）和studyType（番茄钟记录）
    const studyType = record.type || record.studyType || '其他';
    if (!typeStats[studyType]) {
      typeStats[studyType] = 0;
    }
    typeStats[studyType] += record.duration;
  });
  
  const typeData = Object.entries(typeStats).map(([type, duration]) => ({
    type,
    duration
  }));
  
  return {
    code: 200,
    message: '获取成功',
    data: {
      todayDuration,
      weekDuration,
      monthDuration,
      totalDuration: totalStudyTime,
      pomodoroDuration: totalStudyTime, // 假设所有学习时长都是番茄钟产生的
      studyRoomDuration: 0,
      totalStudyDays: new Set(userRecords.map(record => new Date(record.startTime).toDateString())).size,
      studyRecords: userRecords.length,
      dailyData7: generateDailyData(7),
      dailyData30: generateDailyData(30),
      dailyData90: generateDailyData(90),
      typeStats: typeData.length > 0 ? typeData : [
        { type: '编程', duration: 0 },
        { type: '英语', duration: 0 },
        { type: '数学', duration: 0 },
        { type: '其他', duration: 0 }
      ]
    }
  };
};

export const getWeekRank = async () => {
  const startOfWeek = new Date();
  startOfWeek.setDate(startOfWeek.getDate() - startOfWeek.getDay());
  startOfWeek.setHours(0, 0, 0, 0);
  
  const userStats = {};
  
  // 从localStorage重新加载最新的学习记录数据
  let latestMockRecords = [];
  try {
    const storedRecords = localStorage.getItem('mockRecords');
    latestMockRecords = storedRecords ? JSON.parse(storedRecords) : [];
    if (!Array.isArray(latestMockRecords)) {
      latestMockRecords = [];
    }
  } catch (e) {
    console.error('解析mockRecords失败:', e);
    latestMockRecords = [];
  }
  
  latestMockRecords.forEach(record => {
    if (new Date(record.startTime) >= startOfWeek) {
      if (!userStats[record.userId]) {
        userStats[record.userId] = {
          userId: record.userId,
          username: record.username,
          nickname: record.nickname,
          userAvatar: record.userAvatar,
          totalTime: 0
        };
      }
      userStats[record.userId].totalTime += record.duration;
    }
  });
  
  const rankList = Object.values(userStats).sort((a, b) => b.totalTime - a.totalTime);
  
  return {
    code: 200,
    message: '获取成功',
    data: rankList.slice(0, 10)
  };
};

// ============ 用户相关 ============

export const getUserInfo = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const user = mockUsersData[currentUser.id];
  if (!user) {
    return { code: 404, message: '用户不存在' };
  }
  
  return { code: 200, message: '获取成功', data: user };
};

export const updateUserInfo = async (data) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const user = mockUsersData[currentUser.id];
  if (!user) {
    return { code: 404, message: '用户不存在' };
  }
  
  Object.assign(user, data);
  localStorage.setItem('currentUser', JSON.stringify(user));
  
  return { code: 200, message: '更新成功', data: user };
};

// ============ 其他缺失函数 ============

export const getMyPosts = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const myPosts = mockPosts.filter(post => post.userId === currentUser.id);
  return { code: 200, message: '获取成功', data: myPosts };
};

export const getMyGoods = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const myGoods = mockGoods.filter(goods => goods.userId === currentUser.id);
  return { code: 200, message: '获取成功', data: myGoods };
};

export const getMyMaterials = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const myMaterials = mockMaterials.filter(material => material.userId === currentUser.id);
  return { code: 200, message: '获取成功', data: myMaterials };
};

export const getMyLikes = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  // 获取用户点赞的帖子
  const likedPosts = mockLikes
    .filter(like => like.userId === currentUser.id && like.targetType === 'post')
    .map(like => {
      const post = mockPosts.find(post => post.id === like.targetId);
      return post ? { ...post, type: 'post' } : null;
    })
    .filter(Boolean);
  
  // 获取用户点赞的商品
  const likedGoods = mockLikes
    .filter(like => like.userId === currentUser.id && like.targetType === 'goods')
    .map(like => {
      const goods = mockGoods.find(goods => goods.id === like.targetId);
      return goods ? { ...goods, type: 'goods' } : null;
    })
    .filter(Boolean);
  
  // 合并并按时间排序
  const allLiked = [...likedPosts, ...likedGoods].sort((a, b) => {
    return new Date(b.createTime) - new Date(a.createTime);
  });
  
  return { code: 200, message: '获取成功', data: allLiked };
};

export const getMyCollects = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  // 获取用户收藏的帖子
  const collectedPosts = mockCollects
    .filter(collect => collect.userId === currentUser.id && collect.targetType === 'post')
    .map(collect => {
      const post = mockPosts.find(post => post.id === collect.targetId);
      return post ? { ...post, type: 'post' } : null;
    })
    .filter(Boolean);
  
  // 获取用户收藏的商品
  const collectedGoods = mockCollects
    .filter(collect => collect.userId === currentUser.id && collect.targetType === 'goods')
    .map(collect => {
      const goods = mockGoods.find(goods => goods.id === collect.targetId);
      return goods ? { ...goods, type: 'goods' } : null;
    })
    .filter(Boolean);
  
  // 合并并按时间排序
  const allCollected = [...collectedPosts, ...collectedGoods].sort((a, b) => {
    return new Date(b.createTime) - new Date(a.createTime);
  });
  
  return { code: 200, message: '获取成功', data: allCollected };
};

// ============ 管理员相关 ============

export const getAdminPostList = async () => {
  return { code: 200, message: '获取成功', data: mockPosts };
};

export const adminDeletePost = async (id) => {
  const index = mockPosts.findIndex(post => post.id === parseInt(id));
  if (index !== -1) {
    mockPosts.splice(index, 1);
    return { code: 200, message: '删除成功' };
  }
  return { code: 404, message: '帖子不存在' };
};

export const getAdminGoodsList = async () => {
  return { code: 200, message: '获取成功', data: mockGoods };
};

export const adminDeleteGoods = async (id) => {
  const index = mockGoods.findIndex(goods => goods.id === parseInt(id));
  if (index !== -1) {
    mockGoods.splice(index, 1);
    return { code: 200, message: '删除成功' };
  }
  return { code: 404, message: '商品不存在' };
};

export const getAdminUserList = async () => {
  // 只返回非管理员账号
  const users = Object.values(mockUsersData).filter(user => user.role !== 'admin');
  return { code: 200, message: '获取成功', data: { list: users, total: users.length } };
};

export const getStatistics = async () => {
  const userCount = Object.keys(mockUsersData).length;
  const postCount = mockPosts.length;
  const goodsCount = mockGoods.length;
  const commentCount = mockComments.length;
  
  return {
    code: 200,
    message: '获取成功',
    data: {
      userCount,
      postCount,
      goodsCount,
      commentCount
    }
  };
};

export const muteUser = async (id) => {
  const user = mockUsersData[parseInt(id)];
  if (user) {
    user.isMuted = true;
    // 保存到localStorage
    localStorage.setItem('mockUsersData', JSON.stringify(mockUsersData));
    return { code: 200, message: '禁言成功' };
  }
  return { code: 404, message: '用户不存在' };
};

export const unmuteUser = async (id) => {
  const user = mockUsersData[parseInt(id)];
  if (user) {
    user.isMuted = false;
    // 保存到localStorage
    localStorage.setItem('mockUsersData', JSON.stringify(mockUsersData));
    return { code: 200, message: '解除禁言成功' };
  }
  return { code: 404, message: '用户不存在' };
};

export const updateUser = async (id, data) => {
  const user = mockUsersData[parseInt(id)];
  if (user) {
    Object.assign(user, data);
    // 保存到localStorage
    localStorage.setItem('mockUsersData', JSON.stringify(mockUsersData));
    return { code: 200, message: '更新成功', data: user };
  }
  return { code: 404, message: '用户不存在' };
};

export const deleteUser = async (id) => {
  if (mockUsersData[parseInt(id)]) {
    delete mockUsersData[parseInt(id)];
    // 保存到localStorage
    localStorage.setItem('mockUsersData', JSON.stringify(mockUsersData));
    return { code: 200, message: '删除成功' };
  }
  return { code: 404, message: '用户不存在' };
};

// ============ 评论相关 ============

export const getCommentList = async (targetType, targetId) => {
  const comments = mockComments.filter(comment => 
    comment.targetType === targetType && comment.targetId === parseInt(targetId)
  );
  return { code: 200, message: '获取成功', data: comments };
};

export const createComment = async (data) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const newComment = {
    id: commentIdCounter++,
    ...data,
    targetId: parseInt(data.targetId), // 确保targetId是数字类型
    userId: currentUser.id,
    username: currentUser.username,
    nickname: currentUser.nickname,
    userAvatar: currentUser.avatar,
    parentId: data.parentId || 0, // 确保parentId字段存在
    createTime: new Date()
  };
  
  mockComments.push(newComment);
  
  // 更新对应帖子或商品的评论数
  if (data.targetType === 'post') {
    const post = mockPosts.find(p => p.id === parseInt(data.targetId));
    if (post) {
      post.commentCount = (post.commentCount || 0) + 1;
    }
  } else if (data.targetType === 'goods') {
    const goods = mockGoods.find(g => g.id === parseInt(data.targetId));
    if (goods) {
      goods.commentCount = (goods.commentCount || 0) + 1;
    }
  }
  
  // 保存评论数据到localStorage
  localStorage.setItem('mockComments', JSON.stringify(mockComments));
  
  return { code: 200, message: '评论成功', data: newComment };
};

export const deleteComment = async (id) => {
  const index = mockComments.findIndex(comment => comment.id === parseInt(id));
  if (index !== -1) {
    const comment = mockComments[index];
    mockComments.splice(index, 1);
    
    // 更新对应帖子或商品的评论数
    if (comment.targetType === 'post') {
      const post = mockPosts.find(p => p.id === comment.targetId);
      if (post && post.commentCount > 0) {
        post.commentCount--;
      }
    } else if (comment.targetType === 'goods') {
      const goods = mockGoods.find(g => g.id === comment.targetId);
      if (goods && goods.commentCount > 0) {
        goods.commentCount--;
      }
    }
    
    // 保存评论数据到localStorage
    localStorage.setItem('mockComments', JSON.stringify(mockComments));
    return { code: 200, message: '删除成功' };
  }
  return { code: 404, message: '评论不存在' };
};

export const replyComment = async (data) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const newReply = {
    id: commentIdCounter++,
    ...data,
    targetId: parseInt(data.targetId), // 确保targetId是数字类型
    parentId: parseInt(data.parentId), // 确保parentId是数字类型
    userId: currentUser.id,
    username: currentUser.username,
    nickname: currentUser.nickname,
    userAvatar: currentUser.avatar,
    createTime: new Date()
  };
  
  mockComments.push(newReply);
  // 保存评论数据到localStorage
  localStorage.setItem('mockComments', JSON.stringify(mockComments));
  return { code: 200, message: '回复成功', data: newReply };
};

// ============ 点赞收藏相关 ============

export const collectPost = async (id) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const post = mockPosts.find(p => p.id === parseInt(id));
  if (post) {
    // 检查是否已经收藏
    const existingCollect = mockCollects.find(collect => 
      collect.userId === currentUser.id && collect.targetType === 'post' && collect.targetId === parseInt(id)
    );
    
    if (!existingCollect) {
      // 添加收藏记录
      mockCollects.push({
        id: mockCollects.length + 1,
        userId: currentUser.id,
        targetType: 'post',
        targetId: parseInt(id),
        createTime: new Date()
      });
      
      // 增加收藏计数
      if (post.collectCount) {
        post.collectCount++;
      } else {
        post.collectCount = 1;
      }
      
      // 保存到localStorage
      localStorage.setItem('mockCollects', JSON.stringify(mockCollects));
    }
    
    return { code: 200, message: '收藏成功', data: { collectCount: post.collectCount } };
  }
  return { code: 404, message: '帖子不存在' };
};

export const uncollectPost = async (id) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const post = mockPosts.find(p => p.id === parseInt(id));
  if (post) {
    // 查找收藏记录
    const index = mockCollects.findIndex(collect => 
      collect.userId === currentUser.id && collect.targetType === 'post' && collect.targetId === parseInt(id)
    );
    
    if (index !== -1) {
      // 删除收藏记录
      mockCollects.splice(index, 1);
      
      // 减少收藏计数
      if (post.collectCount > 0) {
        post.collectCount--;
      }
      
      // 保存到localStorage
      localStorage.setItem('mockCollects', JSON.stringify(mockCollects));
    }
    
    return { code: 200, message: '取消收藏成功', data: { collectCount: post.collectCount } };
  }
  return { code: 404, message: '帖子不存在' };
};



// ============ 学习资料相关 ============

export const downloadMaterial = async (id) => {
  const material = mockMaterials.find(m => m.id === parseInt(id));
  if (material) {
    material.downloadCount++;
    // 保存到localStorage
    localStorage.setItem('mockMaterials', JSON.stringify(mockMaterials));
    return { code: 200, message: '下载成功', data: { fileUrl: material.fileUrl } };
  }
  return { code: 404, message: '资料不存在' };
};

export const likeMaterial = async (id) => {
  const material = mockMaterials.find(m => m.id === parseInt(id));
  if (material) {
    material.likeCount++;
    return { code: 200, message: '点赞成功' };
  }
  return { code: 404, message: '资料不存在' };
};

export const unlikeMaterial = async (id) => {
  const material = mockMaterials.find(m => m.id === parseInt(id));
  if (material && material.likeCount > 0) {
    material.likeCount--;
    return { code: 200, message: '取消点赞成功' };
  }
  return { code: 404, message: '资料不存在' };
};

export const collectMaterial = async (id) => {
  const material = mockMaterials.find(m => m.id === parseInt(id));
  if (material) {
    const currentUser = getCurrentUser();
    if (currentUser) {
      mockCollects.push({
        id: mockCollects.length + 1,
        userId: currentUser.id,
        targetType: 'material',
        targetId: parseInt(id),
        createTime: new Date()
      });
    }
    
    return { code: 200, message: '收藏成功' };
  }
  return { code: 404, message: '资料不存在' };
};

export const uncollectMaterial = async (id) => {
  const index = mockCollects.findIndex(collect => 
    collect.targetType === 'material' && collect.targetId === parseInt(id)
  );
  if (index !== -1) {
    mockCollects.splice(index, 1);
    return { code: 200, message: '取消收藏成功' };
  }
  return { code: 404, message: '收藏记录不存在' };
};

export const deleteMaterial = async (id) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const index = mockMaterials.findIndex(m => m.id === parseInt(id));
  if (index !== -1) {
    const material = mockMaterials[index];
    // 检查是否是资料的上传者或管理员
    if (material.userId === currentUser.id || currentUser.role === 'admin') {
      mockMaterials.splice(index, 1);
      // 保存到localStorage
      localStorage.setItem('mockMaterials', JSON.stringify(mockMaterials));
      return { code: 200, message: '删除成功' };
    } else {
      return { code: 403, message: '没有权限删除此资料' };
    }
  }
  return { code: 404, message: '资料不存在' };
};

export const checkMaterialLikeStatus = async (id) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 200, data: false };
  }
  
  const hasLiked = mockLikes.some(like => 
    like.userId === currentUser.id && like.targetType === 'material' && like.targetId === parseInt(id)
  );
  
  return { code: 200, data: hasLiked };
};

export const checkMaterialCollectStatus = async (id) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 200, data: false };
  }
  
  const hasCollected = mockCollects.some(collect => 
    collect.userId === currentUser.id && collect.targetType === 'material' && collect.targetId === parseInt(id)
  );
  
  return { code: 200, data: hasCollected };
};

// ============ 私信相关 ============

export const sendMessage = async (data) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  // 与后端 /api/message/send 的 receiverId 一致；兼容旧前端的 userId
  const receiverId = parseInt(
    data.receiverId != null ? data.receiverId : data.userId,
    10
  );
  if (isNaN(receiverId)) {
    return { code: 400, message: '无效的接收者ID' };
  }
  
  const newMessage = {
    id: messageIdCounter++,
    receiverId: receiverId,
    content: data.content,
    senderId: currentUser.id,
    senderName: currentUser.username,
    senderAvatar: currentUser.avatar,
    createTime: new Date(),
    isRead: false
  };
  
  mockMessages.push(newMessage);
  
  // 创建或更新会话
  let conversation = mockConversations.find(conv => 
    (conv.user1Id === currentUser.id && conv.user2Id === receiverId) ||
    (conv.user1Id === receiverId && conv.user2Id === currentUser.id)
  );
  
  if (!conversation) {
    conversation = {
      id: conversationIdCounter++,
      user1Id: currentUser.id,
      user2Id: receiverId,
      lastMessage: data.content,
      lastMessageTime: new Date(),
      unreadCount: 0
    };
    mockConversations.push(conversation);
  } else {
    conversation.lastMessage = data.content;
    conversation.lastMessageTime = new Date();
  }
  
  // 保存消息和会话到localStorage
  localStorage.setItem('mockMessages', JSON.stringify(mockMessages));
  localStorage.setItem('mockConversations', JSON.stringify(mockConversations));
  localStorage.setItem('messageIdCounter', messageIdCounter.toString());
  localStorage.setItem('conversationIdCounter', conversationIdCounter.toString());
  
  return { code: 200, message: '发送成功', data: newMessage };
};

export const getConversations = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const userConversations = mockConversations.filter(conv => 
    (conv.user1Id === currentUser.id || conv.user2Id === currentUser.id) && 
    conv.user1Id !== 'undefined' && 
    conv.user2Id !== 'undefined' && 
    conv.user1Id !== undefined && 
    conv.user2Id !== undefined
  );
  
  // 为每个会话添加用户信息和好友标识
  const enhancedConversations = userConversations.map(conv => {
    // 确定对方用户的ID
    const otherUserId = conv.user1Id === currentUser.id ? conv.user2Id : conv.user1Id;
    
    // 获取对方用户信息
    let otherUser = null;
    
    // 模拟用户列表（从index.js的testAccounts中提取）
    const mockUsers = [
      { id: 1, username: 'xiaoming', nickname: '小明同学', avatar: '/images/avatar-1.svg' },
      { id: 2, username: 'lixueba', nickname: '学霸小李', avatar: '/images/avatar-2.svg' },
      { id: 3, username: 'campusreporter', nickname: '校园记者', avatar: '/images/avatar-3.svg' },
      { id: 4, username: 'techmaster', nickname: '数码达人', avatar: '/images/avatar-4.svg' },
      { id: 5, username: 'secondhand', nickname: '二手小能手', avatar: '/images/avatar-5.svg' },
      { id: 6, username: 'admin', nickname: '超级管理员', avatar: '/images/avatar-admin.svg' }
    ];
    
    // 查找用户
    otherUser = mockUsers.find(user => user.id === otherUserId);
    
    if (!otherUser) {
      // 如果用户不存在，使用默认信息
      otherUser = {
        id: otherUserId,
        username: `user${otherUserId}`,
        nickname: `用户${otherUserId}`,
        avatar: `/images/avatar-${otherUserId % 8 + 1}.svg`
      };
    }
    
    // 检查是否是好友（互相关注）
    const isFollowing = mockFollows.some(follow => 
      follow.followerId === currentUser.id && follow.followingId === otherUserId
    );
    const isFollowed = mockFollows.some(follow => 
      follow.followerId === otherUserId && follow.followingId === currentUser.id
    );
    const isFriend = isFollowing && isFollowed;
    
    return {
      ...conv,
      userId: otherUserId,
      username: otherUser.username,
      nickname: otherUser.nickname,
      avatar: otherUser.avatar,
      isFriend
    };
  });
  
  console.log('增强后的会话列表长度:', enhancedConversations.length);
  if (enhancedConversations.length > 0) {
    console.log('第一个会话对象的详细信息:', JSON.stringify(enhancedConversations[0], null, 2));
  }
  return { code: 200, message: '获取成功', data: enhancedConversations };
};

export const getChatHistory = async (userId) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const messages = mockMessages.filter(msg => 
    (msg.senderId === currentUser.id && msg.receiverId === parseInt(userId)) ||
    (msg.senderId === parseInt(userId) && msg.receiverId === currentUser.id)
  );
  
  return { code: 200, message: '获取成功', data: messages };
};

export const markAsRead = async (userId) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  mockMessages.forEach(msg => {
    if (msg.senderId === parseInt(userId) && msg.receiverId === currentUser.id && !msg.isRead) {
      msg.isRead = true;
    }
  });
  
  // 保存已读状态到localStorage
  localStorage.setItem('mockMessages', JSON.stringify(mockMessages));
  
  return { code: 200, message: '标记已读成功' };
};

export const getUnreadCount = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }

  const unreadCount = mockMessages.filter(msg =>
    msg.receiverId === currentUser.id && !msg.isRead
  ).length;

  return { code: 200, message: '获取成功', data: unreadCount };
};

export const deleteMessage = async (messageId) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }

  const index = mockMessages.findIndex(msg => msg.id === parseInt(messageId));
  if (index !== -1) {
    const message = mockMessages[index];
    if (message.senderId === currentUser.id || currentUser.role === 'admin') {
      mockMessages.splice(index, 1);
      localStorage.setItem('mockMessages', JSON.stringify(mockMessages));
      return { code: 200, message: '删除成功' };
    } else {
      return { code: 403, message: '只能删除自己发送的消息' };
    }
  }
  return { code: 404, message: '消息不存在' };
};

export const deleteConversation = async (userId) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }

  const targetUserId = parseInt(userId);

  const index = mockConversations.findIndex(conv =>
    (conv.user1Id === currentUser.id && conv.user2Id === targetUserId) ||
    (conv.user1Id === targetUserId && conv.user2Id === currentUser.id)
  );

  if (index !== -1) {
    mockConversations.splice(index, 1);
    localStorage.setItem('mockConversations', JSON.stringify(mockConversations));
    return { code: 200, message: '删除成功' };
  }
  return { code: 404, message: '会话不存在' };
};

// ============ 用户详情相关 ============

export const getUserDetail = async (id) => {
  const user = mockUsersData[parseInt(id)];
  if (user) {
    return { code: 200, message: '获取成功', data: user };
  }
  return { code: 404, message: '用户不存在' };
};

export const getUserPosts = async (userId) => {
  const posts = mockPosts.filter(post => post.userId === parseInt(userId));
  return { code: 200, message: '获取成功', data: posts };
};

export const getUserGoods = async (userId) => {
  const goods = mockGoods.filter(goods => goods.userId === parseInt(userId));
  return { code: 200, message: '获取成功', data: goods };
};

// ============ 关注相关 ============

export const followUser = async (userId) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  // 检查是否已经关注
  const existingFollow = mockFollows.find(follow => 
    follow.followerId === currentUser.id && follow.followingId === parseInt(userId)
  );
  
  if (!existingFollow) {
    // 添加关注关系
    mockFollows.push({
      followerId: currentUser.id,
      followingId: parseInt(userId)
    });
    
    // 保存到localStorage
    localStorage.setItem('mockFollows', JSON.stringify(mockFollows));
  }
  
  return { code: 200, message: '关注成功' };
};

export const unfollowUser = async (userId) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  // 查找并删除关注关系
  const index = mockFollows.findIndex(follow => 
    follow.followerId === currentUser.id && follow.followingId === parseInt(userId)
  );
  
  if (index !== -1) {
    mockFollows.splice(index, 1);
    
    // 保存到localStorage
    localStorage.setItem('mockFollows', JSON.stringify(mockFollows));
  }
  
  return { code: 200, message: '取消关注成功' };
};

export const getFollowing = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  // 模拟用户列表（从index.js的testAccounts中提取）
  const mockUsers = [
    { id: 1, username: 'xiaoming', nickname: '小明同学', avatar: '/images/avatar-1.svg' },
    { id: 2, username: 'lixueba', nickname: '学霸小李', avatar: '/images/avatar-2.svg' },
    { id: 3, username: 'campusreporter', nickname: '校园记者', avatar: '/images/avatar-3.svg' },
    { id: 4, username: 'techmaster', nickname: '数码达人', avatar: '/images/avatar-4.svg' },
    { id: 5, username: 'secondhand', nickname: '二手小能手', avatar: '/images/avatar-5.svg' },
    { id: 6, username: 'admin', nickname: '超级管理员', avatar: '/images/avatar-admin.svg' }
  ];
  
  // 基于实际的关注关系返回用户列表
  const followingIds = mockFollows
    .filter(follow => follow.followerId === currentUser.id)
    .map(follow => follow.followingId);
  
  const followingUsers = mockUsers.filter(user => followingIds.includes(user.id));
  
  return { code: 200, message: '获取成功', data: followingUsers };
};

export const getFollowers = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  // 模拟用户列表（从index.js的testAccounts中提取）
  const mockUsers = [
    { id: 1, username: 'xiaoming', nickname: '小明同学', avatar: '/images/avatar-1.svg' },
    { id: 2, username: 'lixueba', nickname: '学霸小李', avatar: '/images/avatar-2.svg' },
    { id: 3, username: 'campusreporter', nickname: '校园记者', avatar: '/images/avatar-3.svg' },
    { id: 4, username: 'techmaster', nickname: '数码达人', avatar: '/images/avatar-4.svg' },
    { id: 5, username: 'secondhand', nickname: '二手小能手', avatar: '/images/avatar-5.svg' },
    { id: 6, username: 'admin', nickname: '超级管理员', avatar: '/images/avatar-admin.svg' }
  ];
  
  // 基于实际的关注关系返回用户列表
  const followerIds = mockFollows
    .filter(follow => follow.followingId === currentUser.id)
    .map(follow => follow.followerId);
  
  const followerUsers = mockUsers.filter(user => followerIds.includes(user.id));
  
  return { code: 200, message: '获取成功', data: followerUsers };
};

export const getFollowStats = async (userId) => {
  const targetUserId = parseInt(userId);
  
  // 基于实际的关注关系计算关注和粉丝数量
  const followingCount = mockFollows
    .filter(follow => follow.followerId === targetUserId)
    .length;
  
  const followersCount = mockFollows
    .filter(follow => follow.followingId === targetUserId)
    .length;
  
  return { code: 200, data: { following: followingCount, followers: followersCount } };
};

export const checkFollowStatus = async (userId) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  // 基于实际的关注关系检查关注状态
  const isFollowing = mockFollows.some(follow => 
    follow.followerId === currentUser.id && follow.followingId === parseInt(userId)
  );
  
  return { code: 200, data: isFollowing };
};

export const getFollowingIds = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  // 基于实际的关注关系返回用户ID列表
  const followingIds = mockFollows
    .filter(follow => follow.followerId === currentUser.id)
    .map(follow => follow.followingId);
  
  return { code: 200, data: followingIds };
};

// ============ 帖子操作相关 ============

export const updatePost = async (data) => {
  const post = mockPosts.find(p => p.id === data.id);
  if (post) {
    Object.assign(post, data);
    return { code: 200, message: '更新成功', data: post };
  }
  return { code: 404, message: '帖子不存在' };
};

export const deletePost = async (id) => {
  const index = mockPosts.findIndex(post => post.id === parseInt(id));
  if (index !== -1) {
    mockPosts.splice(index, 1);
    localStorage.setItem('mockPosts', JSON.stringify(mockPosts));
    return { code: 200, message: '删除成功' };
  }
  return { code: 404, message: '帖子不存在' };
};

// ============ 商品操作相关 ============

export const updateGoods = async (data) => {
  const goods = mockGoods.find(g => g.id === data.id);
  if (goods) {
    Object.assign(goods, data);
    return { code: 200, message: '更新成功', data: goods };
  }
  return { code: 404, message: '商品不存在' };
};

export const deleteGoods = async (id) => {
  const index = mockGoods.findIndex(goods => goods.id === parseInt(id));
  if (index !== -1) {
    mockGoods.splice(index, 1);
    localStorage.setItem('mockGoods', JSON.stringify(mockGoods));
    return { code: 200, message: '删除成功' };
  }
  return { code: 404, message: '商品不存在' };
};

// ============ 学习相关 ============

export const startPomodoro = async (studyType) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const newRecord = {
    id: recordIdCounter++,
    userId: currentUser.id,
    username: currentUser.username,
    nickname: currentUser.nickname,
    userAvatar: currentUser.avatar,
    type: studyType,
    startTime: new Date(),
    duration: 0,
    status: 'studying'
  };
  
  mockRecords.push(newRecord);
  
  // 保存到localStorage
  localStorage.setItem('mockRecords', JSON.stringify(mockRecords));
  localStorage.setItem('recordIdCounter', recordIdCounter.toString());
  
  return { code: 200, message: '开始学习', data: newRecord };
};

export const endPomodoro = async (recordId, duration) => {
  // 从localStorage重新加载最新数据
  const latestMockRecords = JSON.parse(localStorage.getItem('mockRecords')) || [];
  const record = latestMockRecords.find(r => r.id === parseInt(recordId));
  if (record) {
    record.duration = duration;
    record.status = 'completed';
    
    // 保存到localStorage
    localStorage.setItem('mockRecords', JSON.stringify(latestMockRecords));
    
    return { code: 200, message: '学习结束', data: record };
  }
  return { code: 404, message: '学习记录不存在' };
};

export const clockIn = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  let latestMockClocks = [];
  try {
    const storedClocks = localStorage.getItem('mockClocks');
    latestMockClocks = storedClocks ? JSON.parse(storedClocks) : [];
    if (!Array.isArray(latestMockClocks)) {
      latestMockClocks = [];
    }
  } catch (e) {
    console.error('解析mockClocks失败:', e);
    latestMockClocks = [];
  }
  
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const userId = currentUser.id;
  
  const todayClock = latestMockClocks.find(clock => {
    const clockDate = new Date(clock.clockTime);
    clockDate.setHours(0, 0, 0, 0);
    return clock.userId === userId && clockDate.getTime() === today.getTime();
  });
  
  if (todayClock) {
    return { code: 400, message: '今日已打卡' };
  }
  
  // 获取正确的ID
  let storedCounter = parseInt(localStorage.getItem('clockIdCounter')) || 1;
  const newId = storedCounter++;
  localStorage.setItem('clockIdCounter', storedCounter.toString());
  
  const newClock = {
    id: newId,
    userId: userId,
    username: currentUser.username,
    nickname: currentUser.nickname,
    userAvatar: currentUser.avatar,
    clockTime: new Date().toISOString()
  };
  
  latestMockClocks.push(newClock);
  
  // 保存到localStorage
  localStorage.setItem('mockClocks', JSON.stringify(latestMockClocks));
  
  // 计算新的连续打卡天数
  const userClocks = latestMockClocks.filter(clock => clock.userId === userId)
    .sort((a, b) => new Date(b.clockTime) - new Date(a.clockTime));
  
  let continuousDays = 0;
  let checkDate = new Date(today);
  
  while (true) {
    const checkDateStr = checkDate.toDateString();
    const hasClock = userClocks.some(clock => 
      new Date(clock.clockTime).toDateString() === checkDateStr
    );
    
    if (hasClock) {
      continuousDays++;
      checkDate.setDate(checkDate.getDate() - 1);
    } else {
      break;
    }
  }
  
  // 计算今日学习时长
  let latestMockRecords = [];
  try {
    const storedRecords = localStorage.getItem('mockRecords');
    latestMockRecords = storedRecords ? JSON.parse(storedRecords) : [];
    if (!Array.isArray(latestMockRecords)) {
      latestMockRecords = [];
    }
  } catch (e) {
    console.error('解析mockRecords失败:', e);
  }
  
  const userRecords = latestMockRecords.filter(record => record.userId === userId);
  const todayStr = today.toDateString();
  const todayDuration = userRecords
    .filter(record => new Date(record.startTime).toDateString() === todayStr)
    .reduce((sum, record) => sum + record.duration, 0);
  
  return { 
    code: 200, 
    message: '打卡成功', 
    data: {
      ...newClock,
      continuousDays,
      totalDuration: todayDuration
    }
  };
};

export const getStudyRecords = async (startDate, endDate) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  const latestMockRecords = JSON.parse(localStorage.getItem('mockRecords')) || [];
  const userRecords = latestMockRecords.filter(record => 
    record.userId === currentUser.id &&
    new Date(record.startTime) >= new Date(startDate) &&
    new Date(record.startTime) <= new Date(endDate)
  );
  
  return { code: 200, message: '获取成功', data: userRecords };
};

export const clearTodayStudyRecords = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  let latestMockRecords = [];
  try {
    latestMockRecords = JSON.parse(localStorage.getItem('mockRecords')) || [];
  } catch (e) {
    console.error('解析mockRecords失败:', e);
  }
  const today = new Date().toDateString();
  const filteredRecords = latestMockRecords.filter(record => 
    !(record.userId === currentUser.id && new Date(record.startTime).toDateString() === today)
  );
  
  localStorage.setItem('mockRecords', JSON.stringify(filteredRecords));
  
  return { code: 200, message: '清除成功' };
};

export const clearStudyRecordsByDate = async (date) => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  let latestMockRecords = [];
  try {
    latestMockRecords = JSON.parse(localStorage.getItem('mockRecords')) || [];
  } catch (e) {
    console.error('解析mockRecords失败:', e);
  }
  const targetDate = new Date(date).toDateString();
  const filteredRecords = latestMockRecords.filter(record => 
    !(record.userId === currentUser.id && new Date(record.startTime).toDateString() === targetDate)
  );
  
  localStorage.setItem('mockRecords', JSON.stringify(filteredRecords));
  
  return { code: 200, message: '清除成功' };
};

export const clearAllStudyRecords = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }
  
  let latestMockRecords = [];
  try {
    latestMockRecords = JSON.parse(localStorage.getItem('mockRecords')) || [];
  } catch (e) {
    console.error('解析mockRecords失败:', e);
  }
  const filteredRecords = latestMockRecords.filter(record => record.userId !== currentUser.id);
  
  localStorage.setItem('mockRecords', JSON.stringify(filteredRecords));
  
  return { code: 200, message: '清除成功' };
};

export const resetAllData = async () => {
  // 重置全局变量
  mockRecords = [];
  mockClocks = [];
  mockLikes = [];
  mockCollects = [];
  mockComments = [];
  mockConversations = [];
  mockMessages = [];
  mockFollows = [];
  
  recordIdCounter = 1;
  clockIdCounter = 1;
  commentIdCounter = 1;
  conversationIdCounter = 1;
  messageIdCounter = 1;
  
  // 保存到localStorage
  localStorage.setItem('mockRecords', JSON.stringify(mockRecords));
  localStorage.setItem('mockClocks', JSON.stringify(mockClocks));
  localStorage.setItem('mockLikes', JSON.stringify(mockLikes));
  localStorage.setItem('mockCollects', JSON.stringify(mockCollects));
  localStorage.setItem('mockFollows', JSON.stringify(mockFollows));
  localStorage.setItem('recordIdCounter', recordIdCounter.toString());
  localStorage.setItem('clockIdCounter', clockIdCounter.toString());
  localStorage.setItem('mockConversations', JSON.stringify(mockConversations));
  localStorage.setItem('mockMessages', JSON.stringify(mockMessages));
  localStorage.setItem('mockComments', JSON.stringify(mockComments));
  
  return { code: 200, message: '重置成功' };
};

export const getMonthRank = async () => {
  const startOfMonth = new Date();
  startOfMonth.setDate(1);
  startOfMonth.setHours(0, 0, 0, 0);
  
  const userStats = {};
  
  let latestMockRecords = [];
  try {
    const storedRecords = localStorage.getItem('mockRecords');
    latestMockRecords = storedRecords ? JSON.parse(storedRecords) : [];
    if (!Array.isArray(latestMockRecords)) {
      latestMockRecords = [];
    }
  } catch (e) {
    console.error('解析mockRecords失败:', e);
    latestMockRecords = [];
  }
  
  latestMockRecords.forEach(record => {
    if (new Date(record.startTime) >= startOfMonth) {
      if (!userStats[record.userId]) {
        userStats[record.userId] = {
          userId: record.userId,
          username: record.username,
          nickname: record.nickname,
          userAvatar: record.userAvatar,
          totalTime: 0
        };
      }
      userStats[record.userId].totalTime += record.duration;
    }
  });
  
  const rankList = Object.values(userStats).sort((a, b) => b.totalTime - a.totalTime);
  
  return {
    code: 200,
    message: '获取成功',
    data: rankList.slice(0, 10)
  };
};

export const getTotalRank = async () => {
  const userStats = {};
  
  let latestMockRecords = [];
  try {
    const storedRecords = localStorage.getItem('mockRecords');
    latestMockRecords = storedRecords ? JSON.parse(storedRecords) : [];
    if (!Array.isArray(latestMockRecords)) {
      latestMockRecords = [];
    }
  } catch (e) {
    console.error('解析mockRecords失败:', e);
    latestMockRecords = [];
  }
  
  latestMockRecords.forEach(record => {
    if (!userStats[record.userId]) {
      userStats[record.userId] = {
        userId: record.userId,
        username: record.username,
        nickname: record.nickname,
        userAvatar: record.userAvatar,
        totalTime: 0
      };
    }
    userStats[record.userId].totalTime += record.duration;
  });
  
  const rankList = Object.values(userStats).sort((a, b) => b.totalTime - a.totalTime);
  
  return {
    code: 200,
    message: '获取成功',
    data: rankList.slice(0, 10)
  };
};

export const getMyRank = async () => {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return { code: 401, message: '未登录' };
  }

  const latestRecords = JSON.parse(localStorage.getItem('mockRecords')) || mockRecords;

  const userStats = {};

  latestRecords.forEach(record => {
    if (!userStats[record.userId]) {
      userStats[record.userId] = {
        userId: record.userId,
        totalTime: 0
      };
    }
    userStats[record.userId].totalTime += record.duration;
  });
  
  const rankList = Object.values(userStats).sort((a, b) => b.totalTime - a.totalTime);
  const userRank = rankList.findIndex(stat => stat.userId === currentUser.id) + 1;
  
  return {
    code: 200,
    message: '获取成功',
    data: {
      rank: userRank > 0 ? userRank : null,
      totalUsers: rankList.length
    }
  };
};

export const getAdminStudyStats = async () => {
  const latestRecords = JSON.parse(localStorage.getItem('mockRecords')) || mockRecords;
  const totalStudyTime = latestRecords.reduce((sum, record) => sum + record.duration, 0);
  const totalUsers = new Set(latestRecords.map(record => record.userId)).size;

  return {
    code: 200,
    message: '获取成功',
    data: {
      totalStudyTime,
      totalUsers,
      totalRecords: latestRecords.length
    }
  };
};

export const getAdminStudyRecords = async () => {
  const latestRecords = JSON.parse(localStorage.getItem('mockRecords')) || mockRecords;
  return { code: 200, message: '获取成功', data: latestRecords };
};

export const getAdminMaterialList = async () => {
  return { code: 200, message: '获取成功', data: mockMaterials };
};

export const updateMaterialStatus = async (id, status) => {
  const material = mockMaterials.find(m => m.id === parseInt(id));
  if (material) {
    material.status = status;
    return { code: 200, message: '更新成功', data: material };
  }
  return { code: 404, message: '资料不存在' };
};

export const adminDeleteMaterial = async (id) => {
  const index = mockMaterials.findIndex(material => material.id === parseInt(id));
  if (index !== -1) {
    mockMaterials.splice(index, 1);
    localStorage.setItem('mockMaterials', JSON.stringify(mockMaterials));
    return { code: 200, message: '删除成功' };
  }
  return { code: 404, message: '资料不存在' };
};

export const getAdminCommentList = async () => {
  return { code: 200, message: '获取成功', data: mockComments };
};

export const adminDeleteComment = async (id) => {
  const index = mockComments.findIndex(comment => comment.id === parseInt(id));
  if (index !== -1) {
    mockComments.splice(index, 1);
    localStorage.setItem('mockComments', JSON.stringify(mockComments));
    return { code: 200, message: '删除成功' };
  }
  return { code: 404, message: '评论不存在' };
};