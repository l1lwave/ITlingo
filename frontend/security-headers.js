// Response headers for the web pages. This is the only copy of the values: vite.config.ts and
// scripts/visual-check.mjs both import it, and any production web server must send the same list.
// Plain JavaScript (typed by JSDoc), so that Node scripts can import it without a build step.

// Every source is the app's own origin: the build has no inline scripts, <style> tags or data: assets, and
// Google sign-in is a top-level redirect. React sets style={...} through the CSSOM, which style-src allows.
const contentSecurityPolicy = [
  "default-src 'self'",
  "script-src 'self'",
  "style-src 'self'",
  "img-src 'self'", // includes the theory images from /api
  "font-src 'self'",
  "connect-src 'self'",
  "worker-src 'self'", // sw.js
  "manifest-src 'self'",
  "frame-src 'none'",
  "object-src 'none'",
  "base-uri 'none'",
  "form-action 'self'",
  "frame-ancestors 'none'",
].join('; ');

/**
 * Safe for the dev server too.
 * @type {Record<string, string>}
 */
export const baseSecurityHeaders = {
  'X-Content-Type-Options': 'nosniff',
  'X-Frame-Options': 'DENY',
  'Referrer-Policy': 'strict-origin-when-cross-origin',
  'Permissions-Policy': 'camera=(), microphone=(), geolocation=()',
};

/**
 * The full list for the built app. Browsers ignore HSTS over plain http. No includeSubDomains or preload:
 * the ngrok parent domain is shared with other people.
 * @type {Record<string, string>}
 */
export const securityHeaders = {
  ...baseSecurityHeaders,
  'Content-Security-Policy': contentSecurityPolicy,
  'Strict-Transport-Security': 'max-age=31536000',
};
