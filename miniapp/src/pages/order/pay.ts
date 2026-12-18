import { api } from '../../services/api';

Page({
  data: {
    orderId: 0,
    canPay: false,
    payResult: '',
  },
  onLoad(query: Record<string, string>) {
    const orderId = Number(query.orderId || 0);
    this.setData({ orderId });
    this.loadPlan();
  },
  async loadPlan() {
    const meta = await api.get<{ planType: string; wechatPayEnabled: boolean }>(
      '/api/buyer/v1/meta/plan',
    );
    this.setData({ canPay: meta.wechatPayEnabled });
  },
  async onPay() {
    if (!this.data.canPay) {
      wx.showToast({ title: '当前店铺未开通支付', icon: 'none' });
      return;
    }
    const res = await api.post<{ prepayToken: string; notifyKey: string }>(
      `/api/buyer/v1/orders/${this.data.orderId}/pay`,
      {},
    );
    this.setData({ payResult: res.prepayToken });
    wx.showToast({ title: '已创建支付单（开发模拟）', icon: 'success' });
  },
});