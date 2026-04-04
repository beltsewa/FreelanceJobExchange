document.addEventListener('DOMContentLoaded', () => {
    console.log('Login page loaded');
    
    const loginForm = document.getElementById('loginForm');
    
    // Проверка авторизации
    const user = localStorage.getItem('user');
    const token = localStorage.getItem('access_token');
    
    if (user && token) {
        try {
            const userData = JSON.parse(user);
            if (userData.role === 'ADMIN') {
                window.location.href = '../admin/admin-dashboard.html';
                return;
            } else if (userData.role === 'CONTRACTOR') {
                window.location.href = '../executor/executor-dashboard.html';
                return;
            } else if (userData.role === 'CUSTOMER') {
                window.location.href = '../customer/customer-dashboard.html';
                return;
            }
        } catch(e) {}
    }
    
    // Обработка входа
    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            
            const login = document.getElementById('login').value;
            const password = document.getElementById('password').value;
            const notRobot = document.getElementById('not-robot').checked;
            
            if (!notRobot) {
                alert('Пожалуйста, подтвердите, что вы не робот');
                return;
            }
            
            if (!login || !password) {
                alert('Пожалуйста, заполните все поля');
                return;
            }
            
            const submitBtn = loginForm.querySelector('button[type="submit"]');
            const originalText = submitBtn.textContent;
            submitBtn.textContent = 'Вход...';
            submitBtn.disabled = true;
            
            try {
                const response = await fetch('/authentification/login', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ login, password })
                });
                
                const data = await response.json();
                
                if (!data.token) {
                    throw new Error('Неверный логин или пароль');
                }
                
                let role = 'CUSTOMER';
                try {
                    const adminCheck = await fetch('/authentification/admin', {
                        headers: { 'Authorization': `Bearer ${data.token}` }
                    });
                    if (adminCheck.ok) role = 'ADMIN';
                    else {
                        const contractorCheck = await fetch('/authentification/contractor', {
                            headers: { 'Authorization': `Bearer ${data.token}` }
                        });
                        if (contractorCheck.ok) role = 'CONTRACTOR';
                    }
                } catch(e) {}
                
                localStorage.setItem('access_token', data.token);
                localStorage.setItem('user', JSON.stringify({ login, role }));

                // Загрузить полный профиль
                try {
                    const profileRes = await fetch('/users/getMyProfileDetails', {
                        headers: { 'Authorization': `Bearer ${data.token}` }
                    });
                    if (profileRes.ok) {
                        const profile = await profileRes.json();
                        localStorage.setItem('user', JSON.stringify({
                            id: profile.id,
                            login: profile.login,
                            email: profile.email,
                            role: role,
                            profileDescription: profile.profileDescription,
                            isConfirmed: profile.isConfirmed
                        }));
                    }
                } catch(e) { console.log('Profile load failed:', e); }

                if (role === 'ADMIN') {
                    window.location.href = '../admin/admin-dashboard.html';
                } else if (role === 'CONTRACTOR') {
                    window.location.href = '../executor/executor-dashboard.html';
                } else {
                    window.location.href = '../customer/customer-dashboard.html';
                }
                
            } catch (error) {
                alert('Ошибка входа: ' + error.message);
            } finally {
                submitBtn.textContent = originalText;
                submitBtn.disabled = false;
            }
        });
    }
    
    // Кнопка регистрации
    const registerBtn = document.getElementById('registerBtn');
    if (registerBtn) {
        registerBtn.onclick = () => {
            window.location.href = 'register.html';
        };
    }
    
    // ============= ВОССТАНОВЛЕНИЕ ПАРОЛЯ (РЕАЛЬНОЕ API) =============
    let forgotLink = document.querySelector('.forgot-password a');
    
    if (!forgotLink) {
        const allLinks = document.querySelectorAll('a');
        for (let link of allLinks) {
            if (link.textContent.includes('Забыли')) {
                forgotLink = link;
                break;
            }
        }
    }
    
    if (forgotLink) {
        console.log('Forgot password button found');
        
        forgotLink.onclick = async (e) => {
            e.preventDefault();
            
            const email = prompt('Введите email, указанный при регистрации:');
            
            if (!email) return;
            
            if (!email.includes('@')) {
                alert('Введите корректный email');
                return;
            }
            
            try {
                // Реальный запрос к API для отправки кода восстановления
                console.log('Sending forgot password request for:', email);
                
                const response = await fetch('/authentification/forgot-password', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ email: email })
                });
                
                console.log('Response status:', response.status);
                const data = await response.text();
                console.log('Response data:', data);
                
                if (response.ok) {
                    alert(`Код восстановления отправлен на почту ${email}\n\nПроверьте папку "Спам", если письмо не пришло.`);
                    
                    // Переходим на страницу сброса пароля
                    window.location.href = `reset-password.html?email=${encodeURIComponent(email)}`;
                } else {
                    throw new Error(data || 'Пользователь с таким email не найден');
                }
                
            } catch (error) {
                console.error('Forgot password error:', error);
                alert('Ошибка: ' + error.message + '\n\nЕсли вы не регистрировались, сначала зарегистрируйтесь.');
            }
        };
    }
});