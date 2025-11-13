<template>
  <div class="progress-indicator ai-card">
    <h3>AI排课进度</h3>
    <el-progress 
      :percentage="progress" 
      :status="progress === 100 ? 'success' : ''"
      :stroke-width="15"
    />
    <div class="status-text" v-if="progress < 100">
      {{ statusText }}
    </div>
    <div class="status-text success" v-else>
      排课完成！
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  progress: {
    type: Number,
    default: 0
  }
})

const statusText = computed(() => {
  if (props.progress < 30) return '正在分析课程数据...'
  if (props.progress < 60) return '正在计算最优方案...'
  if (props.progress < 90) return '正在优化时间安排...'
  return '即将完成...'
})
</script>

<style lang="scss" scoped>
.progress-indicator {
  padding: 20px;
  margin-bottom: 20px;
  
  h3 {
    margin-top: 0;
    margin-bottom: 15px;
    color: var(--el-text-color-primary);
  }

  .status-text {
    margin-top: 10px;
    color: var(--el-text-color-secondary);
    font-size: 14px;
    
    &.success {
      color: var(--el-color-success);
    }
  }
}
</style>
