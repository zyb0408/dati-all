<template>
  <div id="app">
    <header v-if="$route.path !== '/login'">
      <div class="header-content">
        <h1>知识问答</h1>
        <nav>
          <router-link to="/">首页</router-link>
          <router-link to="/subjects" v-if="user && user.isAdmin === 0">我的学科</router-link>
          <router-link to="/user/questions" v-if="user && user.isAdmin === 0">我的题目</router-link>
          <router-link to="/questions">答题练习</router-link>
          <router-link to="/help">使用说明</router-link>
          <router-link to="/profile">个人信息</router-link>
          <router-link to="/admin" v-if="user && user.isAdmin === 1">管理后台</router-link>
        </nav>
        <div class="user-info" v-if="user">
          <span>欢迎, {{ user.nickname }} ({{ user.username }})</span>
          <button @click="handleLogout" class="logout-btn">退出</button>
        </div>
      </div>
    </header>
    <main>
      <router-view />
    </main>
  </div>
</template>

<script>
import api from './services/api'

export default {
  name: 'App',
  data() {
    return {
      user: null
    }
  },
  async created() {
    await this.loadUserInfo()
    
    // 监听路由变化，确保用户信息同步
    this.$router.afterEach((to, from) => {
      // 每次路由变化后都重新加载用户信息
      this.loadUserInfo()
    });
    
    // 定期检查会话状态
    this.sessionCheckInterval = setInterval(() => {
      this.checkSessionStatus()
    }, 300000) // 每300秒检查一次
  },
  beforeUnmount() {
    // 清除定时器
    if (this.sessionCheckInterval) {
      clearInterval(this.sessionCheckInterval)
    }
  },
  methods: {
    async loadUserInfo() {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        this.user = JSON.parse(userStr)
      } else {
        this.user = null
      }
    },
    async handleLogout() {
      try {
        await api.post('/auth/logout')
        // 清除本地存储的用户信息
        localStorage.removeItem('user')
        // 清除用户数据
        this.user = null
        // 跳转到登录页面
        this.$router.push('/login')
      } catch (error) {
        console.error('登出失败:', error)
        // 即使后端登出失败，也要清除本地信息并跳转
        localStorage.removeItem('user')
        this.user = null
        this.$router.push('/login')
      }
    },
    async checkSessionStatus() {
      try {
        const response = await api.get('/auth/status')
        if (response.code === 200) {
          // 如果返回空数据，表示会话已失效
          if (Object.keys(response.data).length === 0) {
            // 会话已失效，执行登出操作
            this.handleSessionExpired()
          }
        } else {
          // 其他错误情况也视为会话失效
          this.handleSessionExpired()
        }
      } catch (error) {
        console.log('会话状态检查失败')
        // 网络错误等情况也视为会话失效
        this.handleSessionExpired()
      }
    },
    handleSessionExpired() {
      // 清除本地存储的用户信息
      localStorage.removeItem('user')
      // 清除用户数据
      this.user = null
      // 显示提示信息
      // alert('您的登录会话已过期，请重新登录')
      // 跳转到登录页面
      this.$router.push('/login')
    }
  }
}
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
  margin: 0;
  padding: 0;
}

header {
  background-color: #42b983;
  color: white;
  padding: 10px 15px; /* 减小上下内边距 */
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  min-height: 40px; /* 设置最小高度 */
}

.header-content h1 {
  font-size: 1.5rem; /* 调整标题字体大小 */
  margin: 0; /* 移除默认边距 */
}

.user-info {
  display: flex;
  align-items: center;
  gap: 1rem;
  font-size: 0.9rem; /* 调整用户信息字体大小 */
}

.logout-btn {
  background-color: #dc3545; /* 红色背景 */
  color: white; /* 白色文字 */
  border: none;
  padding: 0.4rem 0.8rem; /* 减小内边距 */
  border-radius: 4px;
  cursor: pointer;
  font-weight: bold;
  font-size: 0.9rem; /* 调整按钮字体大小 */
}

.logout-btn:hover {
  background-color: #c82333; /* 深红色背景 */
}

nav {
  margin: 0; /* 移除默认边距 */
}

nav a {
  color: white;
  text-decoration: none;
  margin: 0 8px; /* 调整导航链接间距 */
  padding: 4px 8px; /* 减小内边距 */
  border-radius: 4px;
  font-size: 0.9rem; /* 调整导航链接字体大小 */
}

nav a.router-link-exact-active,
nav a:hover {
  background-color: rgba(255, 255, 255, 0.2);
}
</style>