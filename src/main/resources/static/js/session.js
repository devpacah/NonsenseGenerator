// Only on your own computer: tells the application that a page is open, and adds Quit.

const quit = document.getElementById('quit');

function showStopped() {
  const message = document.createElement('p');
  message.className = 'stopped';
  message.textContent = quit.dataset.stopped;
  document.body.replaceChildren(message);
}

// The application stops when this connection closes. The tabs share one connection through the lock,
// because browsers only allow a few to the same address.
function keepOpen(release) {
  const connection = new EventSource('/app/session');
  connection.addEventListener('error', () => {
    // The browser tries again by itself, unless the application is gone
    setTimeout(() => fetch('/app/name').catch(() => { connection.close(); showStopped(); }), 1000);
  });
  window.addEventListener('pagehide', () => { connection.close(); release?.(); }, { once: true });
}

window.addEventListener('pageshow', () => {
  if (navigator.locks) {
    navigator.locks.request('nonsense-generator', () => new Promise(keepOpen));
  } else {
    keepOpen();
  }
});

quit.addEventListener('click', async () => {
  try {
    await fetch('/app/quit', { method: 'POST', headers: { 'X-Nonsense-Generator': 'quit' } });
  } catch { /* already stopped */ }
  showStopped();
  window.close(); // some browsers do not allow it, and then the message stays
});
