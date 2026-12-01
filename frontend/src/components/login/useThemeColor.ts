import { useEffect } from 'react';

// Sets <meta name="theme-color"> while the calling component is mounted and restores the
// previous value (or removes a meta tag it had to create) on unmount.
export function useThemeColor(color: string): void {
  useEffect(() => {
    let meta = document.querySelector<HTMLMetaElement>('meta[name="theme-color"]');
    const created = meta === null;
    if (!meta) {
      meta = document.createElement('meta');
      meta.name = 'theme-color';
      document.head.appendChild(meta);
    }
    const previous = meta.content;
    meta.content = color;

    return () => {
      if (created) meta.remove();
      else meta.content = previous;
    };
  }, [color]);
}
