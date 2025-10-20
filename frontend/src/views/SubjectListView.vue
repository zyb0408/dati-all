<template>
  <div class="subject-list">
    <div class="actions">
      <button @click="startRandomQuiz">随机答题</button>
      <button @click="goToMySubjects" class="manage-btn">管理我的学科</button>
    </div>
    <div v-if="loading">加载中...</div>
    <div v-else class="subject-grid">
      <div
        v-for="subject in subjects"
        :key="subject.id"
        class="subject-card"
        @mouseenter="handleMouseEnter"
        @mouseleave="hoveredSubject = null"
      >
        <div class="card-content">
          <h3>{{ subject.name }} (ID:{{ subject.id }})</h3>
          <div v-if="subject.unansweredCount !== undefined" class="unanswered-count">
            剩余题目数量: <span class="count">{{ subject.unansweredCount }}</span>
          </div>
          <button
            @click="selectSubject(subject)"
            :disabled="subject.unansweredCount === 0"
            :class="{ 'disabled': subject.unansweredCount === 0 }"
          >
            {{ subject.unansweredCount === 0 ? '无题可答' : '选择学科' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../services/api'
import hoverSound from '../utils/hoverSound'

export default {
  name: 'SubjectListView',
  data() {
    return {
      subjects: [],
      loading: true,
      hoveredSubject: null
    }
  },
  async mounted() {
    await this.loadSubjects()
  },
  methods: {
    async loadSubjects() {
      try {
        // 使用新的API端点获取包含统计信息的学科列表
        const response = await api.get('/subject/list-with-stats')
        if (response.code === 200) {
          this.subjects = response.data
        }
      } catch (error) {
        console.error('加载学科失败:', error)
        // 如果新接口不可用，回退到旧接口
        try {
          const fallbackResponse = await api.get('/subject/list')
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
    handleMouseEnter() {
      // 播放悬停音效
      hoverSound.playHoverSound();
      // 保留原有的悬停逻辑
      this.hoveredSubject = true;
    },
    selectSubject(subject) {
      // 如果没有未答题，则不执行任何操作
      if (subject.unansweredCount === 0) {
        return;
      }
      // 调用后端API获取该学科的随机题目
      this.fetchRandomQuestion(subject.id)
    },
    async startRandomQuiz() {
      // 不选择学科，直接随机获取题目
      this.fetchRandomQuestion(null)
    },
    async fetchRandomQuestion(subjectId) {
      try {
        const params = {}
        if (subjectId) {
          params.subjectId = subjectId
        }

        const response = await api.get('/question/random', { params })
        if (response.code === 200) {
          if (response.data.length > 0) {
            const question = response.data[0]
            // 跳转到题目详情页面，同时传递学科ID参数
            const query = subjectId ? { subjectId: subjectId } : {}
            this.$router.push({ path: `/question/${question.id}`, query })
          } else {
            // 没有找到题目，弹窗提示
            alert('题目已经答完，请补充新的题目。')
          }
        } else {
          console.error('获取题目失败:', response.message)
          alert('获取题目失败: ' + response.message)
        }
      } catch (error) {
        console.error('获取题目失败:', error)
        alert('获取题目失败，请稍后重试。')
      }
    },
    goToMySubjects() {
      this.$router.push('/user/subjects')
    },
    goToHelp() {
      this.$router.push('/help')
    }
  }
}
</script>

<style scoped>
.subject-list {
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

.manage-btn {
  background-color: #3498db;
}

.actions button:hover {
  background-color: #359c6d;
}

.manage-btn:hover {
  background-color: #2980b9;
}

.disabled {
  background-color: #cccccc !important;
  cursor: not-allowed !important;
}

.subject-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.subject-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  align-items: center;
  transition: all 0.3s ease;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
  position: relative;
  overflow: hidden;
}

.subject-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 15px rgba(0, 0, 0, 0.2);
}

.subject-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border-radius: 8px;
  box-shadow: inset 0 0 0 0 rgba(66, 185, 131, 0);
  transition: box-shadow 0.3s ease;
  pointer-events: none;
}

.subject-card:hover::before {
  box-shadow: inset 0 0 0 3px rgba(66, 185, 131, 0.5);
  animation: glow 1.5s ease-in-out infinite alternate;
}

@keyframes glow {
  from {
    box-shadow: inset 0 0 0 3px rgba(66, 185, 131, 0.5);
  }
  to {
    box-shadow: inset 0 0 0 3px rgba(66, 185, 131, 0.8),
                0 0 15px rgba(66, 185, 131, 0.6);
  }
}

.card-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
}

.card-content h3 {
  margin: 0 0 15px 0;
  font-size: 1.3em;
  text-align: center;
  color: #333;
}

.unanswered-count {
  margin-bottom: 15px;
  font-size: 0.9em;
  color: #666;
}

.unanswered-count .count {
  font-weight: bold;
  color: #e74c3c;
}

.card-content button {
  padding: 8px 16px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.card-content button:hover:not(.disabled) {
  background-color: #359c6d;
}

.card-content button:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}
</style>