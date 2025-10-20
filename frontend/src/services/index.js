import api from './api'

// 题目相关API
export const questionService = {
  // 获取随机题目
  getRandomQuestions(params) {
    return api.get('/question/random', { params })
  },
  
  // 根据学科获取题目
  getQuestionsBySubject(subjectId) {
    return api.get(`/question/subject/${subjectId}`)
  },
  
  // 根据难度获取题目
  getQuestionsByDifficulty(difficulty) {
    return api.get(`/question/difficulty/${difficulty}`)
  },
  
  // 分页获取题目列表
  getQuestionList(pageNum = 1, pageSize = 10) {
    return api.get('/question/list', {
      params: { pageNum, pageSize }
    })
  },
  
  // 获取题目详情
  getQuestionById(id) {
    return api.get(`/question/${id}`)
  },
  
  // 添加题目（管理员）
  addQuestion(question) {
    return api.post('/question/', question)
  },
  
  // 更新题目（管理员）
  updateQuestion(question) {
    return api.put('/question/', question)
  },
  
  // 删除题目（管理员）
  deleteQuestion(id) {
    return api.delete(`/question/${id}`)
  }
}

// 学科相关API
export const subjectService = {
  // 获取学科列表
  getSubjectList() {
    return api.get('/subject/list')
  },
  
  // 获取学科详情
  getSubjectById(id) {
    return api.get(`/subject/${id}`)
  },
  
  // 添加学科（管理员）
  addSubject(subject) {
    return api.post('/subject/', subject)
  },
  
  // 更新学科（管理员）
  updateSubject(subject) {
    return api.put('/subject/', subject)
  },
  
  // 删除学科（管理员）
  deleteSubject(id) {
    return api.delete(`/subject/${id}`)
  }
}

// 答题记录相关API
export const answerRecordService = {
  // 保存答题记录
  saveAnswerRecord(record) {
    return api.post('/question/record', record)
  },
  
  // 获取用户答题记录
  getUserRecords(userId) {
    return api.get(`/question/record/user/${userId}`)
  }
}

// 用户相关API（管理员）
export const userService = {
  // 获取用户列表
  getUserList() {
    return api.get('/admin/user/list')
  },
  
  // 添加用户
  addUser(user) {
    return api.post('/admin/user/', user)
  },
  
  // 更新用户
  updateUser(user) {
    return api.put('/admin/user/', user)
  },
  
  // 删除用户
  deleteUser(id) {
    return api.delete(`/admin/user/${id}`)
  }
}

// 管理员题目相关API
export const adminQuestionService = {
  // 获取题目列表（带查询条件和分页）
  getAdminQuestionList(params) {
    return api.get('/admin/question/list', { params })
  },
  
  // 批量删除题目
  batchDeleteQuestions(ids) {
    return api.delete('/admin/question/batch', { data: ids })
  },
  
  // 导入题目
  importQuestions(questions) {
    return api.post('/admin/question/import', questions)
  }
}