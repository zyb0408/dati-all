import { defineStore } from 'pinia'

// 用户状态管理
export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null,
    isLoggedIn: false
  }),
  
  actions: {
    login(userData) {
      this.userInfo = userData
      this.isLoggedIn = true
    },
    
    logout() {
      this.userInfo = null
      this.isLoggedIn = false
    }
  }
})

// 题目状态管理
export const useQuestionStore = defineStore('question', {
  state: () => ({
    questions: [],
    currentQuestion: null
  }),
  
  actions: {
    setQuestions(questions) {
      this.questions = questions
    },
    
    setCurrentQuestion(question) {
      this.currentQuestion = question
    }
  }
})

// 学科状态管理
export const useSubjectStore = defineStore('subject', {
  state: () => ({
    subjects: [],
    currentSubject: null
  }),
  
  actions: {
    setSubjects(subjects) {
      this.subjects = subjects
    },
    
    setCurrentSubject(subject) {
      this.currentSubject = subject
    }
  }
})