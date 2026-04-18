<template>
  <div class="feedback-page" :class="{ 'dark-mode': isDark }">
    <UserNavbar />
    
    <main class="feedback-main">
      <div class="container">
        <div class="page-header">
          <h1>反馈建议</h1>
          <p>您的意见是我们进步的动力</p>
        </div>

        <div class="feedback-content">
          <div class="feedback-form-section">
            <h2>提交反馈</h2>
            
            <form @submit.prevent="submitFeedback" class="feedback-form">
              <div class="form-group">
                <label>反馈类型</label>
                <div class="type-selector">
                  <button
                    v-for="type in feedbackTypes"
                    :key="type.id"
                    type="button"
                    @click="form.type = type.id"
                    :class="['type-btn', { active: form.type === type.id }]"
                  >
                    <span class="type-icon">{{ type.icon }}</span>
                    <span class="type-name">{{ type.name }}</span>
                  </button>
                </div>
              </div>

              <div class="form-row">
                <div class="form-group">
                  <label>标题</label>
                  <input
                    v-model="form.title"
                    type="text"
                    placeholder="请简要描述您的反馈"
                    required
                  />
                </div>
              </div>

              <div class="form-group">
                <label>详细描述</label>
                <textarea
                  v-model="form.content"
                  placeholder="请详细描述您的问题或建议，以便我们更好地了解您的需求..."
                  rows="6"
                  required
                ></textarea>
              </div>

              <div class="form-row">
                <div class="form-group">
                  <label>联系方式（选填）</label>
                  <input
                    v-model="form.contact"
                    type="text"
                    placeholder="手机号或邮箱"
                  />
                </div>
              </div>

              <div class="form-group">
                <label>上传截图（选填）</label>
                <div class="upload-area" @click="triggerUpload" @dragover.prevent @drop.prevent="handleDrop">
                  <input
                    ref="fileInput"
                    type="file"
                    accept="image/*"
                    @change="handleFileChange"
                    style="display: none"
                  />
                  <div v-if="!form.screenshot" class="upload-placeholder">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
                      <circle cx="8.5" cy="8.5" r="1.5"/>
                      <polyline points="21 15 16 10 5 21"/>
                    </svg>
                    <p>点击或拖拽上传截图</p>
                    <span>支持 JPG、PNG 格式</span>
                  </div>
                  <div v-else class="upload-preview">
                    <img :src="form.screenshot" alt="截图预览" />
                    <button type="button" @click.stop="removeScreenshot" class="remove-btn">
                      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <line x1="18" y1="6" x2="6" y2="18"/>
                        <line x1="6" y1="6" x2="18" y2="18"/>
                      </svg>
                    </button>
                  </div>
                </div>
              </div>

              <button type="submit" :disabled="isSubmitting" class="submit-btn">
                <span v-if="!isSubmitting">提交反馈</span>
                <span v-else>提交中...</span>
              </button>
            </form>
          </div>

          <div class="feedback-history">
            <h2>我的反馈记录</h2>
            
            <div v-if="feedbackList.length === 0" class="empty-state">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15a2 2 0 01-2 2H7l-4 4V5a2 2 0 012-2h14a2 2 0 012 2z"/>
              </svg>
              <p>暂无反馈记录</p>
            </div>

            <div v-else class="feedback-list">
              <div v-for="item in feedbackList" :key="item.id" class="feedback-item">
                <div class="feedback-header">
                  <span :class="['type-tag', item.type]">{{ getTypeName(item.type) }}</span>
                  <span :class="['status-tag', item.status]">{{ getStatusName(item.status) }}</span>
                </div>
                <h3>{{ item.title }}</h3>
                <p>{{ item.content }}</p>
                <div class="feedback-footer">
                  <span class="feedback-time">{{ item.createTime }}</span>
                  <div v-if="item.reply" class="feedback-reply">
                    <strong>官方回复：</strong>{{ item.reply }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>

    <footer class="feedback-footer-bar">
      <p>&copy; 2026 StudyRoom. All rights reserved.</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useTheme } from '../../composables/useTheme.js'
import { useUserStore } from '../../store/user.js'
import { ElMessage } from 'element-plus'
import UserNavbar from '../../components/UserNavbar.vue'

const { isDark } = useTheme()
const userStore = useUserStore()

const isSubmitting = ref(false)
const fileInput = ref(null)

const feedbackTypes = [
  { id: 'bug', name: '问题反馈', icon: '🐛' },
  { id: 'feature', name: '功能建议', icon: '💡' },
  { id: 'improve', name: '体验优化', icon: '🚀' },
  { id: 'other', name: '其他', icon: '📝' }
]

const form = reactive({
  type: 'bug',
  title: '',
  content: '',
  contact: '',
  screenshot: null
})

const feedbackList = ref([])

const getTypeName = (type) => {
  const typeObj = feedbackTypes.find(t => t.id === type)
  return typeObj ? typeObj.name : '其他'
}

const getStatusName = (status) => {
  const statusMap = {
    pending: '待处理',
    processing: '处理中',
    resolved: '已解决',
    closed: '已关闭'
  }
  return statusMap[status] || '待处理'
}

const triggerUpload = () => {
  fileInput.value?.click()
}

const handleFileChange = (e) => {
  const file = e.target.files[0]
  if (file) {
    processFile(file)
  }
}

const handleDrop = (e) => {
  const file = e.dataTransfer.files[0]
  if (file && file.type.startsWith('image/')) {
    processFile(file)
  }
}

const processFile = (file) => {
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过5MB')
    return
  }
  
  const reader = new FileReader()
  reader.onload = (e) => {
    form.screenshot = e.target.result
  }
  reader.readAsDataURL(file)
}

const removeScreenshot = () => {
  form.screenshot = null
  if (fileInput.value) {
    fileInput.value.value = ''
  }
}

const submitFeedback = async () => {
  if (!form.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!form.content.trim()) {
    ElMessage.warning('请输入详细描述')
    return
  }

  isSubmitting.value = true
  
  await new Promise(resolve => setTimeout(resolve, 1500))
  
  const newFeedback = {
    id: Date.now(),
    type: form.type,
    title: form.title,
    content: form.content,
    contact: form.contact,
    screenshot: form.screenshot,
    status: 'pending',
    createTime: new Date().toLocaleString('zh-CN'),
    reply: null
  }
  
  feedbackList.value.unshift(newFeedback)
  
  ElMessage.success('感谢您的反馈！我们会尽快处理')
  
  form.title = ''
  form.content = ''
  form.contact = ''
  form.screenshot = null
  
  isSubmitting.value = false
}

onMounted(() => {
})
</script>

<style scoped>
.feedback-page {
  min-height: 100vh;
  background: #f8fafc;
}

.feedback-page.dark-mode {
  background: linear-gradient(135deg, #0f0f1a 0%, #1a1a2e 50%, #0f0f1a 100%);
}

.feedback-main {
  padding: 6rem 1.5rem 4rem;
}

.container {
  max-width: 1000px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 3rem;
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

.feedback-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 2rem;
}

.feedback-form-section,
.feedback-history {
  background: white;
  border-radius: 16px;
  padding: 2rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.dark-mode .feedback-form-section,
.dark-mode .feedback-history {
  background: rgba(30, 30, 50, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
}

.feedback-form-section h2,
.feedback-history h2 {
  font-size: 1.25rem;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 1.5rem;
}

.dark-mode .feedback-form-section h2,
.dark-mode .feedback-history h2 {
  color: #f8fafc;
}

.feedback-form {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-group label {
  font-size: 0.875rem;
  font-weight: 500;
  color: #374151;
}

.dark-mode .form-group label {
  color: #cbd5e1;
}

.type-selector {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 0.5rem;
}

.type-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.25rem;
  padding: 0.75rem 0.5rem;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  background: white;
  cursor: pointer;
  transition: all 0.3s;
}

.dark-mode .type-btn {
  background: rgba(40, 40, 60, 0.6);
  border-color: rgba(80, 80, 100, 0.3);
}

.type-btn:hover {
  border-color: #667eea;
}

.type-btn.active {
  border-color: #667eea;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
}

.dark-mode .type-btn.active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.2) 0%, rgba(118, 75, 162, 0.2) 100%);
}

.type-icon {
  font-size: 1.25rem;
}

.type-name {
  font-size: 0.75rem;
  color: #6b7280;
}

.dark-mode .type-name {
  color: #94a3b8;
}

.type-btn.active .type-name {
  color: #667eea;
}

.dark-mode .type-btn.active .type-name {
  color: #a78bfa;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr;
  gap: 1rem;
}

.form-group input,
.form-group textarea {
  padding: 0.75rem 1rem;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 0.875rem;
  transition: all 0.3s;
  background: white;
  color: #1f2937;
}

.dark-mode .form-group input,
.dark-mode .form-group textarea {
  background: rgba(40, 40, 60, 0.6);
  border-color: rgba(80, 80, 100, 0.3);
  color: #f8fafc;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-group textarea {
  resize: vertical;
  min-height: 100px;
}

.upload-area {
  border: 2px dashed #e5e7eb;
  border-radius: 8px;
  padding: 1.5rem;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.dark-mode .upload-area {
  border-color: rgba(80, 80, 100, 0.3);
}

.upload-area:hover {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.05);
}

.upload-placeholder svg {
  width: 40px;
  height: 40px;
  color: #9ca3af;
  margin-bottom: 0.5rem;
}

.upload-placeholder p {
  font-size: 0.875rem;
  color: #6b7280;
  margin-bottom: 0.25rem;
}

.dark-mode .upload-placeholder p {
  color: #94a3b8;
}

.upload-placeholder span {
  font-size: 0.75rem;
  color: #9ca3af;
}

.upload-preview {
  position: relative;
  display: inline-block;
}

.upload-preview img {
  max-width: 200px;
  max-height: 150px;
  border-radius: 8px;
}

.remove-btn {
  position: absolute;
  top: -8px;
  right: -8px;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #ef4444;
  color: white;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.remove-btn svg {
  width: 14px;
  height: 14px;
}

.submit-btn {
  padding: 0.875rem 2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.empty-state {
  text-align: center;
  padding: 3rem;
  color: #9ca3af;
}

.empty-state svg {
  width: 48px;
  height: 48px;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  max-height: 500px;
  overflow-y: auto;
}

.feedback-item {
  padding: 1rem;
  background: #f9fafb;
  border-radius: 8px;
  border-left: 3px solid #667eea;
}

.dark-mode .feedback-item {
  background: rgba(40, 40, 60, 0.6);
}

.feedback-header {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 0.5rem;
}

.type-tag {
  padding: 0.125rem 0.5rem;
  border-radius: 4px;
  font-size: 0.75rem;
  font-weight: 500;
}

.type-tag.bug {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.type-tag.feature {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
}

.type-tag.improve {
  background: rgba(16, 185, 129, 0.1);
  color: #10b981;
}

.type-tag.other {
  background: rgba(156, 163, 175, 0.1);
  color: #6b7280;
}

.status-tag {
  padding: 0.125rem 0.5rem;
  border-radius: 4px;
  font-size: 0.75rem;
  font-weight: 500;
}

.status-tag.pending {
  background: rgba(245, 158, 11, 0.1);
  color: #f59e0b;
}

.status-tag.processing {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
}

.status-tag.resolved {
  background: rgba(16, 185, 129, 0.1);
  color: #10b981;
}

.status-tag.closed {
  background: rgba(156, 163, 175, 0.1);
  color: #6b7280;
}

.feedback-item h3 {
  font-size: 0.875rem;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 0.25rem;
}

.dark-mode .feedback-item h3 {
  color: #f8fafc;
}

.feedback-item p {
  font-size: 0.8125rem;
  color: #6b7280;
  line-height: 1.5;
  margin-bottom: 0.5rem;
}

.dark-mode .feedback-item p {
  color: #94a3b8;
}

.feedback-footer {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.feedback-time {
  font-size: 0.75rem;
  color: #9ca3af;
}

.feedback-reply {
  font-size: 0.8125rem;
  color: #667eea;
  padding: 0.5rem;
  background: rgba(102, 126, 234, 0.05);
  border-radius: 4px;
}

.dark-mode .feedback-reply {
  background: rgba(102, 126, 234, 0.1);
  color: #a78bfa;
}

.feedback-footer-bar {
  text-align: center;
  padding: 2rem;
  color: #9ca3af;
  font-size: 0.875rem;
}

@media (max-width: 768px) {
  .feedback-content {
    grid-template-columns: 1fr;
  }

  .type-selector {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
