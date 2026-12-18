import { request } from '../../services/api';

interface ProductSummary {
  id: number;
  title: string;
  safetyClassLabel: string;
}

Page({
  data: { products: [] as ProductSummary[] },
  onShow() {
    request<ProductSummary[]>('/api/buyer/v1/products', 'GET')
      .then((products) => this.setData({ products }))
      .catch(() => wx.showToast({ title: '加载失败', icon: 'none' }));
  },
  openDetail(e: WechatMiniprogram.BaseEvent) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: `/pages/catalog/detail?id=${id}` });
  },
  goCenter() {
    wx.navigateTo({ url: '/pages/user/center' });
  },
});