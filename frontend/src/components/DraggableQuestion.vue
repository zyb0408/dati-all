<template>
  <div 
    class="draggable-question"
    :style="{
      transform: `translate(${position.x}px, ${position.y}px) scale(${scale})`,
      cursor: isDragging ? 'grabbing' : 'grab'
    }"
    @mousedown="startDrag"
    @wheel.prevent="handleWheel"
  >
    <div 
      class="question-content" 
      :style="{ fontSize: baseFontSize * scale + 'px' }"
      :class="{ 'page-transition': isTransitioning, 'page-enter': transitionDirection === 'enter', 'page-leave': transitionDirection === 'leave' }"
    >
      <slot></slot>
    </div>
    
    <!-- 缩放控制按钮 -->
    <div class="scale-controls">
      <button @click="zoomIn" class="scale-btn">+</button>
      <button @click="zoomOut" class="scale-btn">-</button>
      <button @click="resetTransform" class="scale-btn">↺</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'DraggableQuestion',
  data() {
    return {
      position: { x: 0, y: 0 },
      scale: 1,
      isDragging: false,
      dragStart: { x: 0, y: 0 },
      dragOffset: { x: 0, y: 0 },
      baseFontSize: 16, // 基础字体大小
      isTransitioning: false,
      transitionDirection: '' // 空字符串表示无动画状态
    }
  },
  methods: {
    startDrag(event) {
      // 只有在点击非按钮区域时才开始拖动
      if (event.target.closest('.scale-btn')) {
        return
      }
      
      this.isDragging = true
      this.dragStart = { x: event.clientX, y: event.clientY }
      this.dragOffset = { ...this.position }
      
      document.addEventListener('mousemove', this.onDrag)
      document.addEventListener('mouseup', this.stopDrag)
    },
    
    onDrag(event) {
      if (!this.isDragging) return
      
      const dx = event.clientX - this.dragStart.x
      const dy = event.clientY - this.dragStart.y
      
      this.position = {
        x: this.dragOffset.x + dx,
        y: this.dragOffset.y + dy
      }
    },
    
    stopDrag() {
      this.isDragging = false
      document.removeEventListener('mousemove', this.onDrag)
      document.removeEventListener('mouseup', this.stopDrag)
    },
    
    handleWheel(event) {
      // 使用鼠标滚轮进行缩放
      const delta = event.deltaY > 0 ? -0.1 : 0.1
      this.scale = Math.max(0.5, Math.min(2, this.scale + delta))
    },
    
    zoomIn() {
      this.scale = Math.min(2, this.scale + 0.1)
    },
    
    zoomOut() {
      this.scale = Math.max(0.5, this.scale - 0.1)
    },
    
    resetTransform() {
      this.position = { x: 0, y: 0 }
      this.scale = 1
    },
    
    // 触发动画
    startTransition(direction = 'enter') {
      this.isTransitioning = true;
      this.transitionDirection = direction;
      
      // 动画结束后重置状态
      setTimeout(() => {
        this.isTransitioning = false;
        this.transitionDirection = '';
      }, 600); // 与CSS动画时长保持一致
    }
  },
  
  beforeDestroy() {
    // 清理事件监听器
    document.removeEventListener('mousemove', this.onDrag)
    document.removeEventListener('mouseup', this.stopDrag)
  }
}
</script>

<style scoped>
.draggable-question {
  position: relative;
  display: inline-block;
  transition: transform 0.1s ease;
  user-select: none;
  perspective: 1000px;
}

.question-content {
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  padding: 20px;
  max-width: 800px;
  transition: font-size 0.1s ease;
  transform-style: preserve-3d;
  transform-origin: center left;
  /* 默认状态 - 正常显示 */
  transform: rotateY(0deg);
}

/* 翻书动画效果 */
.page-transition {
  transition: transform 0.6s cubic-bezier(0.645, 0.045, 0.355, 1);
  backface-visibility: hidden;
}

.page-enter {
  transform: rotateY(180deg);
}

.page-leave {
  transform: rotateY(0deg);
}

.page-leave.page-transition {
  transform: rotateY(-180deg);
}

.scale-controls {
  position: absolute;
  top: 10px;
  right: 10px;
  display: flex;
  gap: 5px;
  z-index: 10;
}

.scale-btn {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  border: none;
  background: rgba(66, 185, 131, 0.8);
  color: white;
  font-weight: bold;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  transition: background-color 0.2s;
}

.scale-btn:hover {
  background: rgba(66, 185, 131, 1);
}

.scale-btn:active {
  transform: scale(0.95);
}
</style>