import { apiFetch } from './http';

export interface Category {
  id: number;
  name: string;
  sortOrder: number;
}

export interface ProductSummary {
  id: number;
  title: string;
  fabricDesc: string;
  safetyClassLabel: string;
  status: string;
}

export interface SkuView {
  id: number;
  sizeLabel: string;
  priceFen: number;
  inStock: boolean;
}

export interface ProductDetail {
  id: number;
  title: string;
  fabricDesc: string;
  safetyClassLabel: string;
  sizeChartJson: string;
  imageUrls: string[];
  skus: SkuView[];
  markupRate: number;
}

export async function login(tenantId: number, username: string, password: string) {
  const data = await apiFetch<{
    accessToken: string;
    tenantId: number;
    planType: string;
  }>('/api/admin/v1/auth/login', {
    method: 'POST',
    body: JSON.stringify({ tenantId, username, password }),
  });
  localStorage.setItem('accessToken', data.accessToken);
  return data;
}

export const listCategories = () => apiFetch<Category[]>('/api/admin/v1/categories');

export const listProducts = (categoryId?: number) => {
  const q = categoryId ? `?categoryId=${categoryId}` : '';
  return apiFetch<ProductSummary[]>(`/api/admin/v1/products${q}`);
};

export const getProduct = (id: number) => apiFetch<ProductDetail>(`/api/admin/v1/products/${id}`);

export async function createProduct(payload: {
  categoryId: number;
  title: string;
  fabricDesc: string;
  safetyClassLabel: string;
  sizeChartJson: string;
  markupRate: number;
  imageUrls: string[];
}) {
  return apiFetch<{ id: number }>('/api/admin/v1/products', {
    method: 'POST',
    body: JSON.stringify(payload),
  });
}

export async function batchSkus(
  productId: number,
  lines: { sizeLabel: string; costFen: number; priceFen: number; stockQty: number }[],
) {
  return apiFetch<void>(`/api/admin/v1/products/${productId}/skus/batch`, {
    method: 'POST',
    body: JSON.stringify({ lines }),
  });
}

export interface IntentOrder {
  id: number;
  skuId: number;
  qty: number;
  status: string;
  productTitle: string;
  sizeLabel: string;
}

export const listIntentOrders = () =>
  apiFetch<IntentOrder[]>('/api/admin/v1/intent-orders');