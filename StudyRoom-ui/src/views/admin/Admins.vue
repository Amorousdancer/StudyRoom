<template>
  <div class="admins-admin">
    <!-- Toolbar -->
    <div class="toolbar">
      <div class="toolbar-left">
        <div class="page-title">
          <div class="title-icon">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
            </svg>
          </div>
          <h2>管理员管理</h2>
        </div>
      </div>

      <div class="toolbar-right">
        <el-button type="primary" @click="showAddDialog" class="add-button">
          <el-icon><Plus /></el-icon>
          添加管理员
        </el-button>

        <!-- Batch Operations -->
        <div v-if="selectedAdmins.length > 0" class="batch-operations">
          <el-divider direction="vertical" />
          <span class="selected-count">已选择 {{ selectedAdmins.length }} 项</span>
          <el-button type="danger" @click="batchDelete" size="small">
            <el-icon><Delete /></el-icon>
            批量删除
          </el-button>
          <el-button type="success" @click="batchUpdateStatus(1)" size="small">
            批量启用
          </el-button>
          <el-button type="warning" @click="batchUpdateStatus(0)" size="small">
            批量禁用
          </el-button>
          <el-button @click="batchUpdateRole(2)" size="small">
            设为超级管理员
          </el-button>
          <el-button @click="batchUpdateRole(1)" size="small">
            设为普通管理员
          </el-button>
          <el-divider direction="vertical" />
        </div>

        <el-button @click="refreshAdmins" class="tool-button">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>

        <el-button @click="loadStatistics" class="tool-button">
          <el-icon><DataAnalysis /></el-icon>
          统计
        </el-button>

        <el-input
          v-model="searchKeyword"
          placeholder="搜索用户名或真实姓名"
          class="search-input"
          @input="searchAdmins"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <el-select v-model="filterRole" placeholder="管理员角色" @change="filterAdmins" class="filter-select">
          <el-option label="全部角色" value="" />
          <el-option label="普通管理员" :value="1" />
          <el-option label="超级管理员" :value="2" />
        </el-select>

        <el-select v-model="filterStatus" placeholder="管理员状态" @change="filterAdmins" class="filter-select">
          <el-option label="全部状态" value="" />
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
      </div>
    </div>

    <!-- Admins Table -->
    <div class="table-container">
      <el-table
        :data="filteredAdmins"
        style="width: 100%"
        v-loading="loading"
        class="admin-table"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="role" label="角色" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.role === 2 ? 'danger' : 'primary'">
              {{ getRoleText(scope.row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status ? 'success' : 'danger'">
              {{ scope.row.status ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginTime" label="最后登录" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.lastLoginTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="viewAdminDetail(scope.row)" class="action-btn">详情</el-button>
            <el-button size="small" @click="editAdmin(scope.row)" class="action-btn">编辑</el-button>
            <el-button
              size="small"
              type="info"
              @click="resetPassword(scope.row)"
              class="action-btn"
              v-if="adminStore.isSuperAdmin"
            >
              重置密码
            </el-button>
            <el-button
              size="small"
              :type="scope.row.status ? 'warning' : 'success'"
              @click="toggleAdminStatus(scope.row)"
              class="action-btn"
            >
              {{ scope.row.status ? '禁用' : '启用' }}
            </el-button>
            <el-button
              v-if="scope.row.role !== 2 && adminStore.isSuperAdmin"
              size="small"
              type="danger"
              @click="deleteAdmin(scope.row)"
              class="action-btn"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Pagination -->
    <div class="pagination-wrapper">
      <el-pagination
        :current-page="currentPage"
        :page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="totalCount"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="admin-pagination"
      />
    </div>

    <!-- Add/Edit Admin Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑管理员' : '添加管理员'"
      width="500px"
      class="admin-dialog"
    >
      <el-form
        ref="adminFormRef"
        :model="adminForm"
        :rules="adminRules"
        label-width="120px"
        class="admin-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="adminForm.username" placeholder="输入用户名" class="lab-input-custom" />
        </el-form-item>

        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input
            v-model="adminForm.password"
            type="password"
            placeholder="输入密码"
            show-password
            class="lab-input-custom"
          />
        </el-form-item>

        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="adminForm.realName" placeholder="输入真实姓名" class="lab-input-custom" />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="adminForm.phone" placeholder="输入手机号" class="lab-input-custom" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="adminForm.email" placeholder="输入邮箱" class="lab-input-custom" />
        </el-form-item>

        <el-form-item label="角色" prop="role">
          <el-select v-model="adminForm.role" placeholder="选择角色" class="lab-input-custom">
            <el-option label="普通管理员" :value="1" />
            <el-option
              v-if="adminStore.isSuperAdmin"
              label="超级管理员"
              :value="2"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-switch v-model="adminForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false" class="tool-button">取消</el-button>
        <el-button type="primary" @click="saveAdmin" class="add-button">
          {{ isEdit ? '保存' : '添加' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- Admin Detail Dialog -->
    <el-dialog
      v-model="detailDialogVisible"
      title="管理员详情"
      width="600px"
      class="admin-dialog"
    >
      <div v-if="selectedAdmin" class="admin-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="管理员ID">{{ selectedAdmin.id }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ selectedAdmin.username }}</el-descriptions-item>
          <el-descriptions-item label="真实姓名">{{ selectedAdmin.realName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ selectedAdmin.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ selectedAdmin.email || '-' }}</el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-tag :type="selectedAdmin.role === 2 ? 'danger' : 'primary'">
              {{ getRoleText(selectedAdmin.role) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="selectedAdmin.status ? 'success' : 'danger'">
              {{ selectedAdmin.status ? '正常' : '禁用' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="最后登录">{{ formatTime(selectedAdmin.lastLoginTime) }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatTime(selectedAdmin.createTime) }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { adminApi } from '../../api/admin.js'
import { batchApi } from '../../api/batchOperations.js'
import { useAdminStore } from '../../store/admin.js'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search, DataAnalysis, Edit, Delete, Lock } from '@element-plus/icons-vue'

// 响应式数据
const loading = ref(false)
const admins = ref([])
const totalCount = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const filterRole = ref('')
const filterStatus = ref('')
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const isEdit = ref(false)
const selectedAdmin = ref(null)
const selectedAdmins = ref([])

// 获取管理员store
const adminStore = useAdminStore()

// 表单引用
const adminFormRef = ref()

// 管理员表单数据
const adminForm = reactive({
  id: null,
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  role: 1,
  status: 1
})

// 表单验证规则
const adminRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
}

// 计算属性
const filteredAdmins = computed(() => {
  let filtered = admins.value

  // 搜索过滤
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    filtered = filtered.filter(admin =>
      admin.username.toLowerCase().includes(keyword) ||
      (admin.realName && admin.realName.toLowerCase().includes(keyword))
    )
  }

  // 角色过滤
  if (filterRole.value !== '') {
    filtered = filtered.filter(admin => admin.role === filterRole.value)
  }

  // 状态过滤
  if (filterStatus.value !== '') {
    filtered = filtered.filter(admin => admin.status === filterStatus.value)
  }

  return filtered
})

// 方法
const loadAdmins = async () => {
  loading.value = true
  try {
    const response = await adminApi.admins.getPage(currentPage.value, pageSize.value)
    if (response.success) {
      admins.value = response.data || []
      totalCount.value = response.total || 0
    }
  } catch (error) {
    console.error('获取管理员列表失败:', error)
    ElMessage.error('获取管理员列表失败')
  } finally {
    loading.value = false
  }
}

const showAddDialog = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const editAdmin = (admin) => {
  isEdit.value = true
  Object.assign(adminForm, admin)
  dialogVisible.value = true
}

const saveAdmin = async () => {
  if (!adminFormRef.value) return

  try {
    await adminFormRef.value.validate()

    if (isEdit.value) {
      const response = await adminApi.admins.update(adminForm.id, adminForm)
      if (response.success) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadAdmins()
      }
    } else {
      const response = await adminApi.admins.create(adminForm)
      if (response.success) {
        ElMessage.success('添加成功')
        dialogVisible.value = false
        loadAdmins()
      }
    }
  } catch (error) {
    console.error('保存管理员失败:', error)
    ElMessage.error('保存失败，请重试')
  }
}

const deleteAdmin = async (admin) => {
  // 检查权限
  if (!adminStore.isSuperAdmin) {
    ElMessage.error('只有超级管理员才能删除管理员')
    return
  }

  // 不能删除自己
  if (admin.id === adminStore.currentAdminId) {
    ElMessage.error('不能删除自己')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确认删除管理员 ${admin.username}？`,
      '确认删除',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const response = await adminApi.admins.delete(admin.id)
    if (response.success) {
      ElMessage.success('删除成功')
      loadAdmins()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除管理员失败:', error)
      ElMessage.error('删除失败，请重试')
    }
  }
}

const toggleAdminStatus = async (admin) => {
  try {
    const response = await adminApi.admins.updateStatus(admin.id, !admin.status)
    if (response.success) {
      ElMessage.success(admin.status ? '禁用成功' : '启用成功')
      loadAdmins()
    }
  } catch (error) {
    console.error('切换管理员状态失败:', error)
    ElMessage.error('操作失败，请重试')
  }
}

const viewAdminDetail = (admin) => {
  selectedAdmin.value = admin
  detailDialogVisible.value = true
}

const searchAdmins = () => {
  // 搜索逻辑在计算属性中处理
}

const filterAdmins = () => {
  // 筛选逻辑在计算属性中处理
}

const refreshAdmins = () => {
  loadAdmins()
}

const resetForm = () => {
  Object.assign(adminForm, {
    id: null,
    username: '',
    password: '',
    realName: '',
    phone: '',
    email: '',
    role: 1,
    status: 1
  })
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadAdmins()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadAdmins()
}

const getRoleText = (role) => {
  const roles = ['', '普通管理员', '超级管理员']
  return roles[role] || '未知'
}

const formatTime = (timeStr) => {
  if (!timeStr) return '-'
  return new Date(timeStr).toLocaleString()
}

// 加载管理员统计信息
const loadStatistics = async () => {
  try {
    const response = await adminApi.admins.getStatistics()
    if (response.success) {
      const stats = response.data
      ElMessageBox.alert(
        `总管理员数: ${stats.totalAdmins}\n活跃管理员: ${stats.activeAdmins}\n今日登录: ${stats.todayLogins}\n7日活跃管理员: ${stats.activeAdminsLast7Days}\n\n角色分布:\n超级管理员: ${stats.roleDistribution.superAdmin}\n普通管理员: ${stats.roleDistribution.normalAdmin}`,
        '管理员统计',
        {
          confirmButtonText: '确定'
        }
      )
    }
  } catch (error) {
    console.error('获取统计信息失败:', error)
    ElMessage.error('获取统计信息失败')
  }
}

// 重置管理员密码
const resetPassword = async (admin) => {
  try {
    const { value } = await ElMessageBox.prompt(
      `为管理员 ${admin.username} (${admin.realName}) 设置新密码`,
      '重置密码',
      {
        confirmButtonText: '确认重置',
        cancelButtonText: '取消',
        inputPattern: /^.{6,}$/,
        inputErrorMessage: '密码长度不能少于6位',
        inputPlaceholder: '请输入新密码'
      }
    )

    if (value) {
      const response = await adminApi.admins.resetPassword(admin.id, value)
      if (response.success) {
        ElMessage.success('密码重置成功')
      } else {
        ElMessage.error(response.message || '密码重置失败')
      }
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('重置密码失败:', error)
      ElMessage.error('重置密码失败')
    }
  }
}

// 批量操作功能
const handleSelectionChange = (selection) => {
  selectedAdmins.value = selection
}

const batchDelete = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedAdmins.value.length} 个管理员吗？此操作不可恢复！`,
      '批量删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const ids = selectedAdmins.value.map(admin => admin.id)
    const data = await batchApi.batchDeleteAdmins(ids)

    if (data.success) {
      ElMessage.success(data.message)
      selectedAdmins.value = []
      loadAdmins()
    } else {
      ElMessage.error(data.message || '批量删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

const batchUpdateStatus = async (status) => {
  try {
    const statusText = status ? '启用' : '禁用'
    await ElMessageBox.confirm(
      `确定要${statusText}选中的 ${selectedAdmins.value.length} 个管理员吗？`,
      `批量${statusText}确认`,
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const ids = selectedAdmins.value.map(admin => admin.id)
    const data = await batchApi.batchUpdateAdminStatus(ids, status)

    if (data.success) {
      ElMessage.success(data.message)
      selectedAdmins.value = []
      loadAdmins()
    } else {
      ElMessage.error(data.message || `批量${statusText}失败`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量更新状态失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

const batchUpdateRole = async (role) => {
  try {
    const roleText = role === 2 ? '超级管理员' : '普通管理员'
    await ElMessageBox.confirm(
      `确定要将选中的 ${selectedAdmins.value.length} 个管理员设置为${roleText}吗？`,
      '批量设置角色确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const ids = selectedAdmins.value.map(admin => admin.id)
    const data = await batchApi.batchUpdateAdminRole(ids, role)

    if (data.success) {
      ElMessage.success(data.message)
      selectedAdmins.value = []
      loadAdmins()
    } else {
      ElMessage.error(data.message || '批量设置角色失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量更新角色失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

// 生命周期
onMounted(() => {
  loadAdmins()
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

.admins-admin {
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

.batch-operations {
  display: flex;
  gap: 0.75rem;
  align-items: center;
  padding: 0.5rem 1rem;
  background: #f5f7fa;
  border-radius: 6px;
  border: 2px solid var(--lab-bright-blue);
}

.selected-count {
  font-family: var(--font-display);
  font-weight: 600;
  color: var(--lab-deep-blue);
  font-size: 0.9rem;
  margin-right: 0.5rem;
}

.search-input {
  width: 16rem;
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

.action-btn {
  font-family: var(--font-display);
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  font-size: 0.75rem;
  padding: 0.5rem 0.75rem;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 2rem;
  background: white;
  border: 3px solid var(--lab-deep-blue);
}

.admin-pagination :deep(.el-pagination) {
  font-family: var(--font-body);
}

.admin-pagination :deep(.el-pagination button) {
  font-family: var(--font-display);
  font-weight: 700;
  text-transform: uppercase;
}

.admin-detail {
  padding: 2rem 0;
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

.admin-form :deep(.el-form-item__label) {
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

  .search-input,
  .filter-select {
    width: 100%;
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
