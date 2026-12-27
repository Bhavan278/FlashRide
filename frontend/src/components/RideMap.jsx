import { useEffect, useRef } from 'react';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import { Info } from 'lucide-react';
import { useTheme } from '../context/ThemeContext';

const DEFAULT_CENTER = [12.9716, 77.5946]; // Bengaluru

export function RideMap({
  sourceLat,
  sourceLon,
  destLat,
  destLon,
  sourceLabel = 'Pickup',
  destLabel = 'Destination',
  height = 390,
  estimated = false,
}) {
  const containerRef = useRef(null);
  const mapRef = useRef(null);
  const tileRef = useRef(null);
  const layerGroupRef = useRef(null);
  const { theme } = useTheme();

  useEffect(() => {
    if (!containerRef.current || mapRef.current) return;
    const map = L.map(containerRef.current, {
      center: DEFAULT_CENTER,
      zoom: 12,
      zoomControl: true,
      scrollWheelZoom: false,
    });
    layerGroupRef.current = L.layerGroup().addTo(map);
    mapRef.current = map;

    return () => {
      map.remove();
      mapRef.current = null;
      tileRef.current = null;
      layerGroupRef.current = null;
    };
  }, []);

  useEffect(() => {
    const map = mapRef.current;
    if (!map) return;
    if (tileRef.current) {
      map.removeLayer(tileRef.current);
    }
    const url = 'https://tile.openstreetmap.org/{z}/{x}/{y}.png';
    tileRef.current = L.tileLayer(url, {
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
      maxZoom: 19,
    }).addTo(map);
  }, []);

  useEffect(() => {
    const map = mapRef.current;
    const group = layerGroupRef.current;
    if (!map || !group) return;
    group.clearLayers();

    const hasSource = Number.isFinite(Number(sourceLat)) && Number.isFinite(Number(sourceLon));
    const hasDest = Number.isFinite(Number(destLat)) && Number.isFinite(Number(destLon));

    const bounds = [];

    if (hasSource) {
      const sPt = [Number(sourceLat), Number(sourceLon)];
      bounds.push(sPt);
      L.circleMarker(sPt, {
        radius: 9,
        color: '#0f141a',
        weight: 2.5,
        fillColor: '#137a52',
        fillOpacity: 1,
      })
        .bindPopup(`<strong>Pickup</strong><br/>${escapeHtml(sourceLabel)}`)
        .addTo(group);
    }

    if (hasDest) {
      const dPt = [Number(destLat), Number(destLon)];
      bounds.push(dPt);
      L.circleMarker(dPt, {
        radius: 9,
        color: '#0f141a',
        weight: 2.5,
        fillColor: '#f0ab1c',
        fillOpacity: 1,
      })
        .bindPopup(`<strong>Destination</strong><br/>${escapeHtml(destLabel)}`)
        .addTo(group);
    }

    if (hasSource && hasDest) {
      const sPt = [Number(sourceLat), Number(sourceLon)];
      const dPt = [Number(destLat), Number(destLon)];
      L.polyline([sPt, dPt], {
        color: theme === 'dark' ? '#f0ab1c' : '#0f141a',
        weight: 3.5,
        dashArray: '7, 7',
        opacity: 0.85,
      }).addTo(group);
    }

    if (bounds.length >= 2) {
      map.fitBounds(bounds, { padding: [52, 52], maxZoom: 15 });
    } else if (bounds.length === 1) {
      map.setView(bounds[0], 13);
    } else {
      map.setView(DEFAULT_CENTER, 11);
    }
  }, [sourceLat, sourceLon, destLat, destLon, sourceLabel, destLabel, theme]);

  return (
    <div>
      <div className="map-frame" style={{ height }}>
        <div ref={containerRef} style={{ width: '100%', height: '100%' }} aria-label="Ride route map" />
      </div>
      <div className="map-note">
        <Info size={13} />
        <span>
          {sourceLat != null && destLat != null
            ? estimated
              ? 'Markers show resolved coordinates with straight-line corridor estimate (no live vehicle GPS stream connected).'
              : 'Markers reflect geocoded pickup and destination coordinates. Live driver GPS streaming is not enabled on this backend.'
            : 'Enter pickup and destination locations to plot route markers.'}
        </span>
      </div>
    </div>
  );
}

function escapeHtml(text) {
  return String(text || '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}
