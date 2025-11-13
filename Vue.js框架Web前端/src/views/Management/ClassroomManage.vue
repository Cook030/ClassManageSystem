<template>
  <div class="classroom-manage">
    <div class="page-header">
      <div class="header-left">
        <h2>教室管理</h2>
        <el-tabs v-model="activeTab" class="management-tabs">
          <el-tab-pane label="教室管理" name="classroom">
            <template #label>
              <el-icon><School /></el-icon>
              <span class="tab-label">教室管理</span>
            </template>
          </el-tab-pane>
          <el-tab-pane label="教学楼管理" name="building">
            <template #label>
              <el-icon><OfficeBuilding /></el-icon>
              <span class="tab-label">教学楼管理</span>
            </template>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- 教室管理内容 -->
    <template v-if="activeTab === 'classroom'">
      <div class="action-bar">
        <div class="action-buttons">
          <el-button-group>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>添加教室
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

      <!-- 搜索栏 -->
      <el-card class="search-card">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="教室编号">
            <el-input v-model="searchForm.code" placeholder="请输入教室编号" clearable />
          </el-form-item>
          <el-form-item label="教室类型">
            <el-select v-model="searchForm.type" placeholder="请选择教室类型" clearable style="min-width: 160px;">
              <el-option label="普通教室" value="普通教室" />
              <el-option label="多媒体教室" value="多媒体教室" />
              <el-option label="实验室" value="实验室" />
              <el-option label="实训车间" value="实训车间" />
              <el-option label="化工仿真实训室" value="化工仿真实训室" />
            </el-select>
          </el-form-item>
          <el-form-item label="容量">
            <el-select v-model="searchForm.capacity" placeholder="请选择容量范围" clearable style="min-width: 160px;">
              <el-option label="小于50人" value="small" />
              <el-option label="50-100人" value="medium" />
              <el-option label="大于100人" value="large" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 教室列表 -->
      <el-card class="table-card">
        <el-table :data="classroomList" border stripe v-loading="loading">
          <el-table-column type="selection" width="55" />
          <el-table-column prop="id" label="教室编号" width="120" />
          <el-table-column prop="airCondit" label="空调" width="80">
            <template #default="{ row }">
              <el-tag :type="row.airCondit === '是' ? 'success' : 'info'">
                {{ row.airCondit }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="building" label="教学楼" width="120" />
          <el-table-column prop="campus" label="校区" width="120" />
          <el-table-column prop="classroomType" label="教室类型" width="120">
            <template #default="{ row }">
              <el-tag :type="getTypeTag(row.classroomType)">
                {{ row.classroomType }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="floor" label="楼层" width="80" />
          <el-table-column prop="inUse" label="是否使用" width="100">
            <template #default="{ row }">
              <el-tag :type="row.inUse === '是' ? 'success' : 'info'">
                {{ row.inUse }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="manageDepart" label="管理部门" min-width="150" />
          <el-table-column prop="maxOccupancy" label="容量" width="80" />
          <el-table-column prop="name" label="教室名称" min-width="150" />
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

      <!-- 添加/编辑教室对话框 -->
      <el-dialog
        :title="dialogType === 'add' ? '添加教室' : '编辑教室'"
        v-model="dialogVisible"
        width="500px"
      >
        <el-form
          ref="classroomFormRef"
          :model="classroomForm"
          :rules="rules"
          label-width="100px"
        >
          <el-form-item label="教室编号" prop="id">
            <el-input v-model="classroomForm.id" placeholder="请输入教室编号" />
          </el-form-item>
          <el-form-item label="教室名称" prop="name">
            <el-input v-model="classroomForm.name" placeholder="请输入教室名称" />
          </el-form-item>
          <el-form-item label="空调" prop="airCondit">
            <el-radio-group v-model="classroomForm.airCondit">
              <el-radio label="是">是</el-radio>
              <el-radio label="否">否</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="教学楼" prop="building">
            <el-select v-model="classroomForm.building" placeholder="请选择教学楼" style="width: 100%">
              <el-option label="车间" value="车间" />
              <el-option label="化学工程实训中心" value="化学工程实训中心" />
            </el-select>
          </el-form-item>
          <el-form-item label="校区" prop="campus">
            <el-select v-model="classroomForm.campus" placeholder="请选择校区" style="width: 100%">
              <el-option label="库尔勒校区" value="库尔勒校区" />
              <el-option label="铁门关校区" value="铁门关校区" />
              <!-- 可以添加更多校区选项 -->
            </el-select>
          </el-form-item>
          <el-form-item label="教室类型" prop="classroomType">
            <el-select v-model="classroomForm.classroomType" placeholder="请选择教室类型" style="width: 100%">
              <el-option label="普通教室" value="普通教室" />
              <el-option label="多媒体教室" value="多媒体教室" />
              <el-option label="实验室" value="实验室" />
              <el-option label="实训车间" value="实训车间" />
            </el-select>
          </el-form-item>
          <el-form-item label="楼层" prop="floor">
            <el-input-number v-model="classroomForm.floor" :min="1" :max="20" style="width: 100%" />
          </el-form-item>
          <el-form-item label="是否使用" prop="inUse">
            <el-radio-group v-model="classroomForm.inUse">
              <el-radio label="是">是</el-radio>
              <el-radio label="否">否</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="管理部门" prop="manageDepart">
            <el-select v-model="classroomForm.manageDepart" placeholder="请选择管理部门" style="width: 100%">
              <el-option label="机械电气工程学院" value="机械电气工程学院" />
              <el-option label="化学与材料工程学院" value="化学与材料工程学院" />
              <el-option label="信息智能工程学院" value="信息智能工程学院" />
              <el-option label="汽车与智能交通学院" value="汽车与智能交通学院" />
              <el-option label="教育艺术学院" value="教育艺术学院" />
              <el-option label="公共基础学院" value="公共基础学院" />
            </el-select>
          </el-form-item>
          <el-form-item label="容量" prop="maxOccupancy">
            <el-input-number v-model="classroomForm.maxOccupancy" :min="1" :max="500" style="width: 100%" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </template>
      </el-dialog>
    </template>

    <!-- 教学楼管理内容 -->
    <template v-else>
      <div class="action-bar">
        <div class="action-buttons">
          <el-button type="primary" @click="handleAddBuilding">
            <el-icon><Plus /></el-icon>添加教学楼
          </el-button>
        </div>
      </div>

      <!-- 教学楼列表 -->
      <el-card class="table-card">
        <el-table :data="buildingList" border stripe v-loading="buildingLoading">
          <el-table-column type="selection" width="55" />
          <el-table-column prop="id" label="教学楼编号" width="120" />
          <el-table-column prop="available" label="是否可用" width="100">
            <template #default="{ row }">
              <el-tag :type="row.available ? 'success' : 'info'">
                {{ row.available ? '可用' : '不可用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="campus" label="校区" width="150" />
          <el-table-column prop="name" label="教学楼名称" min-width="150" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button-group>
                <el-button type="primary" link @click="handleEditBuilding(row)">
                  <el-icon><Edit /></el-icon>编辑
                </el-button>
                <el-button type="danger" link @click="handleDeleteBuilding(row)">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-container">
          <el-pagination
            v-model:current-page="buildingCurrentPage"
            v-model:page-size="buildingPageSize"
            :total="buildingTotal"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleBuildingSizeChange"
            @current-change="handleBuildingCurrentChange"
          />
        </div>
      </el-card>

      <!-- 教学楼表单对话框 -->
      <el-dialog
        :title="buildingDialogType === 'add' ? '添加教学楼' : '编辑教学楼'"
        v-model="buildingDialogVisible"
        width="500px"
      >
        <el-form
          ref="buildingFormRef"
          :model="buildingForm"
          :rules="buildingRules"
          label-width="100px"
        >
          <el-form-item label="教学楼编号" prop="id">
            <el-input v-model="buildingForm.id" placeholder="请输入教学楼编号" />
          </el-form-item>
          <el-form-item label="教学楼名称" prop="name">
            <el-input v-model="buildingForm.name" placeholder="请输入教学楼名称" />
          </el-form-item>
          <el-form-item label="校区" prop="campus">
            <el-select v-model="buildingForm.campus" placeholder="请选择校区" style="width: 100%">
              <el-option label="库尔勒校区" value="库尔勒校区" />
              <el-option label="铁门关校区" value="铁门关校区" />
            </el-select>
          </el-form-item>
          <el-form-item label="是否可用" prop="available">
            <el-radio-group v-model="buildingForm.available">
              <el-radio :label="true">可用</el-radio>
              <el-radio :label="false">不可用</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="buildingDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleBuildingSubmit">确定</el-button>
        </template>
      </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus, Upload, Edit, Delete, School, OfficeBuilding } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAllClassrooms,
  addClassroom,
  updateClassroom,
  deleteClassroom,
  uploadClassroomExcel,
  searchClassrooms,
  getClassroomsByType,
  getClassroomsByMinCapacity,
  getClassroomsByBuilding
} from '@/api/classroom'

import {
  getAllBuildings,
  addBuilding,
  updateBuilding,
  deleteBuilding,
  uploadBuildingExcel,
  searchBuildings,
  getBuildingCount
} from '@/api/building'

// 标签页控制
const activeTab = ref('classroom')

// 搜索表单
const searchForm = reactive({
  code: '',
  type: '',
  capacity: ''
})

// 分页参数
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 表格数据
const loading = ref(false)
const classroomList = ref([])
const allClassrooms = ref([]) // 存储所有数据用于前端分页

// 对话框控制
const dialogVisible = ref(false)
const dialogType = ref('add')
const classroomFormRef = ref(null)
const classroomForm = reactive({
  id: '',
  name: '',
  airCondit: '否',
  building: '',
  campus: '',
  classroomType: '',
  floor: 1,
  inUse: '是',
  manageDepart: '',
  maxOccupancy: 80
})

// 表单验证规则
const rules = {
  id: [{ required: true, message: '请输入教室编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入教室名称', trigger: 'blur' }],
  airCondit: [{ required: true, message: '请选择是否有空调', trigger: 'change' }],
  building: [{ required: true, message: '请选择教学楼', trigger: 'change' }],
  campus: [{ required: true, message: '请选择校区', trigger: 'change' }],
  classroomType: [{ required: true, message: '请选择教室类型', trigger: 'change' }],
  floor: [{ required: true, message: '请输入楼层', trigger: 'blur' }],
  inUse: [{ required: true, message: '请选择是否使用', trigger: 'change' }],
  manageDepart: [{ required: true, message: '请选择管理部门', trigger: 'change' }],
  maxOccupancy: [{ required: true, message: '请输入容量', trigger: 'blur' }]
}

// 获取教室类型标签
const getTypeTag = (type) => {
  const tags = {
    '普通教室': '',
    '多媒体教室': 'success',
    '实验室': 'warning',
    '实训车间': 'danger',
    '化工仿真实训室': 'primary'
  }
  return tags[type] || ''
}

// 获取教室类型名称
const getTypeName = (type) => {
  return type || '未知类型'
}

// 加载教室列表
const loadClassroomList = async () => {
  loading.value = true
  try {
    let response
    if (searchForm.code || searchForm.type || searchForm.capacity) {
      // 根据搜索条件筛选
      if (searchForm.code) {
        response = await searchClassrooms(searchForm.code)
      } else if (searchForm.type) {
        response = await getClassroomsByType(searchForm.type)
      } else if (searchForm.capacity) {
        response = await getAllClassrooms()
        // 本地过滤容量范围
        if (searchForm.capacity === 'small') {
          response = response.filter(item => item.maxOccupancy < 50)
        } else if (searchForm.capacity === 'medium') {
          response = response.filter(item => item.maxOccupancy >= 50 && item.maxOccupancy <= 100)
        } else if (searchForm.capacity === 'large') {
          response = response.filter(item => item.maxOccupancy > 100)
        }
      }
    } else {
      response = await getAllClassrooms()
    }
    allClassrooms.value = response
    total.value = response.length
    // 应用分页
    applyPagination()
  } catch (error) {
    console.error('加载教室列表失败：', error)
    ElMessage.error('加载教室列表失败：' + error.message)
  } finally {
    loading.value = false
  }
}

// 应用分页方法
const applyPagination = () => {
  const startIndex = (currentPage.value - 1) * pageSize.value
  const endIndex = startIndex + pageSize.value
  classroomList.value = allClassrooms.value.slice(startIndex, endIndex)
}

// 搜索方法
const handleSearch = () => {
  currentPage.value = 1
  loadClassroomList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.code = ''
  searchForm.type = ''
  searchForm.capacity = ''
  handleSearch()
}

// 添加教室
const handleAdd = () => {
  dialogType.value = 'add'
  dialogVisible.value = true
  Object.assign(classroomForm, {
    id: '',
    name: '',
    airCondit: '否',
    building: '',
    campus: '',
    classroomType: '',
    floor: 1,
    inUse: '是',
    manageDepart: '',
    maxOccupancy: 80
  })
}

// 编辑教室
const handleEdit = (row) => {
  dialogType.value = 'edit'
  dialogVisible.value = true
  Object.assign(classroomForm, row)
}

// 删除教室
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除教室 "${row.name}" 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteClassroom(row.id)
      ElMessage.success('删除成功')
      loadClassroomList()
    } catch (error) {
      console.error('删除教室失败：', error)
      ElMessage.error('删除失败：' + error.message)
    }
  }).catch(() => {
    // 取消删除操作
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!classroomFormRef.value) return
  
  await classroomFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          await addClassroom(classroomForm)
          ElMessage.success('添加成功')
        } else {
          await updateClassroom(classroomForm.id, classroomForm)
          ElMessage.success('修改成功')
        }
        dialogVisible.value = false
        loadClassroomList()
      } catch (error) {
        console.error('保存教室信息失败：', error)
        ElMessage.error('操作失败：' + error.message)
      }
    }
  })
}

// 批量导入
const handleImport = async (file) => {
  try {
    await uploadClassroomExcel(file.raw)
    ElMessage.success('文件上传成功，数据已导入')
    loadClassroomList()
  } catch (error) {
    console.error('文件上传失败：', error)
    ElMessage.error('文件上传失败：' + error.message)
  }
}

// 分页方法
const handleSizeChange = (val) => {
  pageSize.value = val
  applyPagination()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  applyPagination()
}

// 初始化加载
onMounted(() => {
  loadClassroomList()
})

// 教学楼管理相关
const buildingList = ref([])
const allBuildings = ref([]) // 存储所有教学楼数据用于前端分页
const buildingLoading = ref(false)
const buildingCurrentPage = ref(1)
const buildingPageSize = ref(10)
const buildingTotal = ref(0)
const buildingDialogVisible = ref(false)
const buildingDialogType = ref('add')
const buildingFormRef = ref(null)

// 教学楼表单
const buildingForm = reactive({
  id: '',
  name: '',
  campus: '',
  available: true
})

// 教学楼表单验证规则
const buildingRules = {
  id: [{ required: true, message: '请输入教学楼编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入教学楼名称', trigger: 'blur' }],
  campus: [{ required: true, message: '请选择校区', trigger: 'change' }],
  available: [{ required: true, message: '请选择是否可用', trigger: 'change' }]
}

// 加载教学楼列表
const loadBuildingList = async () => {
  buildingLoading.value = true
  try {
    const response = await getAllBuildings()
    allBuildings.value = response
    buildingTotal.value = response.length
    // 应用分页
    applyBuildingPagination()
  } catch (error) {
    console.error('加载教学楼列表失败：', error)
    ElMessage.error('加载教学楼列表失败：' + error.message)
  } finally {
    buildingLoading.value = false
  }
}

// 应用教学楼分页方法
const applyBuildingPagination = () => {
  const startIndex = (buildingCurrentPage.value - 1) * buildingPageSize.value
  const endIndex = startIndex + buildingPageSize.value
  buildingList.value = allBuildings.value.slice(startIndex, endIndex)
}

// 添加教学楼
const handleAddBuilding = () => {
  buildingDialogType.value = 'add'
  buildingDialogVisible.value = true
  Object.assign(buildingForm, {
    id: '',
    name: '',
    campus: '',
    available: true
  })
}

// 编辑教学楼
const handleEditBuilding = (row) => {
  buildingDialogType.value = 'edit'
  buildingDialogVisible.value = true
  Object.assign(buildingForm, row)
}

// 删除教学楼
const handleDeleteBuilding = (row) => {
  ElMessageBox.confirm(
    `确定要删除教学楼 "${row.name}" 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteBuilding(row.id)
      ElMessage.success('删除成功')
      loadBuildingList()
    } catch (error) {
      console.error('删除教学楼失败：', error)
      ElMessage.error('删除失败：' + error.message)
    }
  }).catch(() => {
    // 取消删除操作
  })
}

// 提交教学楼表单
const handleBuildingSubmit = async () => {
  if (!buildingFormRef.value) return
  
  await buildingFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (buildingDialogType.value === 'add') {
          await addBuilding(buildingForm)
          ElMessage.success('添加成功')
        } else {
          await updateBuilding(buildingForm.id, buildingForm)
          ElMessage.success('修改成功')
        }
        buildingDialogVisible.value = false
        loadBuildingList()
      } catch (error) {
        console.error('保存教学楼信息失败：', error)
        ElMessage.error('操作失败：' + error.message)
      }
    }
  })
}

// 教学楼分页方法
const handleBuildingSizeChange = (val) => {
  buildingPageSize.value = val
  applyBuildingPagination()
}

const handleBuildingCurrentChange = (val) => {
  buildingCurrentPage.value = val
  applyBuildingPagination()
}

// 初始化加载教学楼数据
onMounted(() => {
  loadBuildingList()
})
</script>

<style lang="scss" scoped>
.classroom-manage {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    .header-left {
      display: flex;
      align-items: center;
      gap: 20px;

      h2 {
        margin: 0;
        font-size: 24px;
        color: var(--el-text-color-primary);
      }
    }
  }

  .action-bar {
    display: flex;
    justify-content: flex-end;
    margin-bottom: 20px;

    .action-buttons {
      display: flex;
      gap: 10px;
    }
  }

  .management-tabs {
    :deep(.el-tabs__header) {
      margin-bottom: 0;
    }

    :deep(.el-tabs__nav) {
      border: none;
    }

    :deep(.el-tabs__item) {
      color: var(--el-text-color-primary);
      font-weight: 500;
      
      .el-icon {
        margin-right: 4px;
        vertical-align: middle;
      }

      .tab-label {
        font-size: 16px;
      }

      &.is-active {
        color: var(--el-color-primary);
        background-color: var(--el-color-primary-light-9);
      }

      &:hover {
        color: var(--el-color-primary);
        background-color: var(--el-color-primary-light-9);
      }
    }
  }

  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    .facility-tag {
      margin-right: 5px;
      margin-bottom: 5px;
    }

    .pagination-container {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }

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
</style>
