# 答题系统 API 文档

本文档详细描述了答题系统的所有API接口，包括请求方式、URL、参数、响应格式等信息，方便前端开发人员进行接口对接。

## 公共说明

### 响应格式
所有接口均返回统一的JSON格式：
```json
{
  "code": 200,
  "message": "Success",
  "data": {}
}
```

### 状态码说明
| 状态码 | 说明 |
|-------|------|
| 200 | 请求成功 |
| 401 | 未授权访问 |
| 403 | 权限不足 |
| 500 | 服务器内部错误 |

### 权限说明
- 普通用户接口：需要登录认证
- 管理员接口：需要ADMIN角色权限

## 认证接口

### 1. 用户登录

**接口地址**: `POST /api/auth/login`

**接口说明**: 用户登录认证

**请求参数**: 登录信息 `LoginRequest`
```json
{
  "username": "用户名",
  "password": "密码"
}
```

**响应数据**: 用户信息 `Map<String, Object>`
```json
{
  "id": 1,
  "username": "用户名",
  "nickname": "昵称",
  "isAdmin": 0
}
```

### 2. 用户登出

**接口地址**: `POST /api/auth/logout`

**接口说明**: 用户退出登录

**请求参数**: 无

**响应数据**: Boolean

### 3. 检查登录状态

**接口地址**: `GET /api/auth/status`

**接口说明**: 检查当前用户登录状态

**请求参数**: 无

**响应数据**: 用户信息 `Map<String, Object>`
```json
{
  "id": 1,
  "username": "用户名",
  "nickname": "昵称",
  "isAdmin": 0
}
```

## 题目接口

### 1. 随机抽题

**接口地址**: `GET /api/question/random`

**接口说明**: 根据学科和难度随机抽取题目

**请求参数**:

| 参数名 | 类型 | 是否必填 | 说明 |
|--------|------|----------|------|
| subjectId | Long | 否 | 学科ID |
| difficulty | Integer | 否 | 难度等级（1-简单，2-中等，3-困难） |

**响应数据**: 题目列表 `List<Question>`

### 2. 根据学科获取题目

**接口地址**: `GET /api/question/subject/{subjectId}`

**接口说明**: 根据学科ID获取题目列表

**请求参数**:

| 参数名 | 类型 | 是否必填 | 说明 |
|--------|------|----------|------|
| subjectId | Long | 是 | 学科ID |

**响应数据**: 题目列表 `List<Question>`

### 3. 根据难度获取题目

**接口地址**: `GET /api/question/difficulty/{difficulty}`

**接口说明**: 根据难度等级获取题目列表

**请求参数**:

| 参数名 | 类型 | 是否必填 | 说明 |
|--------|------|----------|------|
| difficulty | Integer | 是 | 难度等级（1-简单，2-中等，3-困难） |

**响应数据**: 题目列表 `List<Question>`

### 4. 获取题目列表（分页）

**接口地址**: `GET /api/question/list`

**接口说明**: 分页获取所有题目

**请求参数**:

| 参数名 | 类型 | 是否必填 | 默认值 | 说明 |
|--------|------|----------|--------|------|
| pageNum | Integer | 否 | 1 | 页码 |
| pageSize | Integer | 否 | 10 | 每页数量 |

**响应数据**: 题目列表 `List<Question>`

### 5. 获取题目详情

**接口地址**: `GET /api/question/{id}`

**接口说明**: 根据题目ID获取题目详情

**请求参数**:

| 参数名 | 类型 | 是否必填 | 说明 |
|--------|------|----------|------|
| id | Long | 是 | 题目ID |

**响应数据**: 题目对象 `Question`

### 6. 添加题目

**接口地址**: `POST /api/question/`

**接口说明**: 添加新题目（仅管理员）

**请求参数**: 题目对象 `Question`
```json
{
  "subjectId": 1,
  "difficulty": 1,
  "type": 1,
  "content": "题目内容",
  "optionA": "选项A",
  "optionB": "选项B",
  "optionC": "选项C",
  "optionD": "选项D",
  "correctAnswer": "A",
  "hint": "提示信息"
}
```

**响应数据**: Boolean

### 7. 更新题目

**接口地址**: `PUT /api/question/`

**接口说明**: 更新题目信息（仅管理员）

**请求参数**: 题目对象 `Question`
```json
{
  "id": 1,
  "subjectId": 1,
  "difficulty": 1,
  "type": 1,
  "content": "题目内容",
  "optionA": "选项A",
  "optionB": "选项B",
  "optionC": "选项C",
  "optionD": "选项D",
  "correctAnswer": "A",
  "hint": "提示信息"
}
```

**响应数据**: Boolean

### 8. 删除题目

**接口地址**: `DELETE /api/question/{id}`

**接口说明**: 根据题目ID删除题目（仅管理员）

**请求参数**:

| 参数名 | 类型 | 是否必填 | 说明 |
|--------|------|----------|------|
| id | Long | 是 | 题目ID |

**响应数据**: Boolean

## 答题记录接口

### 1. 保存答题记录

**接口地址**: `POST /api/question/record`

**接口说明**: 保存用户答题记录

**请求参数**: 答题记录对象 `AnswerRecord`
```json
{
  "userId": 1,
  "totalQuestions": 10,
  "correctCount": 8,
  "score": 80,
  "subjectId": 1,
  "difficulty": 2
}
```

**响应数据**: Boolean

### 2. 获取用户答题记录

**接口地址**: `GET /api/question/record/user/{userId}`

**接口说明**: 根据用户ID获取答题记录

**请求参数**:

| 参数名 | 类型 | 是否必填 | 说明 |
|--------|------|----------|------|
| userId | Long | 是 | 用户ID |

**响应数据**: 答题记录列表 `List<AnswerRecord>`

## 学科接口

### 1. 获取学科列表

**接口地址**: `GET /api/subject/list`

**接口说明**: 获取所有学科列表

**请求参数**: 无

**响应数据**: 学科列表 `List<Subject>`

### 2. 获取学科详情

**接口地址**: `GET /api/subject/{id}`

**接口说明**: 根据ID获取学科详情

**请求参数**:

| 参数名 | 类型 | 是否必填 | 说明 |
|--------|------|----------|------|
| id | Long | 是 | 学科ID |

**响应数据**: 学科对象 `Subject`

### 3. 添加学科

**接口地址**: `POST /api/subject/`

**接口说明**: 添加新学科（仅管理员）

**请求参数**: 学科对象 `Subject`
```json
{
  "name": "学科名称"
}
```

**响应数据**: Boolean

### 4. 更新学科

**接口地址**: `PUT /api/subject/`

**接口说明**: 更新学科信息（仅管理员）

**请求参数**: 学科对象 `Subject`
```json
{
  "id": 1,
  "name": "学科名称"
}
```

**响应数据**: Boolean

### 5. 删除学科

**接口地址**: `DELETE /api/subject/{id}`

**接口说明**: 根据ID删除学科（仅管理员）

**请求参数**:

| 参数名 | 类型 | 是否必填 | 说明 |
|--------|------|----------|------|
| id | Long | 是 | 学科ID |

**响应数据**: Boolean

## 用户学科接口

### 1. 获取我的学科列表

**接口地址**: `GET /api/user/subject/list`

**接口说明**: 获取当前用户创建的所有学科

**请求参数**: 无

**响应数据**: 学科列表 `List<Subject>`

### 2. 添加学科

**接口地址**: `POST /api/user/subject/`

**接口说明**: 添加新学科

**请求参数**: 学科对象 `Subject`
```json
{
  "name": "学科名称"
}
```

**响应数据**: Boolean

### 3. 更新学科

**接口地址**: `PUT /api/user/subject/`

**接口说明**: 更新学科信息

**请求参数**: 学科对象 `Subject`
```json
{
  "id": 1,
  "name": "学科名称"
}
```

**响应数据**: Boolean

### 4. 删除学科

**接口地址**: `DELETE /api/user/subject/{id}`

**接口说明**: 根据ID删除学科

**请求参数**:

| 参数名 | 类型 | 是否必填 | 说明 |
|--------|------|----------|------|
| id | Long | 是 | 学科ID |

**响应数据**: Boolean

## 用户题目接口

### 1. 获取我的题目列表

**接口地址**: `GET /api/user/question/list`

**接口说明**: 分页获取当前用户创建的所有题目

**请求参数**:

| 参数名 | 类型 | 是否必填 | 默认值 | 说明 |
|--------|------|----------|--------|------|
| pageNum | Integer | 否 | 1 | 页码 |
| pageSize | Integer | 否 | 10 | 每页数量 |

**响应数据**: 题目列表 `List<Question>`

### 2. 根据学科获取我的题目

**接口地址**: `GET /api/user/question/subject/{subjectId}`

**接口说明**: 根据学科ID获取当前用户创建的题目列表

**请求参数**:

| 参数名 | 类型 | 是否必填 | 说明 |
|--------|------|----------|------|
| subjectId | Long | 是 | 学科ID |

**响应数据**: 题目列表 `List<Question>`

### 3. 添加题目

**接口地址**: `POST /api/user/question/`

**接口说明**: 添加新题目

**请求参数**: 题目对象 `Question`
```json
{
  "subjectId": 1,
  "difficulty": 1,
  "type": 1,
  "content": "题目内容",
  "optionA": "选项A",
  "optionB": "选项B",
  "optionC": "选项C",
  "optionD": "选项D",
  "correctAnswer": "A",
  "hint": "提示信息"
}
```

**响应数据**: Boolean

### 4. 更新题目

**接口地址**: `PUT /api/user/question/`

**接口说明**: 更新题目信息

**请求参数**: 题目对象 `Question`
```json
{
  "id": 1,
  "subjectId": 1,
  "difficulty": 1,
  "type": 1,
  "content": "题目内容",
  "optionA": "选项A",
  "optionB": "选项B",
  "optionC": "选项C",
  "optionD": "选项D",
  "correctAnswer": "A",
  "hint": "提示信息"
}
```

**响应数据**: Boolean

### 5. 删除题目

**接口地址**: `DELETE /api/user/question/{id}`

**接口说明**: 根据题目ID删除题目

**请求参数**:

| 参数名 | 类型 | 是否必填 | 说明 |
|--------|------|----------|------|
| id | Long | 是 | 题目ID |

**响应数据**: Boolean

## 管理员用户接口

### 1. 获取用户列表

**接口地址**: `GET /api/admin/user/list`

**接口说明**: 获取所有用户列表（仅管理员）

**请求参数**: 无

**响应数据**: 用户列表 `List<User>`

### 2. 添加用户

**接口地址**: `POST /api/admin/user/`

**接口说明**: 添加新用户（仅管理员）

**请求参数**: 用户对象 `User`
```json
{
  "username": "用户名",
  "password": "密码",
  "nickname": "昵称",
  "isAdmin": 0
}
```

**响应数据**: Boolean

### 3. 更新用户

**接口地址**: `PUT /api/admin/user/`

**接口说明**: 更新用户信息（仅管理员）

**请求参数**: 用户对象 `User`
```json
{
  "id": 1,
  "username": "用户名",
  "password": "密码",
  "nickname": "昵称",
  "isAdmin": 0
}
```

**响应数据**: Boolean

### 4. 删除用户

**接口地址**: `DELETE /api/admin/user/{id}`

**接口说明**: 根据ID删除用户（仅管理员）

**请求参数**:

| 参数名 | 类型 | 是否必填 | 说明 |
|--------|------|----------|------|
| id | Long | 是 | 用户ID |

**响应数据**: Boolean

## 管理员题目接口

### 1. 获取题目列表（带查询条件和分页）

**接口地址**: `GET /api/admin/question/list`

**接口说明**: 根据条件获取题目列表（仅管理员）

**请求参数**:

| 参数名 | 类型 | 是否必填 | 默认值 | 说明 |
|--------|------|----------|--------|------|
| subjectId | Long | 否 | - | 学科ID |
| difficulty | Integer | 否 | - | 难度等级 |
| type | Integer | 否 | - | 题目类型 |
| pageNum | Integer | 否 | 1 | 页码 |
| pageSize | Integer | 否 | 10 | 每页数量 |

**响应数据**: 分页题目对象 `Page<Question>`

### 2. 批量删除题目

**接口地址**: `DELETE /api/admin/question/batch`

**接口说明**: 批量删除题目（仅管理员）

**请求参数**: 题目ID列表 `List<Long>`
```json
[1, 2, 3]
```

**响应数据**: Boolean

### 3. 导入题目

**接口地址**: `POST /api/admin/question/import`

**接口说明**: 批量导入题目（仅管理员）

**请求参数**: 题目列表 `List<Question>`
```json
[
  {
    "subjectId": 1,
    "difficulty": 1,
    "type": 1,
    "content": "题目内容",
    "optionA": "选项A",
    "optionB": "选项B",
    "optionC": "选项C",
    "optionD": "选项D",
    "correctAnswer": "A",
    "hint": "提示信息"
  }
]
```

**响应数据**: Boolean

## 数据模型

### Question 题目对象

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 题目ID |
| subjectId | Long | 所属学科ID |
| difficulty | Integer | 难度等级（1-简单，2-中等，3-困难） |
| type | Integer | 题目类型（1-选择题，2-判断题） |
| content | String | 题干内容 |
| optionA | String | 选项A（选择题用） |
| optionB | String | 选项B（选择题用） |
| optionC | String | 选项C（选择题用） |
| optionD | String | 选项D（选择题用） |
| correctAnswer | String | 正确答案 |
| hint | String | 提示信息 |
| answered | Boolean | 答题状态（true-已答，false-未答） |

### Subject 学科对象

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 学科ID |
| name | String | 学科名称 |

### User 用户对象

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 用户ID |
| username | String | 登录账号 |
| password | String | 加密后的密码 |
| nickname | String | 用户昵称 |
| isAdmin | Integer | 是否为管理员（0-否，1-是） |
| createTime | LocalDateTime | 创建时间 |

### AnswerRecord 答题记录对象

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 记录ID |
| userId | Long | 用户ID |
| totalQuestions | Integer | 本轮答题总数 |
| correctCount | Integer | 答对题数 |
| score | Integer | 本轮得分 |
| subjectId | Long | 所选学科 |
| difficulty | Integer | 所选难度 |
| createTime | LocalDateTime | 创建时间 |