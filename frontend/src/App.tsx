import { StatusBadge } from './components/StatusBadge';
import { StatusToggler } from './components/StatusToggler';
import { OrdersSection } from './components/OrdersSection';

function App() {
  return (
    <div>
      <h1>Cloud Native Order Pipeline</h1>

      <h2>Danh sách đơn (fetch thật từ order-service)</h2>
      <OrdersSection />

      <hr />

      <h2>Bài 2–3 — Tham chiếu (props & state)</h2>
      <p>
        <StatusBadge status="PENDING" />
        <StatusBadge status="PROCESSING" />
        <StatusBadge status="COMPLETED" />
        <StatusBadge status="FAILED" />
      </p>
      <StatusToggler />
    </div>
  );
}

export default App
