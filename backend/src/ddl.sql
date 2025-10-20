CREATE TABLE `answer_record` (
                                 `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
                                 `user_id` bigint NOT NULL COMMENT '用户ID',
                                 `total_questions` int NOT NULL COMMENT '本轮答题总数',
                                 `correct_count` int NOT NULL COMMENT '答对题数',
                                 `score` int NOT NULL COMMENT '本轮得分',
                                 `subject_id` bigint DEFAULT NULL COMMENT '所选学科（NULL表示随机抽题）',
                                 `difficulty` tinyint DEFAULT NULL COMMENT '所选难度（NULL表示随机抽题）',
                                 `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 PRIMARY KEY (`id`),
                                 KEY `idx_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='答题记录表';

CREATE TABLE `question` (
                            `id` bigint NOT NULL AUTO_INCREMENT COMMENT '题目ID',
                            `subject_id` bigint NOT NULL COMMENT '所属学科ID',
                            `difficulty` tinyint NOT NULL COMMENT '难度（1-简单，2-中等，3-困难）',
                            `type` tinyint NOT NULL COMMENT '类型（1-选择题，2-判断题）',
                            `content` varchar(500) NOT NULL COMMENT '题干',
                            `option_a` varchar(200) DEFAULT NULL COMMENT '选项A（选择题用）',
                            `option_b` varchar(200) DEFAULT NULL COMMENT '选项B（选择题用）',
                            `option_c` varchar(200) DEFAULT NULL COMMENT '选项C（选择题用）',
                            `option_d` varchar(200) DEFAULT NULL COMMENT '选项D（选择题用）',
                            `correct_answer` varchar(10) NOT NULL COMMENT '正确答案（如A/B/C/D/对/错）',
                            `hint` varchar(200) DEFAULT NULL COMMENT '提示（可为空）',
                            `answered` tinyint(1) DEFAULT '0',
                            `user_id` bigint NOT NULL,
                            PRIMARY KEY (`id`),
                            KEY `idx_subject_difficulty` (`subject_id`,`difficulty`),
                            KEY `idx_question_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=727 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='题目表';

CREATE TABLE `subject` (
                           `id` bigint NOT NULL AUTO_INCREMENT COMMENT '学科ID',
                           `name` varchar(50) NOT NULL COMMENT '学科名称（如历史、科技）',
                           `user_id` bigint NOT NULL,
                           PRIMARY KEY (`id`),
                           UNIQUE KEY `uk_user_name` (`user_id`,`name`),
                           KEY `idx_subject_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='学科分类表';

CREATE TABLE `user` (
                        `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
                        `username` varchar(50) NOT NULL COMMENT '登录账号（唯一）',
                        `password` varchar(100) NOT NULL COMMENT '加密后的密码',
                        `nickname` varchar(50) NOT NULL COMMENT '用户昵称',
                        `is_admin` tinyint NOT NULL DEFAULT '0' COMMENT '是否为管理员（0-否，1-是）',
                        `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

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
                                KEY `idx_user_active` (`user_id`,`is_active`)
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

