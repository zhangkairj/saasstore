import { request } from '../../services/api';

interface SkuView {
  id: number;
  sizeLabel: string;
  priceFen: number;
  inStock: boolean;
}

interface ProductDetail {
  id: number;
  title: string;
  fabricDesc: string;
  safetyClassLabel: string;
  skus: SkuView[];
}

Page({
  data: {
    product: null as ProductDetail | null,
    selectedSkuId: 0,
  },
  onLoad(query: Record<string, string>) {
    const id = query.id;
    request<ProductDetail>(`/api/buyer/v1/products/${id}`, 'GET')
      .then((product) => this.setData({ product }))
      .catch(() => wx.showToast({ title: '加载失败', icon: 'none' }));
  },
  selectSku(e: WechatMiniprogram.BaseEvent) {
    const skuId = Number(e.currentTarget.dataset.skuid);
    this.setData({ selectedSkuId: skuId });
  },
  submitIntent() {
    const { selectedSkuId, product } = this.data;
    if (!selectedSkuId || !product) {
      wx.showToast({ title: '请选择尺码', icon: 'none' });
      return;
    }
    wx.navigateTo({
      url: `/pages/order/intent-submit?skuId=${selectedSkuId}&title=${encodeURIComponent(product.title)}`,
    });
  },
});