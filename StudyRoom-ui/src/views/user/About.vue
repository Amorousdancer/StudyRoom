<template>
  <div class="about-page" :class="{ 'dark-mode': isDark }">
    <UserNavbar />
    
    <main class="about-main">
      <div class="container">
        <div class="hero-section">
          <div class="hero-content">
            <h1>关于我们</h1>
            <p>致力于为每一位学习者提供优质的自习环境</p>
          </div>
        </div>

        <section class="intro-section">
          <div class="section-content">
            <h2>我们的故事</h2>
            <p>
              StudyRoom 成立于2026年，是一家专注于智能自习室管理的科技公司。我们的创始团队由一群热爱学习、追求卓越的年轻人组成，深知一个良好的学习环境对于学习效率的重要性。
            </p>
            <p>
              我们运用先进的技术手段，将传统自习室升级为智能化、数字化的学习空间，让每一位用户都能享受到便捷、舒适的预约和使用体验。
            </p>
          </div>
        </section>

        <section class="stats-section">
          <div class="stat-card">
            <div class="stat-number">10,000+</div>
            <div class="stat-label">注册用户</div>
          </div>
          <div class="stat-card">
            <div class="stat-number">500+</div>
            <div class="stat-label">自习座位</div>
          </div>
          <div class="stat-card">
            <div class="stat-number">50,000+</div>
            <div class="stat-label">预约次数</div>
          </div>
          <div class="stat-card">
            <div class="stat-number">98%</div>
            <div class="stat-label">用户满意度</div>
          </div>
        </section>

        <section class="values-section">
          <h2>我们的价值观</h2>
          <div class="values-grid">
            <div class="value-card">
              <div class="value-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 2L2 7l10 5 10-5-10-5z"/>
                  <path d="M2 17l10 5 10-5"/>
                  <path d="M2 12l10 5 10-5"/>
                </svg>
              </div>
              <h3>专业专注</h3>
              <p>专注于自习室领域，深耕细作，为用户提供最专业的服务</p>
            </div>
            <div class="value-card">
              <div class="value-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <path d="M8 14s1.5 2 4 2 4-2 4-2"/>
                  <line x1="9" y1="9" x2="9.01" y2="9"/>
                  <line x1="15" y1="9" x2="15.01" y2="9"/>
                </svg>
              </div>
              <h3>用户至上</h3>
              <p>始终将用户体验放在首位，倾听用户声音，持续优化服务</p>
            </div>
            <div class="value-card">
              <div class="value-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>
                </svg>
              </div>
              <h3>创新驱动</h3>
              <p>不断探索新技术，用创新思维解决传统问题，提升服务品质</p>
            </div>
            <div class="value-card">
              <div class="value-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/>
                  <circle cx="9" cy="7" r="4"/>
                  <path d="M23 21v-2a4 4 0 00-3-3.87"/>
                  <path d="M16 3.13a4 4 0 010 7.75"/>
                </svg>
              </div>
              <h3>合作共赢</h3>
              <p>与合作伙伴共同成长，构建开放、共享的学习生态系统</p>
            </div>
          </div>
        </section>

        <section class="features-section">
          <h2>我们的优势</h2>
          <div class="features-list">
            <div class="feature-item">
              <div class="feature-number">01</div>
              <div class="feature-content">
                <h3>智能预约系统</h3>
                <p>实时查看座位状态，一键预约，告别排队等候</p>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-number">02</div>
              <div class="feature-content">
                <h3>灵活时长套餐</h3>
                <p>多种时长套餐可选，满足不同学习需求</p>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-number">03</div>
              <div class="feature-content">
                <h3>便捷支付体验</h3>
                <p>支持多种支付方式，充值消费一目了然</p>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-number">04</div>
              <div class="feature-content">
                <h3>实时消息通知</h3>
                <p>预约提醒、到期提醒，重要信息不错过</p>
              </div>
            </div>
          </div>
        </section>

        <section class="team-section">
          <h2>核心团队</h2>
          <div class="team-grid">
            <div class="team-member">
              <div class="member-avatar">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
                  <circle cx="12" cy="7" r="4"/>
                </svg>
              </div>
              <h3>张明</h3>
              <p class="member-role">创始人 & CEO</p>
              <p class="member-desc">10年互联网产品经验，曾任某知名科技公司产品总监</p>
            </div>
            <div class="team-member">
              <div class="member-avatar">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
                  <circle cx="12" cy="7" r="4"/>
                </svg>
              </div>
              <h3>李华</h3>
              <p class="member-role">技术总监</p>
              <p class="member-desc">全栈开发专家，擅长系统架构设计与性能优化</p>
            </div>
            <div class="team-member">
              <div class="member-avatar">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
                  <circle cx="12" cy="7" r="4"/>
                </svg>
              </div>
              <h3>王芳</h3>
              <p class="member-role">运营总监</p>
              <p class="member-desc">资深运营专家，专注于用户体验提升与增长策略</p>
            </div>
          </div>
        </section>

        <section class="contact-section">
          <h2>联系我们</h2>
          <p>如果您有任何问题或合作意向，欢迎随时联系我们</p>
          <div class="contact-info">
            <div class="contact-item">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/>
                <polyline points="22,6 12,13 2,6"/>
              </svg>
              <span>support@studyroom.com</span>
            </div>
            <div class="contact-item">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M22 16.92v3a2 2 0 01-2.18 2 19.79 19.79 0 01-8.63-3.07 19.5 19.5 0 01-6-6 19.79 19.79 0 01-3.07-8.67A2 2 0 014.11 2h3a2 2 0 012 1.72 12.84 12.84 0 00.7 2.81 2 2 0 01-.45 2.11L8.09 9.91a16 16 0 006 6l1.27-1.27a2 2 0 012.11-.45 12.84 12.84 0 002.81.7A2 2 0 0122 16.92z"/>
              </svg>
              <span>400-888-8888</span>
            </div>
            <div class="contact-item">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0118 0z"/>
                <circle cx="12" cy="10" r="3"/>
              </svg>
              <span>北京市海淀区中关村大街1号</span>
            </div>
          </div>
        </section>
      </div>
    </main>

    <footer class="about-footer">
      <p>&copy; 2026 StudyRoom. All rights reserved.</p>
    </footer>
  </div>
</template>

<script setup>
import { useTheme } from '../../composables/useTheme.js'
import UserNavbar from '../../components/UserNavbar.vue'

const { isDark } = useTheme()
</script>

<style scoped>
.about-page {
  min-height: 100vh;
  background: #f8fafc;
}

.about-page.dark-mode {
  background: linear-gradient(135deg, #0f0f1a 0%, #1a1a2e 50%, #0f0f1a 100%);
}

.about-main {
  padding-top: 60px;
}

.container {
  max-width: 1100px;
  margin: 0 auto;
}

.hero-section {
  padding: 4rem 1.5rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  text-align: center;
  color: white;
}

.hero-content h1 {
  font-size: 2.5rem;
  font-weight: 700;
  margin-bottom: 0.5rem;
}

.hero-content p {
  font-size: 1.125rem;
  opacity: 0.9;
}

.intro-section {
  padding: 4rem 1.5rem;
}

.section-content {
  max-width: 800px;
  margin: 0 auto;
  text-align: center;
}

.section-content h2 {
  font-size: 1.75rem;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 1.5rem;
}

.dark-mode .section-content h2 {
  color: #f8fafc;
}

.section-content p {
  font-size: 1rem;
  line-height: 1.8;
  color: #4b5563;
  margin-bottom: 1rem;
}

.dark-mode .section-content p {
  color: #cbd5e1;
}

.stats-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.5rem;
  padding: 3rem 1.5rem;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
}

.dark-mode .stats-section {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
}

.stat-card {
  text-align: center;
  padding: 1.5rem;
}

.stat-number {
  font-size: 2.5rem;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.stat-label {
  font-size: 0.875rem;
  color: #6b7280;
  margin-top: 0.5rem;
}

.dark-mode .stat-label {
  color: #94a3b8;
}

.values-section,
.features-section,
.team-section,
.contact-section {
  padding: 4rem 1.5rem;
}

.values-section h2,
.features-section h2,
.team-section h2,
.contact-section h2 {
  font-size: 1.75rem;
  font-weight: 700;
  color: #1f2937;
  text-align: center;
  margin-bottom: 2rem;
}

.dark-mode .values-section h2,
.dark-mode .features-section h2,
.dark-mode .team-section h2,
.dark-mode .contact-section h2 {
  color: #f8fafc;
}

.values-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.5rem;
  max-width: 1000px;
  margin: 0 auto;
}

.value-card {
  text-align: center;
  padding: 2rem 1rem;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
}

.dark-mode .value-card {
  background: rgba(30, 30, 50, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
}

.value-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.1);
}

.value-icon {
  width: 56px;
  height: 56px;
  margin: 0 auto 1rem;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.value-icon svg {
  width: 28px;
  height: 28px;
  color: white;
}

.value-card h3 {
  font-size: 1rem;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 0.5rem;
}

.dark-mode .value-card h3 {
  color: #f8fafc;
}

.value-card p {
  font-size: 0.875rem;
  color: #6b7280;
  line-height: 1.6;
}

.dark-mode .value-card p {
  color: #94a3b8;
}

.features-list {
  max-width: 800px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.feature-item {
  display: flex;
  align-items: flex-start;
  gap: 1.5rem;
  padding: 1.5rem;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
}

.dark-mode .feature-item {
  background: rgba(30, 30, 50, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
}

.feature-item:hover {
  transform: translateX(5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.feature-number {
  font-size: 2rem;
  font-weight: 700;
  color: #667eea;
  opacity: 0.3;
  line-height: 1;
}

.dark-mode .feature-number {
  color: #a78bfa;
}

.feature-content h3 {
  font-size: 1.125rem;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 0.25rem;
}

.dark-mode .feature-content h3 {
  color: #f8fafc;
}

.feature-content p {
  font-size: 0.875rem;
  color: #6b7280;
}

.dark-mode .feature-content p {
  color: #94a3b8;
}

.team-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 2rem;
  max-width: 900px;
  margin: 0 auto;
}

.team-member {
  text-align: center;
  padding: 2rem;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
}

.dark-mode .team-member {
  background: rgba(30, 30, 50, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
}

.member-avatar {
  width: 80px;
  height: 80px;
  margin: 0 auto 1rem;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.member-avatar svg {
  width: 40px;
  height: 40px;
  color: white;
}

.team-member h3 {
  font-size: 1.125rem;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 0.25rem;
}

.dark-mode .team-member h3 {
  color: #f8fafc;
}

.member-role {
  font-size: 0.875rem;
  color: #667eea;
  margin-bottom: 0.5rem;
}

.dark-mode .member-role {
  color: #a78bfa;
}

.member-desc {
  font-size: 0.8125rem;
  color: #6b7280;
  line-height: 1.5;
}

.dark-mode .member-desc {
  color: #94a3b8;
}

.contact-section {
  text-align: center;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
}

.dark-mode .contact-section {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
}

.contact-section > p {
  font-size: 1rem;
  color: #6b7280;
  margin-bottom: 2rem;
}

.dark-mode .contact-section > p {
  color: #94a3b8;
}

.contact-info {
  display: flex;
  justify-content: center;
  gap: 3rem;
  flex-wrap: wrap;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #4b5563;
}

.dark-mode .contact-item {
  color: #cbd5e1;
}

.contact-item svg {
  width: 20px;
  height: 20px;
  color: #667eea;
}

.dark-mode .contact-item svg {
  color: #a78bfa;
}

.about-footer {
  text-align: center;
  padding: 2rem;
  color: #9ca3af;
  font-size: 0.875rem;
}

@media (max-width: 768px) {
  .hero-content h1 {
    font-size: 1.75rem;
  }

  .stats-section {
    grid-template-columns: repeat(2, 1fr);
  }

  .values-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .team-grid {
    grid-template-columns: 1fr;
    max-width: 300px;
  }

  .contact-info {
    flex-direction: column;
    gap: 1rem;
  }
}

@media (max-width: 480px) {
  .values-grid {
    grid-template-columns: 1fr;
  }

  .feature-item {
    flex-direction: column;
    text-align: center;
  }
}
</style>
