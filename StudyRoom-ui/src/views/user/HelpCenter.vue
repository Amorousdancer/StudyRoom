<template>
  <div class="help-page" :class="{ 'dark-mode': isDark }">
    <UserNavbar />
    
    <main class="help-main">
      <div class="container">
        <div class="page-header">
          <h1>帮助中心</h1>
          <p>常见问题解答，帮助您更好地使用系统</p>
        </div>

        <div class="search-box">
          <input
            v-model="searchQuery"
            type="text"
            placeholder="搜索问题..."
            class="search-input"
          />
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="search-icon">
            <circle cx="11" cy="11" r="8"/>
            <path d="M21 21l-4.35-4.35"/>
          </svg>
        </div>

        <div class="faq-categories">
          <button
            v-for="category in categories"
            :key="category.id"
            @click="activeCategory = category.id"
            :class="['category-btn', { active: activeCategory === category.id }]"
          >
            {{ category.name }}
          </button>
        </div>

        <div class="faq-list">
          <div
            v-for="faq in filteredFaqs"
            :key="faq.id"
            class="faq-item"
          >
            <div class="faq-question" @click="toggleFaq(faq.id)">
              <span>{{ faq.question }}</span>
              <svg
                :class="['arrow-icon', { rotated: expandedFaqs.includes(faq.id) }]"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2"
              >
                <path d="M19 9l-7 7-7-7"/>
              </svg>
            </div>
            <div v-show="expandedFaqs.includes(faq.id)" class="faq-answer">
              <p v-html="faq.answer"></p>
            </div>
          </div>

          <div v-if="filteredFaqs.length === 0" class="no-results">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <path d="M8 15s1.5-2 4-2 4 2 4 2"/>
              <line x1="9" y1="9" x2="9.01" y2="9"/>
              <line x1="15" y1="9" x2="15.01" y2="9"/>
            </svg>
            <p>没有找到相关问题</p>
          </div>
        </div>

        <div class="contact-section">
          <h2>还有问题？</h2>
          <p>如果您没有找到答案，可以通过以下方式联系我们</p>
          <div class="contact-options">
            <router-link to="/contact" class="contact-btn">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M22 16.92v3a2 2 0 01-2.18 2 19.79 19.79 0 01-8.63-3.07 19.5 19.5 0 01-6-6 19.79 19.79 0 01-3.07-8.67A2 2 0 014.11 2h3a2 2 0 012 1.72 12.84 12.84 0 00.7 2.81 2 2 0 01-.45 2.11L8.09 9.91a16 16 0 006 6l1.27-1.27a2 2 0 012.11-.45 12.84 12.84 0 002.81.7A2 2 0 0122 16.92z"/>
              </svg>
              联系我们
            </router-link>
            <router-link to="/feedback" class="contact-btn secondary">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15a2 2 0 01-2 2H7l-4 4V5a2 2 0 012-2h14a2 2 0 012 2z"/>
              </svg>
              提交反馈
            </router-link>
          </div>
        </div>
      </div>
    </main>

    <footer class="help-footer">
      <p>&copy; 2026 StudyRoom. All rights reserved.</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useTheme } from '../../composables/useTheme.js'
import UserNavbar from '../../components/UserNavbar.vue'

const { isDark } = useTheme()

const searchQuery = ref('')
const activeCategory = ref('all')
const expandedFaqs = ref([])

const categories = [
  { id: 'all', name: '全部' },
  { id: 'account', name: '账户相关' },
  { id: 'reservation', name: '预约相关' },
  { id: 'payment', name: '充值支付' },
  { id: 'other', name: '其他问题' }
]

const faqs = [
  {
    id: 1,
    category: 'account',
    question: '如何注册账户？',
    answer: '点击页面右上角的"注册"按钮，填写用户名、密码、手机号等信息，点击提交即可完成注册。注册成功后您可以使用账户登录系统。'
  },
  {
    id: 2,
    category: 'account',
    question: '忘记密码怎么办？',
    answer: '目前暂不支持在线找回密码，请联系管理员重置密码，或发送邮件至 support@studyroom.com 申请重置。'
  },
  {
    id: 3,
    category: 'account',
    question: '如何修改个人信息？',
    answer: '登录后点击右上角头像，进入"个人中心"页面，可以修改您的手机号、邮箱等个人信息。'
  },
  {
    id: 4,
    category: 'reservation',
    question: '如何预约座位？',
    answer: '1. 登录账户后，点击"座位预约"进入座位选择页面<br>2. 选择您想要的座位（绿色表示空闲）<br>3. 选择使用时长套餐<br>4. 确认预约并支付<br>5. 预约成功后，座位将为您保留'
  },
  {
    id: 5,
    category: 'reservation',
    question: '预约后可以取消吗？',
    answer: '预约成功后，在"开始使用"之前可以取消预约，费用将退还到您的账户余额。一旦开始使用，则无法取消。'
  },
  {
    id: 6,
    category: 'reservation',
    question: '座位保留时间是多久？',
    answer: '预约成功后，座位将为您保留30分钟。请在30分钟内点击"开始使用"，否则预约将自动取消，费用退还到账户余额。'
  },
  {
    id: 7,
    category: 'reservation',
    question: '如何开始使用座位？',
    answer: '预约成功后，进入"我的座位"页面，点击"开始使用"按钮即可开始计时。请注意，开始使用后无法取消。'
  },
  {
    id: 8,
    category: 'reservation',
    question: '时间到了会自动结束吗？',
    answer: '是的，当您购买的时长用完后，系统会自动结束使用并释放座位。您也可以提前点击"结束使用"手动释放座位。'
  },
  {
    id: 9,
    category: 'payment',
    question: '如何充值余额？',
    answer: '进入"个人中心"页面，点击"充值"按钮，选择充值金额，通过模拟支付完成充值。充值成功后余额将立即到账。'
  },
  {
    id: 10,
    category: 'payment',
    question: '支持哪些支付方式？',
    answer: '目前支持模拟的银行卡支付、支付宝支付、微信支付三种方式。这是模拟支付流程，不会产生真实交易。'
  },
  {
    id: 11,
    category: 'payment',
    answer: '预约费用会从您的账户余额中扣除。如果余额不足，请先充值后再进行预约。',
    question: '预约费用如何扣除？'
  },
  {
    id: 12,
    category: 'other',
    question: '座位状态代表什么？',
    answer: '<strong>绿色</strong>：空闲，可以预约<br><strong>黄色</strong>：已预约，等待使用<br><strong>红色</strong>：使用中，不可预约'
  },
  {
    id: 13,
    category: 'other',
    question: '如何联系客服？',
    answer: '您可以通过"联系我们"页面获取我们的联系方式，或通过"反馈建议"页面提交您的问题和建议。'
  },
  {
    id: 14,
    category: 'other',
    question: '系统支持什么浏览器？',
    answer: '推荐使用 Chrome、Firefox、Edge 等现代浏览器，不支持 IE 浏览器。建议使用最新版本浏览器以获得最佳体验。'
  }
]

const filteredFaqs = computed(() => {
  let result = faqs
  
  if (activeCategory.value !== 'all') {
    result = result.filter(faq => faq.category === activeCategory.value)
  }
  
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(faq => 
      faq.question.toLowerCase().includes(query) || 
      faq.answer.toLowerCase().includes(query)
    )
  }
  
  return result
})

const toggleFaq = (id) => {
  const index = expandedFaqs.value.indexOf(id)
  if (index > -1) {
    expandedFaqs.value.splice(index, 1)
  } else {
    expandedFaqs.value.push(id)
  }
}
</script>

<style scoped>
.help-page {
  min-height: 100vh;
  background: #f8fafc;
}

.help-page.dark-mode {
  background: linear-gradient(135deg, #0f0f1a 0%, #1a1a2e 50%, #0f0f1a 100%);
}

.help-main {
  padding: 2rem 1rem;
  max-width: 900px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 2rem;
}

.page-header h1 {
  font-size: 2rem;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 0.5rem;
}

.dark-mode .page-header h1 {
  color: #f8fafc;
}

.page-header p {
  font-size: 1rem;
  color: #6b7280;
}

.dark-mode .page-header p {
  color: #94a3b8;
}

.search-box {
  position: relative;
  margin-bottom: 2rem;
}

.search-input {
  width: 100%;
  padding: 1rem 1rem 1rem 3rem;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 1rem;
  transition: all 0.3s;
  background: white;
}

.dark-mode .search-input {
  background: rgba(30, 30, 50, 0.8);
  border-color: rgba(102, 126, 234, 0.2);
  color: #f8fafc;
}

.search-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.search-icon {
  position: absolute;
  left: 1rem;
  top: 50%;
  transform: translateY(-50%);
  width: 20px;
  height: 20px;
  color: #9ca3af;
}

.faq-categories {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 2rem;
  justify-content: center;
}

.category-btn {
  padding: 0.5rem 1.25rem;
  border: 2px solid #e5e7eb;
  border-radius: 20px;
  background: white;
  color: #6b7280;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.dark-mode .category-btn {
  background: rgba(30, 30, 50, 0.8);
  border-color: rgba(80, 80, 100, 0.3);
  color: #94a3b8;
}

.category-btn:hover {
  border-color: #667eea;
  color: #667eea;
}

.category-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: transparent;
  color: white;
}

.faq-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 3rem;
}

.faq-item {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.dark-mode .faq-item {
  background: rgba(30, 30, 50, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
}

.faq-question {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.25rem 1.5rem;
  cursor: pointer;
  font-weight: 600;
  color: #1f2937;
  transition: background 0.3s;
}

.dark-mode .faq-question {
  color: #f8fafc;
}

.faq-question:hover {
  background: #f9fafb;
}

.dark-mode .faq-question:hover {
  background: rgba(40, 40, 60, 0.6);
}

.arrow-icon {
  width: 20px;
  height: 20px;
  color: #9ca3af;
  transition: transform 0.3s;
}

.arrow-icon.rotated {
  transform: rotate(180deg);
}

.faq-answer {
  padding: 0 1.5rem 1.25rem;
  color: #4b5563;
  line-height: 1.7;
  border-top: 1px solid #e5e7eb;
}

.dark-mode .faq-answer {
  color: #cbd5e1;
  border-top-color: rgba(80, 80, 100, 0.3);
}

.faq-answer p {
  margin: 1rem 0 0;
}

.no-results {
  text-align: center;
  padding: 3rem;
  color: #9ca3af;
}

.no-results svg {
  width: 48px;
  height: 48px;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.contact-section {
  text-align: center;
  padding: 2rem;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  border-radius: 16px;
}

.dark-mode .contact-section {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.15) 0%, rgba(118, 75, 162, 0.15) 100%);
}

.contact-section h2 {
  font-size: 1.25rem;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 0.5rem;
}

.dark-mode .contact-section h2 {
  color: #f8fafc;
}

.contact-section p {
  font-size: 0.875rem;
  color: #6b7280;
  margin-bottom: 1.5rem;
}

.dark-mode .contact-section p {
  color: #94a3b8;
}

.contact-options {
  display: flex;
  gap: 1rem;
  justify-content: center;
  flex-wrap: wrap;
}

.contact-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 8px;
  font-size: 0.875rem;
  font-weight: 500;
  text-decoration: none;
  transition: all 0.3s;
}

.contact-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.3);
}

.contact-btn svg {
  width: 18px;
  height: 18px;
}

.contact-btn.secondary {
  background: white;
  color: #667eea;
  border: 2px solid #667eea;
}

.dark-mode .contact-btn.secondary {
  background: transparent;
  color: #a78bfa;
  border-color: #a78bfa;
}

.help-footer {
  text-align: center;
  padding: 2rem;
  color: #9ca3af;
  font-size: 0.875rem;
}

@media (max-width: 640px) {
  .page-header h1 {
    font-size: 1.5rem;
  }

  .faq-question {
    padding: 1rem;
    font-size: 0.875rem;
  }

  .faq-answer {
    padding: 0 1rem 1rem;
  }

  .contact-options {
    flex-direction: column;
  }

  .contact-btn {
    justify-content: center;
  }
}
</style>
