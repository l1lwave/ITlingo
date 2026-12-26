// Retry button of offline.html. A separate file, because the CSP allows no inline scripts.
document.getElementById('retry').addEventListener('click', () => {
  location.reload();
});
