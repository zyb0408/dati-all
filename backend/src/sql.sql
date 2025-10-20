CREATE DATABASE answer_system;

USE answer_system;

-- 用户表
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `nickname` varchar(100) DEFAULT NULL,
  `is_admin` int DEFAULT '0' COMMENT '0-普通用户，1-管理员',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 学科表
CREATE TABLE `subject` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 题目表
CREATE TABLE `question` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `subject_id` bigint NOT NULL,
  `difficulty` int NOT NULL COMMENT '难度等级：1-简单，2-中等，3-困难',
  `type` int NOT NULL COMMENT '题目类型：1-选择题，2-判断题',
  `content` text NOT NULL,
  `option_a` varchar(255) DEFAULT NULL,
  `option_b` varchar(255) DEFAULT NULL,
  `option_c` varchar(255) DEFAULT NULL,
  `option_d` varchar(255) DEFAULT NULL,
  `correct_answer` varchar(10) NOT NULL,
  `hint` varchar(255) DEFAULT NULL,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  PRIMARY KEY (`id`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 答题记录表
CREATE TABLE `answer_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `question_id` bigint NOT NULL,
  `selected_answer` varchar(10) NOT NULL,
  `is_correct` tinyint(1) NOT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户会话表
CREATE TABLE `user_session` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `session_id` varchar(255) NOT NULL,
  `device_id` varchar(255) NOT NULL,
  `login_time` datetime NOT NULL,
  `last_active` datetime NOT NULL,
  `is_active` tinyint(1) DEFAULT '1' COMMENT '1-活跃，0-非活跃',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_user_active` (`user_id`, `is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入用户测试数据
INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `is_admin`, `create_time`) VALUES
(1, 'admin', '$2a$10$abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ012345', '管理员', 1, '2025-10-05 10:00:00'),
(2, 'user1', '$2a$10$abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ012345', '张三', 0, '2025-10-05 10:00:00'),
(3, 'user2', '$2a$10$abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ012345', '李四', 0, '2025-10-05 10:00:00'),
(4, 'user3', '$2a$10$abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ012345', '王五', 0, '2025-10-05 10:00:00');

-- 插入学科测试数据
INSERT INTO `subject` (`id`, `name`, `user_id`) VALUES
(1, '历史', 1),
(2, '科技', 1),
(3, '地理', 1),
(4, '文学', 1),
(5, '体育', 1);

-- 插入题目测试数据
INSERT INTO `question` (`id`, `subject_id`, `difficulty`, `type`, `content`, `option_a`, `option_b`, `option_c`, `option_d`, `correct_answer`, `hint`, `user_id`) VALUES
-- 历史题目 (subject_id = 1)
(1, 1, 1, 1, '秦始皇统一六国的时间是？', '公元前221年', '公元前206年', '公元221年', '公元206年', 'A', '秦始皇建立了中国历史上第一个统一的封建王朝', 1),
(2, 1, 1, 1, '唐朝的开国皇帝是？', '李世民', '李渊', '李治', '李隆基', 'B', '唐高祖李渊在618年建立唐朝', 1),
(3, 1, 2, 1, '明朝的建立者是？', '朱棣', '朱元璋', '朱允炆', '朱由检', 'B', '明太祖朱元璋建立了明朝', 1),
(4, 1, 2, 1, '清朝康熙皇帝的姓名是？', '爱新觉罗·玄烨', '爱新觉罗·胤禛', '爱新觉罗·弘历', '爱新觉罗·载湉', 'A', '康熙帝名玄烨', 1),
(5, 1, 3, 1, '战国时期著名的"完璧归赵"故事的主人公是？', '蔺相如', '廉颇', '赵括', '毛遂', 'A', '蔺相如机智地将和氏璧完好无损地送回赵国', 1),

-- 科技题目 (subject_id = 2)
(6, 2, 1, 1, '计算机的中央处理器简称是？', 'RAM', 'ROM', 'CPU', 'GPU', 'C', 'CPU是计算机的核心部件', 1),
(7, 2, 1, 1, '第一台电子计算机ENIAC诞生于哪一年？', '1945', '1946', '1947', '1948', 'B', 'ENIAC于1946年在美国宾夕法尼亚大学诞生', 1),
(8, 2, 2, 1, '互联网的前身是？', 'Ethernet', 'ARPANET', 'LAN', 'WAN', 'B', 'ARPANET是互联网的前身', 1),
(9, 2, 2, 1, '5G网络的理论下载速度可以达到多少？', '100Mbps', '1Gbps', '10Gbps', '100Gbps', 'C', '5G网络的理论下载速度可达10Gbps', 1),
(10, 2, 3, 1, '量子计算机的基本信息单位是？', '比特', '字节', '量子比特', '量子字节', 'C', '量子比特是量子计算机的基本信息单位', 1),

-- 地理题目 (subject_id = 3)
(11, 3, 1, 1, '世界上最大的洲是？', '非洲', '北美洲', '亚洲', '南美洲', 'C', '亚洲是世界上面积最大、人口最多的大洲', 1),
(12, 3, 1, 1, '世界上最长的河流是？', '亚马逊河', '尼罗河', '长江', '密西西比河', 'B', '尼罗河是世界上最长的河流', 1),
(13, 3, 2, 1, '世界上最大的沙漠是？', '撒哈拉沙漠', '阿拉伯沙漠', '戈壁沙漠', '塔克拉玛干沙漠', 'A', '撒哈拉沙漠是世界上最大的沙漠', 1),
(14, 3, 2, 1, '世界上最高的山峰是？', '乔戈里峰', '干城章嘉峰', '洛子峰', '珠穆朗玛峰', 'D', '珠穆朗玛峰是世界最高峰', 1),
(15, 3, 3, 1, '世界上最大的岛屿是？', '马达加斯加岛', '巴芬岛', '格陵兰岛', '新几内亚岛', 'C', '格陵兰岛是世界上最大的岛屿', 1),

-- 文学题目 (subject_id = 4)
(16, 4, 1, 1, '《红楼梦》的作者是？', '罗贯中', '施耐庵', '吴承恩', '曹雪芹', 'D', '曹雪芹是《红楼梦》的作者', 1),
(17, 4, 1, 1, '《西游记》中孙悟空的武器是？', '青龙偃月刀', '方天画戟', '如意金箍棒', '丈八蛇矛', 'C', '如意金箍棒是孙悟空的武器', 1),
(18, 4, 2, 1, '《诗经》中的"关关雎鸠"下一句是？', '在河之洲', '窈窕淑女', '君子好逑', '参差荇菜', 'A', '关关雎鸠，在河之洲', 1),
(19, 4, 2, 1, '唐宋八大家中唐朝的两位是？', '韩愈、柳宗元', '李白、杜甫', '白居易、元稹', '王勃、骆宾王', 'A', '唐宋八大家中唐朝的是韩愈和柳宗元', 1),
(20, 4, 3, 1, '《离骚》的作者是？', '屈原', '宋玉', '贾谊', '司马相如', 'A', '屈原是《离骚》的作者', 1),

-- 体育题目 (subject_id = 5)
(21, 5, 1, 1, '2008年北京奥运会是第几届夏季奥运会？', '27', '28', '29', '30', 'C', '2008年北京奥运会是第29届夏季奥运会', 1),
(22, 5, 1, 1, '足球比赛每队上场球员人数是？', '9', '10', '11', '12', 'C', '足球比赛每队上场11人', 1),
(23, 5, 2, 1, '篮球比赛中一节比赛时间是？', '8分钟', '10分钟', '12分钟', '15分钟', 'B', '篮球比赛中一节比赛时间是10分钟', 1),
(24, 5, 2, 1, '网球四大满贯赛事中在法国举办的是？', '温布尔登', '美国公开赛', '澳大利亚公开赛', '法国公开赛', 'D', '法国公开赛是网球四大满贯之一', 1),
(25, 5, 3, 1, '冬奥会每几年举办一次？', '2年', '3年', '4年', '5年', 'C', '冬奥会每4年举办一次', 1);