<template>
  <div class="user-subject-view">
    <div class="actions">
      <button @click="showAddSubjectForm = true">添加学科</button>
    </div>
    
    <div v-if="loading">加载中...</div>
    
    <!-- 学科列表 (表格形式) -->
    <div v-else-if="subjects.length > 0" class="table-container">
      <table class="subject-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>学科名称</th>
            <th>未答题目数</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="subject in subjects" :key="subject.id">
            <td>{{ subject.id }}</td>
            <td>{{ subject.name }}</td>
            <td>
              <span v-if="subject.unansweredCount !== undefined" class="unanswered-count">
                {{ subject.unansweredCount }}
              </span>
            </td>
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
  </div>
</template>

<script>
import api from '../services/api'

export default {
  name: 'UserSubjectView',
  data() {
    return {
      subjects: [],
      loading: true,
      showAddSubjectForm: false,
      editingSubject: null,
      subjectForm: {
        name: ''
      }
    }
  },
  async mounted() {
    await this.loadSubjects()
  },
  methods: {
    async loadSubjects() {
      try {
        // 使用新的API端点获取包含统计信息的学科列表
        const response = await api.get('/user/subject/list-with-stats')
        if (response.code === 200) {
          this.subjects = response.data
        }
      } catch (error) {
        console.error('加载学科失败:', error)
        // 如果新接口不可用，回退到旧接口
        try {
          const fallbackResponse = await api.get('/user/subject/list')
          if (fallbackResponse.code === 200) {
            this.subjects = fallbackResponse.data
          }
        } catch (fallbackError) {
          console.error('回退加载学科失败:', fallbackError)
        }
      } finally {
        this.loading = false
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
          response = await api.put('/user/subject/', this.subjectForm)
        } else {
          response = await api.post('/user/subject/', this.subjectForm)
        }
        
        if (response.code === 200) {
          alert('保存成功')
          this.cancelSubjectForm()
          await this.loadSubjects()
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
          const response = await api.delete(`/user/subject/${id}`)
          if (response.code === 200) {
            alert('删除成功')
            await this.loadSubjects()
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
    goToHelp() {
      this.$router.push('/help')
    }
  }
}
</script>

<style scoped>
.user-subject-view {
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
}

.table-container {
  overflow-x: auto;
  margin-bottom: 20px;
}

.subject-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 20px;
}

.subject-table th,
.subject-table td {
  border: 1px solid #ddd;
  padding: 12px;
  text-align: left;
}

.subject-table th {
  background-color: #f2f2f2;
  font-weight: bold;
}

.subject-table tr:nth-child(even) {
  background-color: #f9f9f9;
}

.subject-table tr:hover {
  background-color: #f5f5f5;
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

.unanswered-count {
  font-weight: bold;
  color: #e74c3c;
}
</style>