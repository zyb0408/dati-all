<template>
  <div class="user-question-view">
    <div class="actions">
      <button @click="showAddQuestionForm = true">添加题目</button>
      <button @click="showImportModal = true">批量导入</button>
      <button @click="resetAnsweredQuestions" class="reset-btn">重置已答题目</button>
      <button @click="deleteSelectedQuestions" class="delete-btn" :disabled="selectedQuestions.length === 0">批量删除</button>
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
      <!-- 移除手动筛选按钮 -->
    </div>
    
    <!-- 题目列表 (表格形式) -->
    <div v-if="questions.length > 0" class="table-container">
      <table class="question-table">
        <thead>
          <tr>
            <th>
              <input 
                type="checkbox" 
                :indeterminate="selectedQuestions.length > 0 && selectedQuestions.length < questions.length"
                @change="toggleSelectAll"
                :checked="selectedQuestions.length === questions.length && questions.length > 0"
              >
            </th>
            <th>ID</th>
            <th>题目内容</th>
            <th>学科</th>
            <th>难度</th>
            <th>类型</th>
            <th>答题状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="question in questions" :key="question.id" :class="{ selected: selectedQuestions.includes(question.id) }">
            <td>
              <input 
                type="checkbox" 
                :checked="selectedQuestions.includes(question.id)"
                @change="toggleQuestionSelection(question.id)"
              >
            </td>
            <td>{{ question.id }}</td>
            <td class="question-content">{{ question.content }}</td>
            <td>{{ getSubjectName(question.subjectId) }}</td>
            <td>{{ getDifficultyLabel(question.difficulty) }}</td>
            <td>{{ getTypeLabel(question.type) }}</td>
            <td :class="getAnswerStatusClass(question.answered)">{{ getAnswerStatusLabel(question.answered) }}</td>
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
    
    <!-- 批量导入表单 -->
    <div v-if="showImportModal" class="modal">
      <div class="modal-content">
        <h3>批量导入题目</h3>
        <form @submit.prevent="importQuestions">
          <div class="form-group">
            <label>选择CSV文件:</label>
            <input type="file" ref="csvFile" accept=".csv" required>
            <p class="help-text">CSV文件格式: 题目内容,学科ID,难度(1-3),类型(1-2),选项A,选项B,选项C,选项D,正确答案,提示</p>
          </div>
          <div class="form-actions">
            <button type="submit">导入</button>
            <button type="button" @click="cancelImportForm">取消</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../services/api'

export default {
  name: 'UserQuestionView',
  data() {
    return {
      questions: [],
      subjects: [],
      showAddQuestionForm: false,
      showImportModal: false,
      editingQuestion: null,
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
      // 分页相关数据
      questionPagination: {
        current: 1,
        pages: 1,
        total: 0,
        size: 10
      },
      // 筛选条件
      questionFilters: {
        subjectId: '',
        difficulty: ''
      },
      // 批量删除相关
      selectedQuestions: []
    }
  },
  async mounted() {
    await this.loadData()
  },
  watch: {
    'questionFilters.subjectId'(newVal, oldVal) {
      this.loadQuestions()
    },
    'questionFilters.difficulty'(newVal, oldVal) {
      this.loadQuestions()
    }
  },
  methods: {
    async loadData() {
      await this.loadQuestions()
      await this.loadSubjects()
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
        
        console.log('Sending request with params:', params); // 添加调试日志
        
        const response = await api.get('/user/question/list', { params })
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
        const response = await api.get('/user/subject/list')
        if (response.code === 200) {
          this.subjects = response.data
        }
      } catch (error) {
        console.error('加载学科失败:', error)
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
    getTypeLabel(type) {
      const labels = { 1: '选择题', 2: '判断题' }
      return labels[type] || '未知'
    },
    getAnswerStatusLabel(answered) {
      return answered === 1 ? '已答' : '未答'
    },
    getAnswerStatusClass(answered) {
      return answered === 1 ? 'answered' : 'unanswered'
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
          response = await api.put('/user/question/', this.questionForm)
        } else {
          response = await api.post('/user/question/', this.questionForm)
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
          const response = await api.delete(`/user/question/${id}`)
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
    // 分页相关方法
    async changeQuestionPage(page) {
      if (page >= 1 && page <= this.questionPagination.pages) {
        this.questionPagination.current = page
        await this.loadQuestions()
      }
    },
    // 批量导入相关方法
    async importQuestions() {
      const file = this.$refs.csvFile.files[0]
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
                hint: fields[9].trim()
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
          const response = await api.post('/user/question/batch', questions)
          if (response.code === 200) {
            alert(`成功导入 ${questions.length} 道题目`)
            this.cancelImportForm()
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
    cancelImportForm() {
      this.showImportModal = false
      if (this.$refs.csvFile) {
        this.$refs.csvFile.value = ''
      }
    },
    // 重置已答题目为未答状态
    async resetAnsweredQuestions() {
      if (!confirm('确定要将所有已答题目重置为未答状态吗？此操作不可恢复。')) {
        return;
      }
      
      try {
        const response = await api.post('/question/reset-answered');
        if (response.code === 200) {
          alert(`成功重置 ${response.data} 道题目`);
          // 重新加载题目列表以更新状态显示
          await this.loadQuestions();
        } else {
          alert('重置失败: ' + response.message);
        }
      } catch (error) {
        console.error('重置题目状态失败:', error);
        alert('重置失败，请稍后重试。');
      }
    },
    // 批量删除相关方法
    toggleQuestionSelection(questionId) {
      const index = this.selectedQuestions.indexOf(questionId);
      if (index === -1) {
        // 添加到选中列表
        this.selectedQuestions.push(questionId);
      } else {
        // 从选中列表移除
        this.selectedQuestions.splice(index, 1);
      }
    },
    toggleSelectAll(event) {
      if (event.target.checked) {
        // 全选
        this.selectedQuestions = this.questions.map(q => q.id);
      } else {
        // 取消全选
        this.selectedQuestions = [];
      }
    },
    async deleteSelectedQuestions() {
      if (this.selectedQuestions.length === 0) {
        alert('请先选择要删除的题目');
        return;
      }
      
      if (!confirm(`确定要删除选中的 ${this.selectedQuestions.length} 道题目吗？此操作不可恢复。`)) {
        return;
      }
      
      try {
        const response = await api.delete('/question/batch', { data: this.selectedQuestions });
        if (response.code === 200) {
          alert('删除成功');
          this.selectedQuestions = [];
          await this.loadQuestions();
        } else {
          alert('删除失败: ' + response.message);
        }
      } catch (error) {
        console.error('批量删除题目失败:', error);
        alert('删除失败，请稍后重试。');
      }
    },
    goToHelp() {
      this.$router.push('/help');
    }
  }
}
</script>

<style scoped>
.user-question-view {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-actions .help-btn {
  padding: 8px 16px;
  background-color: #6c757d;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.header-actions .help-btn:hover {
  background-color: #5a6268;
}

.actions {
  margin-bottom: 20px;
}

.actions button {
  padding: 10px 20px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-right: 10px;
}

.reset-btn {
  background-color: #ff9800;
}

.actions button:hover {
  background-color: #359c6d;
}

.reset-btn:hover {
  background-color: #e68a00;
}

.delete-btn:hover {
  background-color: #e65151;
}

.delete-btn:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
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

.question-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 20px;
}

.question-table th,
.question-table td {
  border: 1px solid #ddd;
  padding: 12px;
  text-align: left;
}

.question-table th {
  background-color: #f2f2f2;
  font-weight: bold;
}

.question-table tr:nth-child(even) {
  background-color: #f9f9f9;
}

.question-table tr:hover {
  background-color: #f5f5f5;
}

.question-table tr.selected {
  background-color: #e3f2fd;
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

/* 答题状态样式 */
.answered {
  color: red;
  font-weight: bold;
}

.unanswered {
  color: green;
  font-weight: bold;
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

.help-text {
  font-size: 0.9em;
  color: #666;
  margin-top: 5px;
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
</style>