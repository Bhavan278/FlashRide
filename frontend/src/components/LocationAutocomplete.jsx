import { useEffect, useRef, useState } from 'react';
import { MapPin, Navigation } from 'lucide-react';
import { locationApi } from '../api/client';

export function LocationAutocomplete({
  id,
  label,
  value,
  onChange,
  onSelect,
  placeholder = 'Search city or neighborhood',
  variant = 'pickup',
  required = false,
}) {
  const [open, setOpen] = useState(false);
  const [suggestions, setSuggestions] = useState([]);
  const [loading, setLoading] = useState(false);
  const wrapperRef = useRef(null);

  useEffect(() => {
    const handleOutside = (e) => {
      if (wrapperRef.current && !wrapperRef.current.contains(e.target)) {
        setOpen(false);
      }
    };
    document.addEventListener('mousedown', handleOutside);
    return () => document.removeEventListener('mousedown', handleOutside);
  }, []);

  useEffect(() => {
    if (!open) return;
    let cancelled = false;
    const timer = window.setTimeout(async () => {
      setLoading(true);
      try {
        const res = await locationApi.search(value);
        if (!cancelled) {
          setSuggestions(Array.isArray(res?.data) ? res.data : []);
        }
      } catch {
        if (!cancelled) setSuggestions([]);
      } finally {
        if (!cancelled) setLoading(false);
      }
    }, 180);

    return () => {
      cancelled = true;
      window.clearTimeout(timer);
    };
  }, [value, open]);

  return (
    <div className="field autocomplete" ref={wrapperRef}>
      {label && (
        <label htmlFor={id} className="field-label">
          {label}
        </label>
      )}
      <div className="input-with-icon">
        <span className="input-icon-left">
          {variant === 'pickup' ? <Navigation size={16} /> : <MapPin size={16} />}
        </span>
        <input
          id={id}
          type="text"
          className="input"
          value={value}
          required={required}
          autoComplete="off"
          placeholder={placeholder}
          onFocus={() => setOpen(true)}
          onBlur={() => window.setTimeout(() => setOpen(false), 160)}
          onKeyDown={(e) => {
            if (e.key === 'Escape' || e.key === 'Tab') {
              setOpen(false);
            }
          }}
          onChange={(e) => {
            onChange(e.target.value);
            setOpen(true);
          }}
        />
      </div>

      {open && (loading || suggestions.length > 0) && (
        <div className="autocomplete-menu" role="listbox">
          {loading && suggestions.length === 0 && (
            <div style={{ padding: '10px 12px', fontSize: '0.84rem', color: 'var(--ink-muted)' }}>
              Searching locations...
            </div>
          )}
          {suggestions.map((item, idx) => (
            <button
              key={`${item.displayName}-${idx}`}
              type="button"
              role="option"
              className="autocomplete-item"
              onClick={() => {
                onChange(item.displayName);
                if (onSelect) onSelect(item);
                setOpen(false);
              }}
            >
              <MapPin size={15} style={{ marginTop: 3, color: 'var(--accent)', flexShrink: 0 }} />
              <div>
                <strong>{item.displayName.split(',')[0]}</strong>
                <span>{item.displayName}</span>
              </div>
            </button>
          ))}
        </div>
      )}
    </div>
  );
}
