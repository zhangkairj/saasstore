import { getToken } from './http';

export async function fetchSlowMoving() {
  const token = getToken();
  const res = await fetch('/api/admin/v1/inventory/slow-moving', {
    headers: { Authorization: `Bearer ${token}` },
  });
  return res.json();
}

export function inventoryExportUrl() {
  return '/api/admin/v1/inventory/export';
}

export async function archiveProduct(productId: number) {
  const token = getToken();
  await fetch(`/api/admin/v1/inventory/products/${productId}/status`, {
    method: 'PATCH',
    headers: {
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ status: 'ARCHIVED' }),
  });
}