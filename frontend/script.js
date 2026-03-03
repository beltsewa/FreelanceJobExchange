// Mock Data based on the technical specification
const categories = [
    "Сайты", "Дизайн", "Тексты", "Программирование",
    "3D Графика", "Рисунки и иллюстрации", "Аутсорсинг и консалтинг", 
    "Реклама и Маркетинг", "Инжиниринг", "Продвижение сайтов (SEO)",
    "Маркетплейс менеджмент", "AI — искусственный интеллект", "Аудио/Видео/Фото",
    "Мессенджеры", "Игры", "Социальные сети", "Крипто и блокчейн",
    "Анимация", "Интернет-магазины", "Автоматизация бизнеса",
    "Mobile", "Фирменный стиль", "Браузеры"
];

const users = [
    { name: "Ирина Попова", specialty: "Web разработчик", rating: 4.9, tasks: 127 },
    { name: "Юрий Краков", specialty: "UI/UX дизайнер", rating: 4.8, tasks: 89 },
    { name: "Владислав Иванов", specialty: "Python разработчик", rating: 5.0, tasks: 156 },
    { name: "Анна Смирнова", specialty: "Копирайтер", rating: 4.7, tasks: 234 },
    { name: "Михаил Волков", specialty: "SEO специалист", rating: 4.9, tasks: 67 },
    { name: "Елена Павлова", specialty: "Маркетолог", rating: 4.8, tasks: 112 }
];

const tasks = [
    { id: 1, title: "Разработать сайт-визитку", category: "Сайты", budget: 15000, status: "published", responses: 12, deadline: "7 дней" },
    { id: 2, title: "Написать статью о криптовалютах", category: "Тексты", budget: 5000, status: "published", responses: 8, deadline: "3 дня" },
    { id: 3, title: "Создать логотип для IT компании", category: "Дизайн", budget: 900, status: "published", responses: 15, deadline: "5 дней" },
    { id: 4, title: "Настроить таргет в Instagram", category: "Реклама и Маркетинг", budget: 12000, status: "published", responses: 6, deadline: "4 дня" },
    { id: 5, title: "Разработать Telegram бота", category: "Программирование", budget: 25000, status: "published", responses: 9, deadline: "10 дней" },
    { id: 6, title: "Сделать 3D визуализацию интерьера", category: "3D Графика", budget: 20000, status: "published", responses: 4, deadline: "14 дней" }
];

// Initialize the page
document.addEventListener('DOMContentLoaded', () => {
    populateCategories();
    populateUsers();
    populateCategoryFilter();
    renderTasks(tasks);
    setupEventListeners();
});

// Populate Categories
function populateCategories() {
    const categoriesGrid = document.getElementById('categoriesGrid');
    if (!categoriesGrid) return;
    
    categories.forEach(category => {
        const card = document.createElement('div');
        card.className = 'category-card';
        card.innerHTML = `<h3>${category}</h3>`;
        categoriesGrid.appendChild(card);
    });
}

// Populate Users
function populateUsers() {
    const usersGrid = document.getElementById('usersGrid');
    if (!usersGrid) return;
    
    users.forEach(user => {
        const initials = user.name.split(' ').map(n => n[0]).join('');
        const card = document.createElement('div');
        card.className = 'user-card';
        card.innerHTML = `
            <div class="user-avatar">${initials}</div>
            <div class="user-info">
                <h4>${user.name}</h4>
                <p>${user.specialty}</p>
                <div class="rating">⭐ ${user.rating} • ${user.tasks} работ</div>
            </div>
        `;
        usersGrid.appendChild(card);
    });
}

// Populate Category Filter
function populateCategoryFilter() {
    const categoryFilter = document.getElementById('categoryFilter');
    if (!categoryFilter) return;
    
    categories.forEach(category => {
        const option = document.createElement('option');
        option.value = category;
        option.textContent = category;
        categoryFilter.appendChild(option);
    });
}

// Function to render tasks
function renderTasks(filteredTasks) {
    const tasksList = document.getElementById('tasksList');
    if (!tasksList) return;
    
    tasksList.innerHTML = '';
    
    filteredTasks.forEach(task => {
        const taskElement = document.createElement('div');
        taskElement.className = 'task-item';
        taskElement.innerHTML = `
            <div class="task-info">
                <h3>${task.title}</h3>
                <div class="task-meta">
                    <span>📁 ${task.category}</span>
                    <span>⏰ ${task.deadline}</span>
                    <span>👥 ${task.responses} откликов</span>
                    <span class="task-status">${task.status === 'published' ? 'Открыт' : 'В работе'}</span>
                </div>
            </div>
            <div class="task-price">${task.budget.toLocaleString()} ₽</div>
        `;
        tasksList.appendChild(taskElement);
    });
}

// Filter functionality
function filterTasks() {
    const category = document.getElementById('categoryFilter')?.value || 'all';
    const budget = document.getElementById('budgetFilter')?.value || 'all';
    
    let filtered = [...tasks];
    
    if (category !== 'all') {
        filtered = filtered.filter(task => task.category === category);
    }
    
    if (budget !== 'all') {
        filtered = filtered.filter(task => {
            if (budget === '0-1000') return task.budget <= 1000;
            if (budget === '1000-5000') return task.budget > 1000 && task.budget <= 5000;
            if (budget === '5000+') return task.budget > 5000;
            return true;
        });
    }
    
    renderTasks(filtered);
}

// Setup event listeners
function setupEventListeners() {
    // Filter listeners
    const categoryFilter = document.getElementById('categoryFilter');
    const budgetFilter = document.getElementById('budgetFilter');
    
    if (categoryFilter) {
        categoryFilter.addEventListener('change', filterTasks);
    }
    
    if (budgetFilter) {
        budgetFilter.addEventListener('change', filterTasks);
    }
    
    // Button listeners
    const placeOrderBtn = document.querySelector('.btn-gradient');
    if (placeOrderBtn) {
        placeOrderBtn.addEventListener('click', () => {
            alert('Функция размещения заказа будет доступна после авторизации как "Заказчик"');
        });
    }
    
    const findWorkBtn = document.querySelector('.btn-outline[style*="border-color: #667eea"]');
    if (findWorkBtn) {
        findWorkBtn.addEventListener('click', () => {
            alert('Переход в раздел поиска работы для исполнителей');
        });
    }
    
    const loginBtn = document.querySelector('.btn-outline:not([style*="border-color"])');
    if (loginBtn) {
        loginBtn.addEventListener('click', () => {
            alert('Открытие формы входа');
        });
    }
    
    const registerBtn = document.querySelector('.btn-primary');
    if (registerBtn) {
        registerBtn.addEventListener('click', () => {
            alert('Открытие формы регистрации (Заказчик / Исполнитель)');
        });
    }
    
    // Category card listeners
    document.querySelectorAll('.category-card').forEach(card => {
        card.addEventListener('click', function() {
            const category = this.querySelector('h3')?.textContent;
            if (category && categoryFilter) {
                categoryFilter.value = category;
                filterTasks();
            }
        });
    });
}

// Export for module usage if needed
if (typeof module !== 'undefined' && module.exports) {
    module.exports = { categories, users, tasks, filterTasks, renderTasks };
}