<template>
  <div class="operation-logs">
    <!-- Toolbar -->
    <div class="toolbar">
      <div class="toolbar-left">
        <div class="page-title">
          <div class="title-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.707.293H19a2 2 0 012 2v11a2 2 0 01-2 2z" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </div>
          <div>
            <h2>操作日志</h2>
            <p class="page-description">查看系统操作记录</p>
          </div>
        </div>
      </div>

      <div class="toolbar-right">
        <el-button @click="loadLogs" class="tool-button">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>

        <el-button @click="showStatistics" class="tool-button">
          <el-icon><DataAnalysis /></el-icon>
          统计
        </el-button>
      </div>
    </div>

    <!-- Statistics Cards -->
    <div v-if="statistics" class="statistics-container">
      <div class="stat-card">
        <div class="stat-icon today">📊</div>
        <div class="stat-info">
          <div class="stat-value">{{ statistics.todayOperations }}</div>
          <div class="stat-label">今日操作</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon active">👥</div>
        <div class="stat-info">
          <div class="stat-value">{{ statistics.activeAdminsLast7Days }}</div>
          <div class="stat-label">7日活跃管理员</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon total">📝</div>
        <div class="stat-info">
          <div class="stat-value">{{ statistics.totalLogs }}</div>
          <div class="stat-label">总日志数</div>
        </div>
      </div>
    </div>

    <!-- Logs Table -->
    <div class="table-container">
      <el-table :data="logs" v-loading="loading" class="admin-table" stripe>
        <el-table-column prop="id" label="日志ID" width="80" />
        <el-table-column prop="adminId" label="管理员ID" width="100" />
        <el-table-column prop="operation" label="操作类型" width="150">
          <template #default="scope">
            <el-tag :type="getOperationTagType(scope.row.operation)">
              {{ scope.row.operation }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="操作描述" min-width="300" />
        <el-table-column prop="ipAddress" label="IP地址" width="140" />
        <el-table-column prop="createTime" label="操作时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.createTime) }}
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- Statistics Dialog -->
    <el-dialog
      v-model="statisticsVisible"
      title="操作日志统计"
      width="600px"
      class="admin-dialog"
    >
      <div v-if="statistics" class="statistics-dialog">
        <div class="stat-row">
          <span class="stat-label">今日操作次数：</span>
          <span class="stat-value">{{ statistics.todayOperations }}</span>
        </div>
        <div class="stat-row">
          <span class="stat-label">最近7天活跃管理员：</span>
          <span class="stat-value">{{ statistics.activeAdminsLast7Days }}</span>
        </div>
        <div class="stat-row">
          <span class="stat-label">总日志数量：</span>
          <span class="stat-value">{{ statistics.totalLogs }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { operationLogApi } from '@/api/operationLog'

// 响应式数据
const logs = ref([])
const loading = ref(false)
const statistics = ref(null)
const statisticsVisible = ref(false)

// 分页
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

// 加载操作日志
const loadLogs = async () => {
  loading.value = true
  try {
    const response = await operationLogApi.getAll(currentPage.value, pageSize.value)
    if (response.success) {
      logs.value = response.data || []
      total.value = response.total || 0
    } else {
      ElMessage.error(response.message || '加载操作日志失败')
    }
  } catch (error) {
    console.error('加载操作日志失败:', error)
    ElMessage.error('加载操作日志失败')
  } finally {
    loading.value = false
  }
}

// 显示统计信息
const showStatistics = async () => {
  try {
    const response = await operationLogApi.getStatistics()
    if (response.success) {
      statistics.value = response.data
      statisticsVisible.value = true
    } else {
      ElMessage.error(response.message || '获取统计信息失败')
    }
  } catch (error) {
    console.error('获取统计信息失败:', error)
    ElMessage.error('获取统计信息失败')
  }
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

// 获取操作标签类型
const getOperationTagType = (operation) => {
  const typeMap = {
    '管理员登录': 'success',
    '管理员注册': 'primary',
    '删除管理员': 'danger',
    '更新管理员信息': 'warning',
    '更新管理员状态': 'warning',
    '密码重置': 'info',
    '批量删除管理员': 'danger',
    '批量更新管理员状态': 'warning',
    '批量更新管理员角色': 'warning',
    '添加座位': 'primary',
    '删除座位': 'danger',
    '更新座位': 'warning',
    '更新座位状态': 'warning',
    '添加套餐': 'primary',
    '删除套餐': 'danger',
    '更新套餐': 'warning',
    '用户充值': 'success',
    '用户扣费': 'warning',
    '广播通知': 'primary',
    '定向广播通知': 'primary',
    '处理过期订单': 'info'
  }
  return typeMap[operation] || 'info'
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  loadLogs()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadLogs()
}

// 页面加载时执行
onMounted(() => {
  loadLogs()
  // 自动加载统计信息
  showStatistics()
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

.operation-logs {
  padding: 20px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 20px 24px;
  background: white;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
}

.toolbar-left {
  display: flex;
  align-items: center;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 16px;
}

.title-icon {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.title-icon svg {
  width: 24px;
  height: 24px;
  color: white;
}

.page-title h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
}

.page-description {
  margin: 4px 0 0 0;
  font-size: 14px;
  color: #6b7280;
}

.toolbar-right {
  display: flex;
  gap: 12px;
}

.tool-button {
  display: flex;
  align-items: center;
  gap: 8px;
}

.tool-button .el-icon {
  color: inherit;
}

.table-container {
  background: white;
  border-radius: 12px;
  padding: 20px;
  border: 1px solid #e5e7eb;
}

.admin-table {
  width: 100%;
}

.statistics-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  border: 1px solid #e5e7eb;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
}

.stat-card:nth-child(1)::before {
  background: linear-gradient(90deg, #667eea, #764ba2);
}

.stat-card:nth-child(2)::before {
  background: linear-gradient(90deg, #3b82f6, #60a5fa);
}

.stat-card:nth-child(3)::before {
  background: linear-gradient(90deg, #10b981, #34d399);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  flex-shrink: 0;
}

.stat-icon.today {
  background: linear-gradient(135deg, #667eea15 0%, #764ba215 100%);
}

.stat-icon.active {
  background: #dbeafe;
}

.stat-icon.total {
  background: #d1fae5;
}

.stat-info {
  flex: 1;
}

.stat-info .stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  line-height: 1.2;
}

.stat-info .stat-label {
  font-size: 13px;
  color: #6b7280;
  margin-top: 4px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.statistics-dialog .stat-row {
  display: flex;
  justify-content: space-between;
  padding: 15px 0;
  border-bottom: 1px solid #eee;
}

.statistics-dialog .stat-row:last-child {
  border-bottom: none;
}

.stat-label {
  font-weight: 500;
  color: #666;
}

.stat-value {
  font-weight: bold;
  color: #333;
}
</style>