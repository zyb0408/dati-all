<template>
  <div class="home">

    <main class="main-content">
      <div class="features">
        <div class="feature-card" @click="startRandomQuiz" @mouseenter="playHoverSound">
          <h3>随机练习</h3>
          <p>随机抽取题目进行练习</p>
        </div>
        <div class="feature-card" @click="$router.push('/subjects')" @mouseenter="playHoverSound">
          <h3>学科练习</h3>
          <p>按学科分类进行练习</p>
        </div>
        <div class="feature-card" @click="$router.push('/admin')" v-if="user && user.isAdmin === 1" @mouseenter="playHoverSound">
          <h3>管理后台</h3>
          <p>管理题目、学科和用户</p>
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import api from '../services/api'
import hoverSound from '../utils/hoverSound'

export default {
  name: 'HomeView',
  data() {
    return {
      user: null
    }
  },
  async mounted() {
    this.loadUserInfo()
  },
  methods: {
    loadUserInfo() {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        this.user = JSON.parse(userStr)
      }
    },
    playHoverSound() {
      hoverSound.playHoverSound();
    },
    async handleLogout() {
      try {
        await api.post('/auth/logout')
        // 清除本地存储的用户信息
        localStorage.removeItem('user')
        // 跳转到登录页面
        this.$router.push('/login')
      } catch (error) {
        console.error('登出失败:', error)
        // 即使后端登出失败，也要清除本地信息并跳转
        localStorage.removeItem('user')
        this.$router.push('/login')
      }
    },
    async startRandomQuiz() {
      try {
        // 获取一道随机题目（全局随机，不带学科参数）
        const response = await api.get('/question/random')
        if (response.code === 200) {
          if (response.data.length > 0) {
            const question = response.data[0]
            // 直接跳转到题目详情页面，不传递学科参数
            this.$router.push(`/question/${question.id}`)
          } else {
            // 没有找到题目，弹窗提示
            alert('题目已经答完，请补充新的题目。')
          }
        } else {
          console.error('获取随机题目失败:', response.message)
          alert('获取题目失败: ' + response.message)
        }
      } catch (error) {
        console.error('获取随机题目失败:', error)
        alert('获取题目失败，请稍后重试。')
      }
    }
  }
}
</script>

<style scoped>
.home {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  background-color: #42b983;
  color: white;
  padding: 1rem 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header h1 {
  margin: 0;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.nav-links {
  display: flex;
  gap: 15px;
}

.nav-link {
  color: white;
  text-decoration: none;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.nav-link:hover {
  background-color: rgba(255, 255, 255, 0.2);
}

.main-content {
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
}

.features {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 2rem;
}

.feature-card {
  background-color: white;
  border-radius: 8px;
  padding: 2rem;
  text-align: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
  transform: translateY(0);
  position: relative;
  overflow: hidden;
}

.feature-card::before {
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

.feature-card:hover::before {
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

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.feature-card h3 {
  color: #42b983;
  margin-top: 0;
}

.feature-card p {
  color: #666;
  margin-bottom: 0;
}
</style>