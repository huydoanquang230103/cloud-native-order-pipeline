import { useOrders } from '../hooks/useOrders';
import { useOrderFilter } from '../hooks/useOrderFilter';
import { OrderForm } from './OrderForm';
import { OrderTable } from './OrderTable';
import { StatusFilterBar } from './StatusFilterBar';

export function OrdersSection() {
  const { orders, loading, error, refetch } = useOrders();
  const { filter, setFilter, filtered, counts } = useOrderFilter(orders);

  return (
    <div>
      <OrderForm onCreated={refetch} />
      {loading && <p>Đang tải danh sách đơn…</p>}
      {error && <p className="error">Lỗi tải dữ liệu: {error}</p>}
      {!loading && !error && (
        <>
          <StatusFilterBar filter={filter} counts={counts} onChange={setFilter} />
          <OrderTable orders={filtered} />
        </>
      )}
    </div>
  );
}
