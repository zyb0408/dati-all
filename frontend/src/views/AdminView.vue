<template>
  <div class="admin-view">
    <h1>管理后台</h1>
    <div class="admin-menu">
      <button @click="activeTab = 'questions'">题目管理</button>
      <button @click="activeTab = 'subjects'">学科管理</button>
      <button @click="activeTab = 'users'">用户管理</button>
    </div>
    
    <div class="admin-content">
      <div v-if="activeTab === 'questions'">
        <h2>题目管理</h2>
        <div class="actions">
          <button @click="showAddQuestionForm = true">添加题目</button>
          <button @click="showImportQuestionsForm = true">批量导入</button>
        </div>
        
        <!-- 题目筛选 -->
        <div class="filters">
          <select v-model="questionFilters.subjectId">
            <option value="">全部学科</option>
            <option v-for="subject in subjects" :key="subject.id" :value="subject.id">
              {{ subject.name }}
            </option>
          </select>
          <select v-model="questionFilters.difficulty">
            <option value="">全部难度</option>
            <option value="1">简单</option>
            <option value="2">中等</option>
            <option value="3">困难</option>
          </select>
          <button @click="loadQuestions">筛选</button>
        </div>
        
        <!-- 题目列表 (表格形式) -->
        <div v-if="questions.length > 0" class="table-container">
          <table class="question-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>题目内容</th>
                <th>学科</th>
                <th>难度</th>
                <th>答题状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="question in questions" :key="question.id">
                <td>{{ question.id }}</td>
                <td class="question-content">{{ question.content }}</td>
                <td>{{ getSubjectName(question.subjectId) }}</td>
                <td>{{ getDifficultyLabel(question.difficulty) }}</td>
                <td>
                  <span :class="question.answered ? 'status-answered' : 'status-unanswered'">
                    {{ question.answered ? '已答' : '未答' }}
                  </span>
                </td>
                <td class="actions-cell">
                  <button @click="editQuestion(question)" class="edit-btn">编辑</button>
                  <button @click="deleteQuestion(question.id)" class="delete-btn">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-else>
          <p>暂无题目</p>
        </div>
        
        <!-- 题目分页 -->
        <div class="pagination" v-if="questionPagination.total > 0">
          <button 
            @click="changeQuestionPage(questionPagination.current - 1)" 
            :disabled="questionPagination.current === 1">
            上一页
          </button>
          <span>
            第 {{ questionPagination.current }} 页，共 {{ questionPagination.pages }} 页
          </span>
          <button 
            @click="changeQuestionPage(questionPagination.current + 1)" 
            :disabled="questionPagination.current === questionPagination.pages">
            下一页
          </button>
        </div>
      </div>
      
      <div v-if="activeTab === 'subjects'">
        <h2>学科管理</h2>
        <div class="actions">
          <button @click="showAddSubjectForm = true">添加学科</button>
        </div>
        
        <!-- 学科列表 (表格形式) -->
        <div v-if="subjects.length > 0" class="table-container">
          <table class="subject-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>学科名称</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="subject in subjects" :key="subject.id">
                <td>{{ subject.id }}</td>
                <td>{{ subject.name }}</td>
                <td class="actions-cell">
                  <button @click="editSubject(subject)" class="edit-btn">编辑</button>
                  <button @click="deleteSubject(subject.id)" class="delete-btn">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-else>
          <p>暂无学科</p>
        </div>
        
        <!-- 学科分页 -->
        <div class="pagination" v-if="subjectPagination.total > 0">
          <button 
            @click="changeSubjectPage(subjectPagination.current - 1)" 
            :disabled="subjectPagination.current === 1">
            上一页
          </button>
          <span>
            第 {{ subjectPagination.current }} 页，共 {{ subjectPagination.pages }} 页
          </span>
          <button 
            @click="changeSubjectPage(subjectPagination.current + 1)" 
            :disabled="subjectPagination.current === subjectPagination.pages">
            下一页
          </button>
        </div>
      </div>
      
      <div v-if="activeTab === 'users'">
        <h2>用户管理</h2>
        <div class="actions">
          <button @click="showAddUserForm = true">添加用户</button>
          <button @click="showImportUsersForm = true">批量导入</button>
        </div>
        
        <!-- 用户列表 (表格形式) -->
        <div v-if="users.length > 0" class="table-container">
          <table class="user-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>用户名</th>
                <th>昵称</th>
                <th>管理员</th>
                <th>创建时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="user in users" :key="user.id">
                <td>{{ user.id }}</td>
                <td>{{ user.username }}</td>
                <td>{{ user.nickname }}</td>
                <td>{{ user.isAdmin === 1 ? '是' : '否' }}</td>
                <td>{{ user.createTime }}</td>
                <td class="actions-cell">
                  <button @click="editUser(user)" class="edit-btn">编辑</button>
                  <button @click="deleteUser(user.id)" class="delete-btn">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-else>
          <p>暂无用户</p>
        </div>
        
        <!-- 用户分页 -->
        <div class="pagination" v-if="userPagination.total > 0">
          <button 
            @click="changeUserPage(userPagination.current - 1)" 
            :disabled="userPagination.current === 1">
            上一页
          </button>
          <span>
            第 {{ userPagination.current }} 页，共 {{ userPagination.pages }} 页
          </span>
          <button 
            @click="changeUserPage(userPagination.current + 1)" 
            :disabled="userPagination.current === userPagination.pages">
            下一页
          </button>
        </div>
      </div>
    </div>
    
    <!-- 添加/编辑题目表单 -->
    <div v-if="showAddQuestionForm" class="modal">
      <div class="modal-content">
        <h3>{{ editingQuestion ? '编辑题目' : '添加题目' }}</h3>
        <form @submit.prevent="saveQuestion">
          <div class="form-group">
            <label>题目内容:</label>
            <textarea v-model="questionForm.content" required></textarea>
          </div>
          <div class="form-group">
            <label>学科:</label>
            <div class="radio-group">
              <button 
                v-for="subject in subjects" 
                :key="subject.id"
                type="button"
                :class="['radio-button', { active: questionForm.subjectId === subject.id }]"
                @click="questionForm.subjectId = subject.id"
              >
                {{ subject.name }}
              </button>
            </div>
          </div>
          <div class="form-group">
            <label>难度:</label>
            <div class="radio-group">
              <button 
                type="button"
                :class="['radio-button', { active: questionForm.difficulty === 1 }]"
                @click="questionForm.difficulty = 1"
              >
                简单
              </button>
              <button 
                type="button"
                :class="['radio-button', { active: questionForm.difficulty === 2 }]"
                @click="questionForm.difficulty = 2"
              >
                中等
              </button>
              <button 
                type="button"
                :class="['radio-button', { active: questionForm.difficulty === 3 }]"
                @click="questionForm.difficulty = 3"
              >
                困难
              </button>
            </div>
          </div>
          <div class="form-group">
            <label>题目类型:</label>
            <div class="radio-group">
              <button 
                type="button"
                :class="['radio-button', { active: questionForm.type === 1 }]"
                @click="questionForm.type = 1"
              >
                选择题
              </button>
              <button 
                type="button"
                :class="['radio-button', { active: questionForm.type === 2 }]"
                @click="questionForm.type = 2"
              >
                判断题
              </button>
            </div>
          </div>
          
          <!-- 选择题选项 -->
          <template v-if="questionForm.type == 1">
            <div class="form-group">
              <label>选项A:</label>
              <input type="text" v-model="questionForm.optionA">
            </div>
            <div class="form-group">
              <label>选项B:</label>
              <input type="text" v-model="questionForm.optionB">
            </div>
            <div class="form-group">
              <label>选项C:</label>
              <input type="text" v-model="questionForm.optionC">
            </div>
            <div class="form-group">
              <label>选项D:</label>
              <input type="text" v-model="questionForm.optionD">
            </div>
            <div class="form-group">
              <label>正确答案:</label>
              <div class="radio-group">
                <button 
                  v-if="questionForm.optionA"
                  type="button"
                  :class="['radio-button', { active: questionForm.correctAnswer === 'A' }]"
                  @click="questionForm.correctAnswer = 'A'"
                >
                  A
                </button>
                <button 
                  v-if="questionForm.optionB"
                  type="button"
                  :class="['radio-button', { active: questionForm.correctAnswer === 'B' }]"
                  @click="questionForm.correctAnswer = 'B'"
                >
                  B
                </button>
                <button 
                  v-if="questionForm.optionC"
                  type="button"
                  :class="['radio-button', { active: questionForm.correctAnswer === 'C' }]"
                  @click="questionForm.correctAnswer = 'C'"
                >
                  C
                </button>
                <button 
                  v-if="questionForm.optionD"
                  type="button"
                  :class="['radio-button', { active: questionForm.correctAnswer === 'D' }]"
                  @click="questionForm.correctAnswer = 'D'"
                >
                  D
                </button>
              </div>
            </div>
          </template>
          
          <!-- 判断题选项 -->
          <template v-else-if="questionForm.type == 2">
            <div class="form-group">
              <label>正确答案:</label>
              <div class="radio-group">
                <button 
                  type="button"
                  :class="['radio-button', { active: questionForm.correctAnswer === '对' }]"
                  @click="questionForm.correctAnswer = '对'"
                >
                  对
                </button>
                <button 
                  type="button"
                  :class="['radio-button', { active: questionForm.correctAnswer === '错' }]"
                  @click="questionForm.correctAnswer = '错'"
                >
                  错
                </button>
              </div>
            </div>
          </template>
          
          <div class="form-group">
            <label>提示:</label>
            <textarea v-model="questionForm.hint"></textarea>
          </div>
          <div class="form-actions">
            <button type="submit">保存</button>
            <button type="button" @click="cancelQuestionForm">取消</button>
          </div>
        </form>
      </div>
    </div>
    
    <!-- 添加/编辑学科表单 -->
    <div v-if="showAddSubjectForm" class="modal">
      <div class="modal-content">
        <h3>{{ editingSubject ? '编辑学科' : '添加学科' }}</h3>
        <form @submit.prevent="saveSubject">
          <div class="form-group">
            <label>学科名称:</label>
            <input type="text" v-model="subjectForm.name" required>
          </div>
          <div class="form-actions">
            <button type="submit">保存</button>
            <button type="button" @click="cancelSubjectForm">取消</button>
          </div>
        </form>
      </div>
    </div>
    
    <!-- 添加/编辑用户表单 -->
    <div v-if="showAddUserForm" class="modal">
      <div class="modal-content">
        <h3>{{ editingUser ? '编辑用户' : '添加用户' }}</h3>
        <form @submit.prevent="saveUser">
          <div class="form-group">
            <label>用户名:</label>
            <input type="text" v-model="userForm.username" required>
          </div>
          <div class="form-group">
            <label>密码:</label>
            <input type="password" v-model="userForm.password" :required="!editingUser">
          </div>
          <div class="form-group">
            <label>昵称:</label>
            <input type="text" v-model="userForm.nickname" required>
          </div>
          <div class="form-group">
            <label>
              <input type="checkbox" v-model="userForm.isAdmin" true-value="1" false-value="0">
              是否为管理员
            </label>
          </div>
          <div class="form-actions">
            <button type="submit">保存</button>
            <button type="button" @click="cancelUserForm">取消</button>
          </div>
        </form>
      </div>
    </div>
    
    <!-- 批量导入用户表单 -->
    <div v-if="showImportUsersForm" class="modal">
      <div class="modal-content">
        <h3>批量导入用户</h3>
        <form @submit.prevent="importUsers">
          <div class="form-group">
            <label>选择CSV文件:</label>
            <input type="file" ref="csvFile" accept=".csv" required>
            <p class="help-text">CSV文件格式: username,password,nickname,isAdmin (isAdmin: 0或1)</p>
          </div>
          <div class="form-actions">
            <button type="submit">导入</button>
            <button type="button" @click="cancelImportUsersForm">取消</button>
          </div>
        </form>
      </div>
    </div>
    
    <!-- 批量导入题目表单 -->
    <div v-if="showImportQuestionsForm" class="modal">
      <div class="modal-content">
        <h3>批量导入题目</h3>
        <form @submit.prevent="importQuestions">
          <div class="form-group">
            <label>选择CSV文件:</label>
            <input type="file" ref="questionCsvFile" accept=".csv" required>
            <p class="help-text">CSV文件格式: 题目内容,学科ID,难度(1-3),类型(1-2),选项A,选项B,选项C,选项D,正确答案,提示</p>
          </div>
          <div class="form-actions">
            <button type="submit">导入</button>
            <button type="button" @click="cancelImportQuestionsForm">取消</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../services/api'

export default {
  name: 'AdminView',
  data() {
    return {
      activeTab: 'questions',
      questions: [],
      subjects: [],
      users: [],
      showAddQuestionForm: false,
      showAddSubjectForm: false,
      showAddUserForm: false,
      showImportUsersForm: false,
      showImportQuestionsForm: false,
      editingQuestion: null,
      editingSubject: null,
      editingUser: null,
      questionForm: {
        content: '',
        subjectId: '',
        difficulty: 1,
        type: 1, // 默认为选择题
        optionA: '',
        optionB: '',
        optionC: '',
        optionD: '',
        correctAnswer: '',
        hint: ''
      },
      subjectForm: {
        name: ''
      },
      userForm: {
        username: '',
        password: '',
        nickname: '',
        isAdmin: 0
      },
      // 分页相关数据
      questionPagination: {
        current: 1,
        pages: 1,
        total: 0,
        size: 10
      },
      subjectPagination: {
        current: 1,
        pages: 1,
        total: 0,
        size: 10
      },
      userPagination: {
        current: 1,
        pages: 1,
        total: 0,
        size: 10
      },
      // 筛选条件
      questionFilters: {
        subjectId: '',
        difficulty: ''
      }
    }
  },
  async mounted() {
    await this.loadData()
  },
  methods: {
    async loadData() {
      await this.loadQuestions()
      await this.loadSubjects()
      await this.loadUsers()
    },
    async loadQuestions() {
      try {
        const params = {
          pageNum: this.questionPagination.current,
          pageSize: this.questionPagination.size
        }
        
        // 添加筛选条件
        if (this.questionFilters.subjectId) {
          params.subjectId = this.questionFilters.subjectId
        }
        if (this.questionFilters.difficulty) {
          params.difficulty = this.questionFilters.difficulty
        }
        
        const response = await api.get('/question/list', { params })
        if (response.code === 200) {
          this.questions = response.data.records || response.data
          // 如果是分页数据
          if (response.data.current) {
            this.questionPagination.current = response.data.current
            this.questionPagination.pages = response.data.pages
            this.questionPagination.total = response.data.total
          }
        } else {
          console.error('加载题目失败:', response.message)
        }
      } catch (error) {
        console.error('加载题目失败:', error)
      }
    },
    async loadSubjects() {
      try {
        // 使用新的支持多租户的接口
        const response = await api.get('/subject/list-with-stats')
        if (response.code === 200) {
          this.subjects = response.data
        }
      } catch (error) {
        console.error('加载学科失败:', error)
      }
    },
    async loadUsers() {
      try {
        // 由于后端没有提供用户分页接口，暂时使用全部加载
        const response = await api.get('/admin/user/list')
        if (response.code === 200) {
          this.users = response.data
        }
      } catch (error) {
        console.error('加载用户失败:', error)
      }
    },
    getSubjectName(subjectId) {
      const subject = this.subjects.find(s => s.id === subjectId)
      return subject ? subject.name : '未知学科'
    },
    getDifficultyLabel(difficulty) {
      const labels = { 1: '简单', 2: '中等', 3: '困难' }
      return labels[difficulty] || '未知'
    },
    editQuestion(question) {
      this.editingQuestion = question
      this.questionForm = { ...question }
      this.showAddQuestionForm = true
    },
    async saveQuestion() {
      try {
        let response
        if (this.editingQuestion) {
          response = await api.put('/question/', this.questionForm)
        } else {
          response = await api.post('/question/', this.questionForm)
        }
        
        if (response.code === 200) {
          alert('保存成功')
          this.cancelQuestionForm()
          await this.loadQuestions()
        } else {
          alert('保存失败: ' + response.message)
        }
      } catch (error) {
        console.error('保存题目失败:', error)
        alert('保存失败')
      }
    },
    async deleteQuestion(id) {
      if (confirm('确定要删除这个题目吗？')) {
        try {
          const response = await api.delete(`/question/${id}`)
          if (response.code === 200) {
            alert('删除成功')
            await this.loadQuestions()
          } else {
            alert('删除失败: ' + response.message)
          }
        } catch (error) {
          console.error('删除题目失败:', error)
          alert('删除失败')
        }
      }
    },
    cancelQuestionForm() {
      this.showAddQuestionForm = false
      this.editingQuestion = null
      this.questionForm = {
        content: '',
        subjectId: '',
        difficulty: 1,
        type: 1,
        optionA: '',
        optionB: '',
        optionC: '',
        optionD: '',
        correctAnswer: '',
        hint: ''
      }
    },
    editSubject(subject) {
      this.editingSubject = subject
      this.subjectForm = { ...subject }
      this.showAddSubjectForm = true
    },
    async saveSubject() {
      try {
        let response
        if (this.editingSubject) {
          response = await api.put('/subject/', this.subjectForm)
        } else {
          response = await api.post('/subject/', this.subjectForm)
        }
        
        if (response.code === 200) {
          alert('保存成功')
          this.cancelSubjectForm()
          await this.loadSubjects()
          // 重新加载题目，因为学科列表可能已更新
          await this.loadQuestions()
        } else {
          alert('保存失败: ' + response.message)
        }
      } catch (error) {
        console.error('保存学科失败:', error)
        alert('保存失败')
      }
    },
    async deleteSubject(id) {
      if (confirm('确定要删除这个学科吗？')) {
        try {
          const response = await api.delete(`/subject/${id}`)
          if (response.code === 200) {
            alert('删除成功')
            await this.loadSubjects()
            // 重新加载题目，因为学科列表可能已更新
            await this.loadQuestions()
          } else {
            alert('删除失败: ' + response.message)
          }
        } catch (error) {
          console.error('删除学科失败:', error)
          alert('删除失败')
        }
      }
    },
    cancelSubjectForm() {
      this.showAddSubjectForm = false
      this.editingSubject = null
      this.subjectForm = {
        name: ''
      }
    },
    editUser(user) {
      this.editingUser = user
      // 不在编辑时显示密码
      this.userForm = {
        ...user,
        password: ''
      }
      this.showAddUserForm = true
    },
    async saveUser() {
      try {
        // 检查是否是编辑状态且密码为空
        let userToSave = { ...this.userForm }
        if (this.editingUser && !this.userForm.password) {
          // 如果是编辑且没有输入新密码，则不更新密码
          delete userToSave.password
        }
        
        let response
        if (this.editingUser) {
          response = await api.put('/admin/user/', userToSave)
        } else {
          response = await api.post('/admin/user/', userToSave)
        }
        
        if (response.code === 200) {
          alert('保存成功')
          this.cancelUserForm()
          await this.loadUsers()
        } else {
          alert('保存失败: ' + response.message)
        }
      } catch (error) {
        console.error('保存用户失败:', error)
        alert('保存失败')
      }
    },
    async deleteUser(id) {
      if (confirm('确定要删除这个用户吗？')) {
        try {
          const response = await api.delete(`/admin/user/${id}`)
          if (response.code === 200) {
            alert('删除成功')
            await this.loadUsers()
          } else {
            alert('删除失败: ' + response.message)
          }
        } catch (error) {
          console.error('删除用户失败:', error)
          alert('删除失败')
        }
      }
    },
    cancelUserForm() {
      this.showAddUserForm = false
      this.editingUser = null
      this.userForm = {
        username: '',
        password: '',
        nickname: '',
        isAdmin: 0
      }
    },
    async importUsers() {
      const file = this.$refs.csvFile.files[0]
      if (!file) {
        alert('请选择文件')
        return
      }
      
      const formData = new FormData()
      formData.append('file', file)
      
      try {
        const response = await api.post('/admin/user/import', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        })
        
        if (response.code === 200) {
          alert('导入成功')
          this.cancelImportUsersForm()
          await this.loadUsers()
        } else {
          alert('导入失败: ' + response.message)
        }
      } catch (error) {
        console.error('导入用户失败:', error)
        alert('导入失败')
      }
    },
    cancelImportUsersForm() {
      this.showImportUsersForm = false
      if (this.$refs.csvFile) {
        this.$refs.csvFile.value = ''
      }
    },
    // 分页相关方法
    async changeQuestionPage(page) {
      if (page >= 1 && page <= this.questionPagination.pages) {
        this.questionPagination.current = page
        await this.loadQuestions()
      }
    },
    async changeSubjectPage(page) {
      // 由于后端没有提供学科分页接口，这里暂时不做处理
    },
    async changeUserPage(page) {
      // 由于后端没有提供用户分页接口，这里暂时不做处理
    },
    // 题目批量导入相关方法
    async importQuestions() {
      const file = this.$refs.questionCsvFile.files[0]
      if (!file) {
        alert('请选择文件')
        return
      }
      
      // 读取CSV文件
      const reader = new FileReader()
      reader.onload = async (e) => {
        try {
          const csv = e.target.result
          const lines = csv.split('\n').filter(line => line.trim() !== '')
          if (lines.length <= 1) {
            alert('CSV文件为空或格式不正确')
            return
          }
          
          // 解析CSV数据
          const questions = []
          for (let i = 1; i < lines.length; i++) { // 跳过标题行
            const fields = lines[i].split(',')
            // 确保有足够的字段且题目内容不为空
            if (fields.length >= 10 && fields[0].trim() !== '') {
              const question = {
                content: fields[0].trim(),
                subjectId: parseInt(fields[1].trim()),
                difficulty: parseInt(fields[2].trim()),
                type: parseInt(fields[3].trim()),
                optionA: fields[4].trim(),
                optionB: fields[5].trim(),
                optionC: fields[6].trim(),
                optionD: fields[7].trim(),
                correctAnswer: fields[8].trim(),
                hint: fields[9].trim(),
                answered: 0 // 添加answered字段，默认为0表示未答题
              }
              
              // 验证必要字段是否存在
              if (question.content && !isNaN(question.subjectId) && !isNaN(question.difficulty) && !isNaN(question.type)) {
                questions.push(question)
              }
            }
          }
          
          if (questions.length === 0) {
            alert('没有解析到有效的题目数据')
            return
          }
          
          // 发送导入请求
          const response = await api.post('/admin/question/import', questions)
          if (response.code === 200) {
            alert(`成功导入 ${questions.length} 道题目`)
            this.cancelImportQuestionsForm()
            await this.loadQuestions()
          } else {
            alert('导入失败: ' + response.message)
          }
        } catch (error) {
          console.error('导入题目失败:', error)
          alert('导入失败')
        }
      }
      
      reader.readAsText(file)
    },
    cancelImportQuestionsForm() {
      this.showImportQuestionsForm = false
      if (this.$refs.questionCsvFile) {
        this.$refs.questionCsvFile.value = ''
      }
    }
  }
}
</script>

<style scoped>
.admin-view {
  padding: 20px;
}

.admin-menu {
  margin-bottom: 20px;
}

.admin-menu button {
  margin-right: 10px;
  padding: 10px 20px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.admin-menu button.active {
  background-color: #359c6d;
}

.filters {
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
  align-items: center;
}

.filters select {
  padding: 5px 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

/* 表格样式 */
.table-container {
  overflow-x: auto;
  margin-bottom: 20px;
}

.question-table,
.subject-table,
.user-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 20px;
}

.question-table th,
.question-table td,
.subject-table th,
.subject-table td,
.user-table th,
.user-table td {
  border: 1px solid #ddd;
  padding: 12px;
  text-align: left;
}

.question-table th,
.subject-table th,
.user-table th {
  background-color: #f2f2f2;
  font-weight: bold;
}

.question-table tr:nth-child(even),
.subject-table tr:nth-child(even),
.user-table tr:nth-child(even) {
  background-color: #f9f9f9;
}

.question-table tr:hover,
.subject-table tr:hover,
.user-table tr:hover {
  background-color: #f5f5f5;
}

.question-content {
  max-width: 300px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.actions-cell {
  white-space: nowrap;
}

.actions-cell button {
  margin-right: 5px;
  padding: 5px 10px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.edit-btn {
  background-color: #42b983;
  color: white;
}

.delete-btn {
  background-color: #ff6b6b;
  color: white;
}

/* 分页样式 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  margin-top: 20px;
}

.pagination button {
  padding: 5px 10px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.pagination button:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
}

.modal-content {
  background-color: white;
  padding: 20px;
  border-radius: 4px;
  max-width: 600px;
  width: 90%;
  max-height: 90vh;
  overflow-y: auto;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-weight: bold;
}

.form-group input, .form-group select, .form-group textarea {
  width: 100%;
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-sizing: border-box;
}

.radio-group {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 5px;
}

.radio-button {
  padding: 8px 16px;
  background-color: #f5f5f5;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.radio-button:hover {
  background-color: #e0e0e0;
}

.radio-button.active {
  background-color: #42b983;
  color: white;
  border-color: #42b983;
}

.radio-button:focus {
  outline: none;
  box-shadow: 0 0 0 2px rgba(66, 185, 131, 0.2);
}

.help-text {
  font-size: 12px;
  color: #666;
  margin-top: 5px;
}

.form-actions {
  margin-top: 20px;
}

.form-actions button {
  margin-right: 10px;
  padding: 10px 20px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.status-answered {
  color: #27ae60;
  font-weight: bold;
}

.status-unanswered {
  color: #e74c3c;
  font-weight: bold;
}
</style>
