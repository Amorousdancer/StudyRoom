<template>
  <div class="admin-profile">
    <!-- Toolbar -->
    <div class="toolbar">
      <div class="toolbar-left">
        <div class="page-title">
          <div class="title-icon">👤</div>
          <h2>个人中心</h2>
        </div>
      </div>

      <div class="toolbar-right">
        <el-button @click="loadWorkbenchData" class="tool-button">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <!-- 工作台数据 -->
    <div v-if="workbenchData" class="workbench-container">
      <!-- 个人信息卡片 -->
      <div class="info-card">
        <div class="card-header">
          <h3>个人信息</h3>
        </div>
        <div class="card-body">
          <div class="profile-header">
            <div class="avatar">
              <el-avatar :size="80" :icon="UserFilled" />
            </div>
            <div class="profile-info">
              <h3>{{ workbenchData.adminInfo?.realName }}</h3>
              <p class="username">@{{ workbenchData.adminInfo?.username }}</p>
              <el-tag :type="workbenchData.adminInfo?.role === 2 ? 'danger' : 'primary'" size="large">
                {{ getRoleText(workbenchData.adminInfo?.role) }}
              </el-tag>
            </div>
          </div>
          <div class="profile-details">
            <div class="detail-row">
              <span class="label">用户名：</span>
              <span class="value">{{ workbenchData.adminInfo?.username }}</span>
            </div>
            <div class="detail-row">
              <span class="label">真实姓名：</span>
              <span class="value">{{ workbenchData.adminInfo?.realName }}</span>
            </div>
            <div class="detail-row">
              <span class="label">手机号：</span>
              <span class="value">{{ workbenchData.adminInfo?.phone || '未设置' }}</span>
            </div>
            <div class="detail-row">
              <span class="label">邮箱：</span>
              <span class="value">{{ workbenchData.adminInfo?.email || '未设置' }}</span>
            </div>
            <div class="detail-row">
              <span class="label">最后登录：</span>
              <span class="value">{{ formatTime(workbenchData.adminInfo?.lastLoginTime) }}</span>
            </div>
            <div class="detail-row">
              <span class="label">创建时间：</span>
              <span class="value">{{ formatTime(workbenchData.adminInfo?.createTime) }}</span>
            </div>
          </div>
          <div class="profile-actions">
            <el-button type="primary" @click="showEditDialog">编辑资料</el-button>
            <el-button @click="showPasswordDialog">修改密码</el-button>
          </div>
        </div>
      </div>

      <!-- 统计卡片 -->
      <div class="stats-cards">
        <div class="stat-card">
          <div class="stat-icon">📊</div>
          <div class="stat-info">
            <div class="stat-value">{{ workbenchData.todayOperations }}</div>
            <div class="stat-label">今日操作次数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">👥</div>
          <div class="stat-info">
            <div class="stat-value">{{ workbenchData.systemStats?.totalAdmins || 0 }}</div>
            <div class="stat-label">管理员总数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">🔥</div>
          <div class="stat-info">
            <div class="stat-value">{{ workbenchData.systemStats?.activeAdminsLast7Days || 0 }}</div>
            <div class="stat-label">7日活跃管理员</div>
          </div>
        </div>
      </div>

      <!-- 最近操作 -->
      <div class="recent-logs-card">
        <div class="card-header">
          <h3>最近操作</h3>
        </div>
        <div class="card-body">
          <el-timeline v-if="workbenchData.recentLogs && workbenchData.recentLogs.length > 0">
            <el-timeline-item
              v-for="log in workbenchData.recentLogs"
              :key="log.id"
              :timestamp="formatTime(log.createTime)"
              placement="top"
            >
              <el-card>
                <h4>{{ log.operation }}</h4>
                <p>{{ log.description }}</p>
                <div class="log-meta">
                  <span>IP: {{ log.ipAddress || '未知' }}</span>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无操作记录" />
        </div>
      </div>
    </div>

    <!-- 编辑资料对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑个人资料"
      width="500px"
      class="admin-dialog"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="100px"
      >
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="editForm.realName" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveProfile">保存</el-button>
      </template>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog
      v-model="passwordDialogVisible"
      title="修改密码"
      width="500px"
      class="admin-dialog"
    >
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="100px"
      >
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="changePassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UserFilled } from '@element-plus/icons-vue'
import { adminApi } from '@/api/admin.js'
import { useAdminStore } from '@/store/admin.js'
import request from '@/api/request.js'

const adminStore = useAdminStore()

// 响应式数据
const workbenchData = ref(null)
const editDialogVisible = ref(false)
const passwordDialogVisible = ref(false)

// 编辑表单
const editForm = reactive({
  realName: '',
  phone: '',
  email: ''
})

const editRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

// 密码表单
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 加载工作台数据
const loadWorkbenchData = async () => {
  try {
    if (!adminStore.currentAdminId) {
      ElMessage.error('未登录或登录已过期')
      return
    }

    const data = await request.get(`/admin/workbench/${adminStore.currentAdminId}`)

    if (data.success) {
      workbenchData.value = data.data
    } else {
      ElMessage.error(data.message || '加载工作台数据失败')
    }
  } catch (error) {
    console.error('加载工作台数据失败:', error)
    ElMessage.error('加载工作台数据失败')
  }
}

// 显示编辑对话框
const showEditDialog = () => {
  if (workbenchData.value?.adminInfo) {
    editForm.realName = workbenchData.value.adminInfo.realName || ''
    editForm.phone = workbenchData.value.adminInfo.phone || ''
    editForm.email = workbenchData.value.adminInfo.email || ''
  }
  editDialogVisible.value = true
}

// 保存个人资料
const saveProfile = async () => {
  try {
    const response = await adminApi.admins.update(
      adminStore.currentAdminId,
      editForm
    )

    if (response.success) {
      ElMessage.success('个人资料更新成功')
      editDialogVisible.value = false
      loadWorkbenchData()
    } else {
      ElMessage.error(response.message || '更新失败')
    }
  } catch (error) {
    console.error('更新个人资料失败:', error)
    ElMessage.error('更新个人资料失败')
  }
}

// 显示密码对话框
const showPasswordDialog = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordDialogVisible.value = true
}

// 修改密码
const changePassword = async () => {
  try {
    const response = await adminApi.admins.updatePassword(
      adminStore.currentAdminId,
      passwordForm.oldPassword,
      passwordForm.newPassword
    )

    if (response.success) {
      ElMessage.success('密码修改成功')
      passwordDialogVisible.value = false
    } else {
      ElMessage.error(response.message || '密码修改失败')
    }
  } catch (error) {
    console.error('修改密码失败:', error)
    ElMessage.error('修改密码失败')
  }
}

// 获取角色文本
const getRoleText = (role) => {
  const roles = ['', '普通管理员', '超级管理员']
  return roles[role] || '未知'
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

// 页面加载时执行
onMounted(() => {
  loadWorkbenchData()
})
</script>

<style scoped>
/* 图标修复 */
:deep(.el-icon) {
  width: 1em;
  height: 1em;
}
:deep(.el-icon svg) {
  width: 1em !important;
  height: 1em !important;
}

.admin-profile {
  padding: 20px;
}

.workbench-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.card-header {
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.card-header h3 {
  margin: 0;
  font-size: 1.1rem;
  color: #333;
}

.card-body {
  padding: 20px;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
}

.avatar {
  flex-shrink: 0;
}

.profile-info {
  flex: 1;
}

.profile-info h3 {
  margin: 0 0 5px 0;
  font-size: 1.3rem;
  color: #333;
}

.username {
  margin: 0 0 10px 0;
  color: #666;
  font-size: 0.9rem;
}

.profile-details {
  margin-bottom: 20px;
}

.detail-row {
  display: flex;
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-row .label {
  width: 100px;
  color: #666;
  font-weight: 500;
}

.detail-row .value {
  flex: 1;
  color: #333;
}

.profile-actions {
  display: flex;
  gap: 10px;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}

.stat-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  font-size: 2rem;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 1.8rem;
  font-weight: bold;
  color: #333;
  line-height: 1;
}

.stat-label {
  font-size: 0.9rem;
  color: #666;
  margin-top: 5px;
}

.recent-logs-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.recent-logs-card .card-body {
  padding: 20px;
}

.log-meta {
  margin-top: 10px;
  font-size: 0.85rem;
  color: #999;
}

.el-card h4 {
  margin: 0 0 10px 0;
  font-size: 1rem;
  color: #333;
}

.el-card p {
  margin: 0;
  color: #666;
}
</style>