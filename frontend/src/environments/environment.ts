export const environment = {
  production: true,
  // Proxied cleanly via Nginx (/api -> http://api-gateway:8080/api) — zero hardcoded localhost!
  apiUrl: '/api'
};
