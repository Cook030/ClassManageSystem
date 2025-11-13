<template>
  <div class="classroom-query">
    <!-- 查询条件 -->
    <el-card class="query-card">
      <el-form :inline="true" :model="queryForm" class="query-form">
        <el-form-item label="教学楼">
          <el-select v-model="queryForm.building" placeholder="选择教学楼">
            <el-option label="第一教学楼" value="1" />
            <el-option label="第二教学楼" value="2" />
            <el-option label="第三教学楼" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="教室类型">
          <el-select v-model="queryForm.type" placeholder="选择类型">
            <el-option label="普通教室" value="normal" />
            <el-option label="多媒体教室" value="multimedia" />
            <el-option label="实验室" value="lab" />
          </el-select>
        </el-form-item>
        <el-form-item label="容量">
          <el-select v-model="queryForm.capacity" placeholder="选择容量">
            <el-option label="50人以下" value="50" />
            <el-option label="50-100人" value="100" />
            <el-option label="100人以上" value="150" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="queryForm.date"
            type="date"
            placeholder="选择日期"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 教室列表 -->
    <el-card class="classroom-list">
      <template #header>
        <div class="card-header">
          <span>教室列表</span>
          <el-radio-group v-model="viewType" size="small">
            <el-radio-button label="list">列表视图</el-radio-button>
            <el-radio-button label="grid">网格视图</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <!-- 列表视图 -->
      <el-table
        v-if="viewType === 'list'"
        :data="classroomList"
        style="width: 100%"
        v-loading="loading"
      >
        <el-table-column prop="name" label="教室" width="120" />
        <el-table-column prop="building" label="教学楼" width="120" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="scope">
            <el-tag :type="getClassroomTypeTag(scope.row.type)">
              {{ getClassroomTypeName(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="capacity" label="容量" width="100" />
        <el-table-column prop="facilities" label="设施">
          <template #default="scope">
            <el-tag
              v-for="facility in scope.row.facilities"
              :key="facility"
              size="small"
              class="facility-tag"
            >
              {{ facility }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.available ? 'success' : 'danger'">
              {{ scope.row.available ? '空闲' : '占用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button
              link
              type="primary"
              @click="showTimeTable(scope.row)"
            >
              课表
            </el-button>
            <el-button
              link
              type="primary"
              :disabled="!scope.row.available"
              @click="handleReserve(scope.row)"
            >
              预约
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 网格视图 -->
      <div v-else class="grid-view">
        <el-row :gutter="20">
          <el-col
            v-for="room in classroomList"
            :key="room.id"
            :xs="24"
            :sm="12"
            :md="8"
            :lg="6"
            :xl="4"
          >
            <el-card
              :class="['classroom-card', { 'is-occupied': !room.available }]"
              shadow="hover"
            >
              <h3>{{ room.name }}</h3>
              <p class="building">{{ room.building }}</p>
              <p class="type">
                <el-tag :type="getClassroomTypeTag(room.type)" size="small">
                  {{ getClassroomTypeName(room.type) }}
                </el-tag>
              </p>
              <p class="capacity">容量：{{ room.capacity }}人</p>
              <div class="facilities">
                <el-tag
                  v-for="facility in room.facilities"
                  :key="facility"
                  size="small"
                  class="facility-tag"
                >
                  {{ facility }}
                </el-tag>
              </div>
              <div class="card-footer">
                <el-tag :type="room.available ? 'success' : 'danger'">
                  {{ room.available ? '空闲' : '占用' }}
                </el-tag>
                <div class="actions">
                  <el-button
                    link
                    type="primary"
                    @click="showTimeTable(room)"
                  >
                    课表
                  </el-button>
                  <el-button
                    link
                    type="primary"
                    :disabled="!room.available"
                    @click="handleReserve(room)"
                  >
                    预约
                  </el-button>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[12, 24, 36, 48]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 课表对话框 -->
    <el-dialog
      v-model="timeTableVisible"
      :title="currentRoom?.name + ' 课表'"
      width="800px"
    >
      <el-table :data="timeTableData" border style="width: 100%">
        <el-table-column prop="time" label="时间" width="100" />
        <el-table-column
          v-for="day in weekDays"
          :key="day.value"
          :label="day.label"
        >
          <template #default="scope">
            <div v-if="scope.row[day.value]" class="schedule-cell">
              <p class="course-name">{{ scope.row[day.value].course }}</p>
              <p class="course-info">{{ scope.row[day.value].teacher }}</p>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 预约对话框 -->
    <el-dialog
      v-model="reserveVisible"
      title="教室预约"
      width="500px"
    >
      <el-form
        ref="reserveFormRef"
        :model="reserveForm"
        :rules="reserveRules"
        label-width="100px"
      >
        <el-form-item label="教室">
          {{ currentRoom?.name }}
        </el-form-item>
        <el-form-item label="日期" prop="date">
          <el-date-picker
            v-model="reserveForm.date"
            type="date"
            placeholder="选择日期"
          />
        </el-form-item>
        <el-form-item label="时间段" prop="timeSlot">
          <el-select v-model="reserveForm.timeSlot">
            <el-option label="第一节 (8:00-9:40)" value="1" />
            <el-option label="第二节 (10:00-11:40)" value="2" />
            <el-option label="第三节 (14:00-15:40)" value="3" />
            <el-option label="第四节 (16:00-17:40)" value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="用途" prop="purpose">
          <el-input
            v-model="reserveForm.purpose"
            type="textarea"
            rows="3"
            placeholder="请简要说明用途"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reserveVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReserve">
          确认预约
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

// 查询表单
const queryForm = ref({
  building: '',
  type: '',
  capacity: '',
  date: ''
})

// 视图类型
const viewType = ref('list')

// 加载状态
const loading = ref(false)

// 分页
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(100)

// 对话框显示状态
const timeTableVisible = ref(false)
const reserveVisible = ref(false)

// 当前选中的教室
const currentRoom = ref(null)

// 预约表单
const reserveForm = ref({
  date: '',
  timeSlot: '',
  purpose: ''
})

// 预约表单验证规则
const reserveRules = {
  date: [
    { required: true, message: '请选择日期', trigger: 'change' }
  ],
  timeSlot: [
    { required: true, message: '请选择时间段', trigger: 'change' }
  ],
  purpose: [
    { required: true, message: '请填写用途', trigger: 'blur' },
    { min: 10, message: '用途说明不能少于10个字符', trigger: 'blur' }
  ]
}

// 星期数据
const weekDays = [
  { label: '周一', value: 'monday' },
  { label: '周二', value: 'tuesday' },
  { label: '周三', value: 'wednesday' },
  { label: '周四', value: 'thursday' },
  { label: '周五', value: 'friday' }
]

// 教室列表数据
const classroomList = ref([
  {
    id: 1,
    name: 'A301',
    building: '第一教学楼',
    type: 'multimedia',
    capacity: 80,
    facilities: ['多媒体', '空调', 'WiFi'],
    available: true
  },
  {
    id: 2,
    name: 'B202',
    building: '第二教学楼',
    type: 'normal',
    capacity: 60,
    facilities: ['黑板', '空调'],
    available: false
  }
])

// 课表数据
const timeTableData = ref([
  {
    time: '第一节',
    monday: { course: '高等数学', teacher: '张教授' },
    wednesday: { course: '线性代数', teacher: '李教授' }
  },
  {
    time: '第二节',
    tuesday: { course: '大学英语', teacher: '王教授' }
  }
])

// 获取教室类型标签
const getClassroomTypeTag = (type) => {
  switch (type) {
    case 'multimedia':
      return 'success'
    case 'lab':
      return 'warning'
    default:
      return 'info'
  }
}

// 获取教室类型名称
const getClassroomTypeName = (type) => {
  switch (type) {
    case 'multimedia':
      return '多媒体教室'
    case 'lab':
      return '实验室'
    default:
      return '普通教室'
  }
}

// 查询教室
const handleQuery = async () => {
  loading.value = true
  try {
    // 这里添加查询教室的API调用
    await new Promise(resolve => setTimeout(resolve, 500))
    ElMessage.success('查询成功')
  } catch (error) {
    ElMessage.error('查询失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 重置查询条件
const resetQuery = () => {
  queryForm.value = {
    building: '',
    type: '',
    capacity: '',
    date: ''
  }
}

// 显示课表
const showTimeTable = (room) => {
  currentRoom.value = room
  timeTableVisible.value = true
}

// 处理预约
const handleReserve = (room) => {
  currentRoom.value = room
  reserveForm.value = {
    date: '',
    timeSlot: '',
    purpose: ''
  }
  reserveVisible.value = true
}

// 提交预约
const submitReserve = async () => {
  try {
    // 这里添加提交预约的API调用
    await new Promise(resolve => setTimeout(resolve, 500))
    ElMessage.success('预约成功')
    reserveVisible.value = false
  } catch (error) {
    ElMessage.error('预约失败')
    console.error(error)
  }
}

// 分页处理
const handleSizeChange = (val) => {
  pageSize.value = val
  handleQuery()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  handleQuery()
}
</script>

<style scoped lang="scss">
.classroom-query {
  padding: 20px;

  .query-card {
    margin-bottom: 20px;
  }

  .classroom-list {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .facility-tag {
      margin-right: 4px;
      margin-bottom: 4px;
    }

    .grid-view {
      .classroom-card {
        margin-bottom: 20px;
        transition: all 0.3s;

        &:hover {
          transform: translateY(-5px);
        }

        &.is-occupied {
          opacity: 0.8;
        }

        h3 {
          margin: 0 0 10px;
          font-size: 18px;
        }

        .building,
        .capacity {
          margin: 5px 0;
          color: #606266;
        }

        .type {
          margin: 10px 0;
        }

        .facilities {
          margin: 10px 0;
          min-height: 40px;
        }

        .card-footer {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-top: 10px;
          padding-top: 10px;
          border-top: 1px solid #EBEEF5;

          .actions {
            display: flex;
            gap: 8px;
          }
        }
      }
    }
  }

  .schedule-cell {
    padding: 4px;

    .course-name {
      margin: 0 0 4px;
      font-weight: bold;
      font-size: 14px;
    }

    .course-info {
      margin: 0;
      font-size: 12px;
      color: #606266;
    }
  }

  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}

// 响应式布局
@media (max-width: 768px) {
  .classroom-query {
    padding: 10px;

    .query-form {
      .el-form-item {
        margin-bottom: 10px;
      }
    }
  }
}
</style> 