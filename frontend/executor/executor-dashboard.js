document.addEventListener('DOMContentLoaded', () => {
    // Элементы
    const withdrawBtn = document.querySelector('.btn-withdraw');
    const logoutBtn = document.querySelector('.btn-logout');
    
    // Кнопка "Вывести средства"
    withdrawBtn?.addEventListener('click', () => {
        alert('Вывод средств через ЮMoney. Минимальная сумма: 1000 ₽');
        // Здесь будет интеграция с ЮMoney
        window.location.href = 'finance-executor.html';
    });
    
    // Выход
    logoutBtn?.addEventListener('click', () => {
        window.location.href = '../login/login.html';
    });
    
    // Обработчики для кнопок "Откликнуться"
    document.querySelectorAll('.btn-success').forEach(btn => {
        if (btn.textContent.includes('Откликнуться')) {
            btn.addEventListener('click', function() {
                const taskTitle = this.closest('.task-card').querySelector('h3').textContent;
                if (confirm(`Откликнуться на задание "${taskTitle}"?`)) {
                    alert('Ваш отклик отправлен заказчику!');
                    // Здесь будет логика отправки отклика
                }
            });
        }
    });
    
    // Обработчики для кнопок "Завершить"
    document.querySelectorAll('.btn-small.btn-success').forEach(btn => {
        if (btn.textContent.includes('Завершить')) {
            btn.addEventListener('click', function() {
                if (confirm('Отметить задание как выполненное? Заказчик получит уведомление.')) {
                    alert('Задание отмечено как выполненное. Ожидайте подтверждения заказчика.');
                    // Здесь будет логика завершения задания
                }
            });
        }
    });
    
   
    // Профиль
    document.querySelector('.user-profile')?.addEventListener('click', () => {
        window.location.href = 'settings-executor.html';
    });
});

// Функция для отметки задания как выполненного
function markAsDone(taskId) {
    if (confirm('Отправить задание на проверку заказчику?')) {
        alert(`Задание #${taskId} отправлено на проверку. Статус: "На проверке"`);
        // Здесь будет логика изменения статуса
    }
}

// Функция для отклика на задание
function respondToTask(taskId, price) {
    const userPrice = prompt('Укажите вашу цену (или оставьте бюджет заказчика):', price);
    if (userPrice) {
        alert(`Отклик на задание #${taskId} отправлен! Ваша цена: ${userPrice} ₽`);
    }
}

// Функция для просмотра деталей задания
function viewTaskDetails(taskId) {
    window.location.href = `task-detail.html?id=${taskId}`;
}