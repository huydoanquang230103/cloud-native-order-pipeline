import type { Order } from '../types';

const API_BASE = 'http://localhost:8081';

export async function fetchOrders(signal?: AbortSignal): Promise<Order[]> {
  const res = await fetch(`${API_BASE}/api/orders`, { signal });
  if (!res.ok) {
    throw new Error(`HTTP ${res.status} ${res.statusText}`);
  }
  return (await res.json()) as Order[];
}
