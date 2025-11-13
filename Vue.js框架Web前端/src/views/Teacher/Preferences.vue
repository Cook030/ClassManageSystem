<template>
  <div class="preferences-container">
    <el-card class="preferences-card">
      <template #header>
        <div class="card-header">
          <h2>教学偏好设置</h2>
          <el-button type="primary" @click="savePreferences">保存设置</el-button>
        </div>
      </template>

      <el-form :model="preferences" label-width="120px">
        <!-- 时间偏好 -->
        <el-divider content-position="left">时间偏好</el-divider>
        <el-form-item label="教学时段">
          <el-checkbox-group v-model="preferences.preferredTimeSlots">
            <el-checkbox label="morning">上午（第1-4节）</el-checkbox>
            <el-checkbox label="afternoon">下午（第5-8节）</el-checkbox>
            <el-checkbox label="evening">晚上（第9-11节）</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="每周工作日">
          <el-checkbox-group v-model="preferences.preferredDays">
            <el-checkbox label="1">周一</el-checkbox>
            <el-checkbox label="2">周二</el-checkbox>
            <el-checkbox label="3">周三</el-checkbox>
            <el-checkbox label="4">周四</el-checkbox>
            <el-checkbox label="5">周五</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="连续课程">
          <el-radio-group v-model="preferences.consecutiveClasses">
            <el-radio :label="1">单节课为主</el-radio>
            <el-radio :label="2">双节课为主</el-radio>
            <el-radio :label="3">三节课及以上</el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- 教室偏好 -->
        <el-divider content-position="left">教室偏好</el-divider>
        <el-form-item label="教室类型">
          <el-checkbox-group v-model="preferences.preferredRoomTypes">
            <el-checkbox label="normal">普通教室</el-checkbox>
            <el-checkbox label="multimedia">多媒体教室</el-checkbox>
            <el-checkbox label="computer">计算机教室</el-checkbox>
            <el-checkbox label="lab">实验室</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="教室容量">
          <el-select v-model="preferences.preferredCapacity">
            <el-option label="30人以下" value="small" />
            <el-option label="30-60人" value="medium" />
            <el-option label="60-100人" value="large" />
            <el-option label="100人以上" value="xlarge" />
          </el-select>
        </el-form-item>

        <el-form-item label="教学楼">
          <el-select
            v-model="preferences.preferredBuildings"
            multiple
            placeholder="请选择偏好的教学楼"
          >
            <el-option label="第一教学楼" value="building1" />
            <el-option label="第二教学楼" value="building2" />
            <el-option label="第三教学楼" value="building3" />
            <el-option label="实验楼" value="lab" />
          </el-select>
        </el-form-item>

        <!-- 其他偏好 -->
        <el-divider content-position="left">其他偏好</el-divider>
        <el-form-item label="课程间隔">
          <el-radio-group v-model="preferences.breakPreference">
            <el-radio :label="0">无特殊要求</el-radio>
            <el-radio :label="1">至少间隔一节课</el-radio>
            <el-radio :label="2">尽量集中安排</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="特殊要求">
          <el-input
            v-model="preferences.specialRequirements"
            type="textarea"
            rows="3"
            placeholder="请输入其他特殊要求..."
          />
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const preferences = ref({
  preferredTimeSlots: [],
  preferredDays: [],
  consecutiveClasses: 1,
  preferredRoomTypes: [],
  preferredCapacity: '',
  preferredBuildings: [],
  breakPreference: 0,
  specialRequirements: ''
})

// 保存偏好设置
const savePreferences = async () => {
  try {
    // TODO: 调用API保存偏好设置
    await new Promise(resolve => setTimeout(resolve, 1000))
    ElMessage.success('偏好设置保存成功')
  } catch (error) {
    ElMessage.error('保存失败，请重试')
  }
}
</script>

<style scoped lang="scss">
.preferences-container {
  padding: 20px;

  .preferences-card {
    max-width: 900px;
    margin: 0 auto;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      h2 {
        margin: 0;
        font-size: 18px;
        color: #303133;
      }
    }
  }

  :deep(.el-divider__text) {
    font-size: 16px;
    font-weight: bold;
    color: #409eff;
  }

  .el-form {
    margin-top: 20px;

    .el-form-item {
      margin-bottom: 25px;
    }

    .el-checkbox-group {
      display: flex;
      flex-wrap: wrap;
      gap: 15px;
    }

    .el-select {
      width: 100%;
      max-width: 300px;
    }
  }
}
</style> 