import { useState } from 'react';
import { StatusBadge, type OrderStatus } from './StatusBadge';

const CYCLE: OrderStatus[] = ['PENDING', 'PROCESSING', 'COMPLETED', 'FAILED'];

const advance = (prev: OrderStatus): OrderStatus =>
  CYCLE[(CYCLE.indexOf(prev) + 1) % CYCLE.length];

export function StatusToggler() {
  const [status, setStatus] = useState<OrderStatus>('PENDING');

  return (
    <div>
      <p>
        Trạng thái (state của component này): <StatusBadge status={status} />
      </p>
      <div className="row">
        <button onClick={() => setStatus(advance)}>Tiến →</button>
        <button onClick={() => setStatus('PENDING')}>Đặt lại</button>
      </div>
    </div>
  );
}
