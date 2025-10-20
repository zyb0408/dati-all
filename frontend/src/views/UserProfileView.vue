<template>
  <div class="user-profile-container">
    <div class="profile-card">
      <h2>用户信息</h2>
      <div class="user-info">
        <div class="info-item">
          <label>用户名:</label>
          <span>{{ user.username }}</span>
        </div>
        <div class="info-item">
          <label>昵称:</label>
          <span>{{ user.nickname }}</span>
        </div>
        <div class="info-item">
          <label>角色:</label>
          <span>{{ user.isAdmin ? '管理员' : '普通用户' }}</span>
        </div>
      </div>
    </div>

    <div class="password-card">
      <h2>修改密码</h2>
      <form @submit.prevent="changePassword">
        <div class="form-group">
          <label for="currentPassword">当前密码:</label>
          <input 
            type="password" 
            id="currentPassword" 
            v-model="passwordForm.currentPassword" 
            required
          />
        </div>
        <div class="form-group">
          <label for="newPassword">新密码:</label>
          <input 
            type="password" 
            id="newPassword" 
            v-model="passwordForm.newPassword" 
            required
            minlength="6"
          />
        </div>
        <div class="form-group">
          <label for="confirmPassword">确认新密码:</label>
          <input 
            type="password" 
            id="confirmPassword" 
            v-model="passwordForm.confirmPassword" 
            required
          />
        </div>
        <div class="form-actions">
          <button type="submit" :disabled="loading">
            {{ loading ? '修改中...' : '修改密码' }}
          </button>
        </div>
        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>
        <div v-if="successMessage" class="success-message">
          {{ successMessage }}
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import api from '../services/api'

export default {
  name: 'UserProfileView',
  data() {
    return {
      user: {},
      passwordForm: {
        currentPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      loading: false,
      errorMessage: '',
      successMessage: ''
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
    async changePassword() {
      // 重置消息
      this.errorMessage = ''
      this.successMessage = ''

      // 验证新密码和确认密码是否一致
      if (this.passwordForm.newPassword !== this.passwordForm.confirmPassword) {
        this.errorMessage = '新密码和确认密码不一致'
        return
      }

      // 验证密码长度
      if (this.passwordForm.newPassword.length < 6) {
        this.errorMessage = '新密码长度至少为6位'
        return
      }

      this.loading = true
      
      try {
        const response = await api.post('/auth/change-password', {
          userId: this.user.id,
          currentPassword: this.passwordForm.currentPassword,
          newPassword: this.passwordForm.newPassword
        })

        if (response.code === 200 && response.data === true) {
          this.successMessage = '密码修改成功'
          // 清空表单
          this.passwordForm.currentPassword = ''
          this.passwordForm.newPassword = ''
          this.passwordForm.confirmPassword = ''
        } else if (response.code === 200 && response.data === false) {
          this.errorMessage = '密码修改失败：当前密码错误或用户信息不匹配'
        } else {
          this.errorMessage = response.message || '密码修改失败'
        }
      } catch (error) {
        console.error('修改密码失败:', error)
        if (error.response) {
          // 服务器返回了错误响应
          if (error.response.status === 404) {
            this.errorMessage = '请求的接口不存在，请检查网络连接或联系管理员'
          } else {
            this.errorMessage = `密码修改失败: ${error.response.data.message || error.message}`
          }
        } else if (error.request) {
          // 请求已发出但没有收到响应
          this.errorMessage = '网络连接失败，请检查网络设置'
        } else {
          // 其他错误
          this.errorMessage = '密码修改失败，请稍后重试'
        }
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.user-profile-container {
  max-width: 800px;
  margin: 2rem auto;
  padding: 0 1rem;
}

.profile-card, .password-card {
  background-color: white;
  border-radius: 8px;
  padding: 2rem;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
}

.profile-card h2, .password-card h2 {
  color: #42b983;
  margin-top: 0;
  border-bottom: 1px solid #eee;
  padding-bottom: 1rem;
}

.user-info {
  display: grid;
  gap: 1rem;
}

.info-item {
  display: flex;
  align-items: center;
}

.info-item label {
  font-weight: bold;
  margin-right: 1rem;
  min-width: 80px;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: bold;
}

.form-group input {
  width: 100%;
  padding: 0.5rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-sizing: border-box;
}

.form-actions {
  margin-top: 1.5rem;
}

.form-actions button {
  background-color: #42b983;
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
}

.form-actions button:hover:not(:disabled) {
  background-color: #359c6d;
}

.form-actions button:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.error-message {
  margin-top: 1rem;
  padding: 0.75rem;
  background-color: #f8d7da;
  color: #721c24;
  border: 1px solid #f5c6cb;
  border-radius: 4px;
}

.success-message {
  margin-top: 1rem;
  padding: 0.75rem;
  background-color: #d4edda;
  color: #155724;
  border: 1px solid #c3e6cb;
  border-radius: 4px;
}
</style>