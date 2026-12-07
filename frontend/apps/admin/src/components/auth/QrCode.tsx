'use client';

import qrcode from 'qrcode-generator';
import { useMemo } from 'react';

/**
 * QR code drawn in the browser as SVG from the provisioning URI (Task 14 brief Section 11: no external QR service;
 * the URI holds the secret). Error correction level M; the label names it for screen readers.
 */
export function QrCode({ value, label }: { value: string; label: string }) {
  const path = useMemo(() => {
    const qr = qrcode(0, 'M');
    qr.addData(value);
    qr.make();
    const count = qr.getModuleCount();
    let d = '';
    for (let row = 0; row < count; row += 1) {
      for (let col = 0; col < count; col += 1) {
        if (qr.isDark(row, col)) {
          d += `M${col + 4},${row + 4}h1v1h-1z`;
        }
      }
    }
    return { d, size: count + 8 };
  }, [value]);

  return (
    <svg
      role="img"
      aria-label={label}
      viewBox={`0 0 ${path.size} ${path.size}`}
      className="size-56 rounded-md bg-white"
      shapeRendering="crispEdges"
    >
      <rect width={path.size} height={path.size} fill="#ffffff" />
      <path d={path.d} fill="#000000" />
    </svg>
  );
}
