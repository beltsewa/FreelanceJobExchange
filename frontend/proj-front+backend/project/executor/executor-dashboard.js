document.addEventListener('DOMContentLoaded', async () => {
    const user = JSON.parse(localStorage.getItem('user') || '{}');
    const token = localStorage.getItem('access_token');
    if (!token || !user.login) {
        window.location.href = '../login/login.html';
        return;
    }

    // Update user name in header
    const nameSpan = document.querySelector('.user-profile span');
    const avatar = document.querySelector('.avatar');
    if (nameSpan) nameSpan.textContent = user.login;
    if (avatar) avatar.textContent = user.login[0].toUpperCase();

    // Load data
    await loadDashboardData();

    // Withdraw button
    document.querySelector('.btn-withdraw')?.addEventListener('click', () => {
        alert('Вывод средств через ЮMoney. Минимальная сумма: 1000 ₽');
    });
});

async function loadDashboardData() {
    try {
        // Load responses (my tasks as executor) and all available tasks
        const [myResponses, allTasks] = await Promise.all([
            TasksAPI.getMyResponses().catch(() => []),
            TasksAPI.getAllActualTasks().catch(() => [])
        ]);

        const responses = Array.isArray(myResponses) ? myResponses : [];
        const tasks = Array.isArray(allTasks) ? allTasks : [];

        // Update stats
        const activeCount = responses.filter(r => r.status === 'PROCESS').length;
        const doneCount = responses.filter(r => r.status === 'DONE').length;
        const totalEarned = responses.filter(r => r.status === 'DONE').reduce((s, r) => s + (r.task?.cost || 0), 0);

        const statNumbers = document.querySelectorAll('.stat-number');
        if (statNumbers[0]) statNumbers[0].textContent = activeCount;
        if (statNumbers[1]) statNumbers[1].textContent = doneCount;
        if (statNumbers[2]) statNumbers[2].textContent = totalEarned.toLocaleString() + ' ₽';
        if (statNumbers[3]) statNumbers[3].textContent = responses.length;

        // Render recommended tasks (all available)
        const tasksGrid = document.querySelector('.tasks-grid');
        if (tasksGrid) {
            if (tasks.length === 0) {
                tasksGrid.innerHTML = '<p style="color: #999; padding: 20px;">Нет доступных заданий</p>';
            } else {
                tasksGrid.innerHTML = tasks.slice(0, 3).map(t => `
                    <div class="task-card">
                        <div class="task-header">
                            <h3>${t.name || 'Без названия'}</h3>
                        </div>
                        <div class="task-body">
                            <p class="task-description">${t.description || ''}</p>
                            <div class="task-info">
                                <span>💰 ${(t.cost || 0).toLocaleString()} ₽</span>
                                <span>📅 ${t.publicationDate ? new Date(t.publicationDate).toLocaleDateString('ru-RU') : '—'}</span>
                            </div>
                        </div>
                        <div class="task-footer">
                            <button class="btn-small btn-success" onclick="location.href='task-detail.html?id=${t.id}'">Откликнуться</button>
                        </div>
                    </div>
                `).join('');
            }
        }

        // Render my active tasks (from responses with PROCESS status)
        const tasksList = document.querySelector('.active-tasks .tasks-list');
        if (tasksList) {
            const activeTasks = responses.filter(r => r.status === 'PROCESS');
            if (activeTasks.length === 0) {
                tasksList.innerHTML = '<p style="color: #999; padding: 20px;">Нет активных заданий</p>';
            } else {
                tasksList.innerHTML = activeTasks.map(r => `
                    <div class="task-card">
                        <div class="task-header">
                            <h3>${r.task?.name || 'Задание'}</h3>
                            <span class="task-status in-progress">В работе</span>
                        </div>
                        <div class="task-body">
                            <div class="task-info">
                                <span>👤 Заказчик: ${r.task?.author || '—'}</span>
                            </div>
                            <div class="task-meta">
                                <span class="task-budget">Бюджет: ${(r.task?.cost || 0).toLocaleString()} ₽</span>
                            </div>
                        </div>
                        <div class="task-footer">
                            <button class="btn-small" onclick="location.href='task-progress.html?id=${r.task?.id}'">Детали</button>
                        </div>
                    </div>
                `).join('');
            }
        }

        // Render recent responses
        const responsesList = document.querySelector('.responses-list');
        if (responsesList) {
            if (responses.length === 0) {
                responsesList.innerHTML = '<p style="color: #999; padding: 20px;">Нет откликов</p>';
            } else {
                responsesList.innerHTML = responses.slice(0, 3).map(r => {
                    const statusClass = r.status === 'PROCESS' ? 'accepted' : r.status === 'CANCEL' ? 'rejected' : 'pending';
                    const statusText = r.status === 'PROCESS' ? 'Принят' : r.status === 'CANCEL' ? 'Отклонен' : r.status === 'DONE' ? 'Завершен' : 'Ожидает ответа';
                    return `
                        <div class="response-item">
                            <div class="response-info">
                                <h4>${r.task?.name || 'Задание'}</h4>
                                <p class="response-date">Отклик: ${r.createdAt ? new Date(r.createdAt).toLocaleDateString('ru-RU') : '—'}</p>
                                <p class="response-price">Бюджет: ${(r.task?.cost || 0).toLocaleString()} ₽</p>
                            </div>
                            <span class="response-status ${statusClass}">${statusText}</span>
                        </div>
                    `;
                }).join('');
            }
        }

    } catch (error) {
        console.error('Dashboard load error:', error);
    }
}
