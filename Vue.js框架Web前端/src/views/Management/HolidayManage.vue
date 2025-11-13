<template>
  <div class="holiday-manage">
    <div class="page-header">
      <h2>节假日管理</h2>
      <div class="header-actions">
        <el-button-group>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>添加节假日
          </el-button>
          <el-upload
            class="upload-btn"
            action="#"
            :auto-upload="false"
            :show-file-list="false"
            accept=".xlsx,.xls"
            @change="handleImport"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>批量导入
            </el-button>
          </el-upload>
        </el-button-group>
      </div>
    </div>

    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" @submit.prevent="handleSearch">
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="假期类型">
          <el-select v-model="searchForm.type" placeholder="选择假期类型" clearable>
            <el-option
              v-for="type in holidayTypes"
              :key="type.value"
              :label="type.label"
              :value="type.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table
        :data="holidayList"
        border
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="date" label="日期" width="120" sortable>
          <template #default="{ row }">
            {{ formatDate(row.date) }}
          </template>
        </el-table-column>
        <el-table-column prop="name" label="假期名称" min-width="150" />
        <el-table-column prop="type" label="假期类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getHolidayTypeTag(row.type)">
              {{ getHolidayTypeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="weekdays" label="星期" width="100" />
        <el-table-column prop="classdays" label="课程日" width="100" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button-group>
              <el-button type="primary" link @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button type="danger" link @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog
      :title="dialogType === 'add' ? '添加节假日' : '编辑节假日'"
      v-model="dialogVisible"
      width="500px"
    >
      <el-form
        ref="holidayFormRef"
        :model="holidayForm"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="日期" prop="date">
          <el-date-picker
            v-model="holidayForm.date"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="假期名称" prop="name">
          <el-input v-model="holidayForm.name" placeholder="请输入假期名称" />
        </el-form-item>
        <el-form-item label="假期类型" prop="type">
          <el-select v-model="holidayForm.type" placeholder="请选择假期类型" style="width: 100%">
            <el-option
              v-for="type in holidayTypes"
              :key="type.value"
              :label="type.label"
              :value="type.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="星期" prop="weekdays">
          <el-select v-model="holidayForm.weekdays" placeholder="请选择星期" style="width: 100%">
            <el-option
              v-for="day in weekdayOptions"
              :key="day.value"
              :label="day.label"
              :value="day.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="课程日" prop="classdays">
          <el-input v-model="holidayForm.classdays" placeholder="请输入课程日" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="holidayForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入假期描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus, Upload, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAllHolidays,
  addHoliday,
  updateHoliday,
  deleteHoliday,
  uploadHolidayExcel,
  getHolidaysBetweenDates
} from '@/api/holiday'
import { formatDate } from '@/utils/date'

// 表格数据
const holidayList = ref([])
const fullHolidayList = ref([]) // 保存所有数据
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedHolidays = ref([])

// 搜索表单
const searchForm = reactive({
  dateRange: [],
  type: ''
})

// 假期类型选项
const holidayTypes = [
  { value: 'NATIONAL', label: '法定节假日' },
  { value: 'SCHOOL', label: '学校假期' },
  { value: 'SPECIAL', label: '特殊假期' }
]

// 星期选项
const weekdayOptions = [
  { value: '1', label: '星期一' },
  { value: '2', label: '星期二' },
  { value: '3', label: '星期三' },
  { value: '4', label: '星期四' },
  { value: '5', label: '星期五' },
  { value: '6', label: '星期六' },
  { value: '7', label: '星期日' }
]

// 获取假期类型标签样式
const getHolidayTypeTag = (type) => {
  const types = {
    NATIONAL: 'danger',
    SCHOOL: 'warning',
    SPECIAL: 'info'
  }
  return types[type] || 'info'
}

// 获取假期类型显示文本
const getHolidayTypeLabel = (type) => {
  const types = {
    NATIONAL: '法定节假日',
    SCHOOL: '学校假期',
    SPECIAL: '特殊假期'
  }
  return types[type] || type
}

// 假期表单
const dialogVisible = ref(false)
const dialogType = ref('add')
const holidayFormRef = ref(null)
const holidayForm = reactive({
  date: '',
  name: '',
  type: '',
  weekdays: '',
  classdays: '',
  description: ''
})

// 表单验证规则
const rules = {
  date: [{ required: true, message: '请选择日期', trigger: 'change' }],
  name: [{ required: true, message: '请输入假期名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择假期类型', trigger: 'change' }],
  weekdays: [{ required: true, message: '请选择星期', trigger: 'change' }]
}

// 根据页码和页大小获取当前页数据
const getCurrentPageData = () => {
  const startIndex = (currentPage.value - 1) * pageSize.value
  const endIndex = startIndex + pageSize.value
  return fullHolidayList.value.slice(startIndex, endIndex)
}

// 处理筛选后的假期数据
const handleFilteredHolidays = (holidays) => {
  // 根据type筛选
  let filteredData = holidays
  if (searchForm.type) {
    filteredData = filteredData.filter(item => item.type === searchForm.type)
  }
  
  // 更新总数和分页数据
  fullHolidayList.value = filteredData
  total.value = filteredData.length
  holidayList.value = getCurrentPageData()
}

// 加载假期列表
const loadHolidayList = async () => {
  loading.value = true
  try {
    let response
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      response = await getHolidaysBetweenDates(searchForm.dateRange[0], searchForm.dateRange[1])
    } else {
      response = await getAllHolidays()
    }
    
    // 处理响应数据
    handleFilteredHolidays(response)
  } catch (error) {
    console.error('加载假期列表失败：', error)
    ElMessage.error('加载假期列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索方法
const handleSearch = () => {
  currentPage.value = 1 // 搜索时重置到第一页
  loadHolidayList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.dateRange = []
  searchForm.type = ''
  loadHolidayList()
}

// 添加假期
const handleAdd = () => {
  dialogType.value = 'add'
  dialogVisible.value = true
  Object.assign(holidayForm, {
    date: '',
    name: '',
    type: '',
    weekdays: '',
    classdays: '',
    description: ''
  })
}

// 编辑假期
const handleEdit = (row) => {
  dialogType.value = 'edit'
  dialogVisible.value = true
  Object.assign(holidayForm, row)
}

// 删除假期
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除假期 "${row.name}" 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteHoliday(row.id)
      ElMessage.success('删除成功')
      loadHolidayList()
    } catch (error) {
      console.error('删除假期失败：', error)
      ElMessage.error('删除失败')
    }
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!holidayFormRef.value) return
  await holidayFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          await addHoliday(holidayForm)
          ElMessage.success('添加成功')
        } else {
          await updateHoliday(holidayForm.id, holidayForm)
          ElMessage.success('修改成功')
        }
        dialogVisible.value = false
        loadHolidayList()
      } catch (error) {
        console.error('保存假期信息失败：', error)
        ElMessage.error('操作失败')
      }
    }
  })
}

// 批量导入
const handleImport = async (file) => {
  try {
    await uploadHolidayExcel(file.raw)
    ElMessage.success('文件上传成功，数据已导入')
    loadHolidayList()
  } catch (error) {
    console.error('文件上传失败：', error)
    ElMessage.error('文件上传失败')
  }
}

// 表格选择
const handleSelectionChange = (selection) => {
  selectedHolidays.value = selection
}

// 分页方法
const handleSizeChange = (val) => {
  pageSize.value = val
  holidayList.value = getCurrentPageData()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  holidayList.value = getCurrentPageData()
}

// 初始化加载
onMounted(() => {
  loadHolidayList()
})
</script>

<style lang="scss" scoped>
.holiday-manage {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 24px;
      color: var(--el-text-color-primary);
    }

    .header-actions {
      .upload-btn {
        display: inline-block;
        
        :deep(.el-upload) {
          display: block;
        }
        
        .el-button {
          border-left: 0;
          border-top-left-radius: 0;
          border-bottom-left-radius: 0;
        }
      }
      
      .el-button-group > .el-button:first-child {
        border-right: 0;
        border-top-right-radius: 0;
        border-bottom-right-radius: 0;
      }
    }
  }

  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    .pagination-container {
      margin-top: 20px;
      display: flex;
      justify-content: center;
      width: 100%;
      
      :deep(.el-pagination) {
        justify-content: center;
        width: auto;
      }
    }
  }
}
</style> 