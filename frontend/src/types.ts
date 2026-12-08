import type { OrderStatus } from './components/StatusBadge';

export interface Order {
  id: string;
  customerName: string;
  amount: number;
  attachmentKey: string | null;
  status: OrderStatus;
  createdAt: string;
  updatedAt: string;
}

export type StatusFilter = 'ALL' | OrderStatus;

export const STATUS_FILTERS: StatusFilter[] = [
  'ALL',
  'PENDING',
  'PROCESSING',
  'COMPLETED',
  'FAILED',
];
