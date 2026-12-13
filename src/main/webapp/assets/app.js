/* Expense Approval Dashboard - progressive enhancement only; all rules are enforced server-side. */
(function () {
    'use strict';

    // Disable submit buttons after first click (UX complement to the server-side Struts token interceptor).
    document.querySelectorAll('form.js-once').forEach(function (form) {
        form.addEventListener('submit', function () {
            setTimeout(function () {
                form.querySelectorAll('button[type=submit]').forEach(function (b) { b.disabled = true; });
            }, 0);
        });
    });

    // Charts on the manager dashboard.
    var dataEl = document.getElementById('chart-data');
    if (!dataEl || typeof Chart === 'undefined') { return; }
    var data = JSON.parse(dataEl.textContent);

    var statusCanvas = document.getElementById('statusChart');
    if (statusCanvas) {
        new Chart(statusCanvas, {
            type: 'doughnut',
            data: {
                labels: data.status.labels,
                datasets: [{ data: data.status.counts, backgroundColor: ['#ffc107', '#198754', '#dc3545'] }]
            },
            options: {
                plugins: {
                    legend: { position: 'bottom' },
                    tooltip: { callbacks: { label: function (ctx) {
                        return ctx.label + ': ' + ctx.parsed + ' claim(s), $' + Number(data.status.amounts[ctx.dataIndex]).toLocaleString('en-US', { minimumFractionDigits: 2 });
                    } } }
                }
            }
        });
    }

    var catCanvas = document.getElementById('categoryChart');
    if (catCanvas) {
        new Chart(catCanvas, {
            type: 'bar',
            data: {
                labels: data.category.labels,
                datasets: [{ label: 'Total (USD)', data: data.category.totals, backgroundColor: '#0d6efd' }]
            },
            options: {
                indexAxis: 'y',
                plugins: { legend: { display: false } },
                scales: { x: { ticks: { callback: function (v) { return '$' + v.toLocaleString('en-US'); } } } }
            }
        });
    }
})();
