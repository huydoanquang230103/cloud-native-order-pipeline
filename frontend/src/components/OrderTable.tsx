import { StatusBadge } from './StatusBadge';
import type { Order } from '../types';

interface OrderTableProps {
  orders: Order[];
}

const formatDate = (iso: string) => new Date(iso).toLocaleString('vi-VN');

export function OrderTable({ orders }: OrderTableProps) {
  if (orders.length === 0) {
    return <p className="empty">Chưa có đơn nào.</p>;
  }

  const pendingCount = orders.filter((o) => o.status === 'PENDING').length;

  return (
    <div>
      {pendingCount > 0 && <span className="chip">{pendingCount} đơn đang chờ</span>}
      <table>
        <thead>
          <tr>
            <th>Mã đơn</th>
            <th>Khách hàng</th>
            <th>Trạng thái</th>
            <th>Tổng</th>
            <th>Tệp</th>
            <th>Thời gian</th>
          </tr>
        </thead>
        <tbody>
          {orders.map((order) => (
            <tr
              key={order.id}
              className={order.status === 'FAILED' ? 'row--failed' : undefined}
            >
              <td>{order.id.slice(0, 8)}…</td>
              <td>{order.customerName}</td>
              <td>
                <StatusBadge status={order.status} />
              </td>
              <td>
                {order.amount.toLocaleString('vi-VN', {
                  style: 'currency',
                  currency: 'VND',
                })}
              </td>
              <td>{order.attachmentKey ? '📎' : '—'}</td>
              <td>{formatDate(order.createdAt)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
