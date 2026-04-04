const AUTH_API_URL = '';

async function apiRequest(url, options = {}) {
    const token = localStorage.getItem('access_token');
    
    const headers = {
        'Content-Type': 'application/json',
        'Accept': 'application/json',
        ...options.headers
    };
    
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }
    
    try {
        const response = await fetch(url, {
            ...options,
            headers
        });
        
        if (response.status === 401) {
            localStorage.clear();
            window.location.href = '../login/login.html';
            throw new Error('Сессия истекла');
        }
        
        let data;
        const contentType = response.headers.get('content-type');
        if (contentType && contentType.includes('application/json')) {
            data = await response.json();
        } else {
            data = await response.text();
        }
        
        if (!response.ok) {
            throw new Error(data.message || data.error || `Ошибка ${response.status}`);
        }
        
        return data;
        
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

// ============= АУТЕНТИФИКАЦИЯ =============

// Регистрация
async function register(userData) {
    return apiRequest(`${AUTH_API_URL}/authentification/register`, {
        method: 'POST',
        body: JSON.stringify({
            login: userData.login,
            email: userData.email,
            password: userData.password,
            role: userData.role
        })
    });
}

// Вход
async function login(credentials) {
    const response = await apiRequest(`${AUTH_API_URL}/authentification/login`, {
        method: 'POST',
        body: JSON.stringify({
            login: credentials.login,
            password: credentials.password
        })
    });
    
    if (response.token) {
        localStorage.setItem('access_token', response.token);
        
        // Получаем детали пользователя
        try {
            const userDetails = await getMyProfileDetails();
            let role = userDetails.role?.authority || userDetails.role;
            localStorage.setItem('user', JSON.stringify({
                id: userDetails.id,
                login: userDetails.login,
                email: userDetails.email,
                role: role,
                profileDescription: userDetails.profileDescription
            }));
            response.role = role;
        } catch(e) {
            console.log('Could not get profile details');
        }
    }
    
    return response;
}

// Отправить код подтверждения
async function sendConfirmEmail() {
    return apiRequest(`${AUTH_API_URL}/authentification/sendConfirmEmail`, {
        method: 'POST'
    });
}

// Подтвердить email
async function confirmUserEmail(code) {
    return apiRequest(`${AUTH_API_URL}/authentification/confirmUserEmail`, {
        method: 'PUT',
        body: JSON.stringify(code)
    });
}

// ============= ПОЛУЧЕНИЕ ИНФОРМАЦИИ =============

// Получить детали профиля текущего пользователя
async function getMyProfileDetails() {
    return apiRequest(`${AUTH_API_URL}/users/getMyProfileDetails`);
}

// Получить информацию о пользователе (если подтвержден)
async function getMyProfileInfoIfConfirmed() {
    return apiRequest(`${AUTH_API_URL}/users/getMyProfileInfoIfConfirmed`);
}

// Получить пользователя по логину
async function getUserByLogin(login) {
    return apiRequest(`${AUTH_API_URL}/users/getUserByLogin?login=${encodeURIComponent(login)}`);
}

// Получить логин по ID
async function getLoginById(userId) {
    return apiRequest(`${AUTH_API_URL}/users/getLoginById?id=${userId}`);
}

// Получить email по ID пользователя
async function getUserEmailByUserId(userId) {
    return apiRequest(`${AUTH_API_URL}/users/getUserEmailByUserId?id=${userId}`);
}

// Получить всех заказчиков (только админ)
async function getAllCustomers() {
    return apiRequest(`${AUTH_API_URL}/users/getAllCustomers`);
}

// Получить всех исполнителей (только админ)
async function getAllContractors() {
    return apiRequest(`${AUTH_API_URL}/users/getAllContractors`);
}

// ============= ИНФОРМАЦИЯ ПО РОЛЯМ =============

// Получить информацию о заказчике
async function getCustomerInfo() {
    return apiRequest(`${AUTH_API_URL}/authentification/customer`);
}

// Получить информацию об исполнителе
async function getContractorInfo() {
    return apiRequest(`${AUTH_API_URL}/authentification/contractor`);
}

// Получить информацию об администраторе
async function getAdminInfo() {
    return apiRequest(`${AUTH_API_URL}/authentification/admin`);
}

// ============= РЕДАКТИРОВАНИЕ ПРОФИЛЯ =============

// Изменить логин
async function editUserLogin(newLogin) {
    const response = await apiRequest(`${AUTH_API_URL}/users/editUserLogin`, {
        method: 'PUT',
        body: JSON.stringify(newLogin)
    });
    
    const user = JSON.parse(localStorage.getItem('user') || '{}');
    if (user) {
        user.login = newLogin;
        localStorage.setItem('user', JSON.stringify(user));
    }
    
    return response;
}

// Изменить email
async function editUserEmail(newEmail) {
    const response = await apiRequest(`${AUTH_API_URL}/users/editUserEmail`, {
        method: 'PUT',
        body: JSON.stringify(newEmail)
    });
    
    const user = JSON.parse(localStorage.getItem('user') || '{}');
    if (user) {
        user.email = newEmail;
        localStorage.setItem('user', JSON.stringify(user));
    }
    
    return response;
}

// Изменить пароль
async function editUserPassword(newPassword) {
    return apiRequest(`${AUTH_API_URL}/users/editUserPassword`, {
        method: 'PUT',
        body: JSON.stringify(newPassword)
    });
}

// Изменить описание профиля
async function editUserProfileDescription(description) {
    const response = await apiRequest(`${AUTH_API_URL}/users/editUserProfileDescription`, {
        method: 'PUT',
        body: JSON.stringify(description)
    });
    
    const user = JSON.parse(localStorage.getItem('user') || '{}');
    if (user) {
        user.profileDescription = description;
        localStorage.setItem('user', JSON.stringify(user));
    }
    
    return response;
}

// ============= АДМИНИСТРИРОВАНИЕ =============

// Блокировка пользователя (админ)
async function blockUser(login) {
    return apiRequest(`${AUTH_API_URL}/users/blockUser?login=${encodeURIComponent(login)}`, {
        method: 'PUT',
        body: JSON.stringify('')
    });
}

// Разблокировка пользователя (админ)
async function unblockUser(login) {
    return apiRequest(`${AUTH_API_URL}/users/unblockUser?login=${encodeURIComponent(login)}`, {
        method: 'PUT',
        body: JSON.stringify('')
    });
}

// Выход
async function logout() {
    localStorage.clear();
    window.location.href = '../login/login.html';
}

// Получить текущего пользователя из кэша
function getCurrentUser() {
    return JSON.parse(localStorage.getItem('user') || '{}');
}

window.AuthAPI = {
    // Аутентификация
    register,
    login,
    logout,
    sendConfirmEmail,
    confirmUserEmail,
    
    // Получение информации
    getMyProfileDetails,
    getMyProfileInfoIfConfirmed,
    getUserByLogin,
    getLoginById,
    getUserEmailByUserId,
    getAllCustomers,
    getAllContractors,
    
    // Информация по ролям
    getCustomerInfo,
    getContractorInfo,
    getAdminInfo,
    
    // Редактирование профиля
    editUserLogin,
    editUserEmail,
    editUserPassword,
    editUserProfileDescription,
    
    // Администрирование
    blockUser,
    unblockUser,
    
    // Текущий пользователь
    getCurrentUser
};