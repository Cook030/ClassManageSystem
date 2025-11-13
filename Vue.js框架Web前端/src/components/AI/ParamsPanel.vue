<template>
  <div class="params-panel ai-card">
    <h3>算法参数设置</h3>
    <el-form :model="form" label-width="120px">
      <el-form-item label="优化目标">
        <el-select v-model="form.objective" placeholder="请选择优化目标">
          <el-option label="最小化教师冲突" value="minimize_teacher_conflicts" />
          <el-option label="最优化教室使用" value="optimize_room_usage" />
          <el-option label="平衡课程分布" value="balance_course_distribution" />
        </el-select>
      </el-form-item>

      <el-form-item label="时间限制">
        <el-input-number 
          v-model="form.timeLimit" 
          :min="1" 
          :max="60"
          placeholder="分钟"
        />
      </el-form-item>

      <el-form-item label="优化强度">
        <el-slider
          v-model="form.optimizationLevel"
          :step="1"
          :marks="{1:'低', 5:'中', 10:'高'}"
          :min="1"
          :max="10"
        />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="handleStart">开始排课</el-button>
        <el-button @click="resetForm">重置参数</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { reactive } from 'vue'

const emit = defineEmits(['start'])

const form = reactive({
  objective: 'minimize_teacher_conflicts',
  timeLimit: 10,
  optimizationLevel: 5
})

const handleStart = () => {
  emit('start', { ...form })
}

const resetForm = () => {
  form.objective = 'minimize_teacher_conflicts'
  form.timeLimit = 10
  form.optimizationLevel = 5
}
</script>

<style lang="scss" scoped>
.params-panel {
  padding: 20px;
  margin-bottom: 20px;

  h3 {
    margin-top: 0;
    margin-bottom: 20px;
    color: var(--el-text-color-primary);
  }
}
</style>
