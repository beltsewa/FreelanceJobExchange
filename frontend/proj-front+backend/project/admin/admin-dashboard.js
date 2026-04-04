// Данные
let users = [];
let tasks = [];
let complaints = [];
let platformFee = 10;
let totalTransactions = 0;
let currentComplaintId = null;

function getToken() {
    return localStorage.getItem('access_token');
}

async function apiGet(url) {
    const res = await fetch(url, {
        headers: { 'Authorization': 'Bearer ' + getToken() }
    });
    if (res.status === 204) return [];
    if (res.status === 401 || res.status === 403) {
        localStorage.clear();
        window.location.href = '../login/login.html';
        throw new Error('Unauthorized');
    }
    if (!res.ok) throw new Error('API error ' + res.status);
    return res.json();
}

async function apiPut(url) {
    const res = await fetch(url, {
        method: 'PUT',
        headers: { 'Authorization': 'Bearer ' + getToken() }
    });
    return res;
}

async function apiPost(url, body) {
    const res = await fetch(url, {
        method: 'POST',
        headers: { 'Authorization': 'Bearer ' + getToken(), 'Content-Type': 'application/json' },
        body: body ? JSON.stringify(body) : undefined
    });
    return res;
}

// Загрузка реальных данных из API
async function loadDataFromAPI() {
    try {
        const [customers, contractors] = await Promise.all([
            apiGet('/users/getAllCustomers'),
            apiGet('/users/getAllContractors')
        ]);

        users = [
            ...(Array.isArray(customers) ? customers : []).map(u => ({
                id: u.id,
                name: u.login,
                email: u.email || '—',
                role: 'customer',
                status: u.isBlocked ? 'blocked' : 'active',
                registered: u.registrationDate ? new Date(u.registrationDate).toLocaleDateString('ru-RU') : '—'
            })),
            ...(Array.isArray(contractors) ? contractors : []).map(u => ({
                id: u.id,
                name: u.login,
                email: u.email || '—',
                role: 'executor',
                status: u.isBlocked ? 'blocked' : 'active',
                registered: u.registrationDate ? new Date(u.registrationDate).toLocaleDateString('ru-RU') : '—'
            }))
        ];
    } catch (e) {
        console.error('Failed to load users:', e);
    }

    try {
        const actualTasks = await apiGet('/tasks/getAllActualTasks');
        tasks = (Array.isArray(actualTasks) ? actualTasks : []).map(t => ({
            id: t.id,
            title: t.name,
            category: '—',
            budget: t.cost || 0,
            customer: t.author || '—',
            executor: null,
            status: 'published',
            created: t.publicationDate ? new Date(t.publicationDate).toLocaleDateString('ru-RU') : '—'
        }));
        totalTransactions = tasks.reduce((sum, t) => sum + t.budget, 0);
    } catch (e) {
        console.error('Failed to load tasks:', e);
    }

    try {
        const appeals = await apiGet('/appeals/getAllActualAppeals');
        complaints = (Array.isArray(appeals) ? appeals : []).map(a => ({
            id: a.id,
            from: a.author || '—',
            against: '—',
            type: 'Жалоба',
            description: a.description || a.text || '—',
            taskId: a.taskId || '—',
            status: 'pending',
            created: a.publicationDate ? new Date(a.publicationDate).toLocaleDateString('ru-RU') : '—'
        }));
    } catch (e) {
        console.error('Failed to load appeals:', e);
    }

    // Загрузить локальные настройки
    const savedFee = localStorage.getItem('admin_fee');
    if (savedFee) platformFee = parseFloat(savedFee);
}

// Загрузка страницы
document.addEventListener('DOMContentLoaded', async () => {
    // Проверка авторизации
    const token = getToken();
    const user = JSON.parse(localStorage.getItem('user') || '{}');
    if (!token || user.role !== 'ADMIN') {
        window.location.href = '../login/login.html';
        return;
    }

    await loadDataFromAPI();

    const page = window.location.pathname.split('/').pop();

    if (page === 'admin-dashboard.html') {
        updateStats();
        renderRecentComplaints();
    } else if (page === 'admin-users.html') {
        renderUsersTable();
        setupUsersFilters();
    } else if (page === 'admin-tasks.html') {
        renderTasksTable();
        setupTasksFilters();
    } else if (page === 'admin-complaints.html') {
        renderComplaintsTable();
        setupComplaintsFilters();
    } else if (page === 'admin-finance.html') {
        renderFinance();
    } else if (page === 'admin-settings.html') {
        renderSettings();
    }

    updateNotificationBadge();
    updatePlatformFeeDisplay();
    setupLogout();
    setupNotifications();
});

function updateStats() {
    const totalUsersEl = document.getElementById('totalUsers');
    const customerCount = users.filter(u => u.role === 'customer').length;
    const executorCount = users.filter(u => u.role === 'executor').length;
    if (totalUsersEl) totalUsersEl.textContent = users.length;
    const trendEl = document.getElementById('usersTrend');
    if (trendEl) trendEl.textContent = `Заказчиков: ${customerCount} | Исполнителей: ${executorCount}`;

    const totalTasksEl = document.getElementById('totalTasks');
    if (totalTasksEl) totalTasksEl.textContent = tasks.length;
    const tasksTrendEl = document.getElementById('tasksTrend');
    if (tasksTrendEl) tasksTrendEl.textContent = `Активных: ${tasks.length}`;

    const commissionAmount = Math.floor(totalTransactions * platformFee / 100);
    const totalAmountEl = document.getElementById('totalAmount');
    if (totalAmountEl) totalAmountEl.textContent = totalTransactions.toLocaleString() + ' ₽';
    const commEl = document.getElementById('commissionAmount');
    if (commEl) commEl.textContent = `Комиссия: ${commissionAmount.toLocaleString()} ₽`;

    const activeComplaints = complaints.filter(c => c.status === 'pending').length;
    const complaintsEl = document.getElementById('activeComplaints');
    if (complaintsEl) complaintsEl.textContent = activeComplaints;
}

function renderRecentComplaints() {
    const container = document.getElementById('recentComplaints');
    if (!container) return;
    const pendingComplaints = complaints.filter(c => c.status === 'pending').slice(0, 3);

    if (pendingComplaints.length === 0) {
        container.innerHTML = '<div class="empty-state">Нет новых жалоб</div>';
        return;
    }

    container.innerHTML = pendingComplaints.map(complaint => `
        <div class="complaint-item">
            <div class="complaint-info">
                <h4>${complaint.type}</h4>
                <p>От: ${complaint.from}</p>
                <p>${(complaint.description || '').substring(0, 60)}...</p>
            </div>
            <button class="btn-small" onclick="location.href='admin-complaints.html'">Рассмотреть</button>
        </div>
    `).join('');
}

function renderUsersTable() {
    const tbody = document.getElementById('usersTableBody');
    if (!tbody) return;

    let filteredUsers = [...users];

    const roleFilter = document.getElementById('roleFilter')?.value;
    const statusFilter = document.getElementById('statusFilter')?.value;
    const searchTerm = document.getElementById('searchInput')?.value.toLowerCase();

    if (roleFilter && roleFilter !== 'all') filteredUsers = filteredUsers.filter(u => u.role === roleFilter);
    if (statusFilter && statusFilter !== 'all') filteredUsers = filteredUsers.filter(u => u.status === statusFilter);
    if (searchTerm) filteredUsers = filteredUsers.filter(u => u.name.toLowerCase().includes(searchTerm) || u.email.toLowerCase().includes(searchTerm));

    if (filteredUsers.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="empty-state">Нет пользователей</td></tr>';
        return;
    }

    tbody.innerHTML = filteredUsers.map(user => `
        <tr>
            <td title="${user.id}">${String(user.id).substring(0, 8)}...</td>
            <td>${user.name}</td>
            <td>${user.email}</td>
            <td>${user.role === 'customer' ? 'Заказчик' : 'Исполнитель'}</td>
            <td>${user.registered}</td>
            <td><span class="user-status ${user.status}">${user.status === 'active' ? 'Активен' : 'Заблокирован'}</span></td>
            <td>
                ${user.status === 'active' ?
                    `<button class="btn-small btn-ban" onclick="blockUser('${user.id}')">Заблокировать</button>` :
                    `<button class="btn-small btn-unban" onclick="unblockUser('${user.id}')">Разблокировать</button>`
                }
            </td>
        </tr>
    `).join('');
}

function renderTasksTable() {
    const tbody = document.getElementById('tasksTableBody');
    if (!tbody) return;

    let filteredTasks = [...tasks];
    const statusFilter = document.getElementById('statusFilter')?.value;
    if (statusFilter && statusFilter !== 'all') filteredTasks = filteredTasks.filter(t => t.status === statusFilter);

    if (filteredTasks.length === 0) {
        tbody.innerHTML = '<tr><td colspan="8" class="empty-state">Нет заданий</td></tr>';
        return;
    }

    tbody.innerHTML = filteredTasks.map(task => `
        <tr>
            <td title="${task.id}">${String(task.id).substring(0, 8)}...</td>
            <td>${task.title}</td>
            <td>${task.category}</td>
            <td>${task.budget.toLocaleString()} ₽</td>
            <td>${task.customer}</td>
            <td>${task.executor || '—'}</td>
            <td><span class="task-status published">Опубликовано</span></td>
            <td>
                <button class="btn-small btn-delete" onclick="blockTask('${task.id}')">Заблокировать</button>
            </td>
        </tr>
    `).join('');
}

function renderComplaintsTable() {
    const tbody = document.getElementById('complaintsTableBody');
    if (!tbody) return;

    let filteredComplaints = [...complaints];
    const statusFilter = document.getElementById('statusFilter')?.value;
    if (statusFilter && statusFilter !== 'all') filteredComplaints = filteredComplaints.filter(c => c.status === statusFilter);

    if (filteredComplaints.length === 0) {
        tbody.innerHTML = '<tr><td colspan="8" class="empty-state">Нет жалоб</td></tr>';
        return;
    }

    tbody.innerHTML = filteredComplaints.map(complaint => `
        <tr>
            <td title="${complaint.id}">${String(complaint.id).substring(0, 8)}...</td>
            <td>${complaint.from}</td>
            <td>${complaint.against}</td>
            <td>${complaint.type}</td>
            <td>${(complaint.description || '').substring(0, 40)}...</td>
            <td>${complaint.created}</td>
            <td><span class="complaint-status ${complaint.status}">${complaint.status === 'pending' ? 'Ожидает' : 'Рассмотрена'}</span></td>
            <td>
                ${complaint.status === 'pending' ?
                    `<button class="btn-small" onclick="openComplaintModal('${complaint.id}')">Рассмотреть</button>` :
                    '—'
                }
            </td>
        </tr>
    `).join('');
}

function renderFinance() {
    const commissionAmount = Math.floor(totalTransactions * platformFee / 100);
    const el1 = document.getElementById('totalAmount');
    const el2 = document.getElementById('commissionPercent');
    const el3 = document.getElementById('commissionAmount');
    const el4 = document.getElementById('platformRevenue');
    if (el1) el1.textContent = totalTransactions.toLocaleString() + ' ₽';
    if (el2) el2.textContent = platformFee + '%';
    if (el3) el3.textContent = commissionAmount.toLocaleString() + ' ₽';
    if (el4) el4.textContent = commissionAmount.toLocaleString() + ' ₽';
}

function renderSettings() {
    const feeInput = document.getElementById('settingsFee');
    const minWithdrawInput = document.getElementById('minWithdraw');
    const moderationSelect = document.getElementById('moderationEnabled');
    if (feeInput) feeInput.value = platformFee;
    if (minWithdrawInput) minWithdrawInput.value = localStorage.getItem('minWithdraw') || '1000';
    if (moderationSelect) moderationSelect.value = localStorage.getItem('moderation') || 'manual';
}

function setupUsersFilters() {
    const roleFilter = document.getElementById('roleFilter');
    const statusFilter = document.getElementById('statusFilter');
    const searchInput = document.getElementById('searchInput');
    const resetBtn = document.getElementById('resetFilters');
    if (roleFilter) roleFilter.addEventListener('change', renderUsersTable);
    if (statusFilter) statusFilter.addEventListener('change', renderUsersTable);
    if (searchInput) searchInput.addEventListener('input', renderUsersTable);
    if (resetBtn) resetBtn.addEventListener('click', () => {
        if (roleFilter) roleFilter.value = 'all';
        if (statusFilter) statusFilter.value = 'all';
        if (searchInput) searchInput.value = '';
        renderUsersTable();
    });
}

function setupTasksFilters() {
    const categoryFilter = document.getElementById('categoryFilter');
    const statusFilter = document.getElementById('statusFilter');
    const resetBtn = document.getElementById('resetFilters');
    if (categoryFilter) categoryFilter.addEventListener('change', renderTasksTable);
    if (statusFilter) statusFilter.addEventListener('change', renderTasksTable);
    if (resetBtn) resetBtn.addEventListener('click', () => {
        if (categoryFilter) categoryFilter.value = 'all';
        if (statusFilter) statusFilter.value = 'all';
        renderTasksTable();
    });
}

function setupComplaintsFilters() {
    const statusFilter = document.getElementById('statusFilter');
    const resetBtn = document.getElementById('resetFilters');
    if (statusFilter) statusFilter.addEventListener('change', renderComplaintsTable);
    if (resetBtn) resetBtn.addEventListener('click', () => {
        if (statusFilter) statusFilter.value = 'all';
        renderComplaintsTable();
    });
}

function updateNotificationBadge() {
    const badge = document.getElementById('notificationBadge');
    if (badge) badge.textContent = complaints.filter(c => c.status === 'pending').length;
}

function updatePlatformFeeDisplay() {
    document.querySelectorAll('#platformFeeValue').forEach(el => { el.textContent = platformFee + '%'; });
}

function setupLogout() {
    const logoutBtn = document.querySelector('.btn-logout');
    if (logoutBtn) logoutBtn.onclick = () => { localStorage.clear(); window.location.href = '../login/login.html'; };
}

function setupNotifications() {
    const notifications = document.querySelector('.notifications');
    if (notifications) notifications.onclick = () => { window.location.href = 'admin-complaints.html'; };
}

// Действия с пользователями — реальный API
window.blockUser = async function(userId) {
    if (confirm('Заблокировать пользователя?')) {
        try {
            await apiPut('/users/blockUser?userId=' + userId);
            const user = users.find(u => u.id === userId);
            if (user) user.status = 'blocked';
            alert('Пользователь заблокирован');
            renderUsersTable();
            updateStats();
        } catch(e) { alert('Ошибка: ' + e.message); }
    }
};

window.unblockUser = async function(userId) {
    if (confirm('Разблокировать пользователя?')) {
        try {
            await apiPut('/users/unblockUser?userId=' + userId);
            const user = users.find(u => u.id === userId);
            if (user) user.status = 'active';
            alert('Пользователь разблокирован');
            renderUsersTable();
            updateStats();
        } catch(e) { alert('Ошибка: ' + e.message); }
    }
};

window.blockTask = async function(taskId) {
    if (confirm('Заблокировать задание?')) {
        try {
            await apiPost('/tasks/blockTask?taskId=' + taskId);
            tasks = tasks.filter(t => t.id !== taskId);
            alert('Задание заблокировано');
            renderTasksTable();
            updateStats();
        } catch(e) { alert('Ошибка: ' + e.message); }
    }
};

// Жалобы
window.openComplaintModal = function(complaintId) {
    currentComplaintId = complaintId;
    const complaint = complaints.find(c => c.id === complaintId);
    const modal = document.getElementById('complaintModal');
    const details = document.getElementById('complaintDetails');
    if (modal && details && complaint) {
        details.innerHTML = `
            <p><strong>От:</strong> ${complaint.from}</p>
            <p><strong>На:</strong> ${complaint.against}</p>
            <p><strong>Тип:</strong> ${complaint.type}</p>
            <p><strong>Описание:</strong> ${complaint.description}</p>
            <p><strong>Дата:</strong> ${complaint.created}</p>
        `;
        modal.style.display = 'flex';
        const rejectBtn = document.getElementById('rejectComplaintBtn');
        const blockBtn = document.getElementById('blockUserBtn');
        if (rejectBtn) rejectBtn.onclick = () => resolveComplaint();
        if (blockBtn) blockBtn.onclick = () => resolveComplaint();
    }
};

async function resolveComplaint() {
    const complaint = complaints.find(c => c.id === currentComplaintId);
    if (complaint) {
        try {
            await apiPost('/appeals/closeAppeal?appealId=' + complaint.id);
        } catch(e) {}
        complaint.status = 'resolved';
        closeComplaintModal();
        renderComplaintsTable();
        updateStats();
        updateNotificationBadge();
        alert('Жалоба обработана');
    }
}

window.closeComplaintModal = function() {
    const modal = document.getElementById('complaintModal');
    if (modal) modal.style.display = 'none';
    currentComplaintId = null;
};

window.editFee = function() {
    const modal = document.getElementById('feeModal');
    const input = document.getElementById('feeInput');
    if (modal && input) { input.value = platformFee; modal.style.display = 'flex'; }
};

window.closeFeeModal = function() {
    const modal = document.getElementById('feeModal');
    if (modal) modal.style.display = 'none';
};

window.saveFee = function() {
    const input = document.getElementById('feeInput');
    if (input) {
        platformFee = parseFloat(input.value);
        localStorage.setItem('admin_fee', platformFee);
        alert(`Комиссия: ${platformFee}%`);
        closeFeeModal();
        updatePlatformFeeDisplay();
        updateStats();
        renderFinance();
    }
};

window.saveSettings = function() {
    const fee = document.getElementById('settingsFee')?.value;
    const minWithdraw = document.getElementById('minWithdraw')?.value;
    const moderation = document.getElementById('moderationEnabled')?.value;
    if (fee) { platformFee = parseFloat(fee); localStorage.setItem('admin_fee', platformFee); }
    if (minWithdraw) localStorage.setItem('minWithdraw', minWithdraw);
    if (moderation) localStorage.setItem('moderation', moderation);
    updatePlatformFeeDisplay();
    alert('Настройки сохранены');
};
