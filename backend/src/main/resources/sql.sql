-- auto-generated definition
create schema answer_system collate utf8mb4_0900_ai_ci;



create table if not exists answer_record
(
    id              bigint auto_increment comment '记录ID'
        primary key,
    user_id         bigint                             not null comment '用户ID',
    total_questions int                                not null comment '本轮答题总数',
    correct_count   int                                not null comment '答对题数',
    score           int                                not null comment '本轮得分',
    subject_id      bigint                             null comment '所选学科（NULL表示随机抽题）',
    difficulty      tinyint                            null comment '所选难度（NULL表示随机抽题）',
    create_time     datetime default CURRENT_TIMESTAMP not null
)
    comment '答题记录表';

create index idx_user
    on answer_record (user_id);

create table if not exists question
(
    id             bigint auto_increment comment '题目ID'
        primary key,
    subject_id     bigint               not null comment '所属学科ID',
    difficulty     tinyint              not null comment '难度（1-简单，2-中等，3-困难）',
    type           tinyint              not null comment '类型（1-选择题，2-判断题）',
    content        varchar(500)         not null comment '题干',
    option_a       varchar(200)         null comment '选项A（选择题用）',
    option_b       varchar(200)         null comment '选项B（选择题用）',
    option_c       varchar(200)         null comment '选项C（选择题用）',
    option_d       varchar(200)         null comment '选项D（选择题用）',
    correct_answer varchar(10)          not null comment '正确答案（如A/B/C/D/对/错）',
    hint           varchar(200)         null comment '提示（可为空）',
    answered       tinyint(1) default 0 null,
    user_id        bigint               not null
)
    comment '题目表';

create index idx_question_user_id
    on question (user_id);

create index idx_subject_difficulty
    on question (subject_id, difficulty);

create table if not exists subject
(
    id      bigint auto_increment comment '学科ID'
        primary key,
    name    varchar(50) not null comment '学科名称（如历史、科技）',
    user_id bigint      not null,
    constraint uk_user_name
        unique (user_id, name)
)
    comment '学科分类表';

create index idx_subject_user_id
    on subject (user_id);

create table if not exists user
(
    id          bigint auto_increment comment '用户ID'
        primary key,
    username    varchar(50)                        not null comment '登录账号（唯一）',
    password    varchar(100)                       not null comment '加密后的密码',
    nickname    varchar(50)                        not null comment '用户昵称',
    is_admin    tinyint  default 0                 not null comment '是否为管理员（0-否，1-是）',
    create_time datetime default CURRENT_TIMESTAMP not null,
    constraint uk_username
        unique (username)
)
    comment '用户表';

create table if not exists user_session
(
    id          bigint auto_increment
        primary key,
    user_id     bigint               not null,
    session_id  varchar(255)         not null,
    device_id   varchar(255)         not null,
    login_time  datetime             not null,
    last_active datetime             not null,
    is_active   tinyint(1) default 1 null comment '1-活跃，0-非活跃'
);

create index idx_session_id
    on user_session (session_id);

create index idx_user_active
    on user_session (user_id, is_active);

create index idx_user_id
    on user_session (user_id);

