import { useState, type FormEvent } from 'react';

interface OrderFormProps {
  onCreated: () => void;
}

const API_BASE = 'http://localhost:8081';

export function OrderForm({ onCreated }: OrderFormProps) {
  const [customerName, setCustomerName] = useState('');
  const [amount, setAmount] = useState('');
  const [file, setFile] = useState<File | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);

    if (!customerName.trim()) {
      setError('Vui lòng nhập tên khách hàng.');
      return;
    }
    const amountNum = Number(amount);
    if (!amount || Number.isNaN(amountNum) || amountNum <= 0) {
      setError('Vui lòng nhập số tiền > 0.');
      return;
    }

    const form = new FormData();
    form.append('customerName', customerName.trim());
    form.append('amount', String(amountNum));
    if (file) form.append('file', file);

    setSubmitting(true);
    try {
      const res = await fetch(`${API_BASE}/api/orders`, { method: 'POST', body: form });
      if (!res.ok) {
        throw new Error(`HTTP ${res.status} ${res.statusText}`);
      }
      const created = (await res.json()) as { id: string; status: string };
      setSuccess(`Đã tạo đơn ${created.id.slice(0, 8)}… (status: ${created.status})`);
      setCustomerName('');
      setAmount('');
      setFile(null);
      onCreated();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Tạo đơn thất bại');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form className="order-form" onSubmit={handleSubmit}>
      <h3>Tạo đơn mới</h3>

      <label>
        Tên khách hàng
        <input
          value={customerName}
          onChange={(e) => setCustomerName(e.target.value)}
          placeholder="Nguyễn Văn A"
        />
      </label>

      <label>
        Số tiền (VND)
        <input
          type="number"
          min={0}
          step="0.01"
          value={amount}
          onChange={(e) => setAmount(e.target.value)}
          placeholder="2500000"
        />
      </label>

      <label>
        Tệp đính kèm (không bắt buộc)
        <input
          type="file"
          onChange={(e) => setFile(e.target.files?.[0] ?? null)}
        />
      </label>

      <div className="row">
        <button type="submit" disabled={submitting}>
          {submitting ? 'Đang tạo…' : 'Tạo đơn'}
        </button>
      </div>

      {error && <p className="error">{error}</p>}
      {success && <p className="success">{success}</p>}
    </form>
  );
}
