-- 为subject表添加userId字段
ALTER TABLE subject ADD COLUMN user_id BIGINT NULL COMMENT '用户ID';

-- 为question表添加userId字段
ALTER TABLE question ADD COLUMN user_id BIGINT NULL COMMENT '用户ID';

-- 创建索引以提高查询性能
CREATE INDEX idx_subject_user_id ON subject(user_id);
CREATE INDEX idx_question_user_id ON question(user_id);

-- 更新现有数据，将所有学科和题目分配给管理员用户（假设ID为1）
UPDATE subject SET user_id = 1 WHERE user_id IS NULL;
UPDATE question SET user_id = 1 WHERE user_id IS NULL;

-- 修改字段为非空
ALTER TABLE subject MODIFY COLUMN user_id BIGINT NOT NULL;
ALTER TABLE question MODIFY COLUMN user_id BIGINT NOT NULL;