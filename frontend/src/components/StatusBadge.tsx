export type OrderStatus = 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED';

interface StatusBadgeProps {
  status: OrderStatus;
}

const LABEL: Record<OrderStatus, string> = {
  PENDING: 'Chờ xử lý',
  PROCESSING: 'Đang xử lý',
  COMPLETED: 'Hoàn tất',
  FAILED: 'Thất bại',
};

const STYLE: Record<OrderStatus, string> = {
  PENDING: 'badge badge--pending',
  PROCESSING: 'badge badge--processing',
  COMPLETED: 'badge badge--completed',
  FAILED: 'badge badge--failed',
};

export function StatusBadge({ status }: StatusBadgeProps) {
  return <span className={STYLE[status]}>{LABEL[status]}</span>;
}
