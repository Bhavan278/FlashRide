export function BrandMark({ compact = false }) {
  return (
    <span className="brand">
      <span className="brand-mark" aria-hidden="true">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
          <path
            d="M13.5 2.5L4.5 13.5h6.5L9.5 21.5l10-11h-6.5l.5-8z"
            fill="currentColor"
            style={{ color: 'var(--brand-bolt, #F0AB1C)' }}
          />
        </svg>
      </span>
      {!compact && <span>Flash Ride</span>}
    </span>
  );
}
