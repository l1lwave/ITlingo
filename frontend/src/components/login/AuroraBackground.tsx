import { useEffect, useRef } from 'react';

type Star = {
  x: number;
  y: number;
  r: number;
  base: number;
  speed: number;
  phase: number;
  twinkle: boolean;
};

// About 20 frames per second is enough for a gentle twinkle.
const FRAME_INTERVAL_MS = 50;
const RESIZE_DEBOUNCE_MS = 150;

// Decorative aurora glow with a twinkling star field. Purely visual, hidden from assistive tech.
export default function AuroraBackground() {
  const canvasRef = useRef<HTMLCanvasElement>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)');
    let stars: Star[] = [];
    let frameId: number | null = null;
    let lastFrame = 0;
    let resizeTimer: number | undefined;

    const makeStars = () => {
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      const w = canvas.clientWidth;
      const h = canvas.clientHeight;
      canvas.width = Math.round(w * dpr);
      canvas.height = Math.round(h * dpr);
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      const count = Math.round((w * h) / 2600);
      stars = [];
      for (let i = 0; i < count; i++) {
        stars.push({
          x: Math.random() * w,
          y: Math.random() * h,
          r: Math.random() < 0.9 ? 0.4 + Math.random() * 0.5 : 0.9 + Math.random() * 0.5,
          base: 0.25 + Math.random() * 0.6,
          speed: 0.4 + Math.random() * 1.2,
          phase: Math.random() * Math.PI * 2,
          twinkle: Math.random() < 0.3,
        });
      }
    };

    const drawStars = (time: number) => {
      ctx.clearRect(0, 0, canvas.clientWidth, canvas.clientHeight);
      ctx.fillStyle = '#fff';
      for (const s of stars) {
        const alpha = s.twinkle
          ? s.base * (0.65 + 0.35 * Math.sin((time / 1000) * s.speed + s.phase))
          : s.base;
        ctx.globalAlpha = alpha;
        ctx.beginPath();
        ctx.arc(s.x, s.y, s.r, 0, Math.PI * 2);
        ctx.fill();
      }
      ctx.globalAlpha = 1;
    };

    const loop = (time: number) => {
      if (time - lastFrame > FRAME_INTERVAL_MS) {
        drawStars(time);
        lastFrame = time;
      }
      frameId = requestAnimationFrame(loop);
    };

    const startLoop = () => {
      if (frameId !== null || reduceMotion.matches || document.hidden) return;
      frameId = requestAnimationFrame(loop);
    };

    const stopLoop = () => {
      if (frameId !== null) cancelAnimationFrame(frameId);
      frameId = null;
    };

    const onVisibilityChange = () => {
      if (document.hidden) stopLoop();
      else startLoop();
    };

    // Reduced motion switched on: stop the loop and leave one static frame.
    // Switched off: resume the loop (startLoop still respects document.hidden).
    const onMotionPreferenceChange = () => {
      if (reduceMotion.matches) {
        stopLoop();
        drawStars(performance.now());
      } else {
        startLoop();
      }
    };

    const onResize = () => {
      clearTimeout(resizeTimer);
      resizeTimer = window.setTimeout(() => {
        makeStars();
        drawStars(performance.now());
      }, RESIZE_DEBOUNCE_MS);
    };

    makeStars();
    drawStars(0);
    startLoop();
    document.addEventListener('visibilitychange', onVisibilityChange);
    reduceMotion.addEventListener('change', onMotionPreferenceChange);
    window.addEventListener('resize', onResize);

    return () => {
      stopLoop();
      clearTimeout(resizeTimer);
      document.removeEventListener('visibilitychange', onVisibilityChange);
      reduceMotion.removeEventListener('change', onMotionPreferenceChange);
      window.removeEventListener('resize', onResize);
    };
  }, []);

  return (
    <div className="login-sky" aria-hidden="true">
      <div className="login-blob login-blob-teal" />
      <div className="login-blob login-blob-blue" />
      <div className="login-blob login-blob-violet" />
      <div className="login-curtains" />
      <canvas className="login-stars" ref={canvasRef} />
      <div className="login-fade" />
    </div>
  );
}
