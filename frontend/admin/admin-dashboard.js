// Данные
let users = [
    { id: 1, name: "Анна Смирнова", email: "anna@example.com", role: "customer", status: "active", registered: "10.01.2024" },
    { id: 2, name: "Иван Петров", email: "ivan@example.com", role: "executor", status: "active", registered: "15.01.2024" },
    { id: 3, name: "Дмитрий Волков", email: "dmitry@example.com", role: "executor", status: "blocked", registered: "20.01.2024" },
    { id: 4, name: "Елена Соколова", email: "elena@example.com", role: "executor", status: "active", registered: "01.02.2024" },
    { id: 5, name: "Михаил Дмитриев", email: "mikhail@example.com", role: "customer", status: "active", registered: "05.02.2024" }
];

let tasks = [
    { id: 1, title: "Разработка сайта-визитки", category: "Сайты", budget: 15000, customer: "Анна С.", executor: "Иван П.", status: "in-progress", created: "15.03.2026" },
    { id: 2, title: "Написание статей для блога", category: "Тексты", budget: 8000, customer: "Михаил Д.", executor: "Елена С.", status: "review", created: "18.03.2026" },
    { id: 3, title: "Дизайн логотипа", category: "Дизайн", budget: 8000, customer: "Ольга К.", executor: null, status: "published", created: "20.03.2026" },
    { id: 4, title: "Настройка рекламы", category: "Маркетинг", budget: 12000, customer: "Алексей М.", executor: null, status: "new", created: "22.03.2026" }
];

let complaints = [
    { id: 1, from: "Анна С.", against: "Иван П.", type: "Нарушение сроков", description: "Исполнитель не сдал работу в срок", taskId: 1, status: "pending", created: "22.03.2026" },
    { id: 2, from: "Иван П.", against: "Анна С.", type: "Неоплата", description: "Заказчик не оплатил выполненную работу", taskId: 1, status: "pending", created: "23.03.2026" },
    { id: 3, from: "Елена С.", against: "Михаил Д.", type: "Необоснованный отказ", description: "Заказчик отказался принимать работу без причины", taskId: 2, status: "resolved", created: "20.03.2026" }
];

let platformFee = 10;
let totalTransactions = 156000;
let currentComplaintId = null;

// Сохранение в localStorage
function saveData() {
    localStorage.setItem('admin_users', JSON.stringify(users));
    localStorage.setItem('admin_tasks', JSON.stringify(tasks));
    localStorage.setItem('admin_complaints', JSON.stringify(complaints));
    localStorage.setItem('admin_fee', platformFee);
}

function loadData() {
    const savedUsers = localStorage.getItem('admin_users');
    const savedTasks = localStorage.getItem('admin_tasks');
    const savedComplaints = localStorage.getItem('admin_complaints');
    const savedFee = localStorage.getItem('admin_fee');
    
    if (savedUsers) users = JSON.parse(savedUsers);
    if (savedTasks) tasks = JSON.parse(savedTasks);
    if (savedComplaints) complaints = JSON.parse(savedComplaints);
    if (savedFee) platformFee = parseFloat(savedFee);
}

// Загрузка страницы
document.addEventListener('DOMContentLoaded', () => {
    loadData();
    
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
    const totalUsers = users.length;
    const customers = users.filter(u => u.role === 'customer').length;
    const executors = users.filter(u => u.role === 'executor').length;
    document.getElementById('totalUsers').textContent = totalUsers;
    document.getElementById('usersTrend').textContent = `Заказчиков: ${customers} | Исполнителей: ${executors}`;
    
    const activeTasks = tasks.filter(t => t.status !== 'completed').length;
    const completedTasks = tasks.filter(t => t.status === 'completed').length;
    document.getElementById('totalTasks').textContent = tasks.length;
    document.getElementById('tasksTrend').textContent = `Активных: ${activeTasks} | Завершено: ${completedTasks}`;
    
    const commissionAmount = Math.floor(totalTransactions * platformFee / 100);
    document.getElementById('totalAmount').textContent = totalTransactions.toLocaleString() + ' ₽';
    document.getElementById('commissionAmount').textContent = `Комиссия: ${commissionAmount.toLocaleString()} ₽`;
    
    const activeComplaints = complaints.filter(c => c.status === 'pending').length;
    document.getElementById('activeComplaints').textContent = activeComplaints;
}

function renderRecentComplaints() {
    const container = document.getElementById('recentComplaints');
    const pendingComplaints = complaints.filter(c => c.status === 'pending').slice(0, 3);
    
    if (pendingComplaints.length === 0) {
        container.innerHTML = '<div class="empty-state">Нет новых жалоб</div>';
        return;
    }
    
    container.innerHTML = pendingComplaints.map(complaint => `
        <div class="complaint-item">
            <div class="complaint-info">
                <h4>${complaint.type}</h4>
                <p>От: ${complaint.from} → На: ${complaint.against}</p>
                <p>${complaint.description.substring(0, 60)}...</p>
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
    
    if (roleFilter && roleFilter !== 'all') {
        filteredUsers = filteredUsers.filter(u => u.role === roleFilter);
    }
    if (statusFilter && statusFilter !== 'all') {
        filteredUsers = filteredUsers.filter(u => u.status === statusFilter);
    }
    if (searchTerm) {
        filteredUsers = filteredUsers.filter(u => u.name.toLowerCase().includes(searchTerm) || u.email.toLowerCase().includes(searchTerm));
    }
    
    if (filteredUsers.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="empty-state">Нет пользователей</td></tr>';
        return;
    }
    
    tbody.innerHTML = filteredUsers.map(user => `
        <tr>
            <td>${user.id}</td>
            <td>${user.name}</td>
            <td>${user.email}</td>
            <td>${user.role === 'customer' ? 'Заказчик' : 'Исполнитель'}</td>
            <td>${user.registered}</td>
            <td><span class="user-status ${user.status}">${user.status === 'active' ? 'Активен' : 'Заблокирован'}</span></td>
            <td>
                ${user.status === 'active' ? 
                    `<button class="btn-small btn-ban" onclick="blockUser(${user.id})">Заблокировать</button>` : 
                    `<button class="btn-small btn-unban" onclick="unblockUser(${user.id})">Разблокировать</button>`
                }
                <button class="btn-small btn-delete" onclick="deleteUser(${user.id})">Удалить</button>
            </td>
        </tr>
    `).join('');
}

function renderTasksTable() {
    const tbody = document.getElementById('tasksTableBody');
    if (!tbody) return;
    
    let filteredTasks = [...tasks];
    
    const categoryFilter = document.getElementById('categoryFilter')?.value;
    const statusFilter = document.getElementById('statusFilter')?.value;
    
    if (categoryFilter && categoryFilter !== 'all') {
        filteredTasks = filteredTasks.filter(t => t.category === categoryFilter);
    }
    if (statusFilter && statusFilter !== 'all') {
        filteredTasks = filteredTasks.filter(t => t.status === statusFilter);
    }
    
    if (filteredTasks.length === 0) {
        tbody.innerHTML = '<tr><td colspan="8" class="empty-state">Нет заданий</td></tr>';
        return;
    }
    
    const statusText = {
        'new': 'Черновик',
        'published': 'Опубликовано',
        'in-progress': 'В работе',
        'review': 'На проверке',
        'completed': 'Завершено'
    };
    
    tbody.innerHTML = filteredTasks.map(task => `
        <tr>
            <td>${task.id}</td>
            <td>${task.title}</td>
            <td>${task.category}</td>
            <td>${task.budget.toLocaleString()} ₽</td>
            <td>${task.customer}</td>
            <td>${task.executor || '—'}</td>
            <td><span class="task-status ${task.status}">${statusText[task.status] || task.status}</span></td>
            <td>
                <button class="btn-small btn-delete" onclick="deleteTaskVisual(${task.id})">Удалить</button>
            </td>
        </tr>
    `).join('');
}

function renderComplaintsTable() {
    const tbody = document.getElementById('complaintsTableBody');
    if (!tbody) return;
    
    let filteredComplaints = [...complaints];
    
    const statusFilter = document.getElementById('statusFilter')?.value;
    
    if (statusFilter && statusFilter !== 'all') {
        filteredComplaints = filteredComplaints.filter(c => c.status === statusFilter);
    }
    
    if (filteredComplaints.length === 0) {
        tbody.innerHTML = '<tr><td colspan="8" class="empty-state">Нет жалоб</td></tr>';
        return;
    }
    
    tbody.innerHTML = filteredComplaints.map(complaint => `
        <tr>
            <td>${complaint.id}</td>
            <td>${complaint.from}</td>
            <td>${complaint.against}</td>
            <td>${complaint.type}</td>
            <td>${complaint.description.substring(0, 40)}...</td>
            <td>${complaint.created}</td>
            <td><span class="complaint-status ${complaint.status}">${complaint.status === 'pending' ? 'Ожидает' : 'Рассмотрена'}</span></td>
            <td>
                ${complaint.status === 'pending' ? 
                    `<button class="btn-small" onclick="openComplaintModal(${complaint.id})">Рассмотреть</button>` : 
                    '—'
                }
            </td>
        </tr>
    `).join('');
}

function renderFinance() {
    const commissionAmount = Math.floor(totalTransactions * platformFee / 100);
    const totalAmountEl = document.getElementById('totalAmount');
    const commissionPercentEl = document.getElementById('commissionPercent');
    const commissionAmountEl = document.getElementById('commissionAmount');
    const platformRevenueEl = document.getElementById('platformRevenue');
    
    if (totalAmountEl) totalAmountEl.textContent = totalTransactions.toLocaleString() + ' ₽';
    if (commissionPercentEl) commissionPercentEl.textContent = platformFee + '%';
    if (commissionAmountEl) commissionAmountEl.textContent = commissionAmount.toLocaleString() + ' ₽';
    if (platformRevenueEl) platformRevenueEl.textContent = commissionAmount.toLocaleString() + ' ₽';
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
    if (resetBtn) {
        resetBtn.addEventListener('click', () => {
            if (roleFilter) roleFilter.value = 'all';
            if (statusFilter) statusFilter.value = 'all';
            if (searchInput) searchInput.value = '';
            renderUsersTable();
        });
    }
}

function setupTasksFilters() {
    const categoryFilter = document.getElementById('categoryFilter');
    const statusFilter = document.getElementById('statusFilter');
    const resetBtn = document.getElementById('resetFilters');
    
    if (categoryFilter) categoryFilter.addEventListener('change', renderTasksTable);
    if (statusFilter) statusFilter.addEventListener('change', renderTasksTable);
    if (resetBtn) {
        resetBtn.addEventListener('click', () => {
            if (categoryFilter) categoryFilter.value = 'all';
            if (statusFilter) statusFilter.value = 'all';
            renderTasksTable();
        });
    }
}

function setupComplaintsFilters() {
    const statusFilter = document.getElementById('statusFilter');
    const resetBtn = document.getElementById('resetFilters');
    
    if (statusFilter) statusFilter.addEventListener('change', renderComplaintsTable);
    if (resetBtn) {
        resetBtn.addEventListener('click', () => {
            if (statusFilter) statusFilter.value = 'all';
            renderComplaintsTable();
        });
    }
}

function updateNotificationBadge() {
    const badge = document.getElementById('notificationBadge');
    if (badge) {
        const pendingCount = complaints.filter(c => c.status === 'pending').length;
        badge.textContent = pendingCount;
    }
}

function updatePlatformFeeDisplay() {
    const feeElements = document.querySelectorAll('#platformFeeValue');
    feeElements.forEach(el => {
        if (el) el.textContent = platformFee + '%';
    });
}

function setupLogout() {
    const logoutBtn = document.querySelector('.btn-logout');
    if (logoutBtn) {
        logoutBtn.onclick = () => {
            window.location.href = '../login/login.html';
        };
    }
}

function setupNotifications() {
    const notifications = document.querySelector('.notifications');
    if (notifications) {
        notifications.onclick = () => {
            window.location.href = 'admin-complaints.html';
        };
    }
}

// Действия с пользователями
window.blockUser = function(userId) {
    if (confirm('Заблокировать пользователя?')) {
        const user = users.find(u => u.id === userId);
        user.status = 'blocked';
        saveData();
        alert(`Пользователь ${user.name} заблокирован`);
        renderUsersTable();
        if (window.location.pathname.includes('dashboard')) updateStats();
        updateNotificationBadge();
    }
};

window.unblockUser = function(userId) {
    if (confirm('Разблокировать пользователя?')) {
        const user = users.find(u => u.id === userId);
        user.status = 'active';
        saveData();
        alert(`Пользователь ${user.name} разблокирован`);
        renderUsersTable();
        if (window.location.pathname.includes('dashboard')) updateStats();
    }
};

window.deleteUser = function(userId) {
    if (confirm('Удалить пользователя? Это действие нельзя отменить.')) {
        const user = users.find(u => u.id === userId);
        users = users.filter(u => u.id !== userId);
        saveData();
        alert(`Пользователь ${user.name} удален`);
        renderUsersTable();
        if (window.location.pathname.includes('dashboard')) updateStats();
    }
};

// Визуальное удаление задания (без сохранения)
window.deleteTaskVisual = function(taskId) {
    alert('Функция удаления задания будет доступна в следующей версии');
};

// Жалобы
window.openComplaintModal = function(complaintId) {
    currentComplaintId = complaintId;
    const complaint = complaints.find(c => c.id === complaintId);
    const modal = document.getElementById('complaintModal');
    const details = document.getElementById('complaintDetails');
    
    if (modal && details) {
        details.innerHTML = `
            <p><strong>От:</strong> ${complaint.from}</p>
            <p><strong>На:</strong> ${complaint.against}</p>
            <p><strong>Тип:</strong> ${complaint.type}</p>
            <p><strong>Описание:</strong> ${complaint.description}</p>
            <p><strong>Задание ID:</strong> ${complaint.taskId}</p>
            <p><strong>Дата:</strong> ${complaint.created}</p>
        `;
        modal.style.display = 'flex';
        
        // Настройка кнопок
        document.getElementById('rejectComplaintBtn').onclick = () => rejectComplaint();
        document.getElementById('blockUserBtn').onclick = () => blockUserFromComplaint();
        document.getElementById('deleteTaskBtn').onclick = () => deleteTaskFromComplaint();
    }
};

function rejectComplaint() {
    if (confirm('Отклонить жалобу?')) {
        const complaint = complaints.find(c => c.id === currentComplaintId);
        complaint.status = 'resolved';
        saveData();
        alert('Жалоба отклонена');
        closeComplaintModal();
        renderComplaintsTable();
        if (window.location.pathname.includes('dashboard')) updateStats();
        updateNotificationBadge();
    }
}

function blockUserFromComplaint() {
    const complaint = complaints.find(c => c.id === currentComplaintId);
    if (confirm(`Заблокировать пользователя ${complaint.against}?`)) {
        const user = users.find(u => u.name === complaint.against);
        if (user) {
            user.status = 'blocked';
        }
        complaint.status = 'resolved';
        saveData();
        alert(`Пользователь ${complaint.against} заблокирован`);
        closeComplaintModal();
        renderComplaintsTable();
        renderUsersTable();
        if (window.location.pathname.includes('dashboard')) updateStats();
        updateNotificationBadge();
    }
}

function deleteTaskFromComplaint() {
    const complaint = complaints.find(c => c.id === currentComplaintId);
    if (confirm(`Удалить задание #${complaint.taskId}?`)) {
        tasks = tasks.filter(t => t.id !== complaint.taskId);
        complaint.status = 'resolved';
        saveData();
        alert(`Задание #${complaint.taskId} удалено`);
        closeComplaintModal();
        renderComplaintsTable();
        renderTasksTable();
        if (window.location.pathname.includes('dashboard')) updateStats();
    }
}

window.closeComplaintModal = function() {
    const modal = document.getElementById('complaintModal');
    if (modal) modal.style.display = 'none';
    currentComplaintId = null;
};

// Комиссия
window.editFee = function() {
    const modal = document.getElementById('feeModal');
    const input = document.getElementById('feeInput');
    if (modal && input) {
        input.value = platformFee;
        modal.style.display = 'flex';
    }
};

window.closeFeeModal = function() {
    const modal = document.getElementById('feeModal');
    if (modal) modal.style.display = 'none';
};

window.saveFee = function() {
    const input = document.getElementById('feeInput');
    if (input) {
        platformFee = parseFloat(input.value);
        saveData();
        alert(`Комиссия платформы установлена: ${platformFee}%`);
        closeFeeModal();
        updatePlatformFeeDisplay();
        if (window.location.pathname.includes('dashboard')) updateStats();
        if (window.location.pathname.includes('finance')) renderFinance();
    }
};

// Настройки
window.saveSettings = function() {
    const fee = document.getElementById('settingsFee')?.value;
    const minWithdraw = document.getElementById('minWithdraw')?.value;
    const moderation = document.getElementById('moderationEnabled')?.value;
    
    if (fee) platformFee = parseFloat(fee);
    if (minWithdraw) localStorage.setItem('minWithdraw', minWithdraw);
    if (moderation) localStorage.setItem('moderation', moderation);
    
    saveData();
    updatePlatformFeeDisplay();
    alert('Настройки сохранены');
};