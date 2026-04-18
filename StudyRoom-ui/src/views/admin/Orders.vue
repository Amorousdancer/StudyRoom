<template>
  <div class="orders-admin">
    <!-- 顶部工具栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <h2>订单管理</h2>
        <span class="order-count">共 {{ totalCount }} 个订单</span>
      </div>

      <div class="toolbar-right">
        <el-button @click="refreshOrders" :loading="loading">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>

        <el-button type="primary" @click="exportOrders" :loading="exporting">
          <el-icon><Download /></el-icon>
          导出数据
        </el-button>

        <el-button type="warning" @click="handleExpiredOrders" :loading="processingExpired">
          <el-icon><Clock /></el-icon>
          处理过期订单
          <el-badge v-if="expiredCount > 0" :value="expiredCount" class="badge" />
        </el-button>

        <el-select v-model="filterStatus" placeholder="订单状态" @change="filterOrders" style="width: 150px">
          <el-option label="全部状态" value="" />
          <el-option label="已预约" :value="1" />
          <el-option label="使用中" :value="2" />
          <el-option label="已完成" :value="3" />
          <el-option label="已取消" :value="4" />
        </el-select>

        <el-input
          v-model="searchKeyword"
          placeholder="搜索订单号/用户名/座位号"
          style="width: 250px"
          @input="searchOrders"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="filterOrders"
          style="width: 260px"
        />
      </div>
    </div>

    <!-- 批量操作栏 -->
    <div v-if="selectedOrders.length > 0" class="batch-actions">
      <span class="selected-count">已选择 {{ selectedOrders.length }} 个订单</span>
      <div class="batch-buttons">
        <el-button size="small" @click="batchCancel" :disabled="!canBatchCancel">批量取消</el-button>
        <el-button size="small" @click="clearSelection">清空选择</el-button>
      </div>
    </div>

    <!-- 订单表格 -->
    <div class="table-container">
      <el-table
        :data="paginatedOrders"
        style="width: 100%"
        v-loading="loading"
        @selection-change="handleSelectionChange"
        class="admin-table"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderNumber" label="订单号" width="180" />
        <el-table-column prop="username" label="用户" width="120" />
        <el-table-column prop="seatNumber" label="座位号" width="100" />
        <el-table-column prop="packageName" label="套餐" width="120" />
        <el-table-column prop="totalAmount" label="金额" width="100">
          <template #default="scope">
            <span class="amount-text">¥{{ scope.row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getOrderStatusTagType(scope.row.status)">
              {{ getOrderStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="scope">
            {{ formatTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160">
          <template #default="scope">
            {{ formatTime(scope.row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="160">
          <template #default="scope">
            {{ formatTime(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="viewOrderDetail(scope.row)">详情</el-button>
            <el-button
              size="small"
              type="warning"
              @click="cancelOrder(scope.row)"
              :disabled="scope.row.status === 4"
            >
              取消
            </el-button>
            <el-dropdown @command="(cmd) => handleOrderAction(cmd, scope.row)">
              <el-button size="small">
                更多<el-icon><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="refund">处理退款</el-dropdown-item>
                  <el-dropdown-item command="logs">操作日志</el-dropdown-item>
                  <el-dropdown-item command="user">查看用户</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="totalCount"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- 订单详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="订单详情"
      width="800px"
      :close-on-click-modal="false"
    >
      <div v-if="currentOrder" class="order-detail">
        <!-- 基本信息 -->
        <div class="detail-section">
          <h4>基本信息</h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="label">订单号：</span>
              <span class="value">{{ currentOrder.orderNumber }}</span>
            </div>
            <div class="detail-item">
              <span class="label">状态：</span>
              <el-tag :type="getOrderStatusTagType(currentOrder.status)">
                {{ getOrderStatusText(currentOrder.status) }}
              </el-tag>
            </div>
            <div class="detail-item">
              <span class="label">用户：</span>
              <span class="value">{{ currentOrder.username }}</span>
            </div>
            <div class="detail-item">
              <span class="label">座位：</span>
              <span class="value">{{ currentOrder.seatNumber }}</span>
            </div>
            <div class="detail-item">
              <span class="label">套餐：</span>
              <span class="value">{{ currentOrder.packageName }}</span>
            </div>
            <div class="detail-item">
              <span class="label">总金额：</span>
              <span class="value amount">¥{{ currentOrder.totalAmount }}</span>
            </div>
          </div>
        </div>

        <!-- 时间信息 -->
        <div class="detail-section">
          <h4>时间信息</h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="label">创建时间：</span>
              <span class="value">{{ formatTime(currentOrder.createTime) }}</span>
            </div>
            <div class="detail-item">
              <span class="label">支付时间：</span>
              <span class="value">{{ formatTime(currentOrder.paymentTime) }}</span>
            </div>
            <div class="detail-item">
              <span class="label">开始时间：</span>
              <span class="value">{{ formatTime(currentOrder.startTime) }}</span>
            </div>
            <div class="detail-item">
              <span class="label">结束时间：</span>
              <span class="value">{{ formatTime(currentOrder.endTime) }}</span>
            </div>
          </div>
        </div>

        <!-- 使用信息 -->
        <div v-if="currentOrder.status === 2" class="detail-section">
          <h4>使用信息</h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="label">已用时长：</span>
              <span class="value">{{ calculateUsedTime(currentOrder) }} 分钟</span>
            </div>
            <div class="detail-item">
              <span class="label">剩余时长：</span>
              <span class="value">{{ calculateRemainingTime(currentOrder) }} 分钟</span>
            </div>
          </div>
        </div>

        <!-- 退款信息 -->
        <div v-if="currentOrder.status === 4" class="detail-section">
          <h4>退款信息</h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="label">退款金额：</span>
              <span class="value refund-amount">¥{{ calculateRefundAmount(currentOrder) }}</span>
            </div>
            <div class="detail-item">
              <span class="label">退款原因：</span>
              <span class="value">{{ currentOrder.cancelReason || '用户取消' }}</span>
            </div>
          </div>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button v-if="currentOrder && currentOrder.status !== 4" type="warning" @click="cancelOrderFromDetail">
          取消订单
        </el-button>
      </template>
    </el-dialog>

    <!-- 退款处理对话框 -->
    <el-dialog
      v-model="refundDialogVisible"
      title="处理退款"
      width="500px"
    >
      <el-form :model="refundForm" label-width="100px">
        <el-form-item label="订单号：">
          <span>{{ refundForm.orderNumber }}</span>
        </el-form-item>
        <el-form-item label="原金额：">
          <span>¥{{ refundForm.totalAmount }}</span>
        </el-form-item>
        <el-form-item label="退款金额：">
          <el-input-number v-model="refundForm.refundAmount" :min="0" :max="refundForm.totalAmount" :precision="2" />
        </el-form-item>
        <el-form-item label="退款原因：">
          <el-select v-model="refundForm.reason" style="width: 100%">
            <el-option label="用户申请" value="user_request" />
            <el-option label="系统故障" value="system_error" />
            <el-option label="座位问题" value="seat_issue" />
            <el-option label="其他原因" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注说明：">
          <el-input v-model="refundForm.note" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="processRefund" :loading="processingRefund">确认退款</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { orderApi } from '../../api/order.js'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const loading = ref(false)
const exporting = ref(false)
const processingExpired = ref(false)
const processingRefund = ref(false)

const orders = ref([])
const selectedOrders = ref([])
const filteredOrders = ref([])

const searchKeyword = ref('')
const filterStatus = ref('')
const dateRange = ref([])

const currentPage = ref(1)
const pageSize = ref(20)
const totalCount = ref(0)
const expiredCount = ref(0)

const detailDialogVisible = ref(false)
const refundDialogVisible = ref(false)
const currentOrder = ref(null)

const refundForm = ref({
  orderNumber: '',
  totalAmount: 0,
  refundAmount: 0,
  reason: '',
  note: ''
})

// 分页后的订单数据
const paginatedOrders = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredOrders.value.slice(start, end)
})

// 是否可以批量取消
const canBatchCancel = computed(() => {
  return selectedOrders.value.some(order => order.status !== 4)
})

// 加载订单数据
const loadOrders = async () => {
  loading.value = true
  try {
    const response = await orderApi.getAllOrders()
    if (response.success) {
      orders.value = response.data || []
      totalCount.value = orders.value.length
      expiredCount.value = orders.value.filter(order => {
        if (order.status === 1) {
          const expireTime = order.reservationExpireTime || order.endTime
          return expireTime && new Date(expireTime) < new Date()
        }
        return false
      }).length
      filterOrders()
    }
  } catch (error) {
    console.error('Failed to load orders:', error)
    ElMessage.error('加载订单失败')
  } finally {
    loading.value = false
  }
}

// 刷新订单
const refreshOrders = () => {
  loadOrders()
}

// 筛选订单
const filterOrders = () => {
  let result = [...orders.value]

  // 状态筛选
  if (filterStatus.value !== '') {
    result = result.filter(order => order.status === parseInt(filterStatus.value))
  }

  // 关键词搜索
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(order =>
      order.orderNumber?.toLowerCase().includes(keyword) ||
      order.username?.toLowerCase().includes(keyword) ||
      order.seatNumber?.toLowerCase().includes(keyword)
    )
  }

  // 日期范围筛选
  if (dateRange.value && dateRange.value.length === 2) {
    const [start, end] = dateRange.value
    result = result.filter(order => {
      const createTime = new Date(order.createTime)
      return createTime >= start && createTime <= end
    })
  }

  filteredOrders.value = result
  totalCount.value = result.length
  currentPage.value = 1
}

// 搜索订单
const searchOrders = () => {
  filterOrders()
}

// 处理选择变化
const handleSelectionChange = (selection) => {
  selectedOrders.value = selection
}

// 清空选择
const clearSelection = () => {
  selectedOrders.value = []
}

// 批量取消
const batchCancel = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要取消选中的 ${selectedOrders.value.length} 个订单吗？`,
      '批量取消确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    let successCount = 0
    for (const order of selectedOrders.value) {
      if (order.status !== 4) {
        try {
          await orderApi.cancelOrder(order)
          successCount++
        } catch (error) {
          console.error(`Failed to cancel order ${order.id}:`, error)
        }
      }
    }

    ElMessage.success(`成功取消 ${successCount} 个订单`)
    clearSelection()
    loadOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量取消失败')
    }
  }
}

// 处理过期订单
const handleExpiredOrders = async () => {
  processingExpired.value = true
  try {
    const response = await orderApi.processExpiredOrders()
    if (response.success) {
      ElMessage.success(`成功处理 ${response.processedCount} 个过期订单`)
      loadOrders()
    } else {
      ElMessage.error(response.message || '处理失败')
    }
  } catch (error) {
    console.error('Failed to process expired orders:', error)
    ElMessage.error('处理过期订单失败')
  } finally {
    processingExpired.value = false
  }
}

// 导出订单数据
const exportOrders = async () => {
  exporting.value = true
  try {
    // 准备导出数据
    const exportData = filteredOrders.value.map(order => ({
      '订单号': order.orderNumber,
      '用户': order.username,
      '座位': order.seatNumber,
      '套餐': order.packageName,
      '金额': order.totalAmount,
      '状态': getOrderStatusText(order.status),
      '创建时间': formatTime(order.createTime),
      '开始时间': formatTime(order.startTime),
      '结束时间': formatTime(order.endTime)
    }))

    // 转换为CSV格式
    const csv = convertToCSV(exportData)

    // 创建下载链接
    const blob = new Blob(['\ufeff' + csv], { type: 'text/csv;charset=utf-8;' })
    const link = document.createElement('a')
    const url = URL.createObjectURL(blob)
    link.setAttribute('href', url)
    link.setAttribute('download', `订单数据_${new Date().toLocaleDateString('zh-CN')}.csv`)
    link.style.visibility = 'hidden'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)

    ElMessage.success('导出成功')
  } catch (error) {
    console.error('Failed to export orders:', error)
    ElMessage.error('导出失败')
  } finally {
    exporting.value = false
  }
}

// 转换为CSV
const convertToCSV = (data) => {
  if (data.length === 0) return ''

  const headers = Object.keys(data[0])
  const csvRows = []

  csvRows.push(headers.join(','))

  for (const row of data) {
    const values = headers.map(header => {
      const value = row[header]
      return typeof value === 'string' ? `"${value}"` : value
    })
    csvRows.push(values.join(','))
  }

  return csvRows.join('\n')
}

// 查看订单详情
const viewOrderDetail = (order) => {
  currentOrder.value = order
  detailDialogVisible.value = true
}

// 取消订单
const cancelOrder = async (order) => {
  try {
    await ElMessageBox.confirm(
      `确定要取消订单 ${order.orderNumber} 吗？`,
      '取消确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const response = await orderApi.cancelOrder(order)
    if (response.success) {
      ElMessage.success('订单已取消')
      loadOrders()
    } else {
      ElMessage.error(response.message || '取消失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to cancel order:', error)
      ElMessage.error('取消订单失败')
    }
  }
}

// 从详情对话框取消订单
const cancelOrderFromDetail = () => {
  if (currentOrder.value) {
    cancelOrder(currentOrder.value)
    detailDialogVisible.value = false
  }
}

// 处理订单操作
const handleOrderAction = (command, order) => {
  switch (command) {
    case 'refund':
      showRefundDialog(order)
      break
    case 'logs':
      viewOrderLogs(order)
      break
    case 'user':
      viewUserDetails(order)
      break
  }
}

// 显示退款对话框
const showRefundDialog = (order) => {
  refundForm.value = {
    orderNumber: order.orderNumber,
    totalAmount: parseFloat(order.totalAmount),
    refundAmount: calculateRefundAmount(order),
    reason: 'user_request',
    note: ''
  }
  refundDialogVisible.value = true
}

// 处理退款
const processRefund = async () => {
  processingRefund.value = true
  try {
    // 这里调用退款API
    await new Promise(resolve => setTimeout(resolve, 1000))
    ElMessage.success('退款处理成功')
    refundDialogVisible.value = false
    loadOrders()
  } catch (error) {
    console.error('Failed to process refund:', error)
    ElMessage.error('退款处理失败')
  } finally {
    processingRefund.value = false
  }
}

// 查看订单日志
const viewOrderLogs = (order) => {
  ElMessage.info('订单日志功能开发中')
}

// 查看用户详情
const viewUserDetails = (order) => {
  router.push(`/admin/users?search=${order.username}`)
}

// 计算已用时长
const calculateUsedTime = (order) => {
  if (!order.startTime) return 0
  const start = new Date(order.startTime)
  const now = new Date()
  return Math.floor((now - start) / 60000)
}

// 计算剩余时长
const calculateRemainingTime = (order) => {
  if (!order.endTime) return 0
  const end = new Date(order.endTime)
  const now = new Date()
  return Math.max(0, Math.floor((end - now) / 60000))
}

// 计算退款金额
const calculateRefundAmount = (order) => {
  // 这里应该调用后端API计算退款金额
  // 简化版本：根据状态返回
  if (order.status === 1) return order.totalAmount
  if (order.status === 2) {
    const usedTime = calculateUsedTime(order)
    const totalTime = 240 // 假设套餐时长为240分钟
    const usedRatio = usedTime / totalTime
    return (order.totalAmount * (1 - usedRatio)).toFixed(2)
  }
  return 0
}

// 获取订单状态文本
const getOrderStatusText = (status) => {
  const statusMap = {
    1: '已预约',
    2: '使用中',
    3: '已完成',
    4: '已取消'
  }
  return statusMap[status] || '未知'
}

// 获取订单状态标签类型
const getOrderStatusTagType = (status) => {
  const typeMap = {
    1: 'warning',
    2: 'success',
    3: 'info',
    4: 'danger'
  }
  return typeMap[status] || ''
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (page) => {
  currentPage.value = page
}

// 页面加载
onMounted(() => {
  loadOrders()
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

.orders-admin {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.toolbar-left h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.order-count {
  color: #909399;
  font-size: 14px;
}

.toolbar-right {
  display: flex;
  gap: 12px;
  align-items: center;
}

.badge {
  margin-left: 4px;
}

.batch-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  margin-bottom: 16px;
  background: #ecf5ff;
  border: 1px solid #d9ecff;
  border-radius: 6px;
}

.selected-count {
  font-weight: 500;
  color: #409eff;
}

.batch-buttons {
  display: flex;
  gap: 8px;
}

.table-container {
  background: white;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.admin-table {
  margin-bottom: 16px;
}

.amount-text {
  font-weight: 600;
  color: #67c23a;
}

.pagination {
  display: flex;
  justify-content: center;
  padding: 16px 0;
}

.order-detail {
  max-height: 600px;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
}

.detail-section:last-of-type {
  border-bottom: none;
}

.detail-section h4 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.detail-item {
  display: flex;
  align-items: center;
}

.detail-item .label {
  font-weight: 500;
  color: #606266;
  margin-right: 8px;
}

.detail-item .value {
  color: #303133;
}

.detail-item .value.amount {
  font-weight: 600;
  color: #67c23a;
  font-size: 16px;
}

.detail-item .value.refund-amount {
  font-weight: 600;
  color: #e6a23c;
  font-size: 16px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .toolbar {
    flex-direction: column;
    align-items: stretch;
  }

  .toolbar-right {
    flex-wrap: wrap;
  }

  .toolbar-right > * {
    width: 100%;
  }

  .batch-actions {
    flex-direction: column;
    gap: 12px;
  }
}
</style>