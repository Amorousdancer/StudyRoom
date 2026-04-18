<template>
  <div class="packages-admin">
    <!-- Toolbar -->
    <div class="toolbar">
      <div class="toolbar-left">
        <div class="page-title">
          <div class="title-icon">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
            </svg>
          </div>
          <h2>套餐管理</h2>
        </div>
      </div>

      <div class="toolbar-right">
        <el-button type="primary" @click="showAddDialog" class="add-button">
          <el-icon><Plus /></el-icon>
          添加套餐
        </el-button>

        <el-button @click="refreshPackages" class="tool-button">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>

        <el-select v-model="filterStatus" placeholder="套餐状态" @change="filterPackages" class="filter-select">
          <el-option label="全部状态" value="" />
          <el-option label="启用" :value="true" />
          <el-option label="禁用" :value="false" />
        </el-select>
      </div>
    </div>

    <!-- Packages Table -->
    <div class="table-container">
      <el-table :data="filteredPackages" style="width: 100%" v-loading="loading" class="admin-table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="套餐名称" width="150" />
        <el-table-column prop="durationMinutes" label="时长" width="120">
          <template #default="scope">
            <span class="duration-text">{{ formatDuration(scope.row.durationMinutes) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template #default="scope">
            <span class="price-text">¥{{ scope.row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="isEnabled" label="状态" width="100">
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
            <el-button size="small" @click="editPackage(scope.row)" class="action-btn">编辑</el-button>
            <el-button
              size="small"
              :type="scope.row.isEnabled ? 'warning' : 'success'"
              @click="togglePackageStatus(scope.row)"
              class="action-btn"
            >
              {{ scope.row.isEnabled ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="danger" @click="deletePackage(scope.row)" class="action-btn">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Add/Edit Package Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑套餐' : '添加套餐'"
      width="500px"
      class="admin-dialog"
    >
      <el-form
        ref="packageFormRef"
        :model="packageForm"
        :rules="packageRules"
        label-width="120px"
        class="package-form"
      >
        <el-form-item label="套餐名称" prop="name">
          <el-input v-model="packageForm.name" placeholder="输入套餐名称" class="lab-input-custom" />
        </el-form-item>

        <el-form-item label="时长(分钟)" prop="durationMinutes">
          <el-input-number
            v-model="packageForm.durationMinutes"
            :min="1"
            :max="1440"
            placeholder="输入时长"
            class="lab-input-custom"
          />
        </el-form-item>

        <el-form-item label="价格" prop="price">
          <el-input-number
            v-model="packageForm.price"
            :min="0"
            :precision="2"
            placeholder="输入价格"
            class="lab-input-custom"
          />
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input
            v-model="packageForm.description"
            type="textarea"
            :rows="3"
            placeholder="输入套餐描述"
            class="lab-input-custom"
          />
        </el-form-item>

        <el-form-item label="排序" prop="sortOrder">
          <el-input-number
            v-model="packageForm.sortOrder"
            :min="0"
            :max="999"
            placeholder="输入排序值"
            class="lab-input-custom"
          />
        </el-form-item>

        <el-form-item label="状态" prop="isEnabled">
          <el-switch
            v-model="packageForm.isEnabled"
            active-text="启用"
            inactive-text="禁用"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false" class="tool-button">取消</el-button>
        <el-button type="primary" @click="submitForm" class="add-button">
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

// 响应式数据
const loading = ref(false)
const packages = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const filterStatus = ref('')

// 表单引用
const packageFormRef = ref()

// 套餐表单数据
const packageForm = reactive({
  id: null,
  name: '',
  durationMinutes: 60,
  price: 10,
  description: '',
  sortOrder: 0,
  isEnabled: true
})

// 表单验证规则
const packageRules = {
  name: [
    { required: true, message: '请输入套餐名称', trigger: 'blur' }
  ],
  durationMinutes: [
    { required: true, message: '请输入时长', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' }
  ]
}

// 计算属性
const filteredPackages = computed(() => {
  let filtered = packages.value
  
  if (filterStatus.value !== '') {
    filtered = filtered.filter(pkg => pkg.isEnabled === filterStatus.value)
  }
  
  return filtered
})

// 方法
const loadPackages = async () => {
  loading.value = true
  try {
    const response = await adminApi.packages.getAll()
    if (response.success) {
      packages.value = response.data || []
    }
  } catch (error) {
    console.error('获取套餐列表失败:', error)
    ElMessage.error('获取套餐列表失败')
  } finally {
    loading.value = false
  }
}

const showAddDialog = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const editPackage = (pkg) => {
  isEdit.value = true
  Object.assign(packageForm, pkg)
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!packageFormRef.value) return

  try {
    await packageFormRef.value.validate()

    if (isEdit.value) {
      const response = await adminApi.packages.update(packageForm.id, packageForm)
      if (response.success) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadPackages()
      }
    } else {
      const response = await adminApi.packages.create(packageForm)
      if (response.success) {
        ElMessage.success('添加成功')
        dialogVisible.value = false
        loadPackages()
      }
    }
  } catch (error) {
    console.error('保存套餐失败:', error)
    ElMessage.error('保存失败，请重试')
  }
}

const deletePackage = async (pkg) => {
  try {
    await ElMessageBox.confirm(
      `确认删除套餐 ${pkg.name}？`,
      '确认删除',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const response = await adminApi.packages.delete(pkg.id)
    if (response.success) {
      ElMessage.success('删除成功')
      loadPackages()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除套餐失败:', error)
      ElMessage.error('删除失败，请重试')
    }
  }
}

const togglePackageStatus = async (pkg) => {
  try {
    const response = await adminApi.packages.updateStatus(pkg.id, !pkg.isEnabled)
    if (response.success) {
      ElMessage.success(pkg.isEnabled ? '禁用成功' : '启用成功')
      loadPackages()
    }
  } catch (error) {
    console.error('切换套餐状态失败:', error)
    ElMessage.error('操作失败，请重试')
  }
}

const filterPackages = () => {
  // 筛选逻辑在计算属性中处理
}

const refreshPackages = () => {
  loadPackages()
}

const resetForm = () => {
  Object.assign(packageForm, {
    id: null,
    name: '',
    durationMinutes: 60,
    price: 10,
    description: '',
    sortOrder: 0,
    isEnabled: true
  })
}

const formatDuration = (minutes) => {
  if (minutes < 60) {
    return `${minutes}分钟`
  } else if (minutes < 1440) {
    const hours = Math.floor(minutes / 60)
    const remainingMinutes = minutes % 60
    return remainingMinutes > 0 ? `${hours}小时${remainingMinutes}分钟` : `${hours}小时`
  } else {
    const days = Math.floor(minutes / 1440)
    const remainingHours = Math.floor((minutes % 1440) / 60)
    return remainingHours > 0 ? `${days}天${remainingHours}小时` : `${days}天`
  }
}

const formatTime = (timeStr) => {
  if (!timeStr) return '-'
  return new Date(timeStr).toLocaleString()
}

// 生命周期
onMounted(() => {
  loadPackages()
})
</script>

<style scoped>
@import '../../styles/frontend-design-system.css';

/* 图标修复 */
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

.packages-admin {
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

.duration-text,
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

.package-form :deep(.el-form-item__label) {
  font-family: var(--font-display);
  font-weight:  700;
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

/* Element Plus switch customization */
:deep(.el-switch.is-checked .el-switch__core) {
  background-color: var(--lab-bright-blue);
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
