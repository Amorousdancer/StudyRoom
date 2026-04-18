<template>
  <div class="privacy-page" :class="{ 'dark-mode': isDark }">
    <UserNavbar />
    
    <main class="privacy-main">
      <div class="container">
        <div class="page-header">
          <h1>隐私政策</h1>
          <p>最后更新日期：2026年1月1日</p>
        </div>

        <div class="privacy-content">
          <section class="privacy-section">
            <h2>引言</h2>
            <p>StudyRoom 自习室管理系统（以下简称"我们"）非常重视您的隐私保护。本隐私政策旨在向您说明我们如何收集、使用、存储和保护您的个人信息。请您在使用本系统前仔细阅读本政策。</p>
          </section>

          <section class="privacy-section">
            <h2>一、我们收集的信息</h2>
            <p>为了向您提供服务，我们可能收集以下信息：</p>
            <div class="info-category">
              <h3>1. 账户信息</h3>
              <ul>
                <li>用户名和密码（加密存储）</li>
                <li>手机号码</li>
                <li>电子邮箱</li>
                <li>真实姓名（选填）</li>
              </ul>
            </div>
            <div class="info-category">
              <h3>2. 交易信息</h3>
              <ul>
                <li>充值记录</li>
                <li>消费记录</li>
                <li>预约记录</li>
                <li>使用记录</li>
              </ul>
            </div>
            <div class="info-category">
              <h3>3. 设备信息</h3>
              <ul>
                <li>设备类型和操作系统</li>
                <li>浏览器类型和版本</li>
                <li>IP地址</li>
                <li>访问时间和页面</li>
              </ul>
            </div>
          </section>

          <section class="privacy-section">
            <h2>二、信息的使用目的</h2>
            <p>我们收集的信息将用于以下目的：</p>
            <ul>
              <li>提供、维护和改进我们的服务</li>
              <li>处理您的预约和支付请求</li>
              <li>发送服务通知和提醒</li>
              <li>响应您的咨询和反馈</li>
              <li>分析用户行为，优化用户体验</li>
              <li>保障系统安全，防止欺诈行为</li>
              <li>遵守法律法规的要求</li>
            </ul>
          </section>

          <section class="privacy-section">
            <h2>三、信息的共享与披露</h2>
            <p>我们承诺对您的个人信息保密，不会向第三方出售您的个人信息。但在以下情况下，我们可能会共享您的信息：</p>
            <ul>
              <li><strong>经您同意：</strong>在获得您明确同意的情况下</li>
              <li><strong>服务提供商：</strong>与帮助我们运营业务的合作伙伴共享（如支付服务商），但仅限于提供服务所需的信息</li>
              <li><strong>法律要求：</strong>根据法律法规、法院命令或政府要求</li>
              <li><strong>保护权益：</strong>为保护我们、用户或公众的权益、财产或安全</li>
            </ul>
          </section>

          <section class="privacy-section">
            <h2>四、信息的存储与保护</h2>
            <p>我们采取多种安全措施保护您的个人信息：</p>
            <ul>
              <li><strong>数据加密：</strong>使用SSL/TLS加密传输，密码使用不可逆加密存储</li>
              <li><strong>访问控制：</strong>严格限制员工对用户数据的访问权限</li>
              <li><strong>安全审计：</strong>定期进行安全审计和漏洞扫描</li>
              <li><strong>数据备份：</strong>定期备份数据，防止数据丢失</li>
            </ul>
            <p>您的数据存储在中国境内的服务器上，我们不会将数据传输至境外。</p>
          </section>

          <section class="privacy-section">
            <h2>五、信息的保留期限</h2>
            <p>我们会在以下期限内保留您的个人信息：</p>
            <ul>
              <li>账户信息：在您使用账户期间保留，账户注销后保留6个月</li>
              <li>交易记录：保留3年，用于财务核算和纠纷处理</li>
              <li>日志信息：保留6个月</li>
              <li>其他信息：在实现收集目的后删除</li>
            </ul>
          </section>

          <section class="privacy-section">
            <h2>六、您的权利</h2>
            <p>您对您的个人信息享有以下权利：</p>
            <div class="rights-grid">
              <div class="right-item">
                <h3>访问权</h3>
                <p>您有权访问我们持有的您的个人信息</p>
              </div>
              <div class="right-item">
                <h3>更正权</h3>
                <p>您有权更正不准确或不完整的个人信息</p>
              </div>
              <div class="right-item">
                <h3>删除权</h3>
                <p>在特定情况下，您有权要求删除您的个人信息</p>
              </div>
              <div class="right-item">
                <h3>注销权</h3>
                <p>您有权注销账户，我们将删除或匿名化您的个人信息</p>
              </div>
            </div>
          </section>

          <section class="privacy-section">
            <h2>七、Cookie的使用</h2>
            <p>我们使用Cookie和类似技术来：</p>
            <ul>
              <li>保持您的登录状态</li>
              <li>记住您的偏好设置</li>
              <li>分析网站流量和使用情况</li>
            </ul>
            <p>您可以通过浏览器设置管理Cookie，但这可能影响某些功能的使用。</p>
          </section>

          <section class="privacy-section">
            <h2>八、未成年人保护</h2>
            <p>我们的服务面向所有年龄段用户。对于14周岁以下的未成年人，我们建议在监护人的陪同下使用本系统，并由监护人协助完成账户注册和信息填写。我们不会故意收集未成年人的个人信息。</p>
          </section>

          <section class="privacy-section">
            <h2>九、政策的更新</h2>
            <p>我们可能会不时更新本隐私政策。更新后的政策将在本页面公布，重大变更时我们会通过系统通知或其他方式告知您。建议您定期查看本政策。</p>
          </section>

          <section class="privacy-section">
            <h2>十、联系我们</h2>
            <p>如果您对本隐私政策有任何疑问、意见或请求，请通过以下方式联系我们：</p>
            <div class="contact-cards">
              <div class="contact-card">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/>
                  <polyline points="22,6 12,13 2,6"/>
                </svg>
                <span>support@studyroom.com</span>
              </div>
              <div class="contact-card">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M22 16.92v3a2 2 0 01-2.18 2 19.79 19.79 0 01-8.63-3.07 19.5 19.5 0 01-6-6 19.79 19.79 0 01-3.07-8.67A2 2 0 014.11 2h3a2 2 0 012 1.72 12.84 12.84 0 00.7 2.81 2 2 0 01-.45 2.11L8.09 9.91a16 16 0 006 6l1.27-1.27a2 2 0 012.11-.45 12.84 12.84 0 002.81.7A2 2 0 0122 16.92z"/>
                </svg>
                <span>400-888-8888</span>
              </div>
              <div class="contact-card">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0118 0z"/>
                  <circle cx="12" cy="10" r="3"/>
                </svg>
                <span>北京市海淀区中关村大街1号</span>
              </div>
            </div>
          </section>
        </div>

        <div class="privacy-footer-info">
          <p>如您对本隐私政策有任何疑问，请<a href="/contact">联系我们</a></p>
        </div>
      </div>
    </main>

    <footer class="privacy-footer">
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
.privacy-page {
  min-height: 100vh;
  background: #f8fafc;
}

.privacy-page.dark-mode {
  background: linear-gradient(135deg, #0f0f1a 0%, #1a1a2e 50%, #0f0f1a 100%);
}

.privacy-main {
  padding: 6rem 1.5rem 4rem;
}

.container {
  max-width: 800px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 3rem;
  padding-bottom: 2rem;
  border-bottom: 1px solid #e5e7eb;
}

.dark-mode .page-header {
  border-bottom-color: rgba(80, 80, 100, 0.3);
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
  font-size: 0.875rem;
  color: #6b7280;
}

.dark-mode .page-header p {
  color: #94a3b8;
}

.privacy-content {
  background: white;
  border-radius: 16px;
  padding: 2rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.dark-mode .privacy-content {
  background: rgba(30, 30, 50, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
}

.privacy-section {
  margin-bottom: 2rem;
}

.privacy-section:last-child {
  margin-bottom: 0;
}

.privacy-section h2 {
  font-size: 1.125rem;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 1rem;
  padding-left: 0.75rem;
  border-left: 3px solid #667eea;
}

.dark-mode .privacy-section h2 {
  color: #f8fafc;
  border-left-color: #a78bfa;
}

.privacy-section p {
  font-size: 0.9375rem;
  line-height: 1.8;
  color: #4b5563;
  margin-bottom: 0.75rem;
}

.dark-mode .privacy-section p {
  color: #cbd5e1;
}

.privacy-section ul {
  list-style: none;
  padding: 0;
  margin: 0.75rem 0;
}

.privacy-section li {
  position: relative;
  padding-left: 1.5rem;
  margin-bottom: 0.5rem;
  font-size: 0.9375rem;
  line-height: 1.7;
  color: #4b5563;
}

.dark-mode .privacy-section li {
  color: #cbd5e1;
}

.privacy-section li::before {
  content: '•';
  position: absolute;
  left: 0.5rem;
  color: #667eea;
}

.dark-mode .privacy-section li::before {
  color: #a78bfa;
}

.info-category {
  margin: 1rem 0;
  padding: 1rem;
  background: #f9fafb;
  border-radius: 8px;
}

.dark-mode .info-category {
  background: rgba(40, 40, 60, 0.6);
}

.info-category h3 {
  font-size: 0.9375rem;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 0.5rem;
}

.dark-mode .info-category h3 {
  color: #f8fafc;
}

.info-category ul {
  margin: 0;
}

.info-category li {
  font-size: 0.875rem;
}

.rights-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
  margin-top: 1rem;
}

.right-item {
  padding: 1rem;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  border-radius: 8px;
}

.dark-mode .right-item {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
}

.right-item h3 {
  font-size: 0.9375rem;
  font-weight: 600;
  color: #667eea;
  margin-bottom: 0.25rem;
}

.dark-mode .right-item h3 {
  color: #a78bfa;
}

.right-item p {
  font-size: 0.8125rem;
  color: #6b7280;
  margin: 0;
}

.dark-mode .right-item p {
  color: #94a3b8;
}

.contact-cards {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  margin-top: 1rem;
}

.contact-card {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1rem;
  background: #f9fafb;
  border-radius: 8px;
  color: #4b5563;
  font-size: 0.875rem;
}

.dark-mode .contact-card {
  background: rgba(40, 40, 60, 0.6);
  color: #cbd5e1;
}

.contact-card svg {
  width: 18px;
  height: 18px;
  color: #667eea;
}

.dark-mode .contact-card svg {
  color: #a78bfa;
}

.privacy-footer-info {
  text-align: center;
  margin-top: 2rem;
  padding: 1.5rem;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  border-radius: 12px;
}

.dark-mode .privacy-footer-info {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
}

.privacy-footer-info p {
  font-size: 0.875rem;
  color: #6b7280;
}

.dark-mode .privacy-footer-info p {
  color: #94a3b8;
}

.privacy-footer-info a {
  color: #667eea;
  text-decoration: none;
}

.dark-mode .privacy-footer-info a {
  color: #a78bfa;
}

.privacy-footer-info a:hover {
  text-decoration: underline;
}

.privacy-footer {
  text-align: center;
  padding: 2rem;
  color: #9ca3af;
  font-size: 0.875rem;
}

@media (max-width: 640px) {
  .privacy-content {
    padding: 1.5rem;
  }

  .privacy-section h2 {
    font-size: 1rem;
  }

  .privacy-section p,
  .privacy-section li {
    font-size: 0.875rem;
  }

  .rights-grid {
    grid-template-columns: 1fr;
  }

  .contact-cards {
    flex-direction: column;
  }
}
</style>
