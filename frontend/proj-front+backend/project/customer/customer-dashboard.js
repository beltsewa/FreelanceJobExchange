// Глобальная переменная для текущего пользователя
let currentUser = null;
let userRole = null;

// Загрузка профиля пользователя
async function loadUserProfile() {
    try {
        const token = localStorage.getItem('access_token');
        if (!token) return;
        
        const userDetails = await AuthAPI.getMyProfileDetails();
        console.log('Profile loaded:', userDetails);
        
        let role = userDetails.role?.authority || userDetails.role;
        const updatedUser = {
            id: userDetails.id,
            login: userDetails.login,
            email: userDetails.email,
            role: role,
            profileDescription: userDetails.profileDescription,
            isConfirmed: userDetails.isConfirmed
        };
        localStorage.setItem('user', JSON.stringify(updatedUser));
        
        const userNameSpan = document.querySelector('.user-profile span');
        if (userNameSpan) {
            userNameSpan.textContent = userDetails.login;
        }
        
        const avatar = document.querySelector('.avatar');
        if (avatar) {
            avatar.textContent = userDetails.login.charAt(0).toUpperCase();
        }
        
        currentUser = updatedUser;
        userRole = role;
        
    } catch (error) {
        console.error('Error loading profile:', error);
    }
}

// Загрузка данных при открытии страницы
document.addEventListener('DOMContentLoaded', async () => {
    const token = localStorage.getItem('access_token');
    let user = JSON.parse(localStorage.getItem('user') || '{}');
    
    if (!token || !user.login) {
        console.log('Не авторизован, перенаправление на страницу входа');
        window.location.href = '../login/login.html';
        return;
    }
    
    await loadUserProfile();
    
    user = JSON.parse(localStorage.getItem('user') || '{}');
    currentUser = user;
    userRole = user.role;
    
    updateUserName(user.login);
    
    const currentPage = window.location.pathname.split('/').pop();
    
    if (currentPage === 'customer-dashboard.html' || currentPage === '') {
        await loadDashboardData();
    } else if (currentPage === 'tasks.html') {
        await loadMyTasks();
    } else if (currentPage === 'responses.html') {
        await loadAllResponses();
    }
    
    setupEventListeners();
});

function updateUserName(login) {
    const userNameSpan = document.querySelector('.user-profile span');
    if (userNameSpan) {
        userNameSpan.textContent = login;
    }
    const avatar = document.querySelector('.avatar');
    if (avatar && login) {
        avatar.textContent = login.charAt(0).toUpperCase();
    }
}

function canReceiveResponses(taskStatus) {
    // Backend uses SEARCHING_CONTRACTORS while some old templates expect OPEN
    return taskStatus === 'SEARCHING_CONTRACTORS' || taskStatus === 'OPEN';
}

function normalizeResponse(response) {
    const task = response?.task || {};
    return {
        responseId: response?.id || response?.responseId || null,
        taskId: task?.id || response?.taskId || null,
        authorId: response?.authorId || null,
        authorName: response?.authorName || null,
        specialty: response?.specialty || 'Специалист',
        taskName: task?.name || response?.taskName || 'Задание',
        price: task?.cost ?? response?.price ?? 0,
        comment: response?.comment || ''
    };
}

async function enrichResponses(responses) {
    const normalized = (Array.isArray(responses) ? responses : []).map(normalizeResponse);
    const ids = [...new Set(normalized.map(r => r.authorId).filter(Boolean))];
    if (ids.length === 0) return normalized;

    const authHeader = localStorage.getItem('access_token')
        ? { Authorization: `Bearer ${localStorage.getItem('access_token')}` }
        : {};

    const pairs = await Promise.all(ids.map(async (id) => {
        try {
            const res = await fetch(`/users/getLoginById?id=${encodeURIComponent(id)}`, {
                headers: authHeader
            });
            if (!res.ok) return [id, null];
            const login = await res.text();
            return [id, login || null];
        } catch (_e) {
            return [id, null];
        }
    }));

    const namesMap = new Map(pairs);
    return normalized.map(r => ({
        ...r,
        authorName: r.authorName || namesMap.get(r.authorId) || 'Исполнитель'
    }));
}

async function loadDashboardData() {
    try {
        const tasks = await TasksAPI.getMyActualTasks();
        console.log('Активные задания:', tasks);
        
        updateStats(tasks);
        renderActiveTasks(tasks);
        
        const responsesRaw = await TasksAPI.getAllMyResponses();
        const responses = await enrichResponses(responsesRaw);
        console.log('Отклики:', responses);
        renderRecentResponses(responses);
        
    } catch (error) {
        console.error('Ошибка загрузки данных:', error);
        showNotification('Ошибка загрузки данных: ' + error.message, 'error');
    }
}

function updateStats(tasks) {
    if (!tasks) return;
    
    const activeTasks = tasks.filter(t => t.status !== 'CLOSED').length;
    const closedTasks = tasks.filter(t => t.status === 'CLOSED').length;
    const totalCost = tasks.reduce((sum, t) => sum + (t.cost || 0), 0);
    
    const activeCountEl = document.querySelector('.stat-card:first-child .stat-number');
    const completedCountEl = document.querySelector('.stat-card:nth-child(2) .stat-number');
    const spentEl = document.querySelector('.stat-card:nth-child(3) .stat-number');
    
    if (activeCountEl) activeCountEl.textContent = activeTasks;
    if (completedCountEl) completedCountEl.textContent = closedTasks;
    if (spentEl) spentEl.textContent = totalCost.toLocaleString() + ' ₽';
}

function renderActiveTasks(tasks) {
    const container = document.querySelector('.tasks-list');
    if (!container) return;
    
    const activeTasks = tasks?.filter(t => t.status !== 'CLOSED').slice(0, 3) || [];
    
    if (activeTasks.length === 0) {
        container.innerHTML = '<div class="empty-state">Нет активных заданий</div>';
        return;
    }
    
    container.innerHTML = activeTasks.map(task => `
        <div class="task-card" data-task-id="${task.id}">
            <div class="task-header">
                <h3>${task.name || 'Без названия'}</h3>
                <span class="task-status ${getStatusClass(task.status)}">${getStatusText(task.status)}</span>
            </div>
            <div class="task-body">
                <div class="task-info">
                    <span>📁 ${task.category || 'Без категории'}</span>
                    <span>📅 ${formatDate(task.publicationDate)}</span>
                </div>
                <div class="task-meta">
                    <span class="task-budget">Бюджет: ${(task.cost || 0).toLocaleString()} ₽</span>
                </div>
            </div>
            <div class="task-footer">
                <button class="btn-small" onclick="viewTaskDetails('${task.id}')">Детали</button>
                ${canReceiveResponses(task.status) ? `<button class="btn-small btn-success" onclick="viewResponses('${task.id}')">Отклики</button>` : ''}
            </div>
        </div>
    `).join('');
}

function renderRecentResponses(responses) {
    const container = document.querySelector('.responses-list');
    if (!container) return;
    
    const recentResponses = responses?.slice(0, 2) || [];
    
    if (recentResponses.length === 0) {
        container.innerHTML = '<div class="empty-state">Нет новых откликов</div>';
        return;
    }
    
    container.innerHTML = recentResponses.map(response => `
        <div class="response-item" data-response-id="${response.id}" data-task-id="${response.taskId}">
            <div class="executor-info">
                <div class="executor-avatar">${getInitials(response.authorName || 'U')}</div>
                <div class="executor-details">
                    <h4>${response.authorName || 'Исполнитель'}</h4>
                    <p>${response.specialty || 'Специалист'}</p>
                </div>
            </div>
            <div class="response-details">
                <p class="response-task">Отклик на: <strong>${response.taskName || 'Задание'}</strong></p>
                <p class="response-price">Предложение: ${(response.price || 0).toLocaleString()} ₽</p>
                <p class="response-comment">${response.comment || ''}</p>
            </div>
            <div class="response-actions">
                ${response.responseId ? `<button class="btn-small btn-success" onclick="selectExecutor('${response.responseId}', '${response.taskId || ''}')">Выбрать</button>` : `<button class="btn-small" disabled title="ID отклика не пришёл с сервера">Недоступно</button>`}
            </div>
        </div>
    `).join('');
}

async function loadMyTasks() {
    const container = document.querySelector('.tasks-list');
    if (!container) return;
    
    try {
        const tasks = await TasksAPI.getMyActualTasks();
        console.log('Мои задания:', tasks);
        
        if (!tasks || tasks.length === 0) {
            container.innerHTML = '<div class="empty-state">У вас нет заданий</div>';
            return;
        }
        
        container.innerHTML = tasks.map(task => `
            <div class="task-card" data-task-id="${task.id}">
                <div class="task-header">
                    <h3>${task.name || 'Без названия'}</h3>
                    <span class="task-status ${getStatusClass(task.status)}">${getStatusText(task.status)}</span>
                </div>
                <div class="task-body">
                    <div class="task-info">
                        <span>📅 ${formatDate(task.publicationDate)}</span>
                    </div>
                    <div class="task-meta">
                        <span class="task-budget">Бюджет: ${(task.cost || 0).toLocaleString()} ₽</span>
                    </div>
                    <div class="task-description">${task.description || ''}</div>
                </div>
                <div class="task-footer">
                    <button class="btn-small" onclick="viewTaskDetails('${task.id}')">Детали</button>
                    ${canReceiveResponses(task.status) ? `<button class="btn-small btn-success" onclick="viewResponses('${task.id}')">Отклики</button>` : ''}
                    ${task.status === 'IN_PROGRESS' ? `<button class="btn-small" onclick="closeTask('${task.id}')">Завершить</button>` : ''}
                </div>
            </div>
        `).join('');
        
    } catch (error) {
        console.error('Ошибка загрузки заданий:', error);
        container.innerHTML = '<div class="empty-state">Ошибка загрузки заданий</div>';
    }
}

async function loadAllResponses() {
    const container = document.querySelector('.responses-list');
    if (!container) return;
    
    try {
        const responsesRaw = await TasksAPI.getAllMyResponses();
        const responses = await enrichResponses(responsesRaw);
        console.log('Все отклики:', responses);
        
        if (!responses || responses.length === 0) {
            container.innerHTML = '<div class="empty-state">Нет откликов на ваши задания</div>';
            return;
        }
        
        container.innerHTML = responses.map(response => `
            <div class="response-card" data-response-id="${response.id}" data-task-id="${response.taskId}">
                <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px;">
                    <div style="display: flex; align-items: center; gap: 15px;">
                        <div class="executor-avatar" style="width: 50px; height: 50px;">${getInitials(response.authorName || 'U')}</div>
                        <div>
                            <h3>${response.authorName || 'Исполнитель'}</h3>
                            <p style="color: #666;">${response.specialty || 'Специалист'}</p>
                        </div>
                    </div>
                </div>
                <div style="margin-bottom: 15px;">
                    <p><strong>Задание:</strong> ${response.taskName || 'Задание'}</p>
                    <p><strong>Предложение:</strong> ${(response.price || 0).toLocaleString()} ₽</p>
                    <p style="color: #666; font-size: 14px;">${response.comment || ''}</p>
                </div>
                <div style="display: flex; gap: 10px;">
                    ${response.responseId ? `<button class="btn-success" onclick="selectExecutor('${response.responseId}', '${response.taskId || ''}')">Выбрать исполнителя</button>` : `<button class="btn-small" disabled title="ID отклика не пришёл с сервера">Выбор недоступен</button>`}
                </div>
            </div>
        `).join('');
        
    } catch (error) {
        console.error('Ошибка загрузки откликов:', error);
        container.innerHTML = '<div class="empty-state">Ошибка загрузки откликов</div>';
    }
}

async function createNewTask() {
    const name = document.getElementById('taskName')?.value;
    const description = document.getElementById('taskDescription')?.value;
    const cost = parseFloat(document.getElementById('taskBudget')?.value);
    
    if (!name || !description || !cost) {
        alert('Пожалуйста, заполните все поля');
        return;
    }
    
    if (userRole !== 'CUSTOMER') {
        alert('Только заказчики могут создавать задания');
        return;
    }
    
    const submitBtn = document.querySelector('button[type="submit"]');
    const originalText = submitBtn?.textContent;
    if (submitBtn) {
        submitBtn.textContent = 'Публикация...';
        submitBtn.disabled = true;
    }
    
    try {
        const newTask = await TasksAPI.createTask({
            name: name,
            description: description,
            cost: cost
        });
        
        alert(`Задание "${name}" успешно создано!`);
        window.location.href = 'tasks.html';
        
    } catch (error) {
        console.error('Ошибка создания задания:', error);
        alert('Ошибка создания задания: ' + error.message);
    } finally {
        if (submitBtn) {
            submitBtn.textContent = originalText;
            submitBtn.disabled = false;
        }
    }
}

window.viewTaskDetails = function(taskId) {
    window.location.href = `task-detail.html?id=${taskId}`;
};

window.viewResponses = function(taskId) {
    window.location.href = `responses.html?taskId=${taskId}`;
};

window.selectExecutor = async function(responseId, taskId) {
    if (confirm('Выбрать этого исполнителя? Средства будут зарезервированы.')) {
        try {
            await TasksAPI.markResponseAsDone(responseId);
            alert('Исполнитель выбран! Средства зарезервированы.');
            location.reload();
        } catch (error) {
            console.error('Ошибка выбора исполнителя:', error);
            alert('Ошибка: ' + error.message);
        }
    }
};

window.closeTask = async function(taskId) {
    if (confirm('Завершить задание?')) {
        try {
            await TasksAPI.closeTask(taskId);
            alert('Задание завершено!');
            location.reload();
        } catch (error) {
            console.error('Ошибка завершения:', error);
            alert('Ошибка: ' + error.message);
        }
    }
};

function getStatusClass(status) {
    const statusMap = {
        'OPEN': 'new',
        'IN_PROGRESS': 'in-progress',
        'REVIEW': 'review',
        'CLOSED': 'completed'
    };
    return statusMap[status] || 'new';
}

function getStatusText(status) {
    const statusMap = {
        'OPEN': 'Опубликовано',
        'IN_PROGRESS': 'В работе',
        'REVIEW': 'На проверке',
        'CLOSED': 'Завершено'
    };
    return statusMap[status] || 'Опубликовано';
}

function formatDate(dateString) {
    if (!dateString) return 'Дата не указана';
    const date = new Date(dateString);
    return date.toLocaleDateString('ru-RU');
}

function getInitials(name) {
    if (!name) return 'U';
    return name.charAt(0).toUpperCase();
}

function showNotification(message, type) {
    const notification = document.createElement('div');
    notification.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        padding: 12px 20px;
        border-radius: 5px;
        color: white;
        font-size: 14px;
        z-index: 1000;
        animation: slideIn 0.3s ease;
    `;
    
    if (type === 'error') {
        notification.style.backgroundColor = '#dc3545';
    } else if (type === 'success') {
        notification.style.backgroundColor = '#28a745';
    } else {
        notification.style.backgroundColor = '#667eea';
    }
    
    notification.textContent = message;
    document.body.appendChild(notification);
    
    setTimeout(() => {
        notification.style.opacity = '0';
        setTimeout(() => notification.remove(), 300);
    }, 3000);
}

function setupEventListeners() {
    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', () => {
            localStorage.clear();
            sessionStorage.clear();
            window.location.href = '../login/login.html';
        });
    }
    
    const depositBtn = document.querySelector('.btn-deposit');
    if (depositBtn) {
        depositBtn.addEventListener('click', () => {
            alert('Интеграция с ЮMoney будет добавлена позже');
        });
    }
    
    const createForm = document.getElementById('createTaskForm');
    if (createForm) {
        createForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            await createNewTask();
        });
    }
    
    const publishBtn = document.querySelector('.btn-success');
    if (publishBtn && window.location.pathname.includes('create-task')) {
        publishBtn.onclick = createNewTask;
    }
}
