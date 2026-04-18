<template>
  <div class="broadcast-notification">
    <!-- Toolbar -->
    <div class="toolbar">
      <div class="toolbar-left">
        <div class="page-title">
          <div class="title-icon">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path d="M11 5.882V19.24a1.76 1.76 0 01-3.417.592l-2.147-6.15M18 13a3 3 0 100-6M5.436 13.683A4.001 4.001 0 017 6h1.832c4.1 0 7.625-1.234 9.168-3v14c-1.543-1.766-5.067-3-9.168-3H7a3.988 3.988 0 01-1.564-.317z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
            </svg>
          </div>
          <div>
            <h2>广播通知</h2>
            <p class="page-description">向所有用户或指定用户发送系统通知</p>
          </div>
        </div>
      </div>

      <div class="toolbar-right">
        <el-button @click="loadHistory" class="tool-button">
          <el-icon><Refresh /></el-icon>
          刷新历史
        </el-button>
      </div>
    </div>

    <!-- Broadcast Form Card -->
    <div class="form-section">
      <div class="section-header">
        <div class="section-title">发送通知</div>
      </div>

      <el-form
        ref="broadcastFormRef"
        :model="broadcastForm"
        :rules="broadcastRules"
        label-width="120px"
        class="broadcast-form"
      >
        <el-form-item label="通知类型" prop="type">
          <el-select v-model="broadcastForm.type" placeholder="选择通知类型" class="lab-input-custom">
            <el-option label="系统提醒" :value="1" />
            <el-option label="系统通知" :value="2" />
            <el-option label="活动通知" :value="3" />
            <el-option label="维护通知" :value="4" />
            <el-option label="重要公告" :value="5" />
            <el-option label="其他通知" :value="6" />
          </el-select>
        </el-form-item>

        <el-form-item label="通知标题" prop="title">
          <el-input
            v-model="broadcastForm.title"
            placeholder="输入通知标题"
            maxlength="100"
            show-word-limit
            class="lab-input-custom"
          />
        </el-form-item>

        <el-form-item label="通知内容" prop="content">
          <el-input
            v-model="broadcastForm.content"
            type="textarea"
            :rows="6"
            placeholder="输入通知内容"
            maxlength="500"
            show-word-limit
            class="lab-input-custom"
          />
        </el-form-item>

        <el-form-item label="发送范围" prop="targetType">
          <el-radio-group v-model="broadcastForm.targetType" @change="handleTargetTypeChange">
            <el-radio :label="'all'">所有用户</el-radio>
            <el-radio :label="'selected'">指定用户</el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- User Selection -->
        <el-form-item v-if="broadcastForm.targetType === 'selected'" label="选择用户" prop="selectedUsers">
          <div class="user-selection">
            <el-select
              v-model="broadcastForm.selectedUsers"
              multiple
              filterable
              placeholder="选择要发送通知的用户"
              class="lab-input-custom"
              :loading="usersLoading"
            >
              <el-option
                v-for="user in users"
                :key="user.id"
                :label="`${user.username} (${user.nickname || user.realName || '未设置'})`"
                :value="user.id"
              />
            </el-select>
            <div class="user-count">
              已选择 {{ broadcastForm.selectedUsers.length }} 个用户
            </div>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            :loading="sending"
            @click="handleSendNotification"
            class="add-button"
          >
            {{ sending ? '发送中...' : '发送通知' }}
          </el-button>
          <el-button @click="handleReset" class="tool-button">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- History Section -->
    <div class="history-section">
      <div class="section-header">
        <div class="section-title">发送历史</div>
      </div>

      <div class="table-container">
        <el-table :data="historyList" v-loading="historyLoading" style="width: 100%" class="admin-table">
          <el-table-column prop="type" label="类型" width="100">
            <template #default="scope">
              <el-tag :type="getTypeTagType(scope.row.type)">
                {{ getTypeText(scope.row.type) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="title" label="标题" min-width="150" />
          <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
          <el-table-column prop="targetType" label="发送范围" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.targetType === 'all' ? 'success' : 'info'">
                {{ scope.row.targetType === 'all' ? '所有用户' : '指定用户' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="successCount" label="发送成功" width="100" />
          <el-table-column prop="createTime" label="发送时间" width="180">
            <template #default="scope">
              {{ formatDateTime(scope.row.createTime) }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { notificationApi } from '@/api/notification.js'
import { userApi } from '@/api/user.js'

// 响应式数据
const broadcastFormRef = ref()
const sending = ref(false)
const usersLoading = ref(false)
const historyLoading = ref(false)
const users = ref([])
const historyList = ref([])

// 表单数据
const broadcastForm = reactive({
  type: 2, // 默认系统通知
  title: '',
  content: '',
  targetType: 'all', // all-所有用户, selected-指定用户
  selectedUsers: []
})

// 表单验证规则
const broadcastRules = {
  type: [
    { required: true, message: '请选择通知类型', trigger: 'change' }
  ],
  title: [
    { required: true, message: '请输入通知标题', trigger: 'blur' },
    { min: 1, max: 100, message: '标题长度在 1 到 100 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入通知内容', trigger: 'blur' },
    { min: 1, max: 500, message: '内容长度在 1 到 500 个字符', trigger: 'blur' }
  ],
  targetType: [
    { required: true, message: '请选择发送范围', trigger: 'change' }
  ],
  selectedUsers: [
    {
      validator: (rule, value, callback) => {
        if (broadcastForm.targetType === 'selected' && (!value || value.length === 0)) {
          callback(new Error('请选择至少一个用户'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ]
}

// 获取通知类型文本
const getTypeText = (type) => {
  const typeMap = {
    1: '系统提醒',
    2: '系统通知',
    3: '活动通知',
    4: '维护通知',
    5: '重要公告',
    6: '其他通知'
  }
  return typeMap[type] || '未知'
}

// 获取通知类型标签类型
const getTypeTagType = (type) => {
  const typeMap = {
    1: 'warning',
    2: 'info',
    3: 'success',
    4: 'danger',
    5: 'danger',
    6: ''
  }
  return typeMap[type] || ''
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN')
}

// 处理发送范围变化
const handleTargetTypeChange = (value) => {
  if (value === 'all') {
    broadcastForm.selectedUsers = []
  }
}

// 加载用户列表
const loadUsers = async () => {
  try {
    usersLoading.value = true
    const response = await userApi.getUsers({ page: 1, size: 1000 })
    console.log('用户列表响应:', response)

    // 由于响应拦截器已经处理了success检查，这里直接使用response
    if (response && response.success) {
      users.value = response.data || []
      console.log('加载用户成功:', users.value.length, '个用户')
    } else {
      const errorMsg = response?.message || '未知错误'
      console.error('API返回错误:', response)
      ElMessage.error('加载用户列表失败: ' + errorMsg)
    }
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败: ' + (error.message || '网络错误'))
  } finally {
    usersLoading.value = false
  }
}

// 发送通知
const handleSendNotification = async () => {
  try {
    // 表单验证
    await broadcastFormRef.value.validate()

    // 确认发送
    const targetText = broadcastForm.targetType === 'all' ? '所有用户' : `${broadcastForm.selectedUsers.length}个指定用户`
    await ElMessageBox.confirm(
      `确定要向${targetText}发送通知吗？`,
      '确认发送',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    sending.value = true

    // 准备请求数据
    const requestData = {
      type: broadcastForm.type,
      title: broadcastForm.title,
      content: broadcastForm.content
    }

    let response
    if (broadcastForm.targetType === 'all') {
      // 发送给所有用户
      console.log('发送广播通知给所有用户:', requestData)
      response = await notificationApi.broadcastToAllUsers(requestData)
    } else {
      // 发送给指定用户
      requestData.userIds = broadcastForm.selectedUsers
      console.log('发送广播通知给指定用户:', requestData)
      response = await notificationApi.broadcastToUsers(requestData)
    }

    console.log('广播通知响应:', response)

    if (response && response.success) {
      ElMessage.success(response.message)
      // 添加到历史记录
      historyList.value.unshift({
        type: broadcastForm.type,
        title: broadcastForm.title,
        content: broadcastForm.content,
        targetType: broadcastForm.targetType,
        successCount: response.successCount || 0,
        createTime: new Date().toISOString()
      })
      // 重置表单
      handleReset()
    } else {
      ElMessage.error(response?.message || '发送失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('发送通知失败:', error)
      ElMessage.error('发送通知失败')
    }
  } finally {
    sending.value = false
  }
}

// 重置表单
const handleReset = () => {
  broadcastFormRef.value?.resetFields()
  broadcastForm.type = 2
  broadcastForm.targetType = 'all'
  broadcastForm.selectedUsers = []
}

// 加载历史记录
const loadHistory = () => {
  // 这里可以从后端加载历史记录，暂时使用本地存储
  const history = localStorage.getItem('broadcast_history')
  if (history) {
    try {
      historyList.value = JSON.parse(history)
    } catch (error) {
      console.error('解析历史记录失败:', error)
    }
  }
}

// 保存历史记录到本地存储
const saveHistory = () => {
  localStorage.setItem('broadcast_history', JSON.stringify(historyList.value))
}

// 监听历史记录变化，自动保存
watch(historyList, saveHistory, { deep: true })

// 组件挂载时加载数据
onMounted(() => {
  loadUsers()
  loadHistory()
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

.broadcast-notification {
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
  flex: 1;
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
  flex-shrink: 0;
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

.page-description {
  margin: 0.25rem 0 0 0;
  font-family: var(--font-body);
  font-size: 0.875rem;
  color: var(--lab-warm-gray);
}

.toolbar-right {
  display: flex;
  gap: 1rem;
  align-items: center;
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

.form-section,
.history-section {
  background: white;
  border: 3px solid var(--lab-deep-blue);
  padding: 2rem;
  position: relative;
}

.form-section::before,
.history-section::before {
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

.section-header {
  margin-bottom: 1.5rem;
}

.section-title {
  font-family: var(--font-display);
  font-size: 1.25rem;
  font-weight: 700;
  color: var(--lab-deep-blue);
  text-transform: uppercase;
  letter-spacing: 0.05em;
  padding-bottom: 0.75rem;
  border-bottom: 3px solid var(--lab-accent-yellow);
}

.broadcast-form {
  max-width: 50rem;
}

.user-selection {
  width: 100%;
}

.user-count {
  margin-top: 0.5rem;
  font-family: var(--font-body);
  font-size: 0.75rem;
  color: var(--lab-warm-gray);
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.table-container {
  margin-top: 0;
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

:deep(.el-textarea__inner) {
  background: white;
  border: 2px solid var(--lab-warm-gray);
  box-shadow: none;
  transition: all 0.3s var(--lab-transition-sharp);
  font-family: var(--font-body);
}

:deep(.el-textarea__inner):hover {
  border-color: var(--lab-deep-blue);
}

:deep(.el-textarea__inner):focus {
  border-color: var(--lab-deep-blue);
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

/* Element Plus select customization */
:deep(.el-select .el-input__wrapper) {
  background: white;
  border: 2px solid var(--lab-warm-gray);
}

:deep(.el-select:hover .el-input__wrapper) {
  border-color: var(--lab-deep-blue);
}

/* Element Plus radio customization */
:deep(.el-radio__input.is-checked .el-radio__inner) {
  background-color: var(--lab-bright-blue);
  border-color: var(--lab-bright-blue);
}

/* Responsive */
@media (max-width: 1024px) {
  .toolbar {
    flex-direction: column;
    gap: 1.5rem;
    align-items: stretch;
  }

  .toolbar-left {
    flex-wrap: wrap;
  }

  .broadcast-form {
    max-width: 100%;
  }
}

@media (max-width: 768px) {
  .page-title h2 {
    font-size: 1.5rem;
  }

  .toolbar-left {
    flex-wrap: wrap;
  }

  .title-icon {
    width: 2.5rem;
    height: 2.5rem;
  }
}
</style>
