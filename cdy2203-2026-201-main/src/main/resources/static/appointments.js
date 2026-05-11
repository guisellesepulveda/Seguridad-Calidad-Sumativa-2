async function loadAppointments() {
    console.log('-> Frontend: loadAppointments called');

    try {
        console.log('-> Frontend: GET /api/appointments');
        const response = await apiFetch('/api/appointments');
        console.log('<- Frontend: GET /api/appointments status=' + response.status);

        const appointments = await response.json();
        console.log('<- Frontend: GET /api/appointments body=', appointments);
        const tbody = document.getElementById('appointmentsTableBody');
        tbody.innerHTML = '';

        if (!appointments.length) {
            tbody.innerHTML = '<tr><td colspan="7">No hay citas agendadas.</td></tr>';
            return;
        }

        appointments.forEach(appointment => {
            const row = document.createElement('tr');
            row.innerHTML = `<td>${appointment.id}</td><td>${appointment.patientId}</td><td>${appointment.date}</td><td>${appointment.time}</td><td>${appointment.reason}</td><td>${appointment.veterinarian}</td><td><a class="btn btn-primary btn-small" href="/billing/new?appointmentId=${appointment.id}">Facturar</a></td>`;
            tbody.appendChild(row);
        });
    } catch (error) {
        console.error('Frontend: GET /api/appointments error=', error.message, error.stack);
        document.getElementById('appointmentsTableBody').innerHTML = '<tr><td colspan="7">Error cargando citas.</td></tr>';
    }
}

document.addEventListener('DOMContentLoaded', function() {
    loadAppointments();
});
