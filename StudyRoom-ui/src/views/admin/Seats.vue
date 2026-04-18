<template>
  <div class="seats-admin">
    <!-- Toolbar -->
    <div class="toolbar">
      <div class="toolbar-left">
        <div class="page-title">
          <div class="title-icon">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path d="M4 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2V6zM14 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V6zM4 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2v-2zM14 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
            </svg>
          </div>
          <h2>座位管理</h2>
        </div>
      </div>

      <div class="toolbar-right">
        <el-button type="primary" @click="showAddDialog" class="add-button">
          <el-icon><Plus /></el-icon>
          添加座位
        </el-button>

        <el-button @click="refreshSeats" class="tool-button">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>

        <el-select v-model="filterArea" placeholder="座位区域" @change="filterSeats" class="filter-select">
          <el-option label="全部区域" value="" />
          <el-option label="A区" value="A区" />
          <el-option label="B区" value="B区" />
          <el-option label="C区" value="C区" />
        </el-select>

        <el-select v-model="filterStatus" placeholder="座位状态" @change="filterSeats" class="filter-select">
          <el-option label="全部状态" value="" />
          <el-option label="空闲" :value="0" />
          <el-option label="已预约" :value="1" />
          <el-option label="使用中" :value="2" />
        </el-select>
      </div>
    </div>

    <!-- Seats Table -->
    <div class="table-container">
      <el-table :data="filteredSeats" style="width: 100%" v-loading="loading" class="admin-table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="seatNumber" label="座位编号" width="120" />
        <el-table-column prop="seatName" label="座位名称" width="150" />
        <el-table-column prop="area" label="区域" width="100" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="scope">
            <span class="type-badge">{{ getTypeText(scope.row.type) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="pricePerHour" label="价格/小时" width="120">
          <template #default="scope">
            <span class="price-text">¥{{ scope.row.pricePerHour || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="isEnabled" label="启用状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.isEnabled ? 'success' : 'danger'">
              {{ scope.row.isEnabled ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="editSeat(scope.row)" class="action-btn">编辑</el-button>
            <el-button
              size="small"
              :type="scope.row.isEnabled ? 'warning' : 'success'"
              @click="toggleSeatStatus(scope.row)"
              class="action-btn"
            >
              {{ scope.row.isEnabled ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="danger" @click="deleteSeat(scope.row)" class="action-btn">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Add/Edit Seat Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑座位' : '添加座位'"
      width="500px"
      class="admin-dialog"
    >
      <el-form
        ref="seatFormRef"
        :model="seatForm"
        :rules="seatRules"
        label-width="120px"
        class="seat-form"
      >
        <el-form-item label="座位编号" prop="seatNumber">
          <el-input v-model="seatForm.seatNumber" placeholder="输入座位编号" class="lab-input-custom" />
        </el-form-item>

        <el-form-item label="座位名称" prop="seatName">
          <el-input v-model="seatForm.seatName" placeholder="输入座位名称" class="lab-input-custom" />
        </el-form-item>

        <el-form-item label="区域" prop="area">
          <el-select v-model="seatForm.area" placeholder="选择区域" class="lab-input-custom">
            <el-option label="A区" value="A区" />
            <el-option label="B区" value="B区" />
            <el-option label="C区" value="C区" />
          </el-select>
        </el-form-item>

        <el-form-item label="座位类型" prop="type">
          <el-select v-model="seatForm.type" placeholder="选择座位类型" class="lab-input-custom">
            <el-option label="普通座位" :value="0" />
            <el-option label="包间" :value="1" />
            <el-option label="讨论区" :value="2" />
          </el-select>
        </el-form-item>

        <el-form-item label="价格/小时" prop="pricePerHour">
          <el-input-number
            v-model="seatForm.pricePerHour"
            :min="0"
            :precision="2"
            placeholder="输入价格"
            class="lab-input-custom"
          />
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input
            v-model="seatForm.description"
            type="textarea"
            :rows="3"
            placeholder="输入座位描述"
            class="lab-input-custom"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false" class="tool-button">取消</el-button>
        <el-button type="primary" @click="saveSeat" class="add-button">
          {{ isEdit ? '保存' : '添加' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { adminApi } from '../../api/admin.js'
import { ElMessage, ElMessageBox } from 'element-plus'
import { SEAT_STATUS } from '../../api/config.js'

// 响应式数据
const loading = ref(false)
const seats = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const filterArea = ref('')
const filterStatus = ref('')

// 表单引用
const seatFormRef = ref()

// 座位表单数据
const seatForm = reactive({
  id: null,
  seatNumber: '',
  seatName: '',
  area: '',
  type: 0,
  pricePerHour: 10,
  description: ''
})

// 表单验证规则
const seatRules = {
  seatNumber: [
    { required: true, message: '请输入座位编号', trigger: 'blur' }
  ],
  seatName: [
    { required: true, message: '请输入座位名称', trigger: 'blur' }
  ],
  area: [
    { required: true, message: '请选择区域', trigger: 'change' }
  ],
  type: [
    { required: true, message: '请选择座位类型', trigger: 'change' }
  ],
  pricePerHour: [
    { required: true, message: '请输入价格', trigger: 'blur' }
  ]
}

// 计算属性
const filteredSeats = computed(() => {
  let filtered = seats.value
  
  if (filterArea.value) {
    filtered = filtered.filter(seat => seat.area === filterArea.value)
  }
  
  if (filterStatus.value !== '') {
    filtered = filtered.filter(seat => seat.status === filterStatus.value)
  }
  
  return filtered
})

// 方法
const loadSeats = async () => {
  loading.value = true
  try {
    const response = await adminApi.seats.getAll()
    if (response.success) {
      seats.value = response.data || []
    }
  } catch (error) {
    console.error('获取座位列表失败:', error)
    ElMessage.error('获取座位列表失败')
  } finally {
    loading.value = false
  }
}

const showAddDialog = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const editSeat = (seat) => {
  isEdit.value = true
  Object.assign(seatForm, seat)
  dialogVisible.value = true
}

const saveSeat = async () => {
  if (!seatFormRef.value) return
  
  try {
    await seatFormRef.value.validate()
    
    if (isEdit.value) {
      const response = await adminApi.seats.update(seatForm.id, seatForm)
      if (response.success) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadSeats()
      }
    } else {
      const response = await adminApi.seats.create(seatForm)
      if (response.success) {
        ElMessage.success('添加成功')
        dialogVisible.value = false
        loadSeats()
      }
    }
  } catch (error) {
    console.error('保存座位失败:', error)
    ElMessage.error('保存失败，请重试')
  }
}

const deleteSeat = async (seat) => {
  try {
    await ElMessageBox.confirm(
      `确认删除座位 ${seat.seatNumber}？`,
      '确认删除',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const response = await adminApi.seats.delete(seat.id)
    if (response.success) {
      ElMessage.success('删除成功')
      loadSeats()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除座位失败:', error)
      ElMessage.error('删除失败，请重试')
    }
  }
}

const toggleSeatStatus = async (seat) => {
  try {
    const newStatus = seat.isEnabled ? 0 : 1
    const response = await adminApi.seats.update(seat.id, { isEnabled: newStatus })
    if (response.success) {
      ElMessage.success(newStatus ? '启用成功' : '禁用成功')
      loadSeats()
    }
  } catch (error) {
    console.error('切换座位状态失败:', error)
    ElMessage.error('操作失败，请重试')
  }
}

const filterSeats = () => {
  // 筛选逻辑在计算属性中处理
}

const refreshSeats = () => {
  loadSeats()
}

const resetForm = () => {
  Object.assign(seatForm, {
    id: null,
    seatNumber: '',
    seatName: '',
    area: '',
    type: 0,
    pricePerHour: 10,
    description: ''
  })
}

const getTypeText = (type) => {
  const types = ['普通座位', '包间', '讨论区']
  return types[type] || '未知'
}

const getStatusText = (status) => {
  const statuses = ['空闲', '已预约', '使用中']
  return statuses[status] || '未知'
}

const getStatusTagType = (status) => {
  const types = ['success', 'warning', 'danger']
  return types[status] || 'info'
}

const formatTime = (timeStr) => {
  if (!timeStr) return '-'
  return new Date(timeStr).toLocaleString()
}

// 生命周期
onMounted(() => {
  loadSeats()
})
</script>

<style scoped>
@import '../../styles/frontend-design-system.css';

/* 图标修复：确保 el-icon 内 SVG 正确渲染 */
:deep(.el-icon) {
  width: 1em;
  height: 1em;
}
:deep(.el-icon svg) {
  width: 1em !important;
  height: 1em !important;
}

:deep(.add-button .el-icon svg),
:deep(.tool-button .el-icon svg) {
  width: 1em !important;
  height: 1em !important;
}

.seats-admin {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 2rem;
  background: white;
  border: 3px solid var(--lab-deep-blue);
  position: relative;
}

.toolbar::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: repeating-linear-gradient(
    45deg,
    var(--lab-deep-blue),
    var(--lab-accent-yellow) 10px,
    var(--lab-deep-blue) 20px
  );
}

.toolbar-left {
  display: flex;
  gap: 2rem;
  align-items: center;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.title-icon {
  width: 3rem;
  height: 3rem;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--lab-deep-blue);
  clip-path: polygon(6px 0, 100% 0, 100% calc(100% - 6px), calc(100% - 6px) 100%, 0 100%, 0 6px);
}

.title-icon svg {
  color: var(--lab-accent-yellow);
}

.page-title h2 {
  margin: 0;
  font-family: var(--font-display);
  font-size: 1.75rem;
  font-weight: 700;
  color: var(--lab-deep-blue);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.toolbar-right {
  display: flex;
  gap: 1rem;
  align-items: center;
  flex-wrap: wrap;
}

.add-button {
  font-family: var(--font-display);
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  padding: 0.625rem 1.25rem;
  background: var(--lab-bright-blue);
  border-color: var(--lab-bright-blue);
  color: white;
}

.add-button:hover {
  background: var(--lab-deep-blue);
  border-color: var(--lab-deep-blue);
}

.add-button .el-icon {
  color: inherit;
}

.tool-button {
  font-family: var(--font-display);
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  padding: 0.625rem 1.25rem;
}

.tool-button .el-icon {
  color: inherit;
}

.filter-select {
  width: 10rem;
}

.table-container {
  background: white;
  border: 3px solid var(--lab-deep-blue);
  overflow: hidden;
}

.admin-table {
  width: 100%;
}

.admin-table :deep(.el-table__header) {
  background: var(--lab-deep-blue);
  color: white;
}

.admin-table :deep(.el-table__header th) {
  font-family: var(--font-display);
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  font-size: 0.75rem;
  padding: 1rem 0.75rem;
}

.admin-table :deep(.el-table__body tr) {
  transition: all 0.3s var(--lab-transition-smooth);
}

.admin-table :deep(.el-table__body tr:hover) {
  background: var(--lab-clean-white);
}

.admin-table :deep(.el-table__body td) {
  padding: 1rem 0.75rem;
  border-bottom: 1px solid var(--lab-warm-gray);
}

.type-badge {
  font-family: var(--font-display);
  font-weight: 700;
  font-size: 0.75rem;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: var(--lab-deep-blue);
}

.price-text {
  font-family: var(--font-display);
  font-weight: 700;
  color: var(--lab-deep-blue);
}

.action-btn {
  font-family: var(--font-display);
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  font-size: 0.75rem;
  padding: 0.5rem 0.75rem;
}

.admin-dialog :deep(.el-dialog__header) {
  background: var(--lab-deep-blue);
  color: white;
  padding: 1.5rem;
}

.admin-dialog :deep(.el-dialog__title) {
  font-family: var(--font-display);
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.admin-dialog :deep(.el-dialog__body) {
  padding: 2rem;
}

.seat-form :deep(.el-form-item__label) {
  font-family: var(--font-display);
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  font-size: 0.75rem;
  color: var(--lab-deep-blue);
}

/* Element Plus input customization */
:deep(.el-input__wrapper) {
  background: white;
  border: 2px solid var(--lab-warm-gray);
  box-shadow: none;
  transition: all 0.3s var(--lab-transition-sharp);
}

:deep(.el-input__wrapper):hover {
  border-color: var(--lab-deep-blue);
}

:deep(.el-input__wrapper.is-focus) {
  border-color: var(--lab-deep-blue);
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

:deep(.el-input__inner) {
  font-family: var(--font-body);
}

:deep(.el-input-number .el-input__wrapper) {
  background: white;
  border: 2px solid var(--lab-warm-gray);
}

/* Element Plus select customization */
:deep(.el-select .el-input__wrapper) {
  background: white;
  border: 2px solid var(--lab-warm-gray);
}

:deep(.el-select:hover .el-input__wrapper) {
  border-color: var(--lab-deep-blue);
}

/* Responsive */
@media (max-width: 1024px) {
  .toolbar {
    flex-direction: column;
    gap: 1.5rem;
    align-items: stretch;
  }

  .toolbar-right {
    flex-wrap: wrap;
  }

  .filter-select {
    flex: 1;
  }
}

@media (max-width: 768px) {
  .page-title h2 {
    font-size: 1.5rem;
  }

  .toolbar-left {
    flex-wrap: wrap;
  }
}
</style>
