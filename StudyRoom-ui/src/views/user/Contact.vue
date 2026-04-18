<template>
  <div class="contact-page" :class="{ 'dark-mode': isDark }">
    <UserNavbar />
    
    <main class="contact-main">
      <div class="container">
        <div class="page-header">
          <h1>联系我们</h1>
          <p>我们随时准备为您提供帮助</p>
        </div>

        <div class="contact-grid">
          <div class="contact-info">
            <div class="info-card">
              <div class="info-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M22 16.92v3a2 2 0 01-2.18 2 19.79 19.79 0 01-8.63-3.07 19.5 19.5 0 01-6-6 19.79 19.79 0 01-3.07-8.67A2 2 0 014.11 2h3a2 2 0 012 1.72 12.84 12.84 0 00.7 2.81 2 2 0 01-.45 2.11L8.09 9.91a16 16 0 006 6l1.27-1.27a2 2 0 012.11-.45 12.84 12.84 0 002.81.7A2 2 0 0122 16.92z"/>
                </svg>
              </div>
              <div class="info-content">
                <h3>电话咨询</h3>
                <p>400-888-8888</p>
                <span class="info-note">工作日 9:00 - 18:00</span>
              </div>
            </div>

            <div class="info-card">
              <div class="info-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/>
                  <polyline points="22,6 12,13 2,6"/>
                </svg>
              </div>
              <div class="info-content">
                <h3>电子邮箱</h3>
                <p>support@studyroom.com</p>
                <span class="info-note">24小时内回复</span>
              </div>
            </div>

            <div class="info-card">
              <div class="info-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0118 0z"/>
                  <circle cx="12" cy="10" r="3"/>
                </svg>
              </div>
              <div class="info-content">
                <h3>办公地址</h3>
                <p>北京市海淀区中关村大街1号</p>
                <span class="info-note">科技大厦A座18层</span>
              </div>
            </div>

            <div class="info-card">
              <div class="info-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <polyline points="12 6 12 12 16 14"/>
                </svg>
              </div>
              <div class="info-content">
                <h3>营业时间</h3>
                <p>周一至周日</p>
                <span class="info-note">06:00 - 22:00</span>
              </div>
            </div>
          </div>

          <div class="contact-form-section">
            <h2>发送消息</h2>
            <p>填写以下表单，我们会尽快与您联系</p>
            
            <form @submit.prevent="submitForm" class="contact-form">
              <div class="form-row">
                <div class="form-group">
                  <label>姓名</label>
                  <input
                    v-model="form.name"
                    type="text"
                    placeholder="请输入您的姓名"
                    required
                  />
                </div>
                <div class="form-group">
                  <label>电话</label>
                  <input
                    v-model="form.phone"
                    type="tel"
                    placeholder="请输入联系电话"
                  />
                </div>
              </div>

              <div class="form-group">
                <label>邮箱</label>
                <input
                  v-model="form.email"
                  type="email"
                  placeholder="请输入电子邮箱"
                  required
                />
              </div>

              <div class="form-group">
                <label>主题</label>
                <select v-model="form.subject" required>
                  <option value="">请选择主题</option>
                  <option value="咨询">业务咨询</option>
                  <option value="投诉">投诉建议</option>
                  <option value="合作">商务合作</option>
                  <option value="其他">其他问题</option>
                </select>
              </div>

              <div class="form-group">
                <label>留言内容</label>
                <textarea
                  v-model="form.message"
                  placeholder="请详细描述您的问题或建议..."
                  rows="5"
                  required
                ></textarea>
              </div>

              <button type="submit" :disabled="isSubmitting" class="submit-btn">
                <span v-if="!isSubmitting">发送消息</span>
                <span v-else>发送中...</span>
              </button>
            </form>
          </div>
        </div>

        <div class="map-section">
          <h2>位置地图</h2>
          <div class="map-placeholder">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0118 0z"/>
              <circle cx="12" cy="10" r="3"/>
            </svg>
            <p>北京市海淀区中关村大街1号 科技大厦A座18层</p>
          </div>
        </div>
      </div>
    </main>

    <footer class="contact-footer">
      <p>&copy; 2026 StudyRoom. All rights reserved.</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useTheme } from '../../composables/useTheme.js'
import { ElMessage } from 'element-plus'
import UserNavbar from '../../components/UserNavbar.vue'

const { isDark } = useTheme()

const isSubmitting = ref(false)

const form = reactive({
  name: '',
  phone: '',
  email: '',
  subject: '',
  message: ''
})

const submitForm = async () => {
  isSubmitting.value = true
  
  await new Promise(resolve => setTimeout(resolve, 1500))
  
  ElMessage.success('消息已发送，我们会尽快与您联系！')
  
  form.name = ''
  form.phone = ''
  form.email = ''
  form.subject = ''
  form.message = ''
  
  isSubmitting.value = false
}
</script>

<style scoped>
.contact-page {
  min-height: 100vh;
  background: #f8fafc;
}

.contact-page.dark-mode {
  background: linear-gradient(135deg, #0f0f1a 0%, #1a1a2e 50%, #0f0f1a 100%);
}

.contact-main {
  padding: 6rem 1.5rem 4rem;
}

.container {
  max-width: 1100px;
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

.contact-grid {
  display: grid;
  grid-template-columns: 1fr 1.5fr;
  gap: 3rem;
  margin-bottom: 3rem;
}

.contact-info {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.info-card {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  padding: 1.25rem;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
}

.dark-mode .info-card {
  background: rgba(30, 30, 50, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
}

.info-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.info-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.info-icon svg {
  width: 24px;
  height: 24px;
  color: white;
}

.info-content h3 {
  font-size: 0.875rem;
  font-weight: 600;
  color: #6b7280;
  margin-bottom: 0.25rem;
}

.dark-mode .info-content h3 {
  color: #94a3b8;
}

.info-content p {
  font-size: 1rem;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 0.25rem;
}

.dark-mode .info-content p {
  color: #f8fafc;
}

.info-note {
  font-size: 0.75rem;
  color: #9ca3af;
}

.dark-mode .info-note {
  color: #64748b;
}

.contact-form-section {
  background: white;
  border-radius: 16px;
  padding: 2rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.dark-mode .contact-form-section {
  background: rgba(30, 30, 50, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
}

.contact-form-section h2 {
  font-size: 1.25rem;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 0.25rem;
}

.dark-mode .contact-form-section h2 {
  color: #f8fafc;
}

.contact-form-section > p {
  font-size: 0.875rem;
  color: #6b7280;
  margin-bottom: 1.5rem;
}

.dark-mode .contact-form-section > p {
  color: #94a3b8;
}

.contact-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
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

.form-group input,
.form-group select,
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
.dark-mode .form-group select,
.dark-mode .form-group textarea {
  background: rgba(40, 40, 60, 0.6);
  border-color: rgba(80, 80, 100, 0.3);
  color: #f8fafc;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-group textarea {
  resize: vertical;
  min-height: 120px;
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
  margin-top: 0.5rem;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.map-section {
  background: white;
  border-radius: 16px;
  padding: 2rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.dark-mode .map-section {
  background: rgba(30, 30, 50, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
}

.map-section h2 {
  font-size: 1.25rem;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 1rem;
}

.dark-mode .map-section h2 {
  color: #f8fafc;
}

.map-placeholder {
  height: 300px;
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 1rem;
}

.dark-mode .map-placeholder {
  background: linear-gradient(135deg, rgba(40, 40, 60, 0.6) 0%, rgba(30, 30, 50, 0.6) 100%);
}

.map-placeholder svg {
  width: 64px;
  height: 64px;
  color: #9ca3af;
}

.dark-mode .map-placeholder svg {
  color: #64748b;
}

.map-placeholder p {
  font-size: 0.875rem;
  color: #6b7280;
}

.dark-mode .map-placeholder p {
  color: #94a3b8;
}

.contact-footer {
  text-align: center;
  padding: 2rem;
  color: #9ca3af;
  font-size: 0.875rem;
}

@media (max-width: 768px) {
  .contact-grid {
    grid-template-columns: 1fr;
    gap: 2rem;
  }

  .form-row {
    grid-template-columns: 1fr;
  }

  .map-placeholder {
    height: 200px;
  }
}
</style>
