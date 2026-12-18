import { api } from '../../services/api';

interface Campaign {
  id: number;
  productId: number;
  status: string;
  etaDesc?: string;
  gapBySize: Record<string, number>;
  fulfilled: boolean;
}

Page({
  data: {
    campaigns: [] as Campaign[],
  },
  onShow() {
    this.load();
  },
  async load() {
    const campaigns = await api.get<Campaign[]>('/api/buyer/v1/group-buy/campaigns');
    this.setData({ campaigns });
  },
});