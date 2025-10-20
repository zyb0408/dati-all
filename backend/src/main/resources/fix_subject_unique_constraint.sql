-- 删除原有的全局唯一索引
ALTER TABLE subject DROP INDEX uk_name;

-- 添加组合唯一索引：同一用户不能创建同名学科
ALTER TABLE subject ADD UNIQUE KEY uk_user_name (user_id, name);