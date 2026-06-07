DROP TABLE IF EXISTS student;

CREATE TABLE student (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
                         student_no VARCHAR(20) NOT NULL COMMENT '学号',
                         name VARCHAR(50) NOT NULL COMMENT '姓名',
                         age INT COMMENT '年龄',
                         gender VARCHAR(10) COMMENT '性别',
                         major VARCHAR(100) COMMENT '专业',
                         phone VARCHAR(20) COMMENT '电话',
                         email VARCHAR(100) COMMENT '邮箱'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;