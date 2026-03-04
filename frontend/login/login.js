document.addEventListener('DOMContentLoaded', () => {
    const loginForm = document.getElementById('loginForm');
    
    // Обработка отправки формы
    loginForm.addEventListener('submit', (e) => {
        e.preventDefault();
        
        const login = document.getElementById('login').value;
        const password = document.getElementById('password').value;
        const notRobot = document.getElementById('not-robot').checked;
        
        // Проверка капчи
        if (!notRobot) {
            alert('Пожалуйста, подтвердите, что вы не робот');
            return;
        }
        
        // Простая валидация
        if (!login || !password) {
            alert('Пожалуйста, заполните все поля');
            return;
        }
        
        // Имитация входа (в реальном проекте здесь будет запрос к серверу)
        if (login === 'admin@test.com' && password === '123456') {
            alert('Успешный вход! Перенаправление в панель администратора...');
            window.location.href = 'admin-dashboard.html'; // замените на реальную страницу
        } else if (login === 'executor@test.com' && password === '123456') {
            alert('Успешный вход! Перенаправление в кабинет исполнителя...');
            window.location.href = 'executor-dashboard.html'; // замените на реальную страницу
        } else if (login === 'customer@test.com' && password === '123456') {
            alert('Успешный вход! Перенаправление в кабинет заказчика...');
            window.location.href = 'customer-dashboard.html'; // замените на реальную страницу
        } else {
            alert('Неверный логин или пароль');
        }
    });
    
    // Кнопка регистрации
    document.getElementById('registerBtn').addEventListener('click', () => {
        alert('Переход на страницу регистрации - будет добавлено позже');
        // window.location.href = 'register.html';
    });
    
    // Быстрый вход по ролям
    document.querySelectorAll('.role-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            const role = btn.dataset.role;
            
            // Автоматическое заполнение формы для демо
            if (role === 'customer') {
                document.getElementById('login').value = 'customer@test.com';
                document.getElementById('password').value = '123456';
            } else if (role === 'executor') {
                document.getElementById('login').value = 'executor@test.com';
                document.getElementById('password').value = '123456';
            } else if (role === 'admin') {
                document.getElementById('login').value = 'admin@test.com';
                document.getElementById('password').value = '123456';
            }
            
            document.getElementById('not-robot').checked = true;
            
            // Подсветка выбранной роли
            document.querySelectorAll('.role-btn').forEach(b => b.style.background = 'white');
            btn.style.background = '#e0e7ff';
        });
    });
    
    // Обработка нажатия на "Забыли пароль?"
    document.querySelector('.forgot-password a').addEventListener('click', (e) => {
        e.preventDefault();
        alert('Функция восстановления пароля будет доступна позже');
    });
});