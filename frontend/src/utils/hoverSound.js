// 悬停音效工具类
class HoverSound {
  constructor() {
    // 创建音频上下文
    this.audioContext = null;
    this.isAudioSupported = typeof AudioContext !== 'undefined' || typeof webkitAudioContext !== 'undefined';
    
    if (this.isAudioSupported) {
      this.audioContext = new (AudioContext || webkitAudioContext)();
    }
  }
  
  // 播放悬停音效（轻柔的提示音）
  playHoverSound() {
    if (!this.isAudioSupported || !this.audioContext) return;
    
    try {
      const oscillator = this.audioContext.createOscillator();
      const gainNode = this.audioContext.createGain();
      
      oscillator.connect(gainNode);
      gainNode.connect(this.audioContext.destination);
      
      oscillator.type = 'sine';
      oscillator.frequency.setValueAtTime(880, this.audioContext.currentTime); // A5
      
      // 快速衰减的音量包络
      gainNode.gain.setValueAtTime(0.2, this.audioContext.currentTime);
      gainNode.gain.exponentialRampToValueAtTime(0.01, this.audioContext.currentTime + 0.1);
      
      oscillator.start(this.audioContext.currentTime);
      oscillator.stop(this.audioContext.currentTime + 0.1);
    } catch (e) {
      console.warn('无法播放悬停音效:', e);
    }
  }
}

export default new HoverSound();