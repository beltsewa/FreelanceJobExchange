document.addEventListener('DOMContentLoaded', () => {
    // Элементы
    const modal = document.getElementById('createTaskModal');
    const createTaskBtn = document.querySelector('[href="#create-task"]');
    const depositBtn = document.querySelector('.btn-deposit');
    const logoutBtn = document.querySelector('.btn-logout');
    const closeBtn = document.querySelector('.close');
    const createTaskForm = document.getElementById('createTaskForm');
    
    // Открытие модального окна создания задания
    createTaskBtn?.addEventListener('click', (e) => {
        e.preventDefault();
        modal.style.display = 'block';
    });
    
    // Кнопка "Пополнить" в балансе
    depositBtn?.addEventListener('click', () => {
        alert('Интеграция с ЮMoney для пополнения счета');
        // Здесь будет открытие платежного шлюза ЮMoney
    });
    
    // Выход
    logoutBtn?.addEventListener('click', () => {
        window.location.href = '../login/login.html';
    });
    
    // Закрытие модального окна
    closeBtn?.addEventListener('click', () => {
        modal.style.display = 'none';
    });
    
    // Закрытие по клику вне модального окна
    window.addEventListener('click', (e) => {
        if (e.target === modal) {
            modal.style.display = 'none';
        }
    });
    
    // Сохранение черновика задания
    createTaskForm?.addEventListener('submit', (e) => {
        e.preventDefault();
        alert('Задание сохранено как черновик (статус: new)');
        modal.style.display = 'none';
    });
    
    // Обработчики для всех кнопок "Чат"
    document.querySelectorAll('.btn-small:contains("Чат")').forEach(btn => {
        btn.addEventListener('click', () => {
            alert('Чат с исполнителем (будет реализован в следующем спринте)');
        });
    });
    
    // Обработчики для кнопок "Принять работу"
    document.querySelectorAll('.btn-success').forEach(btn => {
        if (btn.textContent.includes('Принять работу')) {
            btn.addEventListener('click', function() {
                if (confirm('Подтвердить выполнение задания? Средства будут переведены исполнителю.')) {
                    alert('Задание завершено. Средства разблокированы и переведены исполнителю.');
                    // Здесь будет логика подтверждения выполнения
                    this.closest('.task-card').remove();
                }
            });
        }
    });
    
    // Обработчики для кнопок "Выбрать" исполнителя
    document.querySelectorAll('.response-actions .btn-success').forEach(btn => {
        btn.addEventListener('click', function() {
            const executorName = this.closest('.response-item').querySelector('.executor-details h4').textContent;
            if (confirm(`Выбрать ${executorName} исполнителем? Средства будут зарезервированы.`)) {
                alert('Исполнитель выбран. Средства зарезервированы на счете.');
                // Здесь будет логика выбора исполнителя
                this.closest('.response-item').remove();
            }
        });
    });
    
    // Кнопка "Пополнить" в быстрых действиях
    document.querySelector('[href="#deposit"]')?.addEventListener('click', (e) => {
        e.preventDefault();
        alert('Пополнение счета через ЮMoney');
    });
    
    // Кнопка "Найти исполнителя"
    document.querySelector('[href="#find-executor"]')?.addEventListener('click', (e) => {
        e.preventDefault();
        window.location.href = 'index.html'; // На главную для поиска
    });
});

// Функция для публикации задания
function publishTask() {
    alert('Задание опубликовано! Статус: published. Отображается в ленте заданий.');
    document.getElementById('createTaskModal').style.display = 'none';
}

// Функция для выбора исполнителя
function selectExecutor(executorId, taskId) {
    alert(`Исполнитель выбран. Средства зарезервированы. Статус задания: in process`);
}

// Функция для подтверждения выполнения
function confirmCompletion(taskId) {
    alert('Задание выполнено. Средства переведены исполнителю. Статус: done');
}

// Функция для отмены задания
function cancelTask(taskId) {
    if (confirm('Отменить задание?')) {
        alert('Задание отменено. Средства разблокированы.');
    }
}