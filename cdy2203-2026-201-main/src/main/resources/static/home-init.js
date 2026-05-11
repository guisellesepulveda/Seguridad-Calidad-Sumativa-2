document.addEventListener('DOMContentLoaded', async function() {
    if (await hasAuthSession()) {
        document.getElementById('btnPatients').classList.remove('hidden-by-default');
        document.getElementById('btnAppointments').classList.remove('hidden-by-default');
        document.getElementById('btnPets').classList.remove('hidden-by-default');
        document.getElementById('btnInvoices').classList.remove('hidden-by-default');
        document.getElementById('btnLogout').classList.remove('hidden-by-default');
    } else {
        document.getElementById('btnLogin').classList.remove('hidden-by-default');
    }

    document.getElementById('btnLogout').addEventListener('click', async function() {
        await logout();
    });
});
