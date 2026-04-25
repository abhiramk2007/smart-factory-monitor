let itemsChart;
let currentChart;

// Updates the clock in the dashboard header every second.
function startClock() {
  setInterval(() => {
    document.getElementById('liveClock').textContent = new Date().toLocaleString();
  }, 1000);
}

// Fetches dashboard summary and populates conveyor cards.
async function loadDashboardSummary() {
  const res = await fetch('/api/dashboard/summary');
  const data = await res.json();
  const cards = document.getElementById('conveyorCards');
  cards.innerHTML = data.conveyors.map(c => `
    <div class="card">
      <h3>${c.conveyorId}</h3>
      <p>Item Count: ${c.todayItemCount}</p>
      <p>Avg Vibration: ${Number(c.avgVibration).toFixed(2)}</p>
      <p>Avg Current: ${Number(c.avgCurrent).toFixed(2)} A</p>
      <span class="badge ${c.status}">${c.status}</span>
    </div>
  `).join('');

  const workers = await fetch('/api/worker/status').then(r => r.json());
  document.getElementById('workerTableBody').innerHTML = workers.map(w => `
    <tr><td>${w.workerName}</td><td>${w.conveyorId || '-'}</td><td>${w.status}</td><td>${w.lastSeen}</td></tr>
  `).join('');
}

// Fetches weekly sensor series and initializes/upgrades Chart.js line charts.
async function loadCharts() {
  const a = await fetch('/api/sensor/weekly?conveyorId=conveyor_a').then(r => r.json());
  const b = await fetch('/api/sensor/weekly?conveyorId=conveyor_b').then(r => r.json());
  const labels = [...new Set([...a.map(x => x.date), ...b.map(x => x.date)])];
  const series = (rows, key) => labels.map(d => (rows.find(r => r.date === d) || {})[key] || 0);

  const itemConfig = {
    type: 'line',
    data: { labels, datasets: [
      { label: 'Conveyor A', data: series(a, 'totalItems'), borderColor: '#00b894' },
      { label: 'Conveyor B', data: series(b, 'totalItems'), borderColor: '#1a1a2e' }
    ] }
  };
  const currentConfig = {
    type: 'line',
    data: { labels, datasets: [
      { label: 'Conveyor A', data: series(a, 'avgCurrent'), borderColor: '#00b894' },
      { label: 'Conveyor B', data: series(b, 'avgCurrent'), borderColor: '#e67e22' }
    ] }
  };

  if (itemsChart) itemsChart.destroy();
  if (currentChart) currentChart.destroy();
  itemsChart = new Chart(document.getElementById('itemsChart'), itemConfig);
  currentChart = new Chart(document.getElementById('currentChart'), currentConfig);
}

// Fetches unresolved alerts and renders resolve buttons.
async function loadAlerts() {
  const alerts = await fetch('/api/alerts/active').then(r => r.json());
  const container = document.getElementById('alertsContainer');
  container.innerHTML = alerts.map(a => `
    <div class="alert-card">
      <div><strong>${a.alertType}</strong> (${a.severity}) - ${a.message}</div>
      <button onclick="resolveAlert(${a.id})">Resolve</button>
    </div>
  `).join('');
}

// Calls resolve endpoint for one alert and refreshes alert + summary data.
async function resolveAlert(id) {
  await fetch(`/api/alerts/resolve/${id}`, { method: 'POST' });
  await refreshAll();
}

// Opens PDF generation endpoint in a new tab.
function setupReportButton() {
  document.getElementById('reportBtn').addEventListener('click', () => {
    window.open('/api/report/generate?from=2025-01-14&to=2025-01-21', '_blank');
  });
}

async function refreshAll() {
  await loadDashboardSummary();
  await loadCharts();
  await loadAlerts();
}

window.addEventListener('load', async () => {
  startClock();
  setupReportButton();
  await refreshAll();
  setInterval(refreshAll, 10000);
});
