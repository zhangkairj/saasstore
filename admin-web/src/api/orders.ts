import { apiFetch } from './http';

export interface OrderRow {
  id: number;
  orderNo: string;
  source: string;
  paidFen: number;
  freightFen: number;
  profitFen: number;
  status: string;
}

export const listOrders = () => apiFetch<OrderRow[]>('/api/admin/v1/orders');

export async function confirmIntent(payload: {
  intentOrderId: number;
  paidFen: number;
  freightFen: number;
  source: string;
  shipTrackingNo?: string;
}) {
  return apiFetch<{ id: number }>('/api/admin/v1/orders/from-intent', {
    method: 'POST',
    body: JSON.stringify(payload),
  });
}

export async function fetchProfitReport(period: 'day' | 'week' | 'month' = 'day') {
  return apiFetch<Record<string, unknown>>(`/api/admin/v1/reports/profit?period=${period}`);
}

export function profitExportUrl(period: string) {
  return `/api/admin/v1/reports/profit/export?period=${period}`;
}