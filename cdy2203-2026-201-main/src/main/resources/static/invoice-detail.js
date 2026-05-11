function formatCurrency(value) {
    const amount = Number(value || 0);
    return new Intl.NumberFormat('es-CL', { style: 'currency', currency: 'CLP' }).format(amount);
}

function getInvoiceIdFromPath() {
    const segments = window.location.pathname.split('/').filter(Boolean);
    return segments[segments.length - 1];
}

async function fetchJson(url) {
    const response = await apiFetch(url);

    if (!response.ok) {
        const message = await response.text();
        throw new Error(message || `Error consultando ${url}`);
    }

    return response.json();
}

function setText(id, value) {
    document.getElementById(id).textContent = value || '-';
}

async function loadInvoiceDetail() {
    const invoiceId = getInvoiceIdFromPath();
    try {
        const invoice = await fetchJson(`/api/invoices/${invoiceId}`);
        const [appointments, patients] = await Promise.all([
            fetchJson('/api/appointments'),
            fetchJson('/api/patients')
        ]);

        const appointment = appointments.find(item => String(item.id) === String(invoice.appointmentId));
        const patient = appointment ? patients.find(item => String(item.id) === String(appointment.patientId)) : null;

        setText('invoiceNumber', `Factura #${invoice.id}`);
        setText('detailIssueDate', invoice.issueDate);
        setText('detailAppointment', appointment ? `Visita ${appointment.id}` : `Visita ${invoice.appointmentId}`);

        setText('detailPatientName', patient?.name || 'No disponible');
        setText('detailPatientOwner', patient?.owner || 'No disponible');
        setText('detailPatientSpecies', patient ? `${patient.species} / ${patient.breed}` : 'No disponible');

        setText('detailVisitDate', appointment?.date || 'No disponible');
        setText('detailVisitTime', appointment?.time || 'No disponible');
        setText('detailVisitReason', appointment?.reason || 'No disponible');
        setText('detailVeterinarian', appointment?.veterinarian || 'No disponible');

        setText('detailSubtotal', formatCurrency(invoice.subtotal));
        setText('detailVatAmount', formatCurrency(invoice.vatAmount));
        setText('detailTotal', formatCurrency(invoice.total));
        setText('detailNotes', invoice.notes || 'Sin observaciones.');

        const tbody = document.getElementById('detailItemsBody');
        tbody.innerHTML = '';

        if (!invoice.items || !invoice.items.length) {
            tbody.innerHTML = '<tr><td colspan="5">La factura no tiene detalle.</td></tr>';
            return;
        }

        invoice.items.forEach(item => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${item.type}</td>
                <td>${item.description}</td>
                <td>${item.quantity}</td>
                <td>${formatCurrency(item.unitPrice)}</td>
                <td>${formatCurrency(item.lineTotal)}</td>
            `;
            tbody.appendChild(row);
        });
    } catch (error) {
        console.error('Frontend: invoice detail error=', error);
        document.getElementById('invoiceReceipt').innerHTML = `<p class="form-error">${error.message || 'No fue posible cargar el comprobante.'}</p>`;
    }
}

document.addEventListener('DOMContentLoaded', function() {
    const printBtn = document.getElementById('printBtn');
    if (printBtn) {
        printBtn.addEventListener('click', function() {
            window.print();
        });
    }

    loadInvoiceDetail();
});
