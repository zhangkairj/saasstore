import { request } from '../../services/api';

interface IntentOrder {
  id: number;
  productTitle: string;
  sizeLabel: string;
  qty: number;
  status: string;
}

interface BuyerOrder {
  id: number;
  orderNo: string;
  status: string;
  profitFen: number;
  paidFen: number;
}

Page({
  data: {
    intents: [] as IntentOrder[],
    orders: [] as BuyerOrder[],
  },
  onShow() {
    Promise.all([
      request<IntentOrder[]>('/api/buyer/v1/intent-orders', 'GET'),
      request<BuyerOrder[]>('/api/buyer/v1/orders', 'GET'),
    ])
      .then(([intents, orders]) => this.setData({ intents, orders }))
      .catch(() => wx.showToast({ title: '加载失败', icon: 'none' }));
  },
});