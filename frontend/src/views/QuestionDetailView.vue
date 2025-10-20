<template>
  <div class="question-detail">
    <div v-if="loading">加载中...</div>
    <DraggableQuestion ref="draggableQuestion" v-else-if="question">
      <h1>{{ question.content }}</h1>
      <!-- 学科和难度标签 -->
      <div class="question-tags">
        <span class="tag subject-tag">{{ getSubjectName(question.subjectId) }}</span>
        <span class="tag difficulty-tag" :class="getDifficultyClass(question.difficulty)">
          {{ getDifficultyLabel(question.difficulty) }}
        </span>
        <span class="tag correct-count-tag" v-if="totalCorrectCount > 0">
          已答对: {{ totalCorrectCount }}
        </span>
      </div>
      <div class="options">
        <!-- 选择题选项 -->
        <div v-if="question.type === 1">
          <div 
            class="option" 
            :class="{ selected: selectedOption === 'A' }"
            v-if="question.optionA !== undefined && question.optionA !== null && question.optionA !== ''"
            @click="selectOption('A')"
          >
            A. {{ question.optionA }}
          </div>
          <div 
            class="option" 
            :class="{ selected: selectedOption === 'B' }"
            v-if="question.optionB !== undefined && question.optionB !== null && question.optionB !== ''"
            @click="selectOption('B')"
          >
            B. {{ question.optionB }}
          </div>
          <div 
            class="option" 
            :class="{ selected: selectedOption === 'C' }"
            v-if="question.optionC !== undefined && question.optionC !== null && question.optionC !== ''"
            @click="selectOption('C')"
          >
            C. {{ question.optionC }}
          </div>
          <div 
            class="option" 
            :class="{ selected: selectedOption === 'D' }"
            v-if="question.optionD !== undefined && question.optionD !== null && question.optionD !== ''"
            @click="selectOption('D')"
          >
            D. {{ question.optionD }}
          </div>
        </div>
        
        <!-- 判断题选项 -->
        <div v-else-if="question.type === 2">
          <div 
            class="option" 
            :class="{ selected: selectedOption === '对' }"
            @click="selectOption('对')"
          >
            对 (Y/1)
          </div>
          <div 
            class="option" 
            :class="{ selected: selectedOption === '错' }"
            @click="selectOption('错')"
          >
            错 (T/2)
          </div>
        </div>
      </div>
      <div class="actions">
        <button @click="submitAnswer" :disabled="!selectedOption">提交答案 (Enter)</button>
        <button @click="showHint" v-if="question.hint && !showHintFlag">显示提示 (H)</button>
        <button @click="nextQuestion">下一题 (N/空格)</button>
      </div>
    </DraggableQuestion>
    <div v-else>未找到题目</div>
    
    <!-- 答题结果弹窗 -->
    <div v-if="showResultModal" class="modal-overlay" @click="closeModal">
      <div class="modal-content" @click.stop>
        <div class="result-icon" :class="{ 'success': isCorrect, 'failure': !isCorrect }">
          {{ isCorrect ? '🎉' : '😔' }}
        </div>
        <div class="result-message">
          <h2>{{ isCorrect ? '恭喜你！回答正确！' : '很遗憾，回答错误' }}</h2>
          <p v-if="!isCorrect" v-html="getStatsDescription()"></p>
          <p v-if="!isCorrect">请再接再厉！</p>
          <p v-if="!isCorrect">正确答案是: {{ question.correctAnswer }}</p>
        </div>
        <button class="close-button" @click="closeModal">关闭 (Esc/Enter)</button>
      </div>
    </div>
    
    <!-- 提示信息弹窗 -->
    <div v-if="showHintModal" class="modal-overlay" @click="closeHintModal">
      <div class="modal-content hint-modal" @click.stop>
        <div class="hint-header">
          <h2>题目提示</h2>
        </div>
        <div class="hint-content">
          <p>{{ question.hint }}</p>
        </div>
        <button class="close-button" @click="closeHintModal">关闭 (Esc/Enter)</button>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../services/api'
import soundUtils from '../utils/sound'
import questionStats from '../utils/questionStats'
import DraggableQuestion from '../components/DraggableQuestion.vue'

export default {
  name: 'QuestionDetailView',
  components: {
    DraggableQuestion
  },
  props: {
    id: {
      type: String,
      required: true
    }
  },
  data() {
    return {
      question: null,
      loading: true,
      selectedOption: '',
      submitted: false,
      isCorrect: false,
      showHintFlag: false,
      // 存储当前题目的学科ID，用于下一题的请求
      currentSubjectId: null,
      // 标记是否来自学科选择的答题模式
      isSubjectMode: false,
      // 控制结果弹窗显示
      showResultModal: false,
      // 控制提示弹窗显示
      showHintModal: false,
      // 存储学科信息
      subjects: [],
      // 总答对题目数量
      totalCorrectCount: 0
    }
  },
  // 添加键盘事件监听
  async mounted() {
    // 每次新打开页面时重置答题统计
    questionStats.clearStats();
    
    await this.loadQuestion()
    await this.loadSubjects()
    // 从查询参数中获取学科ID（如果有的话）
    const subjectId = this.$route.query.subjectId
    if (subjectId) {
      this.currentSubjectId = parseInt(subjectId)
      this.isSubjectMode = true
    }
    
    // 计算总答对题目数量（此时应该为0）
    this.calculateTotalCorrectCount();
  },
  // 添加键盘事件监听器
  created() {
    window.addEventListener('keydown', this.handleKeydown);
  },
  // 移除键盘事件监听器
  beforeDestroy() {
    window.removeEventListener('keydown', this.handleKeydown);
  },
  methods: {
    // 添加键盘事件处理函数
    handleKeydown(event) {
      // 防止在输入框中按快捷键触发
      if (event.target.tagName === 'INPUT' || event.target.tagName === 'TEXTAREA') {
        return;
      }

      // 如果有弹窗显示，优先处理弹窗关闭
      if (this.showResultModal || this.showHintModal) {
        if (event.key === 'Escape' || event.key === 'Enter') {
          event.preventDefault();
          if (this.showResultModal) {
            this.closeModal();
          }
          if (this.showHintModal) {
            this.closeHintModal();
          }
        }
        return;
      }

      // 处理选项快捷键
      if (this.question && !this.submitted) {
        // 选择题快捷键 (A/B/C/D 或 1/2/3/4)
        if (this.question.type === 1) {
          switch (event.key.toLowerCase()) {
            case 'a':
            case '1':
              event.preventDefault();
              if (this.question.optionA !== undefined && this.question.optionA !== null && this.question.optionA !== '') {
                this.selectOption('A');
              }
              break;
            case 'b':
            case '2':
              event.preventDefault();
              if (this.question.optionB !== undefined && this.question.optionB !== null && this.question.optionB !== '') {
                this.selectOption('B');
              }
              break;
            case 'c':
            case '3':
              event.preventDefault();
              if (this.question.optionC !== undefined && this.question.optionC !== null && this.question.optionC !== '') {
                this.selectOption('C');
              }
              break;
            case 'd':
            case '4':
              event.preventDefault();
              if (this.question.optionD !== undefined && this.question.optionD !== null && this.question.optionD !== '') {
                this.selectOption('D');
              }
              break;
          }
        }
        // 判断题快捷键 (Y/T 或 1/2)
        else if (this.question.type === 2) {
          switch (event.key.toLowerCase()) {
            case 'y':
            case '1':
              event.preventDefault();
              this.selectOption('对');
              break;
            case 't':
            case '2':
              event.preventDefault();
              this.selectOption('错');
              break;
          }
        }
      }

      // 根据按键执行相应操作
      switch (event.key) {
        case 'Enter':
          // 提交答案
          event.preventDefault();
          if (this.selectedOption && !this.submitted) {
            this.submitAnswer();
          }
          break;
        case 'h':
        case 'H':
          // 显示提示
          event.preventDefault();
          if (this.question && this.question.hint && !this.showHintFlag) {
            this.showHint();
          }
          break;
        case ' ':
          // 空格键下一题
          event.preventDefault();
          this.nextQuestion();
          break;
        case 'n':
        case 'N':
          // N键下一题
          event.preventDefault();
          this.nextQuestion();
          break;
      }
    },
    async loadQuestion() {
      try {
        const response = await api.get(`/question/${this.id}`)
        if (response.code === 200) {
          this.question = response.data
          // 只有在不是从学科模式进入时，才更新currentSubjectId
          if (!this.isSubjectMode) {
            this.currentSubjectId = this.question.subjectId
          }
        }
      } catch (error) {
        console.error('加载题目失败:', error)
      } finally {
        this.loading = false
      }
    },
    async loadSubjects() {
      try {
        // 加载学科列表以获取学科名称
        const response = await api.get('/subject/list')
        if (response.code === 200) {
          this.subjects = response.data
        }
      } catch (error) {
        console.error('加载学科列表失败:', error)
      }
    },
    // 获取学科名称
    getSubjectName(subjectId) {
      const subject = this.subjects.find(s => s.id === subjectId)
      return subject ? subject.name : `学科ID: ${subjectId}`
    },
    // 获取难度标签文本
    getDifficultyLabel(difficulty) {
      const labels = { 1: '简单', 2: '中等', 3: '困难' }
      return labels[difficulty] || '未知难度'
    },
    // 获取难度标签样式类
    getDifficultyClass(difficulty) {
      const classes = { 1: 'easy', 2: 'medium', 3: 'hard' }
      return classes[difficulty] || 'unknown'
    },
    // 计算总答对题目数量
    calculateTotalCorrectCount() {
      const stats = questionStats.getStats();
      this.totalCorrectCount = Object.values(stats).reduce((total, subject) => total + subject.count, 0);
    },

    // 获取统计信息描述
    getStatsDescription() {
      const stats = questionStats.getStats();
      const entries = Object.entries(stats);
      
      if (entries.length === 0) {
        return '本次答题中没有答对任何题目';
      }
      
      // 为不同学科使用不同颜色
      const descriptions = entries.map(([subjectId, data], index) => {
        const colors = ['#42b983', '#ff9800', '#2196f3', '#9c27b0', '#e91e63'];
        const color = colors[index % colors.length];
        return `<span style="color: ${color}; font-weight: bold;">${data.name}: ${data.count}题</span>`;
      });
      
      return `本次答题中共答对 ${descriptions.join('，')}`;
    },
    // 新增方法：选择选项
    selectOption(option) {
      this.selectedOption = option;
      // 播放选项选中音效
      soundUtils.playSelectSound();
    },
    async submitAnswer() {
      this.submitted = true
      this.isCorrect = this.selectedOption === this.question.correctAnswer
      
      // 播放音效
      if (this.isCorrect) {
        soundUtils.playSuccessSound();
        // 记录答对的题目到统计中
        const subjectName = this.getSubjectName(this.question.subjectId);
        questionStats.addCorrectAnswer(this.question.subjectId, subjectName);
        // 重新计算总答对题目数量
        this.calculateTotalCorrectCount();
      } else {
        soundUtils.playFailureSound();
      }
      
      // 显示结果弹窗
      this.showResultModal = true;
      
      // 更新题目状态为已答
      try {
        // 先更新本地状态
        this.question.answered = 1
        // 然后发送请求到后端更新数据库
        const updateData = { ...this.question }
        await api.put('/question/', updateData)
      } catch (error) {
        console.error('更新题目状态失败:', error)
      }
    },
    showHint() {
      this.showHintModal = true;
      // 播放提示音效
      soundUtils.playHintSound();
    },
    async nextQuestion() {
      // 播放下一题音效
      soundUtils.playNextQuestionSound();
      
      // 触发离开动画
      if (this.$refs.draggableQuestion) {
        this.$refs.draggableQuestion.startTransition('leave');
      }
      
      // 等待动画完成后获取下一题
      setTimeout(async () => {
        // 获取下一题，保持在同一学科内（如果之前指定了学科）
        try {
          const params = {}
          // 只有在学科模式下才传递学科ID参数
          if (this.isSubjectMode && this.currentSubjectId) {
            params.subjectId = this.currentSubjectId
          }
          
          const response = await api.get('/question/random', { params })
          if (response.code === 200 && response.data.length > 0) {
            const nextQuestion = response.data[0]
            // 跳转到下一题，学科模式下传递学科ID参数
            const query = this.isSubjectMode && this.currentSubjectId ? { subjectId: this.currentSubjectId } : {}
            this.$router.push({ path: `/question/${nextQuestion.id}`, query })
            // 重置状态
            this.resetState()
            this.question = nextQuestion
            
            // 触发进入动画
            this.$nextTick(() => {
              if (this.$refs.draggableQuestion) {
                this.$refs.draggableQuestion.startTransition('enter');
              }
            });
          } else {
            console.error('未找到下一题')
          }
        } catch (error) {
          console.error('获取下一题失败:', error)
        }
      }, 300); // 等待离开动画完成
    },
    resetState() {
      this.selectedOption = ''
      this.submitted = false
      this.isCorrect = false
      this.showHintFlag = false
      this.showResultModal = false
      this.showHintModal = false
      
      // 如果上次答题错误，则重置答题统计
      if (this.submitted && !this.isCorrect) {
        questionStats.clearStats();
        this.totalCorrectCount = 0;
      }
    },
    closeModal() {
      this.showResultModal = false
      
      // 如果是答错的情况，重置答题统计
      if (!this.isCorrect) {
        questionStats.clearStats();
        this.totalCorrectCount = 0;
      }
    },
    closeHintModal() {
      this.showHintModal = false
    }
  }
}
</script>

<style scoped>
.question-detail {
  padding: 20px;
  width: 100%;
  height: 100%;
  position: relative;
}

/* 标签样式 */
.question-tags {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.tag {
  padding: 5px 10px;
  border-radius: 15px;
  font-size: 0.9em;
  font-weight: bold;
}

.subject-tag {
  background-color: #42b983;
  color: white;
}

.difficulty-tag {
  color: white;
}

.difficulty-tag.easy {
  background-color: #28a745; /* 绿色 */
}

.difficulty-tag.medium {
  background-color: #ffc107; /* 黄色 */
  color: #333; /* 黄色背景下使用深色文字 */
}

.difficulty-tag.hard {
  background-color: #dc3545; /* 红色 */
}

.correct-count-tag {
  background-color: #17a2b8; /* 蓝绿色 */
  color: white;
}

.options {
  margin: 20px 0;
}

.option {
  margin: 10px 0;
  padding: 15px 20px;
  border: 2px solid #ddd;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: #fff;
  font-size: 28px; /* 增大选项字体 */
}

.option:hover {
  border-color: #42b983;
  background-color: #f8f8f8;
}

.option.selected {
  border-color: #42b983;
  background-color: #e8f4f1;
  box-shadow: 0 0 0 2px rgba(66, 185, 131, 0.2);
}

.actions {
  margin: 20px 0;
}

.actions button {
  padding: 10px 20px;
  margin-right: 10px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.actions button:hover:not(:disabled) {
  background-color: #359c6d;
}

.actions button:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.result {
  margin: 20px 0;
  padding: 15px;
  border-radius: 4px;
}

.correct {
  background-color: #d4edda;
  color: #155724;
  border: 1px solid #c3e6cb;
}

.incorrect {
  background-color: #f8d7da;
  color: #721c24;
  border: 1px solid #f5c6cb;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background-color: white;
  padding: 30px;
  border-radius: 10px;
  text-align: center;
  max-width: 400px;
  width: 90%;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
  animation: modalAppear 0.3s ease-out;
}

.hint-modal {
  max-width: 500px;
}

.hint-header h2 {
  margin-top: 0;
  color: #333;
}

.hint-content p {
  font-size: 1.1em;
  line-height: 1.6;
  color: #555;
  text-align: left;
  margin: 20px 0;
}

@keyframes modalAppear {
  from {
    opacity: 0;
    transform: scale(0.8);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.result-icon {
  font-size: 4em;
  margin-bottom: 20px;
}

.result-message h2 {
  margin: 0 0 10px 0;
  color: #333;
}

.result-message p {
  margin: 0 0 20px 0;
  color: #666;
  font-size: 1.1em;
}

.close-button {
  padding: 10px 25px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 1em;
  transition: background-color 0.3s;
}

.close-button:hover {
  background-color: #359c6d;
}

/* 成功和失败状态的颜色 */
.success {
  color: #28a745;
}

.failure {
  color: #dc3545;
}
</style>