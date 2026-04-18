<template>
  <div class="terms-page" :class="{ 'dark-mode': isDark }">
    <UserNavbar />
    
    <main class="terms-main">
      <div class="container">
        <div class="page-header">
          <h1>使用条款</h1>
          <p>最后更新日期：2026年1月1日</p>
        </div>

        <div class="terms-content">
          <section class="terms-section">
            <h2>一、服务条款的接受</h2>
            <p>欢迎使用 StudyRoom 自习室管理系统（以下简称"本系统"）。在使用本系统之前，请您仔细阅读以下条款。使用本系统即表示您同意接受这些条款的约束。如果您不同意这些条款，请勿使用本系统。</p>
          </section>

          <section class="terms-section">
            <h2>二、服务说明</h2>
            <p>本系统为用户提供自习室座位预约、在线支付、使用管理等服务。我们保留随时修改、暂停或终止服务的权利，恕不另行通知。</p>
            <ul>
              <li>座位预约服务：用户可在线查看座位状态并进行预约</li>
              <li>在线支付服务：用户可通过系统进行充值和支付</li>
              <li>使用管理服务：用户可管理自己的预约记录和使用状态</li>
              <li>消息通知服务：系统会向用户发送预约提醒等通知</li>
            </ul>
          </section>

          <section class="terms-section">
            <h2>三、用户注册</h2>
            <p>使用本系统需要先注册账户。您同意：</p>
            <ul>
              <li>提供真实、准确、完整的个人资料</li>
              <li>及时更新您的个人资料以保持其准确性</li>
              <li>对您的账户和密码的安全负责</li>
              <li>对您账户下的所有活动和事件负责</li>
              <li>如发现任何未经授权使用您账户的情况，立即通知我们</li>
            </ul>
          </section>

          <section class="terms-section">
            <h2>四、用户行为规范</h2>
            <p>您同意不会：</p>
            <ul>
              <li>使用本系统进行任何违法或不当的活动</li>
              <li>冒充他人或伪造身份信息</li>
              <li>干扰或破坏本系统的正常运行</li>
              <li>未经授权访问他人的账户或数据</li>
              <li>传播病毒、木马或其他恶意代码</li>
              <li>收集或存储其他用户的个人信息</li>
              <li>将账户转借、出租或出售给他人使用</li>
            </ul>
          </section>

          <section class="terms-section">
            <h2>五、预约规则</h2>
            <p>使用座位预约服务时，您同意遵守以下规则：</p>
            <ul>
              <li>预约成功后，座位将为您保留30分钟，请在规定时间内开始使用</li>
              <li>超过保留时间未开始使用的预约将自动取消，费用退还至账户余额</li>
              <li>开始使用后无法取消预约</li>
              <li>使用时间到期后，系统将自动结束使用并释放座位</li>
              <li>请爱护公共设施，保持环境整洁</li>
              <li>请勿在自习室内大声喧哗或进行影响他人的活动</li>
            </ul>
          </section>

          <section class="terms-section">
            <h2>六、支付与退款</h2>
            <p>关于支付和退款：</p>
            <ul>
              <li>本系统采用预充值模式，用户需先充值后消费</li>
              <li>充值成功后，金额将即时到账</li>
              <li>预约取消后，费用将退还至账户余额</li>
              <li>账户余额可随时申请提现，将在3-5个工作日内处理</li>
              <li>如有任何支付问题，请联系客服处理</li>
            </ul>
          </section>

          <section class="terms-section">
            <h2>七、知识产权</h2>
            <p>本系统的所有内容，包括但不限于文字、图片、软件、代码、商标等，均属于本系统或其许可方所有，受相关知识产权法律保护。未经授权，您不得复制、修改、传播或用于商业目的。</p>
          </section>

          <section class="terms-section">
            <h2>八、免责声明</h2>
            <p>在法律允许的范围内：</p>
            <ul>
              <li>本系统不对因网络、设备故障等原因导致的服务中断负责</li>
              <li>本系统不对用户因违反本条款而导致的任何损失负责</li>
              <li>本系统不对第三方链接的内容负责</li>
              <li>本系统保留随时修改服务内容和价格的权利</li>
            </ul>
          </section>

          <section class="terms-section">
            <h2>九、隐私保护</h2>
            <p>我们重视您的隐私保护。关于我们如何收集、使用和保护您的个人信息，请参阅我们的<a href="/privacy" class="link">隐私政策</a>。</p>
          </section>

          <section class="terms-section">
            <h2>十、条款修改</h2>
            <p>我们保留随时修改本条款的权利。修改后的条款将在本系统公布，您继续使用本系统即表示您接受修改后的条款。如果您不同意修改后的条款，请停止使用本系统。</p>
          </section>

          <section class="terms-section">
            <h2>十一、争议解决</h2>
            <p>因使用本系统而产生的任何争议，双方应首先协商解决。协商不成的，任何一方均可向本系统所在地人民法院提起诉讼。</p>
          </section>

          <section class="terms-section">
            <h2>十二、联系我们</h2>
            <p>如果您对本条款有任何疑问，请通过以下方式联系我们：</p>
            <ul>
              <li>邮箱：support@studyroom.com</li>
              <li>电话：400-888-8888</li>
              <li>地址：北京市海淀区中关村大街1号 科技大厦A座18层</li>
            </ul>
          </section>
        </div>

        <div class="terms-footer-info">
          <p>如您对本使用条款有任何疑问，请<a href="/contact">联系我们</a></p>
        </div>
      </div>
    </main>

    <footer class="terms-footer">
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
.terms-page {
  min-height: 100vh;
  background: #f8fafc;
}

.terms-page.dark-mode {
  background: linear-gradient(135deg, #0f0f1a 0%, #1a1a2e 50%, #0f0f1a 100%);
}

.terms-main {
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

.terms-content {
  background: white;
  border-radius: 16px;
  padding: 2rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.dark-mode .terms-content {
  background: rgba(30, 30, 50, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.15);
}

.terms-section {
  margin-bottom: 2rem;
}

.terms-section:last-child {
  margin-bottom: 0;
}

.terms-section h2 {
  font-size: 1.125rem;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 1rem;
  padding-left: 0.75rem;
  border-left: 3px solid #667eea;
}

.dark-mode .terms-section h2 {
  color: #f8fafc;
  border-left-color: #a78bfa;
}

.terms-section p {
  font-size: 0.9375rem;
  line-height: 1.8;
  color: #4b5563;
  margin-bottom: 0.75rem;
}

.dark-mode .terms-section p {
  color: #cbd5e1;
}

.terms-section ul {
  list-style: none;
  padding: 0;
  margin: 0.75rem 0;
}

.terms-section li {
  position: relative;
  padding-left: 1.5rem;
  margin-bottom: 0.5rem;
  font-size: 0.9375rem;
  line-height: 1.7;
  color: #4b5563;
}

.dark-mode .terms-section li {
  color: #cbd5e1;
}

.terms-section li::before {
  content: '•';
  position: absolute;
  left: 0.5rem;
  color: #667eea;
}

.dark-mode .terms-section li::before {
  color: #a78bfa;
}

.link {
  color: #667eea;
  text-decoration: none;
}

.dark-mode .link {
  color: #a78bfa;
}

.link:hover {
  text-decoration: underline;
}

.terms-footer-info {
  text-align: center;
  margin-top: 2rem;
  padding: 1.5rem;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  border-radius: 12px;
}

.dark-mode .terms-footer-info {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
}

.terms-footer-info p {
  font-size: 0.875rem;
  color: #6b7280;
}

.dark-mode .terms-footer-info p {
  color: #94a3b8;
}

.terms-footer-info a {
  color: #667eea;
  text-decoration: none;
}

.dark-mode .terms-footer-info a {
  color: #a78bfa;
}

.terms-footer-info a:hover {
  text-decoration: underline;
}

.terms-footer {
  text-align: center;
  padding: 2rem;
  color: #9ca3af;
  font-size: 0.875rem;
}

@media (max-width: 640px) {
  .terms-content {
    padding: 1.5rem;
  }

  .terms-section h2 {
    font-size: 1rem;
  }

  .terms-section p,
  .terms-section li {
    font-size: 0.875rem;
  }
}
</style>
