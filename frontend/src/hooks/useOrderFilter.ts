import { useState } from 'react';
import type { Order, StatusFilter } from '../types';

export function useOrderFilter(orders: Order[]) {
  const [filter, setFilter] = useState<StatusFilter>('ALL');

  // derived: tính tại render, KHÔNG lưu trong state
  const filtered =
    filter === 'ALL' ? orders : orders.filter((o) => o.status === filter);

  const counts: Record<StatusFilter, number> = {
    ALL: orders.length,
    PENDING: orders.filter((o) => o.status === 'PENDING').length,
    PROCESSING: orders.filter((o) => o.status === 'PROCESSING').length,
    COMPLETED: orders.filter((o) => o.status === 'COMPLETED').length,
    FAILED: orders.filter((o) => o.status === 'FAILED').length,
  };

  return { filter, setFilter, filtered, counts };
}
