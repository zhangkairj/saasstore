import { request } from '../../services/api';

Page({
  data: { skuId: 0, title: '' },
  onLoad(query: Record<string, string>) {
    this.setData({
      skuId: Number(query.skuId),
      title: decodeURIComponent(query.title || ''),
    });
  },
  confirm() {
    const { skuId } = this.data;
    request<{ status: string }>('/api/buyer/v1/intent-orders', 'POST', { skuId, qty: 1 })
      .then(() => {
        wx.showToast({ title: '已提交意向' });
        wx.redirectTo({ url: '/pages/user/center' });
      })
      .catch(() => wx.showToast({ title: '提交失败', icon: 'none' }));
  },
});