<script>
    // Данные заданий
    let availableTasks = [
        { id: 1, title: "Разработка интернет-магазина на WordPress", category: "Сайты", budget: 50000, deadline: "10.04.2026", description: "Нужно разработать интернет-магазин на WordPress с корзиной и оплатой", customer: "Алексей М.", date: "20.03.2026" },
        { id: 2, title: "Написание SEO-текстов для блога", category: "Тексты", budget: 15000, deadline: "25.04.2026", description: "Требуется 10 статей для блога по 3000 знаков на тему IT", customer: "Екатерина С.", date: "22.03.2026" },
        { id: 3, title: "Дизайн мобильного приложения", category: "Дизайн", budget: 35000, deadline: "05.04.2026", description: "Разработать UI/UX дизайн для фитнес приложения (15 экранов)", customer: "Дмитрий К.", date: "18.03.2026" },
        { id: 4, title: "Создание логотипа для IT компании", category: "Дизайн", budget: 8000, deadline: "15.04.2026", description: "Разработать современный логотип для IT стартапа", customer: "Ольга Н.", date: "23.03.2026" },
        { id: 5, title: "Верстка landing page", category: "Сайты", budget: 12000, deadline: "20.04.2026", description: "Сверстать одностраничный сайт по макету Figma", customer: "Максим П.", date: "21.03.2026" },
        { id: 6, title: "Настройка таргетинга в Instagram", category: "Маркетинг", budget: 20000, deadline: "12.04.2026", description: "Настроить рекламную кампанию для магазина одежды", customer: "Анна С.", date: "19.03.2026" }
    ];
    
    function renderTasks() {
        let filtered = [...availableTasks];
        
        const category = document.getElementById('categoryFilter').value;
        const from = parseInt(document.getElementById('budgetFrom').value);
        const to = parseInt(document.getElementById('budgetTo').value);
        const sort = document.getElementById('sortBy').value;
        
        if (category !== 'all') {
            filtered = filtered.filter(t => t.category === category);
        }
        if (from) filtered = filtered.filter(t => t.budget >= from);
        if (to) filtered = filtered.filter(t => t.budget <= to);
        
        if (sort === 'budget-high') filtered.sort((a, b) => b.budget - a.budget);
        if (sort === 'budget-low') filtered.sort((a, b) => a.budget - b.budget);
        
        document.getElementById('resultsCount').textContent = filtered.length + ' заданий';
        
        const container = document.getElementById('tasksContainer');
        if (filtered.length === 0) {
            container.innerHTML = '<div class="empty-state">Заданий не найдено. Попробуйте изменить фильтры.</div>';
            return;
        }
        
        container.innerHTML = filtered.map(task => `
            <div class="task-card">
                <div class="task-header">
                    <h3>${task.title}</h3>
                    <span class="task-category">${task.category}</span>
                </div>
                <div class="task-body">
                    <p class="task-description">${task.description}</p>
                    <div class="task-info">
                        <span>💰 ${task.budget.toLocaleString()} ₽</span>
                        <span>⏰ до ${task.deadline}</span>
                        <span>👤 ${task.customer}</span>
                        <span>📅 ${task.date}</span>
                    </div>
                </div>
                <div class="task-footer">
                    <button class="btn-small btn-success" onclick="respondToTask(${task.id})">Откликнуться</button>
                    <button class="btn-small" onclick="viewDetails(${task.id})">Подробнее</button>
                </div>
            </div>
        `).join('');
    }
    
    window.respondToTask = function(taskId) {
        const task = availableTasks.find(t => t.id === taskId);
        alert(`✓ Отклик отправлен!\n\nЗадание: ${task.title}\nЗаказчик: ${task.customer}\n\nЗаказчик получит уведомление.`);
    };
    
    window.viewDetails = function(taskId) {
        const task = availableTasks.find(t => t.id === taskId);
        alert(`📋 Детали задания:\n\nНазвание: ${task.title}\nКатегория: ${task.category}\nБюджет: ${task.budget.toLocaleString()} ₽\nСрок: ${task.deadline}\nЗаказчик: ${task.customer}\n\nОписание:\n${task.description}`);
    };
    
    document.getElementById('applyFilters').addEventListener('click', renderTasks);
    document.getElementById('resetFilters').addEventListener('click', () => {
        document.getElementById('categoryFilter').value = 'all';
        document.getElementById('budgetFrom').value = '';
        document.getElementById('budgetTo').value = '';
        document.getElementById('sortBy').value = 'newest';
        renderTasks();
    });
    
    document.querySelector('.btn-withdraw').onclick = () => alert('Вывод средств через ЮMoney. Минимальная сумма: 1000 ₽');
    document.querySelector('.btn-logout').onclick = () => window.location.href = '../login/login.html';
    
    renderTasks();
</script>