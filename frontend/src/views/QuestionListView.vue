<template>
  <div class="question-list">
    <div class="header">
      <h1>题目列表</h1>
      <div class="search-filters">
        <input 
          type="text" 
          v-model="searchKeyword" 
          placeholder="搜索题目内容..." 
          class="search-input"
        />
        <select v-model="filterSubject" class="filter-select">
          <option value="">所有学科</option>
          <option v-for="subject in subjects" :key="subject.id" :value="subject.id">
            {{ subject.name }}
          </option>
        </select>
        <select v-model="filterDifficulty" class="filter-select">
          <option value="">所有难度</option>
          <option value="1">简单</option>
          <option value="2">中等</option>
          <option value="3">困难</option>
        </select>
      </div>
    </div>
    
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else>
      <div class="questions-summary">
        共找到 {{ filteredQuestions.length }} 道题目
      </div>
      
      <div 
        v-for="question in filteredQuestions" 
        :key="question.id" 
        class="question-item"
        @click="goToQuestionDetail(question.id)"
      >
        <div class="question-header">
          <h3 class="question-content">{{ question.content }}</h3>
          <div class="question-meta">
            <span class="subject-tag">{{ getSubjectName(question.subjectId) }}</span>
            <span :class="['difficulty-tag', `difficulty-${question.difficulty}`]">
              {{ getDifficultyLabel(question.difficulty) }}
            </span>
            <span :class="['type-tag', `type-${question.type}`]">
              {{ getQuestionTypeLabel(question.type) }}
            </span>
          </div>
        </div>
        <div class="question-footer">
          <div class="answer-status" :class="{ answered: question.answered }">
            {{ question.answered ? '已答' : '未答' }}
          </div>
          <router-link :to="'/question/' + question.id" class="view-detail-link">
            查看详情
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../services/api'

export default {
  name: 'QuestionListView',
  data() {
    return {
      questions: [],
      subjects: [],
      loading: true,
      searchKeyword: '',
      filterSubject: '',
      filterDifficulty: ''
    }
  },
  computed: {
    filteredQuestions() {
      return this.questions.filter(question => {
        // 搜索关键词过滤
        const matchesKeyword = !this.searchKeyword || 
          question.content.toLowerCase().includes(this.searchKeyword.toLowerCase())
        
        // 学科过滤
        const matchesSubject = !this.filterSubject || 
          question.subjectId === parseInt(this.filterSubject)
        
        // 难度过滤
        const matchesDifficulty = !this.filterDifficulty || 
          question.difficulty === parseInt(this.filterDifficulty)
        
        return matchesKeyword && matchesSubject && matchesDifficulty
      })
    }
  },
  async mounted() {
    await this.loadQuestions()
    await this.loadSubjects()
  },
  methods: {
    async loadQuestions() {
      try {
        const response = await api.get('/question/list')
        if (response.code === 200) {
          this.questions = response.data
        }
      } catch (error) {
        console.error('加载题目失败:', error)
      } finally {
        this.loading = false
      }
    },
    async loadSubjects() {
      try {
        const response = await api.get('/subject/list')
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
    getQuestionTypeLabel(type) {
      const labels = { 1: '选择题', 2: '判断题' }
      return labels[type] || '未知'
    },
    goToQuestionDetail(id) {
      this.$router.push(`/question/${id}`)
    }
  }
}
</script>

<style scoped>
.question-list {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 15px;
}

.header h1 {
  margin: 0;
  color: #333;
}

.search-filters {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.search-input,
.filter-select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.search-input {
  min-width: 200px;
}

.search-input:focus,
.filter-select:focus {
  outline: none;
  border-color: #42b983;
  box-shadow: 0 0 0 2px rgba(66, 185, 131, 0.2);
}

.questions-summary {
  margin-bottom: 20px;
  color: #666;
  font-size: 14px;
}

.question-item {
  background-color: white;
  border: 1px solid #e1e4e8;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.question-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  border-color: #42b983;
}

.question-header {
  margin-bottom: 15px;
}

.question-content {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 16px;
  line-height: 1.5;
}

.question-meta {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.subject-tag,
.difficulty-tag,
.type-tag {
  display: inline-block;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.subject-tag {
  background-color: #e1f0ff;
  color: #1a73e8;
}

.difficulty-1 {
  background-color: #e6f4ea;
  color: #137333;
}

.difficulty-2 {
  background-color: #fef7e0;
  color: #d38a00;
}

.difficulty-3 {
  background-color: #fce8e6;
  color: #c5221f;
}

.type-1 {
  background-color: #e8eaed;
  color: #5f6368;
}

.type-2 {
  background-color: #fde2be;
  color: #b05f00;
}

.question-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.answer-status {
  font-size: 13px;
  padding: 4px 8px;
  border-radius: 4px;
  background-color: #f1f3f4;
  color: #5f6368;
}

.answer-status.answered {
  background-color: #e6f4ea;
  color: #137333;
}

.view-detail-link {
  color: #42b983;
  text-decoration: none;
  font-weight: 500;
  padding: 6px 12px;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.view-detail-link:hover {
  background-color: #f0f9f5;
  text-decoration: underline;
}

.loading {
  text-align: center;
  padding: 40px;
  color: #666;
}

@media (max-width: 768px) {
  .header {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-filters {
    justify-content: center;
  }
  
  .question-meta {
    flex-direction: column;
    gap: 5px;
  }
  
  .question-footer {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
}
</style>
```