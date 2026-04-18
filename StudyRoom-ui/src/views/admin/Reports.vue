<template>
  <div class="admin-page reports-admin">
    <!-- 工具栏 -->
    <div class="admin-toolbar">
      <div class="admin-toolbar-left">
        <h1 class="admin-toolbar-title">数据报表</h1>
        <span class="admin-toolbar-subtitle">查看系统运营数据分析</span>
      </div>
      <div class="admin-toolbar-right">
        <button @click="exportReport" class="admin-button admin-button-primary" :disabled="!reportData">
          <svg class="btn-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15v4a2 2 0 01-2 2H5a2 2 0 01-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>
          导出报表
        </button>
        <button @click="refreshReport" class="admin-button admin-button-secondary" :disabled="loading">
          {{ loading ? '加载中...' : '刷新' }}
        </button>
      </div>
    </div>

    <!-- 筛选条件 -->
    <div class="filter-bar">
      <div class="filter-group">
        <select v-model="filterForm.reportType" @change="onReportTypeChange" class="filter-select">
          <option value="revenue">收入报表</option>
          <option value="customer-flow">客流报表</option>
          <option value="seat-utilization">座位利用率</option>
          <option value="user-activity">用户活跃度</option>
        </select>
        <el-date-picker
          v-model="filterForm.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="onDateRangeChange"
          class="date-picker"
        />
      </div>
      <button @click="generateReport" class="admin-button admin-button-primary" :disabled="loading">
        <svg class="btn-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
        {{ loading ? '生成中...' : '生成报表' }}
      </button>
    </div>

    <!-- 报表内容 -->
    <div v-if="reportData" class="report-content">
      <!-- 收入报表 -->
      <template v-if="filterForm.reportType === 'revenue'">
        <div class="admin-stats-grid">
          <div class="admin-stat-card">
            <div class="admin-stat-icon" style="background: linear-gradient(135deg, #10b981, #34d399);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="1" x2="12" y2="23"/><path d="M17 5H9.5a3.5 3.5 0 000 7h5a3.5 3.5 0 010 7H6"/></svg>
            </div>
            <div class="admin-stat-content">
              <p class="admin-stat-value">&yen;{{ reportData.totalRevenue || 0 }}</p>
              <p class="admin-stat-label">总收入</p>
            </div>
          </div>
          <div class="admin-stat-card">
            <div class="admin-stat-icon" style="background: linear-gradient(135deg, #667eea, #764ba2);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>
            </div>
            <div class="admin-stat-content">
              <p class="admin-stat-value">{{ reportData.totalOrders || 0 }}</p>
              <p class="admin-stat-label">总订单数</p>
            </div>
          </div>
          <div class="admin-stat-card">
            <div class="admin-stat-icon" style="background: linear-gradient(135deg, #f59e0b, #fbbf24);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="1" x2="12" y2="23"/><path d="M17 5H9.5a3.5 3.5 0 000 7h5a3.5 3.5 0 010 7H6"/></svg>
            </div>
            <div class="admin-stat-content">
              <p class="admin-stat-value">&yen;{{ reportData.totalOrders > 0 ? (reportData.totalRevenue / reportData.totalOrders).toFixed(2) : '0.00' }}</p>
              <p class="admin-stat-label">平均订单金额</p>
            </div>
          </div>
          <div class="admin-stat-card">
            <div class="admin-stat-icon" style="background: linear-gradient(135deg, #3b82f6, #60a5fa);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
            </div>
            <div class="admin-stat-content">
              <p class="admin-stat-value">{{ reportData.daysInRange || '-' }}</p>
              <p class="admin-stat-label">统计天数</p>
            </div>
          </div>
        </div>
      </template>

      <!-- 客流报表 -->
      <template v-if="filterForm.reportType === 'customer-flow'">
        <div class="admin-stats-grid">
          <div class="admin-stat-card">
            <div class="admin-stat-icon" style="background: linear-gradient(135deg, #667eea, #764ba2);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 00-3-3.87"/><path d="M16 3.13a4 4 0 010 7.75"/></svg>
            </div>
            <div class="admin-stat-content">
              <p class="admin-stat-value">{{ reportData.totalVisitors || 0 }}</p>
              <p class="admin-stat-label">总客流量（人次）</p>
            </div>
          </div>
          <div class="admin-stat-card">
            <div class="admin-stat-icon" style="background: linear-gradient(135deg, #10b981, #34d399);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="23 6 13.5 15.5 8.5 10.5 1 18"/><polyline points="17 6 23 6 23 12"/></svg>
            </div>
            <div class="admin-stat-content">
              <p class="admin-stat-value">{{ reportData.avgDailyVisitors || 0 }}</p>
              <p class="admin-stat-label">日均客流</p>
            </div>
          </div>
          <div class="admin-stat-card">
            <div class="admin-stat-icon" style="background: linear-gradient(135deg, #f59e0b, #fbbf24);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
            </div>
            <div class="admin-stat-content">
              <p class="admin-stat-value">{{ reportData.data ? reportData.data.length : 0 }}</p>
              <p class="admin-stat-label">统计天数</p>
            </div>
          </div>
        </div>
      </template>

      <!-- 座位利用率 -->
      <template v-if="filterForm.reportType === 'seat-utilization'">
        <div class="admin-stats-grid">
          <div class="admin-stat-card">
            <div class="admin-stat-icon" style="background: linear-gradient(135deg, #667eea, #764ba2);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/></svg>
            </div>
            <div class="admin-stat-content">
              <p class="admin-stat-value">{{ reportData.totalSeats || 0 }}</p>
              <p class="admin-stat-label">座位总数</p>
            </div>
          </div>
          <div class="admin-stat-card">
            <div class="admin-stat-icon" style="background: linear-gradient(135deg, #10b981, #34d399);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 11.08V12a10 10 0 11-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
            </div>
            <div class="admin-stat-content">
              <p class="admin-stat-value">{{ reportData.enabledSeats || 0 }}</p>
              <p class="admin-stat-label">启用座位</p>
            </div>
          </div>
          <div class="admin-stat-card">
            <div class="admin-stat-icon" style="background: linear-gradient(135deg, #f59e0b, #fbbf24);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="20" x2="18" y2="10"/><line x1="12" y1="20" x2="12" y2="4"/><line x1="6" y1="20" x2="6" y2="14"/></svg>
            </div>
            <div class="admin-stat-content">
              <p class="admin-stat-value">{{ reportData.avgUtilization || 0 }}%</p>
              <p class="admin-stat-label">平均利用率</p>
            </div>
          </div>
          <div class="admin-stat-card">
            <div class="admin-stat-icon" style="background: linear-gradient(135deg, #3b82f6, #60a5fa);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
            </div>
            <div class="admin-stat-content">
              <p class="admin-stat-value">{{ reportData.daysInRange || '-' }}</p>
              <p class="admin-stat-label">统计天数</p>
            </div>
          </div>
        </div>
      </template>

      <!-- 用户活跃度 -->
      <template v-if="filterForm.reportType === 'user-activity'">
        <div class="admin-stats-grid">
          <div class="admin-stat-card">
            <div class="admin-stat-icon" style="background: linear-gradient(135deg, #667eea, #764ba2);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/><circle cx="9" cy="7" r="4"/></svg>
            </div>
            <div class="admin-stat-content">
              <p class="admin-stat-value">{{ reportData.totalActiveUsers || 0 }}</p>
              <p class="admin-stat-label">活跃用户</p>
            </div>
          </div>
          <div class="admin-stat-card">
            <div class="admin-stat-icon" style="background: linear-gradient(135deg, #10b981, #34d399);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
            </div>
            <div class="admin-stat-content">
              <p class="admin-stat-value">{{ reportData.avgUsageMinutes || 0 }}<small>分钟</small></p>
              <p class="admin-stat-label">平均使用时长</p>
            </div>
          </div>
          <div class="admin-stat-card">
            <div class="admin-stat-icon" style="background: linear-gradient(135deg, #3b82f6, #60a5fa);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
            </div>
            <div class="admin-stat-content">
              <p class="admin-stat-value">{{ reportData.daysInRange || '-' }}</p>
              <p class="admin-stat-label">统计天数</p>
            </div>
          </div>
        </div>
      </template>

      <!-- 图表区域 -->
      <div class="chart-card">
        <h3 class="chart-title">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="20" x2="18" y2="10"/><line x1="12" y1="20" x2="12" y2="4"/><line x1="6" y1="20" x2="6" y2="14"/></svg>
          {{ chartTitle }}
        </h3>
        <div ref="chartRef" class="chart-container"></div>
      </div>

      <!-- 详细数据表格 -->
      <div class="admin-table-container">
        <table class="admin-table">
          <thead>
            <tr>
              <th v-for="col in tableColumns" :key="col.prop">{{ col.label }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="!reportData.data || reportData.data.length === 0">
              <td :colspan="tableColumns.length" class="empty-row">
                <div class="empty-state">
                  <span>暂无数据</span>
                </div>
              </td>
            </tr>
            <tr v-for="(row, idx) in reportData.data" :key="idx">
              <td v-for="col in tableColumns" :key="col.prop">
                <template v-if="col.prop === 'utilizationRate'">
                  <span :class="getUtilClass(row[col.prop])">{{ row[col.prop] }}%</span>
                </template>
                <template v-else-if="col.prop === 'totalSpent' || col.prop === 'revenue'">
                  &yen;{{ row[col.prop] }}
                </template>
                <template v-else-if="col.prop === 'seatName'">
                  {{ row[col.prop] || row['seatNumber'] || '-' }}
                </template>
                <template v-else>
                  {{ row[col.prop] }}
                </template>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else class="empty-page">
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <path d="M9 17v-2m3 2v-4m3 4v-6m2 10H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
      </svg>
      <p>请选择报表类型和时间范围，然后点击「生成报表」</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick, onMounted, onUnmounted } from 'vue'
import { adminApi } from '../../api/admin.js'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

const loading = ref(false)
const reportData = ref(null)
const chartRef = ref(null)
let chartInstance = null

const filterForm = reactive({
  reportType: 'revenue',
  dateRange: []
})

const chartTitle = computed(() => {
  const titles = {
    'revenue': '收入趋势',
    'customer-flow': '客流趋势',
    'seat-utilization': '座位利用率排行',
    'user-activity': '用户活跃度排行'
  }
  return titles[filterForm.reportType] || ''
})

const tableColumns = computed(() => {
  const columns = {
    revenue: [
      { prop: 'date', label: '日期' },
      { prop: 'revenue', label: '收入（元）' }
    ],
    'customer-flow': [
      { prop: 'date', label: '日期' },
      { prop: 'visitors', label: '客流量（人次）' }
    ],
    'seat-utilization': [
      { prop: 'seatNumber', label: '座位号' },
      { prop: 'seatName', label: '座位名称' },
      { prop: 'usageMinutes', label: '使用时长（分钟）' },
      { prop: 'utilizationRate', label: '利用率' }
    ],
    'user-activity': [
      { prop: 'username', label: '用户名' },
      { prop: 'orderCount', label: '订单数' },
      { prop: 'usageMinutes', label: '使用时长（分钟）' },
      { prop: 'totalSpent', label: '消费金额' }
    ]
  }
  return columns[filterForm.reportType] || []
})

const getUtilClass = (rate) => {
  if (rate >= 60) return 'util-high'
  if (rate >= 30) return 'util-medium'
  return 'util-low'
}

const onReportTypeChange = () => {
  reportData.value = null
}

const onDateRangeChange = () => {
  reportData.value = null
}

const refreshReport = () => {
  if (reportData.value) generateReport()
}

const generateReport = async () => {
  if (!filterForm.dateRange || filterForm.dateRange.length !== 2) {
    ElMessage.warning('请选择时间范围')
    return
  }

  loading.value = true
  try {
    const startDate = filterForm.dateRange[0].toISOString().split('T')[0]
    const endDate = filterForm.dateRange[1].toISOString().split('T')[0]

    let response
    switch (filterForm.reportType) {
      case 'revenue':
        response = await adminApi.reports.getRevenueReport(startDate, endDate)
        break
      case 'customer-flow':
        response = await adminApi.reports.getCustomerFlowReport(startDate, endDate)
        break
      case 'seat-utilization':
        response = await adminApi.reports.getSeatUtilizationReport(startDate, endDate)
        break
      case 'user-activity':
        response = await adminApi.reports.getUserActivityReport(startDate, endDate)
        break
    }

    if (response.success) {
      reportData.value = response.data
      ElMessage.success('报表生成成功')
      await nextTick()
      renderChart()
    } else {
      ElMessage.error(response.message || '生成报表失败')
    }
  } catch (error) {
    console.error('生成报表失败:', error)
    ElMessage.error('生成报表失败，请重试')
  } finally {
    loading.value = false
  }
}

const renderChart = () => {
  if (!chartRef.value || !reportData.value) return

  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }

  chartInstance = echarts.init(chartRef.value)
  const type = filterForm.reportType

  if (type === 'revenue') {
    renderRevenueChart()
  } else if (type === 'customer-flow') {
    renderCustomerFlowChart()
  } else if (type === 'seat-utilization') {
    renderSeatUtilChart()
  } else if (type === 'user-activity') {
    renderUserActivityChart()
  }
}

const renderRevenueChart = () => {
  const data = reportData.value.data || []
  chartInstance.setOption({
    tooltip: { trigger: 'axis', formatter: params => `${params[0].axisValue}<br/>收入: ¥${params[0].value}` },
    grid: { left: 60, right: 30, top: 30, bottom: 40 },
    xAxis: { type: 'category', data: data.map(d => d.date), axisLabel: { rotate: 30, fontSize: 11 } },
    yAxis: { type: 'value', axisLabel: { formatter: '¥{value}' } },
    series: [{
      type: 'bar',
      data: data.map(d => d.revenue),
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#667eea' },
          { offset: 1, color: '#764ba2' }
        ])
      }
    }]
  })
}

const renderCustomerFlowChart = () => {
  const data = reportData.value.data || []
  chartInstance.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 30, top: 30, bottom: 40 },
    xAxis: { type: 'category', data: data.map(d => d.date), axisLabel: { rotate: 30, fontSize: 11 } },
    yAxis: { type: 'value' },
    series: [{
      type: 'line',
      data: data.map(d => d.visitors),
      smooth: true,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(102,126,234,0.3)' },
          { offset: 1, color: 'rgba(102,126,234,0.02)' }
        ])
      },
      lineStyle: { color: '#667eea', width: 2 },
      itemStyle: { color: '#667eea' }
    }]
  })
}

const renderSeatUtilChart = () => {
  const data = (reportData.value.data || []).slice(0, 15)
  chartInstance.setOption({
    tooltip: { trigger: 'axis', formatter: params => `${params[0].name}<br/>利用率: ${params[0].value}%` },
    grid: { left: 100, right: 40, top: 20, bottom: 30 },
    xAxis: { type: 'value', max: 100, axisLabel: { formatter: '{value}%' } },
    yAxis: { type: 'category', data: data.map(d => d.seatName || d.seatNumber), inverse: true },
    series: [{
      type: 'bar',
      data: data.map(d => d.utilizationRate),
      itemStyle: {
        borderRadius: [0, 4, 4, 0],
        color: params => {
          const v = params.value
          if (v >= 60) return '#10b981'
          if (v >= 30) return '#f59e0b'
          return '#ef4444'
        }
      }
    }]
  })
}

const renderUserActivityChart = () => {
  const data = (reportData.value.data || []).slice(0, 15)
  chartInstance.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 80, right: 40, top: 30, bottom: 40 },
    xAxis: { type: 'category', data: data.map(d => d.username), axisLabel: { rotate: 30, fontSize: 11 } },
    yAxis: { type: 'value', name: '使用时长(分钟)' },
    series: [{
      name: '使用时长',
      type: 'bar',
      data: data.map(d => d.usageMinutes),
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#3b82f6' },
          { offset: 1, color: '#60a5fa' }
        ])
      }
    }]
  })
}

const exportReport = () => {
  if (!reportData.value || !reportData.value.data || reportData.value.data.length === 0) {
    ElMessage.warning('没有可导出的数据')
    return
  }

  const typeNames = {
    revenue: '收入报表',
    'customer-flow': '客流报表',
    'seat-utilization': '座位利用率报表',
    'user-activity': '用户活跃度报表'
  }

  const exportData = reportData.value.data.map(row => {
    const item = {}
    tableColumns.value.forEach(col => {
      item[col.label] = row[col.prop] ?? ''
    })
    return item
  })

  const headers = Object.keys(exportData[0])
  const csv = [
    headers.join(','),
    ...exportData.map(row => headers.map(h => `"${row[h]}"`).join(','))
  ].join('\n')

  const blob = new Blob(['\ufeff' + csv], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = `${typeNames[filterForm.reportType]}_${reportData.value.startDate}_${reportData.value.endDate}.csv`
  link.click()
  ElMessage.success('导出成功')
}

const handleResize = () => {
  if (chartInstance) chartInstance.resize()
}

onMounted(() => {
  // Default to last 30 days
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 30)
  filterForm.dateRange = [start, end]

  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
/* 筛选栏 */
.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 12px;
}

.filter-select {
  padding: 10px 12px;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  font-size: 14px;
  outline: none;
  background: white;
  cursor: pointer;
}

.filter-select:focus {
  border-color: #667eea;
}

.date-picker {
  width: 320px;
}

.btn-icon {
  width: 16px;
  height: 16px;
  vertical-align: -2px;
  margin-right: 4px;
}

/* 图表 */
.chart-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 20px;
  border: 1px solid #e5e7eb;
}

.chart-title {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  display: flex;
  align-items: center;
  gap: 8px;
}

.chart-title svg {
  width: 20px;
  height: 20px;
  color: #667eea;
}

.chart-container {
  width: 100%;
  height: 350px;
}

/* 利用率颜色 */
.util-high {
  color: #10b981;
  font-weight: 600;
}

.util-medium {
  color: #f59e0b;
  font-weight: 600;
}

.util-low {
  color: #ef4444;
  font-weight: 600;
}

/* 空页面 */
.empty-page {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
  color: #9ca3af;
  gap: 16px;
}

.empty-page svg {
  width: 56px;
  height: 56px;
}

.empty-page p {
  font-size: 15px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #9ca3af;
  padding: 32px 0;
}

/* 表格内金额 */
.admin-table td {
  font-size: 14px;
}

/* 响应式 */
@media (max-width: 768px) {
  .filter-bar {
    flex-direction: column;
    align-items: stretch;
  }
  .filter-group {
    flex-direction: column;
  }
  .date-picker {
    width: 100%;
  }
  .chart-container {
    height: 260px;
  }
}
</style>
