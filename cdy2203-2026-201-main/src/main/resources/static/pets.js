let currentPets = [];

function escapeHtml(value) {
    return String(value ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#39;');
}

function showMessage(text, isError) {
    const message = document.getElementById('petsMessage');
    message.textContent = text;
    message.style.color = isError ? 'red' : '#333';
}

function getPetById(id) {
    return currentPets.find(p => Number(p.id) === Number(id));
}

function getPrimaryPhoto(pet) {
    if (!pet || !pet.photos) {
        return '';
    }

    if (Array.isArray(pet.photos) && pet.photos.length > 0) {
        return String(pet.photos[0] || '').trim();
    }

    if (typeof pet.photos === 'string') {
        return pet.photos.trim();
    }

    return '';
}

async function markAsAdopted(id) {
    try {
        const response = await apiFetch(`/api/pets/${id}/adopted`, {
            method: 'PATCH'
        });
        if (response.ok) {
            showMessage('Mascota marcada como adoptada.', false);
            loadAllPets();
        } else {
            showMessage('Error al actualizar mascota.', true);
        }
    } catch (error) {
        showMessage('Error: ' + error.message, true);
    }
}

async function markAsUnavailable(id) {
    try {
        const response = await apiFetch(`/api/pets/${id}/unavailable`, {
            method: 'PATCH'
        });
        if (response.ok) {
            showMessage('Mascota marcada como no disponible.', false);
            loadAllPets();
        } else {
            showMessage('Error al actualizar mascota.', true);
        }
    } catch (error) {
        showMessage('Error: ' + error.message, true);
    }
}

async function deletePet(id) {
    if (!confirm('¿Está seguro de que desea eliminar esta mascota?')) {
        return;
    }

    try {
        const response = await apiFetch(`/api/pets/${id}`, {
            method: 'DELETE'
        });
        if (response.ok) {
            showMessage('Mascota eliminada correctamente.', false);
            loadAllPets();
        } else {
            showMessage('Error al eliminar mascota.', true);
        }
    } catch (error) {
        showMessage('Error: ' + error.message, true);
    }
}

function renderPets(pets) {
    const tbody = document.getElementById('petsTableBody');
    tbody.innerHTML = '';

    if (!pets.length) {
        tbody.innerHTML = '<tr><td colspan="10">No hay mascotas para mostrar.</td></tr>';
        return;
    }

    pets.forEach(pet => {
        const photo = getPrimaryPhoto(pet);
        const isUnavailable = pet.status === 'unavailable';
        const isAdopted = pet.status === 'adopted';
        const cannotAdopt = isAdopted || isUnavailable;
        const cannotSetUnavailable = isUnavailable || isAdopted;
        const row = document.createElement('tr');
        
        const photoHtml = photo
            ? '<img class="pet-photo" src="' + escapeHtml(photo) + '" alt="Foto de ' + escapeHtml(pet.name || 'mascota') + '" loading="lazy" />'
            : '<span class="pet-photo-empty">Sin foto</span>';
        
        row.innerHTML =
            '<td>' + escapeHtml(pet.id) + '</td>' +
            '<td>' + photoHtml + '</td>' +
            '<td>' + escapeHtml(pet.name) + '</td>' +
            '<td>' + escapeHtml(pet.species) + '</td>' +
            '<td>' + escapeHtml(pet.breed) + '</td>' +
            '<td>' + escapeHtml(pet.age) + '</td>' +
            '<td>' + escapeHtml(pet.gender) + '</td>' +
            '<td>' + escapeHtml(pet.location || '-') + '</td>' +
            '<td>' + escapeHtml(pet.status || 'available') + '</td>' +
            '<td class="pet-actions">' +
                '<button class="btn btn-primary pet-adopt-btn" data-pet-id="' + escapeHtml(pet.id) + '" ' +
                    (cannotAdopt ? 'disabled' : '') +
                '>Adoptar</button> ' +
                '<button class="btn btn-secondary pet-unavailable-btn" data-pet-id="' + escapeHtml(pet.id) + '" ' +
                    (cannotSetUnavailable ? 'disabled' : '') +
                '>No disponible</button> ' +
                '<button class="btn btn-secondary pet-delete-btn" data-pet-id="' + escapeHtml(pet.id) + '">Eliminar</button>' +
            '</td>';
        
        tbody.appendChild(row);
    });

    attachPetEventListeners();
}

function attachPetEventListeners() {
    document.querySelectorAll('.pet-adopt-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            const petId = this.getAttribute('data-pet-id');
            markAsAdopted(petId);
        });
    });

    document.querySelectorAll('.pet-unavailable-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            const petId = this.getAttribute('data-pet-id');
            markAsUnavailable(petId);
        });
    });

    document.querySelectorAll('.pet-delete-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            const petId = this.getAttribute('data-pet-id');
            deletePet(petId);
        });
    });
}

async function loadAllPets() {
    try {
        const response = await apiFetch('/api/pets');
        if (!response.ok) {
            showMessage('Error al cargar mascotas.', true);
            return;
        }
        currentPets = await response.json();
        renderPets(currentPets);
    } catch (error) {
        showMessage('Error: ' + error.message, true);
    }
}

async function filterPets() {
    const species = document.getElementById('species')?.value?.toLowerCase() || '';
    const gender = document.getElementById('gender')?.value || '';
    const location = document.getElementById('location')?.value?.toLowerCase() || '';
    const age = document.getElementById('age')?.value;
    const status = document.getElementById('status')?.value || '';

    const filtered = currentPets.filter(pet => {
        if (species && !String(pet.species || '').toLowerCase().includes(species)) return false;
        if (gender && pet.gender !== gender) return false;
        if (location && !String(pet.location || '').toLowerCase().includes(location)) return false;
        if (age && Number(pet.age) !== Number(age)) return false;
        if (status && pet.status !== status) return false;
        return true;
    });

    renderPets(filtered);
}

document.addEventListener('DOMContentLoaded', function() {
    const searchForm = document.getElementById('searchForm');
    if (searchForm) {
        searchForm.addEventListener('submit', function(e) {
            e.preventDefault();
            filterPets();
        });
    }

    const btnReset = document.getElementById('btnReset');
    if (btnReset) {
        btnReset.addEventListener('click', function() {
            document.getElementById('searchForm')?.reset();
            renderPets(currentPets);
        });
    }

    const btnLoadAll = document.getElementById('btnLoadAll');
    if (btnLoadAll) {
        btnLoadAll.addEventListener('click', function() {
            renderPets(currentPets);
        });
    }

    loadAllPets();
});
