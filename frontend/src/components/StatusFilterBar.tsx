import { STATUS_FILTERS, type StatusFilter } from '../types';

interface StatusFilterBarProps {
  filter: StatusFilter;
  counts: Record<StatusFilter, number>;
  onChange: (filter: StatusFilter) => void;
}

export function StatusFilterBar({
  filter,
  counts,
  onChange,
}: StatusFilterBarProps) {
  return (
    <div className="filter-bar" role="group" aria-label="Lọc theo trạng thái">
      {STATUS_FILTERS.map((f) => {
        const active = f === filter;
        return (
          <button
            key={f}
            type="button"
            className={active ? 'chip chip--active' : 'chip'}
            aria-pressed={active}
            onClick={() => onChange(f)}
          >
            {f === 'ALL' ? 'Tất cả' : f} ({counts[f]})
          </button>
        );
      })}
    </div>
  );
}
