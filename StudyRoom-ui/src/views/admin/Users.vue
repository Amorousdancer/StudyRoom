<template>
  <div class="admin-page users-admin">
    <!-- 工具栏 -->
    <div class="admin-toolbar">
      <div class="admin-toolbar-left">
        <h1 class="admin-toolbar-title">用户管理</h1>
        <span class="admin-toolbar-subtitle">管理用户账户和余额</span>
      </div>
      <div class="admin-toolbar-right">
        <button @click="showAddUserDialog" class="admin-button admin-button-success">
          + 添加用户
        </button>
        <button @click="exportUsers" class="admin-button admin-button-primary" :disabled="filteredUsers.length === 0">
          导出数据
        </button>
        <button @click="loadUsers" class="admin-button admin-button-secondary" :disabled="loading">
          {{ loading ? '加载中...' : '刷新' }}
        </button>
      </div>
    </div>

    <!-- 搜索与筛选栏 -->
    <div class="filter-bar">
      <div class="search-box">
        <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索用户名、手机号、邮箱..."
          class="search-input"
          @input="debouncedSearch"
        />
        <button v-if="searchKeyword" @click="clearSearch" class="search-clear">&times;</button>
      </div>
      <div class="filter-group">
        <select v-model="filterStatus" class="filter-select" @change="handleFilter">
          <option value="">全部状态</option>
          <option value="1">正常</option>
          <option value="0">禁用</option>
        </select>
        <span class="result-count">共 {{ filteredUsers.length }} 条结果</span>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="admin-stats-grid">
      <div class="admin-stat-card">
        <div class="admin-stat-icon" style="background: linear-gradient(135deg, #667eea, #764ba2);">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/>
            <circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 00-3-3.87"/><path d="M16 3.13a4 4 0 010 7.75"/>
          </svg>
        </div>
        <div class="admin-stat-content">
          <p class="admin-stat-value">{{ statistics.total || 0 }}</p>
          <p class="admin-stat-label">总用户数</p>
        </div>
      </div>
      <div class="admin-stat-card">
        <div class="admin-stat-icon" style="background: linear-gradient(135deg, #10b981, #34d399);">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M22 11.08V12a10 10 0 11-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/>
          </svg>
        </div>
        <div class="admin-stat-content">
          <p class="admin-stat-value">{{ statistics.active || 0 }}</p>
          <p class="admin-stat-label">正常用户</p>
        </div>
      </div>
      <div class="admin-stat-card">
        <div class="admin-stat-icon" style="background: linear-gradient(135deg, #ef4444, #f87171);">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/><line x1="15" y1="9" x2="9" y2="15"/><line x1="9" y1="9" x2="15" y2="15"/>
          </svg>
        </div>
        <div class="admin-stat-content">
          <p class="admin-stat-value">{{ statistics.disabled || 0 }}</p>
          <p class="admin-stat-label">禁用用户</p>
        </div>
      </div>
      <div class="admin-stat-card">
        <div class="admin-stat-icon" style="background: linear-gradient(135deg, #f59e0b, #fbbf24);">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="12" y1="1" x2="12" y2="23"/>
            <path d="M17 5H9.5a3.5 3.5 0 000 7h5a3.5 3.5 0 010 7H6"/>
          </svg>
        </div>
        <div class="admin-stat-content">
          <p class="admin-stat-value">&yen;{{ statistics.totalBalance || '0.00' }}</p>
          <p class="admin-stat-label">总余额</p>
        </div>
      </div>
    </div>

    <!-- 用户表格 -->
    <div class="admin-table-container">
      <div v-if="loading" class="table-loading">
        <div class="loading-spinner"></div>
        <span>加载中...</span>
      </div>
      <table v-else class="admin-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>用户信息</th>
            <th>联系方式</th>
            <th>余额</th>
            <th>状态</th>
            <th>注册时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="paginatedUsers.length === 0">
            <td colspan="7" class="empty-row">
              <div class="empty-state">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/><line x1="8" y1="15" x2="16" y2="15"/>
                  <line x1="9" y1="9" x2="9.01" y2="9"/><line x1="15" y1="9" x2="15.01" y2="9"/>
                </svg>
                <span>暂无用户数据</span>
              </div>
            </td>
          </tr>
          <tr v-for="user in paginatedUsers" :key="user.id" class="data-row" @click="viewUserDetail(user)">
            <td class="td-id">{{ user.id }}</td>
            <td>
              <div class="user-info">
                <div class="user-avatar" :style="{ background: getAvatarColor(user.username) }">
                  {{ getAvatarText(user.username) }}
                </div>
                <div class="user-meta">
                  <span class="user-name">{{ user.username }}</span>
                  <span class="user-nickname">{{ user.nickname || '未设置昵称' }}</span>
                </div>
              </div>
            </td>
            <td>
              <div class="contact-info">
                <span v-if="user.phone">{{ user.phone }}</span>
                <span v-else class="text-muted">-</span>
                <span v-if="user.email" class="text-muted">{{ user.email }}</span>
              </div>
            </td>
            <td>
              <span class="balance-text">&yen;{{ user.balance || '0.00' }}</span>
            </td>
            <td>
              <span :class="['status-tag', user.status === 1 ? 'status-active' : 'status-disabled']">
                {{ user.status === 1 ? '正常' : '禁用' }}
              </span>
            </td>
            <td class="td-time">{{ formatDate(user.createTime) }}</td>
            <td @click.stop="">
              <div class="action-buttons">
                <button @click="editUser(user)" class="action-btn" title="编辑">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7"/>
                    <path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z"/>
                  </svg>
                </button>
                <button @click="openBalanceDialog(user, 'recharge')" class="action-btn action-btn-green" title="充值">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/>
                  </svg>
                </button>
                <button @click="openBalanceDialog(user, 'deduct')" class="action-btn action-btn-orange" title="扣费">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <line x1="5" y1="12" x2="19" y2="12"/>
                  </svg>
                </button>
                <button @click="viewUserOrders(user)" class="action-btn" title="查看订单">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/>
                    <polyline points="14 2 14 8 20 8"/>
                  </svg>
                </button>
                <button
                  @click="toggleUserStatus(user)"
                  :class="['action-btn', user.status === 1 ? 'action-btn-red' : 'action-btn-green']"
                  :title="user.status === 1 ? '禁用' : '启用'"
                >
                  <svg v-if="user.status === 1" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <circle cx="12" cy="12" r="10"/><line x1="4.93" y1="4.93" x2="19.07" y2="19.07"/>
                  </svg>
                  <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M22 11.08V12a10 10 0 11-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/>
                  </svg>
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>

      <!-- 分页 -->
      <div v-if="filteredUsers.length > 0" class="admin-pagination">
        <span class="pagination-info">第 {{ (currentPage - 1) * pageSize + 1 }}-{{ Math.min(currentPage * pageSize, filteredUsers.length) }} 条，共 {{ filteredUsers.length }} 条</span>
        <div class="pagination-buttons">
          <button @click="currentPage = 1" :disabled="currentPage === 1" class="page-btn">首页</button>
          <button @click="currentPage--" :disabled="currentPage === 1" class="page-btn">&lsaquo;</button>
          <button
            v-for="page in displayedPages"
            :key="page"
            @click="currentPage = page"
            :class="['page-btn', { active: page === currentPage }]"
          >
            {{ page }}
          </button>
          <button @click="currentPage++" :disabled="currentPage === totalPages" class="page-btn">&rsaquo;</button>
          <button @click="currentPage = totalPages" :disabled="currentPage === totalPages" class="page-btn">末页</button>
        </div>
      </div>
    </div>

    <!-- 用户详情对话框 -->
    <div v-if="showDetailDialog" class="admin-dialog-overlay" @click.self="closeDetailDialog">
      <div class="admin-dialog" style="max-width: 560px;">
        <div class="admin-dialog-header">
          <h3 class="admin-dialog-title">
            <svg class="dialog-title-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/><circle cx="12" cy="7" r="4"/>
            </svg>
            用户详情
          </h3>
          <button @click="closeDetailDialog" class="close-btn">&times;</button>
        </div>
        <div class="admin-dialog-body" v-if="currentUser">
          <div class="detail-profile">
            <div class="profile-avatar" :style="{ background: getAvatarColor(currentUser.username) }">
              {{ getAvatarText(currentUser.username) }}
            </div>
            <div class="profile-info">
              <h4>{{ currentUser.username }}</h4>
              <span :class="['status-tag', currentUser.status === 1 ? 'status-active' : 'status-disabled']">
                {{ currentUser.status === 1 ? '正常' : '禁用' }}
              </span>
            </div>
          </div>

          <div class="detail-grid">
            <div class="detail-item">
              <span class="detail-label">昵称</span>
              <span class="detail-value">{{ currentUser.nickname || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">手机号</span>
              <span class="detail-value">{{ currentUser.phone || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">邮箱</span>
              <span class="detail-value">{{ currentUser.email || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">余额</span>
              <span class="detail-value balance">&yen;{{ currentUser.balance || '0.00' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">注册时间</span>
              <span class="detail-value">{{ formatDate(currentUser.createTime) }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">最后登录</span>
              <span class="detail-value">{{ formatDate(currentUser.lastLoginTime) }}</span>
            </div>
          </div>

          <div class="detail-actions">
            <button @click="editUser(currentUser)" class="detail-action-btn">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z"/>
              </svg>
              编辑信息
            </button>
            <button @click="openBalanceDialog(currentUser, 'recharge')" class="detail-action-btn green">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/>
              </svg>
              充值
            </button>
            <button @click="openBalanceDialog(currentUser, 'deduct')" class="detail-action-btn orange">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="5" y1="12" x2="19" y2="12"/>
              </svg>
              扣费
            </button>
            <button @click="resetPassword" class="detail-action-btn blue">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a4 4 0 014-4"/>
              </svg>
              重置密码
            </button>
          </div>
        </div>
        <div class="admin-dialog-footer">
          <button @click="closeDetailDialog" class="admin-button admin-button-secondary">
            <svg class="btn-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 6L6 18M6 6l12 12"/></svg>
            关闭
          </button>
        </div>
      </div>
    </div>

    <!-- 编辑/添加用户对话框 -->
    <div v-if="showEditDialog" class="admin-dialog-overlay" @click.self="showEditDialog = false">
      <div class="admin-dialog" style="max-width: 500px;">
        <div class="admin-dialog-header">
          <h3 class="admin-dialog-title">
            <svg class="dialog-title-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z"/>
            </svg>
            {{ isAddMode ? '添加用户' : '编辑用户' }}
          </h3>
          <button @click="showEditDialog = false" class="close-btn">&times;</button>
        </div>
        <div class="admin-dialog-body">
          <div class="admin-form-group">
            <label class="admin-form-label">用户名 <span class="required">*</span></label>
            <input v-model="editForm.username" type="text" class="admin-input" placeholder="请输入用户名" :disabled="!isAddMode" />
          </div>
          <div v-if="isAddMode" class="admin-form-group">
            <label class="admin-form-label">密码 <span class="required">*</span></label>
            <input v-model="editForm.password" type="password" class="admin-input" placeholder="请输入密码" />
          </div>
          <div class="admin-form-group">
            <label class="admin-form-label">昵称</label>
            <input v-model="editForm.nickname" type="text" class="admin-input" placeholder="请输入昵称" />
          </div>
          <div class="admin-form-group">
            <label class="admin-form-label">手机号</label>
            <input v-model="editForm.phone" type="text" class="admin-input" placeholder="请输入手机号" />
          </div>
          <div class="admin-form-group">
            <label class="admin-form-label">邮箱</label>
            <input v-model="editForm.email" type="text" class="admin-input" placeholder="请输入邮箱" />
          </div>
        </div>
        <div class="admin-dialog-footer">
          <button @click="showEditDialog = false" class="admin-button admin-button-secondary">
            <svg class="btn-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 6L6 18M6 6l12 12"/></svg>
            取消
          </button>
          <button @click="saveUser" class="admin-button admin-button-primary" :disabled="saving">
            <svg class="btn-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M19 21H5a2 2 0 01-2-2V5a2 2 0 012-2h11l5 5v11a2 2 0 01-2 2z"/><polyline points="17 21 17 13 7 13 7 21"/><polyline points="7 3 7 8 15 8"/></svg>
            {{ saving ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 充值/扣费对话框 -->
    <div v-if="showBalanceDialog" class="admin-dialog-overlay" @click.self="showBalanceDialog = false">
      <div class="admin-dialog" style="max-width: 440px;">
        <div class="admin-dialog-header">
          <h3 class="admin-dialog-title">
            <svg class="dialog-title-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="12" y1="1" x2="12" y2="23"/><path d="M17 5H9.5a3.5 3.5 0 000 7h5a3.5 3.5 0 010 7H6"/>
            </svg>
            {{ balanceType === 'recharge' ? '用户充值' : '用户扣费' }}
          </h3>
          <button @click="showBalanceDialog = false" class="close-btn">&times;</button>
        </div>
        <div class="admin-dialog-body">
          <div class="balance-user-info">
            <span>用户：{{ balanceUser?.username }}</span>
            <span>当前余额：<strong>&yen;{{ balanceUser?.balance || '0.00' }}</strong></span>
          </div>
          <div class="admin-form-group">
            <label class="admin-form-label">{{ balanceType === 'recharge' ? '充值金额' : '扣费金额' }} <span class="required">*</span></label>
            <input
              v-model.number="balanceAmount"
              type="number"
              step="0.01"
              min="0.01"
              class="admin-input"
              :placeholder="balanceType === 'recharge' ? '请输入充值金额' : '请输入扣费金额'"
            />
            <div class="quick-amounts">
              <button v-for="amt in quickAmountOptions" :key="amt" @click="balanceAmount = amt" class="quick-amount-btn">{{ amt }}</button>
            </div>
          </div>
          <div class="admin-form-group">
            <label class="admin-form-label">{{ balanceType === 'recharge' ? '备注说明' : '扣费原因' }} <span v-if="balanceType === 'deduct'" class="required">*</span></label>
            <input
              v-model="balanceNote"
              type="text"
              class="admin-input"
              :placeholder="balanceType === 'recharge' ? '请输入备注说明（可选）' : '请输入扣费原因（必填）'"
            />
          </div>
        </div>
        <div class="admin-dialog-footer">
          <button @click="showBalanceDialog = false" class="admin-button admin-button-secondary">
            <svg class="btn-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 6L6 18M6 6l12 12"/></svg>
            取消
          </button>
          <button
            @click="processBalance"
            :class="['admin-button', balanceType === 'recharge' ? 'admin-button-success' : 'admin-button-warning']"
            :disabled="!balanceAmount || balanceAmount <= 0 || saving"
          >
            <svg v-if="balanceType === 'recharge'" class="btn-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
            <svg v-else class="btn-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="5" y1="12" x2="19" y2="12"/></svg>
            {{ saving ? '处理中...' : (balanceType === 'recharge' ? '确认充值' : '确认扣费') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { userApi } from '../../api/user.js'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const users = ref([])
const filteredUsers = ref([])
const searchKeyword = ref('')
const filterStatus = ref('')
const loading = ref(false)
const saving = ref(false)

const currentPage = ref(1)
const pageSize = ref(15)

const showDetailDialog = ref(false)
const showEditDialog = ref(false)
const showBalanceDialog = ref(false)
const currentUser = ref(null)
const balanceUser = ref(null)
const balanceType = ref('recharge')
const balanceAmount = ref(null)
const balanceNote = ref('')
const isAddMode = ref(false)

const editForm = ref({
  username: '',
  password: '',
  nickname: '',
  phone: '',
  email: ''
})

const quickAmountOptions = [10, 20, 50, 100, 200]

const statistics = ref({
  total: 0,
  active: 0,
  disabled: 0,
  totalBalance: '0.00'
})

let searchTimer = null

const paginatedUsers = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredUsers.value.slice(start, end)
})

const totalPages = computed(() => {
  return Math.max(1, Math.ceil(filteredUsers.value.length / pageSize.value))
})

const displayedPages = computed(() => {
  const pages = []
  const maxVisible = 5
  let startPage = Math.max(1, currentPage.value - 2)
  let endPage = Math.min(totalPages.value, startPage + maxVisible - 1)
  if (endPage - startPage < maxVisible - 1) {
    startPage = Math.max(1, endPage - maxVisible + 1)
  }
  for (let i = startPage; i <= endPage; i++) {
    pages.push(i)
  }
  return pages
})

const loadUsers = async () => {
  loading.value = true
  try {
    const response = await userApi.getAllUsers()
    if (response.success) {
      users.value = response.data || []
      updateStatistics()
      handleFilter()
    }
  } catch (error) {
    console.error('Failed to load users:', error)
    ElMessage.error('加载用户数据失败')
  } finally {
    loading.value = false
  }
}

const updateStatistics = () => {
  statistics.value.total = users.value.length
  statistics.value.active = users.value.filter(u => u.status === 1).length
  statistics.value.disabled = users.value.filter(u => u.status === 0).length
  statistics.value.totalBalance = users.value.reduce((sum, u) => sum + (parseFloat(u.balance) || 0), 0).toFixed(2)
}

const debouncedSearch = () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    handleFilter()
  }, 300)
}

const clearSearch = () => {
  searchKeyword.value = ''
  handleFilter()
}

const handleFilter = () => {
  let result = [...users.value]
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(user =>
      user.username?.toLowerCase().includes(keyword) ||
      user.nickname?.toLowerCase().includes(keyword) ||
      user.phone?.includes(keyword) ||
      user.email?.toLowerCase().includes(keyword)
    )
  }
  if (filterStatus.value !== '') {
    result = result.filter(user => user.status === parseInt(filterStatus.value))
  }
  filteredUsers.value = result
  currentPage.value = 1
}

const getAvatarText = (username) => {
  if (!username) return '?'
  return username.charAt(0).toUpperCase()
}

const getAvatarColor = (username) => {
  if (!username) return '#667eea'
  const colors = ['#667eea', '#f59e0b', '#10b981', '#ef4444', '#8b5cf6', '#ec4899', '#3b82f6']
  let hash = 0
  for (let i = 0; i < username.length; i++) {
    hash = username.charCodeAt(i) + ((hash << 5) - hash)
  }
  return colors[Math.abs(hash) % colors.length]
}

const formatDate = (time) => {
  if (!time) return '-'
  const d = new Date(time)
  if (isNaN(d.getTime())) return '-'
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${day} ${h}:${min}`
}

const viewUserDetail = (user) => {
  currentUser.value = { ...user }
  showDetailDialog.value = true
}

const closeDetailDialog = () => {
  showDetailDialog.value = false
  currentUser.value = null
}

const editUser = (user) => {
  isAddMode.value = false
  editForm.value = {
    id: user.id,
    username: user.username,
    password: '',
    nickname: user.nickname || '',
    phone: user.phone || '',
    email: user.email || ''
  }
  showEditDialog.value = true
}

const showAddUserDialog = () => {
  isAddMode.value = true
  editForm.value = {
    username: '',
    password: '',
    nickname: '',
    phone: '',
    email: ''
  }
  showEditDialog.value = true
}

const saveUser = async () => {
  if (!editForm.value.username) {
    ElMessage.warning('请输入用户名')
    return
  }
  if (isAddMode.value && !editForm.value.password) {
    ElMessage.warning('请输入密码')
    return
  }
  saving.value = true
  try {
    let response
    if (isAddMode.value) {
      response = await userApi.register(editForm.value)
    } else {
      const { id, ...data } = editForm.value
      response = await userApi.updateUser(editForm.value.id, data)
    }
    if (response.success) {
      ElMessage.success(isAddMode.value ? '添加成功' : '保存成功')
      showEditDialog.value = false
      await loadUsers()
      if (currentUser.value && !isAddMode.value) {
        const updated = users.value.find(u => u.id === editForm.value.id)
        if (updated) currentUser.value = { ...updated }
      }
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    console.error('Failed to save user:', error)
    ElMessage.error('操作失败')
  } finally {
    saving.value = false
  }
}

const openBalanceDialog = (user, type) => {
  balanceUser.value = { ...user }
  balanceType.value = type
  balanceAmount.value = null
  balanceNote.value = ''
  showBalanceDialog.value = true
}

const processBalance = async () => {
  if (!balanceAmount.value || balanceAmount.value <= 0) {
    ElMessage.warning('请输入有效金额')
    return
  }
  if (balanceType.value === 'deduct' && !balanceNote.value) {
    ElMessage.warning('请输入扣费原因')
    return
  }
  saving.value = true
  try {
    const response = balanceType.value === 'recharge'
      ? await userApi.rechargeBalance(balanceUser.value.id, balanceAmount.value)
      : await userApi.deductBalance(balanceUser.value.id, balanceAmount.value)
    if (response.success) {
      ElMessage.success(`${balanceType.value === 'recharge' ? '充值' : '扣费'}成功：¥${balanceAmount.value}`)
      showBalanceDialog.value = false
      await loadUsers()
      // 刷新详情弹窗中的用户数据
      if (currentUser.value) {
        const updated = users.value.find(u => u.id === currentUser.value.id)
        if (updated) currentUser.value = { ...updated }
      }
      if (balanceUser.value) {
        const updated = users.value.find(u => u.id === balanceUser.value.id)
        if (updated) balanceUser.value = { ...updated }
      }
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    console.error('Failed to process balance:', error)
    ElMessage.error('操作失败')
  } finally {
    saving.value = false
  }
}

const resetPassword = async () => {
  try {
    await ElMessageBox.confirm('确定要重置该用户的密码为 123456 吗？', '确认重置', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const response = await userApi.resetPassword(currentUser.value.id, '123456')
    if (response.success) {
      ElMessage.success('密码已重置为：123456')
    } else {
      ElMessage.error(response.message || '重置失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to reset password:', error)
      ElMessage.error('重置密码失败')
    }
  }
}

const viewUserOrders = (user) => {
  router.push({ path: '/admin/orders', query: { userId: user.id, username: user.username } })
}

const toggleUserStatus = async (user) => {
  const action = user.status === 1 ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确定要${action}用户「${user.username}」吗？`, `确认${action}`, {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const newStatus = user.status === 1 ? 0 : 1
    // 用 updateUser 更新状态
    const response = await userApi.updateUser(user.id, { status: newStatus })
    if (response.success) {
      ElMessage.success(`${action}成功`)
      await loadUsers()
      if (currentUser.value && currentUser.value.id === user.id) {
        currentUser.value.status = newStatus
      }
    } else {
      ElMessage.error(response.message || `${action}失败`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to toggle user status:', error)
    }
  }
}

const exportUsers = () => {
  const exportData = filteredUsers.value.map(user => ({
    '用户名': user.username,
    '昵称': user.nickname || '',
    '手机号': user.phone || '',
    '邮箱': user.email || '',
    '余额': user.balance || '0',
    '状态': user.status === 1 ? '正常' : '禁用',
    '注册时间': formatDate(user.createTime),
    '最后登录': formatDate(user.lastLoginTime)
  }))
  const csv = convertToCSV(exportData)
  const blob = new Blob(['\ufeff' + csv], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = `用户数据_${new Date().toLocaleDateString('zh-CN')}.csv`
  link.click()
  ElMessage.success('导出成功')
}

const convertToCSV = (data) => {
  if (data.length === 0) return ''
  const headers = Object.keys(data[0])
  const rows = [headers.join(',')]
  for (const row of data) {
    rows.push(headers.map(h => typeof row[h] === 'string' ? `"${row[h]}"` : row[h]).join(','))
  }
  return rows.join('\n')
}

onMounted(() => {
  loadUsers()
})

onUnmounted(() => {
  clearTimeout(searchTimer)
})
</script>

<style scoped>
/* ===== 弹窗遮罩层 - 固定浮层 ===== */
:deep(.admin-dialog-overlay) {
  position: fixed !important;
  inset: 0 !important;
  z-index: 2000 !important;
  background: rgba(0, 0, 0, 0.45) !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  padding: 24px !important;
  overflow-y: auto !important;
}

:deep(.admin-dialog-overlay .admin-dialog) {
  position: relative !important;
  width: 100% !important;
  max-height: 90vh !important;
  display: flex !important;
  flex-direction: column !important;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25) !important;
  animation: dialogFadeIn 0.2s ease-out !important;
}

:deep(.admin-dialog-overlay .admin-dialog-body) {
  overflow-y: auto !important;
  flex: 1 !important;
}

/* 对话框标题图标 */
:deep(.dialog-title-icon) {
  width: 22px;
  height: 22px;
  vertical-align: -4px;
  margin-right: 8px;
}

/* 按钮内图标 */
.btn-icon {
  width: 16px;
  height: 16px;
  vertical-align: -2px;
  margin-right: 4px;
}

.admin-dialog-footer .admin-button {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

@keyframes dialogFadeIn {
  from { opacity: 0; transform: translateY(16px) scale(0.97); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

/* 搜索与筛选 */
.filter-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.search-box {
  position: relative;
  flex: 1;
  min-width: 240px;
  max-width: 400px;
}

.search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  width: 18px;
  height: 18px;
  color: #9ca3af;
}

.search-input {
  width: 100%;
  padding: 10px 36px 10px 40px;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  font-size: 14px;
  outline: none;
  transition: all 0.2s;
  background: white;
  box-sizing: border-box;
}

.search-input:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.search-clear {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  font-size: 16px;
  color: #9ca3af;
  cursor: pointer;
  padding: 4px;
  line-height: 1;
}

.search-clear:hover {
  color: #6b7280;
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

.result-count {
  font-size: 13px;
  color: #9ca3af;
}

/* 表格加载 */
.table-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #9ca3af;
  gap: 12px;
}

.loading-spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #e5e7eb;
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 空状态 */
.empty-row {
  text-align: center;
  padding: 48px 0 !important;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #9ca3af;
}

.empty-state svg {
  width: 40px;
  height: 40px;
}

/* 用户信息 */
.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 14px;
  flex-shrink: 0;
}

.user-meta {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-name {
  font-weight: 500;
  color: #1f2937;
  font-size: 14px;
}

.user-nickname {
  font-size: 12px;
  color: #9ca3af;
}

.contact-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-size: 13px;
}

.text-muted {
  color: #9ca3af;
}

.balance-text {
  font-weight: 600;
  color: #10b981;
}

/* 状态标签 */
.status-tag {
  display: inline-flex;
  align-items: center;
  padding: 3px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-active {
  background: #d1fae5;
  color: #059669;
}

.status-disabled {
  background: #fee2e2;
  color: #dc2626;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 6px;
}

.action-btn {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  background: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  color: #6b7280;
}

.action-btn svg {
  display: block;
  flex-shrink: 0;
}

.action-btn:hover {
  border-color: #667eea;
  color: #667eea;
  background: #f0f0ff;
}

.action-btn-green:hover {
  border-color: #10b981;
  color: #10b981;
  background: #ecfdf5;
}

.action-btn-orange:hover {
  border-color: #f59e0b;
  color: #f59e0b;
  background: #fffbeb;
}

.action-btn-red:hover {
  border-color: #ef4444;
  color: #ef4444;
  background: #fef2f2;
}

.data-row {
  cursor: pointer;
  transition: background 0.15s;
}

.data-row:hover {
  background: #f8f9ff;
}

.td-id {
  color: #9ca3af;
  font-size: 13px;
}

.td-time {
  font-size: 13px;
  color: #6b7280;
}

/* 分页 */
.pagination-info {
  font-size: 13px;
  color: #9ca3af;
}

.pagination-buttons {
  display: flex;
  gap: 4px;
}

.page-btn {
  min-width: 36px;
  height: 36px;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  background: white;
  cursor: pointer;
  font-size: 13px;
  color: #6b7280;
  transition: all 0.2s;
}

.page-btn:hover:not(:disabled) {
  border-color: #667eea;
  color: #667eea;
}

.page-btn.active {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  border-color: transparent;
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

/* 详情弹窗 */
.detail-profile {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f3f4f6;
}

.profile-avatar {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 22px;
}

.profile-info h4 {
  margin: 0 0 6px 0;
  font-size: 18px;
  color: #1f2937;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-label {
  font-size: 12px;
  color: #9ca3af;
  font-weight: 500;
}

.detail-value {
  font-size: 14px;
  color: #1f2937;
}

.detail-value.balance {
  color: #10b981;
  font-weight: 600;
  font-size: 18px;
}

.detail-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.detail-action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px;
  border-radius: 10px;
  border: 1px solid #e5e7eb;
  background: white;
  cursor: pointer;
  font-size: 13px;
  color: #6b7280;
  transition: all 0.2s;
}

.detail-action-btn svg {
  width: 16px;
  height: 16px;
}

.detail-action-btn:hover {
  border-color: #667eea;
  color: #667eea;
}

.detail-action-btn.green:hover {
  border-color: #10b981;
  color: #10b981;
}

.detail-action-btn.orange:hover {
  border-color: #f59e0b;
  color: #f59e0b;
}

.detail-action-btn.blue:hover {
  border-color: #3b82f6;
  color: #3b82f6;
}

/* 余额弹窗 */
.balance-user-info {
  display: flex;
  justify-content: space-between;
  padding: 12px 16px;
  background: #f9fafb;
  border-radius: 10px;
  margin-bottom: 16px;
  font-size: 14px;
}

.quick-amounts {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

.quick-amount-btn {
  flex: 1;
  padding: 6px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: white;
  cursor: pointer;
  font-size: 13px;
  color: #6b7280;
  transition: all 0.2s;
}

.quick-amount-btn:hover {
  border-color: #667eea;
  color: #667eea;
}

/* 关闭按钮 */
.close-btn {
  background: none;
  border: none;
  color: white;
  font-size: 24px;
  cursor: pointer;
  padding: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
}

/* 表单必填 */
.required {
  color: #ef4444;
}

/* 响应式 */
@media (max-width: 768px) {
  .filter-bar {
    flex-direction: column;
    align-items: stretch;
  }
  .search-box {
    max-width: none;
  }
  .detail-grid {
    grid-template-columns: 1fr;
  }
  .detail-actions {
    grid-template-columns: 1fr;
  }
}
</style>
