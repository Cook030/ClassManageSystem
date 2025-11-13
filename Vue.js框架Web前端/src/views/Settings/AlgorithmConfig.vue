<template>
  <div class="settings-page">
    <div class="page-header">
      <h2>系统设置</h2>
    </div>

    <el-tabs v-model="activeTab" class="settings-tabs">
      <!-- 算法参数设置 -->
      <el-tab-pane label="算法参数" name="algorithm">
        <el-card class="settings-card">
          <template #header>
            <div class="card-header">
              <span>AI排课算法参数配置</span>
              <el-button type="primary" @click="handleSaveAlgorithm">保存配置</el-button>
            </div>
          </template>
          
          <el-form 
            ref="algorithmFormRef"
            :model="algorithmForm" 
            :rules="algorithmRules"
            label-width="160px"
          >
            <el-form-item label="默认优化目标" prop="defaultObjective">
              <el-select v-model="algorithmForm.defaultObjective" style="width: 300px">
                <el-option label="最小化教师冲突" value="minimize_teacher_conflicts" />
                <el-option label="最优化教室使用" value="optimize_room_usage" />
                <el-option label="平衡课程分布" value="balance_course_distribution" />
              </el-select>
            </el-form-item>

            <el-form-item label="最大迭代次数" prop="maxIterations">
              <el-input-number 
                v-model="algorithmForm.maxIterations"
                :min="100"
                :max="10000"
                :step="100"
                style="width: 300px"
              />
            </el-form-item>

            <el-form-item label="时间窗口限制" prop="timeWindowLimit">
              <el-input-number 
                v-model="algorithmForm.timeWindowLimit"
                :min="1"
                :max="60"
                :step="1"
                style="width: 300px"
              >
                <template #suffix>分钟</template>
              </el-input-number>
            </el-form-item>

            <el-form-item label="并行计算线程数" prop="threadCount">
              <el-input-number 
                v-model="algorithmForm.threadCount"
                :min="1"
                :max="16"
                :step="1"
                style="width: 300px"
              />
            </el-form-item>

            <el-form-item label="优化权重设置">
              <div class="weight-settings">
                <div class="weight-item">
                  <span>教师偏好权重</span>
                  <el-slider 
                    v-model="algorithmForm.weights.teacher"
                    :min="0"
                    :max="100"
                    :step="5"
                  />
                </div>
                <div class="weight-item">
                  <span>教室利用率权重</span>
                  <el-slider 
                    v-model="algorithmForm.weights.classroom"
                    :min="0"
                    :max="100"
                    :step="5"
                  />
                </div>
                <div class="weight-item">
                  <span>时间分布权重</span>
                  <el-slider 
                    v-model="algorithmForm.weights.timeDistribution"
                    :min="0"
                    :max="100"
                    :step="5"
                  />
                </div>
              </div>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>

      <!-- 基础设置 -->
      <el-tab-pane label="基础设置" name="basic">
        <el-card class="settings-card">
          <template #header>
            <div class="card-header">
              <span>基础配置</span>
              <el-button type="primary" @click="handleSaveBasic">保存配置</el-button>
            </div>
          </template>

          <el-form 
            ref="basicFormRef"
            :model="basicForm"
            :rules="basicRules"
            label-width="160px"
          >
            <el-form-item label="系统名称" prop="systemName">
              <el-input 
                v-model="basicForm.systemName"
                placeholder="请输入系统名称"
                style="width: 300px"
              />
            </el-form-item>

            <el-form-item label="学期设置" prop="semester">
              <el-select v-model="basicForm.semester" style="width: 300px">
                <el-option label="2024年春季学期" value="2024-spring" />
                <el-option label="2024年秋季学期" value="2024-fall" />
              </el-select>
            </el-form-item>

            <el-form-item label="每日课程节数" prop="dailyPeriods">
              <el-input-number 
                v-model="basicForm.dailyPeriods"
                :min="4"
                :max="12"
                :step="1"
                style="width: 300px"
              />
            </el-form-item>

            <el-form-item label="数据备份">
              <div class="backup-settings">
                <el-switch
                  v-model="basicForm.autoBackup"
                  active-text="自动备份"
                />
                <el-select 
                  v-model="basicForm.backupFrequency"
                  placeholder="备份频率"
                  :disabled="!basicForm.autoBackup"
                  style="width: 200px; margin-left: 20px"
                >
                  <el-option label="每天" value="daily" />
                  <el-option label="每周" value="weekly" />
                  <el-option label="每月" value="monthly" />
                </el-select>
              </div>
            </el-form-item>
            
            <el-form-item label="安全设置">
              <el-button type="warning" @click="openChangePasswordDialog">修改管理员密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>
    </el-tabs>
    
    <!-- 修改密码对话框 -->
    <el-dialog
      v-model="passwordDialogVisible"
      title="修改管理员(001)密码"
      width="30%"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="100px"
      >
        <el-form-item label="原密码" prop="oldPassword">
          <el-input 
            v-model="passwordForm.oldPassword" 
            type="password"
            placeholder="请输入原密码"
          />
        </el-form-item>
        
        <el-form-item label="修改口令" prop="securityCode">
          <el-input 
            v-model="passwordForm.securityCode" 
            placeholder="请输入修改口令"
          />
        </el-form-item>
        
        <el-form-item label="新密码" prop="newPassword">
          <el-input 
            v-model="passwordForm.newPassword" 
            type="password"
            placeholder="请输入新密码"
          />
        </el-form-item>
        
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input 
            v-model="passwordForm.confirmPassword" 
            type="password"
            placeholder="请再次输入新密码"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="passwordDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleChangePassword">确认</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { changePassword } from '@/api/user'

// 当前激活的标签页
const activeTab = ref('algorithm')

// 算法参数表单
const algorithmFormRef = ref(null)
const algorithmForm = reactive({
  defaultObjective: 'minimize_teacher_conflicts',
  maxIterations: 1000,
  timeWindowLimit: 10,
  threadCount: 4,
  weights: {
    teacher: 35,
    classroom: 35,
    timeDistribution: 30
  }
})

// 算法参数验证规则
const algorithmRules = {
  defaultObjective: [{ required: true, message: '请选择默认优化目标', trigger: 'change' }],
  maxIterations: [{ required: true, message: '请设置最大迭代次数', trigger: 'blur' }],
  timeWindowLimit: [{ required: true, message: '请设置时间窗口限制', trigger: 'blur' }],
  threadCount: [{ required: true, message: '请设置并行计算线程数', trigger: 'blur' }]
}

// 基础设置表单
const basicFormRef = ref(null)
const basicForm = reactive({
  systemName: 'AI智能排课系统',
  semester: '2024-spring',
  dailyPeriods: 5,
  autoBackup: true,
  backupFrequency: 'daily'
})

// 基础设置验证规则
const basicRules = {
  systemName: [{ required: true, message: '请输入系统名称', trigger: 'blur' }],
  semester: [{ required: true, message: '请选择学期', trigger: 'change' }],
  dailyPeriods: [{ required: true, message: '请设置每日课程节数', trigger: 'blur' }]
}

// 保存算法参数
const handleSaveAlgorithm = async () => {
  if (!algorithmFormRef.value) return
  await algorithmFormRef.value.validate((valid) => {
    if (valid) {
      // TODO: 实现保存逻辑
      ElMessage.success('算法参数保存成功')
    }
  })
}

// 保存基础设置
const handleSaveBasic = async () => {
  if (!basicFormRef.value) return
  await basicFormRef.value.validate((valid) => {
    if (valid) {
      // TODO: 实现保存逻辑
      ElMessage.success('基础设置保存成功')
    }
  })
}

// 密码修改对话框
const passwordDialogVisible = ref(false)
const passwordFormRef = ref(null)
const passwordForm = reactive({
  oldPassword: '',
  securityCode: '',
  newPassword: '',
  confirmPassword: ''
})

// 自定义验证器：验证两次输入的密码是否一致
const validatePasswordConfirm = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

// 自定义验证器：验证修改口令
const validateSecurityCode = (rule, value, callback) => {
  if (value !== '030309') {
    callback(new Error('修改口令不正确'))
  } else {
    callback()
  }
}

// 密码表单验证规则
const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  securityCode: [
    { required: true, message: '请输入修改口令', trigger: 'blur' },
    { validator: validateSecurityCode, trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validatePasswordConfirm, trigger: 'blur' }
  ]
}

// 打开修改密码对话框
const openChangePasswordDialog = () => {
  passwordForm.oldPassword = ''
  passwordForm.securityCode = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordDialogVisible.value = true
}

// 处理修改密码
const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 预设管理员密码
        const DEFAULT_PASSWORD = '123456';
        
        console.log('表单输入的原密码:', passwordForm.oldPassword);
        
        // 获取存储的密码，如果没有则使用默认密码
        let adminPassword = localStorage.getItem('admin_password');
        adminPassword = adminPassword ? adminPassword.trim() : null;
        console.log('存储的密码:', adminPassword);
        
        // 如果没有设置过密码或密码为空，则使用默认密码
        const correctOldPassword = adminPassword || DEFAULT_PASSWORD;
        console.log('正确的旧密码应该是:', correctOldPassword);
        
        // 1. 检查输入的是否是默认密码
        const isDefaultPassword = passwordForm.oldPassword.trim() === DEFAULT_PASSWORD;
        // 2. 检查输入的是否是已保存的密码
        const isSavedPassword = adminPassword && passwordForm.oldPassword.trim() === adminPassword;
        
        console.log('是默认密码?', isDefaultPassword);
        console.log('是已保存密码?', isSavedPassword);
        
        // 如果都不匹配，则密码错误
        if (!isDefaultPassword && !isSavedPassword) {
          ElMessage.warning(`原密码不正确，请输入${adminPassword ? '您设置的密码' : '默认密码123456'}`);
          console.log('密码验证失败');
          return;
        }
        
        console.log('密码验证通过');
        
        // 验证新密码不能与原密码相同
        if (passwordForm.newPassword === passwordForm.oldPassword) {
          ElMessage.warning('新密码不能与原密码相同');
          return;
        }
        
        // 密码复杂度验证 - 简化为只要6个字符即可
        if (passwordForm.newPassword.length < 6) {
          ElMessage.warning('密码长度不能少于6个字符');
          return;
        }
        
        // 获取用户信息，如果不存在则创建基础信息
        const userInfoStr = localStorage.getItem('user_info');
        let userInfo = null;
        
        try {
          userInfo = userInfoStr ? JSON.parse(userInfoStr) : null;
        } catch (e) {
          console.warn('解析用户信息失败', e);
        }
        
        if (!userInfo) {
          userInfo = {
            id: '001',
            name: 'admin',
            role: 'admin'
          };
        }
        
        // 更新密码和用户信息
        localStorage.setItem('admin_password', passwordForm.newPassword.trim());
        userInfo.passwordUpdatedAt = new Date().toISOString();
        localStorage.setItem('user_info', JSON.stringify(userInfo));
        
        ElMessage.success('密码修改成功，新密码: ' + passwordForm.newPassword);
        passwordDialogVisible.value = false;
        
        console.log('密码已成功更新为:', passwordForm.newPassword);
      } catch (error) {
        console.error('修改密码失败:', error);
        ElMessage.error('密码修改失败: ' + (error.message || '未知错误'));
      }
    }
  });
}
</script>

<style lang="scss" scoped>
.settings-page {
  .page-header {
    margin-bottom: 20px;
    
    h2 {
      margin: 0;
      font-size: 24px;
      color: var(--el-text-color-primary);
    }
  }

  .settings-tabs {
    :deep(.el-tabs__content) {
      padding: 20px 0;
    }
  }

  .settings-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .weight-settings {
      .weight-item {
        display: flex;
        align-items: center;
        margin-bottom: 15px;

        span {
          width: 120px;
          margin-right: 20px;
        }

        .el-slider {
          flex: 1;
        }
      }
    }

    .backup-settings {
      display: flex;
      align-items: center;
    }
  }
}
</style>
