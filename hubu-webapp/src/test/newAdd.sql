CREATE TABLE `user_base` (
                             `user_id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户唯一标识',
                             `name` VARCHAR(50) NOT NULL COMMENT '姓名',
                             `id_card` VARCHAR(18) UNIQUE COMMENT '身份证号',
                             `gender` TINYINT COMMENT '性别（0-女，1-男）',
                             `phone` VARCHAR(20) COMMENT '联系电话',
                             `email` VARCHAR(100) COMMENT '邮箱',
                             `register_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                             `update_time` DATETIME ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             KEY `idx_phone` (`phone`) COMMENT '手机号查询索引'
) ENGINE=InnoDB COMMENT '用户基础信息表';

CREATE TABLE `user_training` (
                                 `training_id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '培训记录ID',
                                 `user_id` INT NOT NULL COMMENT '关联用户ID',
                                 `training_name` VARCHAR(100) NOT NULL COMMENT '培训项目名称',
                                 `start_date` DATE COMMENT '开始时间',
                                 `end_date` DATE COMMENT '结束时间',
                                 `institution` VARCHAR(100) COMMENT '培训机构',
                                 `score` DECIMAL(5,2) COMMENT '成绩',
                                 `certificate_no` VARCHAR(50) UNIQUE COMMENT '证书编号',
                                 `status` TINYINT COMMENT '状态（0-未完成，1-已完成）',
                                 KEY `idx_user_id` (`user_id`) COMMENT '关联用户查询索引',
                                 CONSTRAINT `fk_training_user` FOREIGN KEY (`user_id`) REFERENCES `user_base` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT '用户培训信息表';

CREATE TABLE `user_career` (
                               `career_id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '职业记录ID',
                               `user_id` INT NOT NULL COMMENT '关联用户ID',
                               `company_name` VARCHAR(100) NOT NULL COMMENT '公司名称',
                               `position` VARCHAR(50) COMMENT '职位',
                               `start_date` DATE COMMENT '入职时间',
                               `end_date` DATE COMMENT '离职时间',
                               `department` VARCHAR(50) COMMENT '部门',
                               `job_desc` TEXT COMMENT '工作描述',
                               KEY `idx_user_id` (`user_id`) COMMENT '关联用户查询索引',
                               CONSTRAINT `fk_career_user` FOREIGN KEY (`user_id`) REFERENCES `user_base` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT '用户职业信息表';



CREATE TABLE `user_interaction` (
                                    `interaction_id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '互动记录ID',
                                    `user_id` INT NOT NULL COMMENT '关联用户ID',
                                    `interaction_type` TINYINT NOT NULL COMMENT '类型（1-留言，2-评论，3-点赞）',
                                    `content` TEXT COMMENT '互动内容',
                                    `target_id` INT COMMENT '互动对象ID（如培训ID、文章ID）',
                                    `target_type` VARCHAR(20) COMMENT '互动对象类型',
                                    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '互动时间',
                                    KEY `idx_user_id` (`user_id`) COMMENT '关联用户查询索引',
                                    KEY `idx_create_time` (`create_time`) COMMENT '时间排序索引',
                                    CONSTRAINT `fk_interaction_user` FOREIGN KEY (`user_id`) REFERENCES `user_base` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT '用户互动信息表';

