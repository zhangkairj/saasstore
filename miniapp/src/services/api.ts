const API_BASE = 'http://localhost:8080';
const TENANT_ID = '1';

function buyerHeaders(): WechatMiniprogram.IAnyObject {
  const openid = wx.getStorageSync('buyerOpenid') || 'dev-buyer-001';
  wx.setStorageSync('buyerOpenid', openid);
  return {
    'Content-Type': 'application/json',
    'X-Tenant-Id': TENANT_ID,
    'X-Buyer-Openid': openid,
  };
}

export const api = {
  get<T>(path: string) {
    return request<T>(path, 'GET');
  },
  post<T>(path: string, data?: object) {
    return request<T>(path, 'POST', data);
  },
};

export function request<T>(path: string, method: 'GET' | 'POST', data?: object): Promise<T> {
  return new Promise((resolve, reject) => {
    wx.request({
      url: `${API_BASE}${path}`,
      method,
      header: buyerHeaders(),
      data,
      success: (res) => {
        if (res.statusCode >= 200 && res.statusCode < 300) {
          resolve(res.data as T);
          return;
        }
        reject(new Error(String(res.data)));
      },
      fail: reject,
    });
  });
}