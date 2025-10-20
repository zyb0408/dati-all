// 答题统计工具类
class QuestionStats {
  constructor() {
    this.storageKey = 'questionStats';
    this.stats = this.loadStats();
  }
  
  // 从本地存储加载统计信息
  loadStats() {
    try {
      const statsStr = localStorage.getItem(this.storageKey);
      return statsStr ? JSON.parse(statsStr) : {};
    } catch (e) {
      console.warn('无法加载答题统计信息:', e);
      return {};
    }
  }
  
  // 保存统计信息到本地存储
  saveStats() {
    try {
      localStorage.setItem(this.storageKey, JSON.stringify(this.stats));
    } catch (e) {
      console.warn('无法保存答题统计信息:', e);
    }
  }
  
  // 增加正确答题记录
  addCorrectAnswer(subjectId, subjectName) {
    if (!this.stats[subjectId]) {
      this.stats[subjectId] = {
        name: subjectName,
        count: 0
      };
    }
    this.stats[subjectId].count++;
    this.saveStats();
  }
  
  // 获取统计信息
  getStats() {
    return this.stats;
  }
  
  // 清空统计信息
  clearStats() {
    this.stats = {};
    localStorage.removeItem(this.storageKey);
  }
  
  // 获取统计信息的文本描述
  getStatsDescription(subjects) {
    const entries = Object.entries(this.stats);
    if (entries.length === 0) {
      return '';
    }
    
    return entries.map(([subjectId, data]) => {
      return `${data.name}: ${data.count}题`;
    }).join('，');
  }
  
  // 获取统计信息的HTML描述（带颜色）
  getStatsHtmlDescription(subjects) {
    const entries = Object.entries(this.stats);
    if (entries.length === 0) {
      return '';
    }
    
    return entries.map(([subjectId, data], index) => {
      // 为不同学科使用不同颜色
      const colors = ['#42b983', '#ff9800', '#2196f3', '#9c27b0', '#e91e63'];
      const color = colors[index % colors.length];
      return `<span style="color: ${color}; font-weight: bold;">${data.name}: ${data.count}题</span>`;
    }).join('，');
  }
}

export default new QuestionStats();