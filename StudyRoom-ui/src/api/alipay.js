import request from './request.js'

export const alipayApi = {
  // 模拟支付宝支付（account=手机号，paymentPassword=6位支付密码）
  pay(account, paymentPassword, amount) {
    return request.post('/alipay/pay', { account, paymentPassword, amount })
  },

  // 查询指定支付宝账户信息
  getAccountInfo(account) {
    return request.get('/alipay/account-info', { params: { account } })
  }
}
