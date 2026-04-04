// login/api/client.js - Единый API клиент
const API_BASE = {
    AUTH: '',
    TASKS: ''
};

// Управление токеном
const Storage = {
    getToken: () => localStorage.getItem('access_token'),
    setToken: (token) => localStorage.setItem('access_token', token),
    removeToken: () => localStorage.removeItem('access_token'),
    getUser: () => JSON.parse(localStorage.getItem('user') || '{}'),
    setUser: (user) => localStorage.setItem('user', JSON.stringify(user)),
    clear: () => {
        localStorage.removeItem('access_token');
        localStorage.removeItem('user');
    }
};

// Базовый запрос
async function request(url, options = {}) {
    const token = Storage.getToken();
    const headers = {
        'Content-Type': 'application/json',
        ...options.headers
    };
    if (token) headers['Authorization'] = `Bearer ${token}`;

    try {
        const response = await fetch(url, { ...options, headers });
        
        if (response.status === 401) {
            Storage.clear();
            window.location.href = '../login/login.html';
            throw new Error('Сессия истекла');
        }

        if (response.status === 204) return [];

        const text = await response.text();
        let data;
        try { data = text ? JSON.parse(text) : {}; } catch(e) { data = text; }
        if (!response.ok) throw new Error((data && data.message) || data || `Ошибка ${response.status}`);
        return data || {};
    } catch (error) {
        console.error('API error:', error);
        throw error;
    }
}

// ============= АУТЕНТИФИКАЦИЯ =============
const auth = {
    register: (data) => request(`${API_BASE.AUTH}/authentification/register`, {
        method: 'POST',
        body: JSON.stringify(data)
    }),
    
    login: async (credentials) => {
        const data = await request(`${API_BASE.AUTH}/authentification/login`, {
            method: 'POST',
            body: JSON.stringify(credentials)
        });
        
        if (data.token) {
            Storage.setToken(data.token);
            try {
                const profile = await users.getMyProfileDetails();
                const role = profile.role?.authority || profile.role;
                Storage.setUser({ ...profile, role });
                data.role = role;
            } catch(e) {
                console.log('Could not get profile');
            }
        }
        return data;
    },
    
    logout: () => Storage.clear(),
    
    sendConfirmEmail: () => request(`${API_BASE.AUTH}/authentification/sendConfirmEmail`, { method: 'POST' }),
    
    confirmEmail: (code) => request(`${API_BASE.AUTH}/authentification/confirmUserEmail`, {
        method: 'PUT',
        body: JSON.stringify(code)
    })
};

// ============= ПОЛЬЗОВАТЕЛИ =============
const users = {
    getMyProfileDetails: () => request(`${API_BASE.AUTH}/users/getMyProfileDetails`),
    getMyProfileInfo: () => request(`${API_BASE.AUTH}/users/getMyProfileInfoIfConfirmed`),
    getUserByLogin: (login) => request(`${API_BASE.AUTH}/users/getUserByLogin?login=${encodeURIComponent(login)}`),
    getLoginById: (id) => request(`${API_BASE.AUTH}/users/getLoginById?id=${id}`),
    getUserEmailById: (id) => request(`${API_BASE.AUTH}/users/getUserEmailByUserId?id=${id}`),
    getAllCustomers: () => request(`${API_BASE.AUTH}/users/getAllCustomers`),
    getAllContractors: () => request(`${API_BASE.AUTH}/users/getAllContractors`),
    
    getCustomerInfo: () => request(`${API_BASE.AUTH}/authentification/customer`),
    getContractorInfo: () => request(`${API_BASE.AUTH}/authentification/contractor`),
    getAdminInfo: () => request(`${API_BASE.AUTH}/authentification/admin`),
    
    editLogin: (newLogin) => request(`${API_BASE.AUTH}/users/editUserLogin`, {
        method: 'PUT',
        body: JSON.stringify(newLogin)
    }),
    editEmail: (newEmail) => request(`${API_BASE.AUTH}/users/editUserEmail`, {
        method: 'PUT',
        body: JSON.stringify(newEmail)
    }),
    editPassword: (newPassword) => request(`${API_BASE.AUTH}/users/editUserPassword`, {
        method: 'PUT',
        body: JSON.stringify(newPassword)
    }),
    editDescription: (desc) => request(`${API_BASE.AUTH}/users/editUserProfileDescription`, {
        method: 'PUT',
        body: JSON.stringify(desc)
    }),
    
    block: (login) => request(`${API_BASE.AUTH}/users/blockUser?login=${encodeURIComponent(login)}`, {
        method: 'PUT',
        body: JSON.stringify('')
    }),
    unblock: (login) => request(`${API_BASE.AUTH}/users/unblockUser?login=${encodeURIComponent(login)}`, {
        method: 'PUT',
        body: JSON.stringify('')
    })
};

// ============= ЗАДАНИЯ =============
const tasks = {
    getAllActual: () => request(`${API_BASE.TASKS}/tasks/getAllActualTasks`),
    getMyActual: () => request(`${API_BASE.TASKS}/tasks/getAllActualCustomersTasks`),
    getMyClosed: () => request(`${API_BASE.TASKS}/tasks/getAllClosedCustomersTasks`),
    create: (data) => request(`${API_BASE.TASKS}/tasks/addTask`, {
        method: 'POST',
        body: JSON.stringify(data)
    }),
    edit: (taskId, data) => request(`${API_BASE.TASKS}/tasks/editTask?taskId=${taskId}`, {
        method: 'PUT',
        body: JSON.stringify(data)
    }),
    close: (taskId) => request(`${API_BASE.TASKS}/tasks/closeTask?taskId=${taskId}`, { method: 'PUT' }),
    block: (taskId) => request(`${API_BASE.TASKS}/tasks/blockTask?taskId=${taskId}`, { method: 'POST' }),
    
    addResponse: (data) => request(`${API_BASE.TASKS}/responses/addResponseToTask`, {
        method: 'POST',
        body: JSON.stringify(data)
    }),
    getResponsesToTask: (taskId) => request(`${API_BASE.TASKS}/responses/getAllResponsesToTask?taskId=${taskId}`),
    getAllMyResponses: () => request(`${API_BASE.TASKS}/responses/getAllResponsesToAllCustomersTasks`),
    getMyResponses: () => request(`${API_BASE.TASKS}/responses/getAllContractorsTasksResponses`),
    markResponseDone: (responseId) => request(`${API_BASE.TASKS}/responses/markTaskResponseAsDone?responseId=${responseId}`, { method: 'PUT' }),
    
    addAppeal: (data) => request(`${API_BASE.TASKS}/appeals/addAppeal`, {
        method: 'POST',
        body: JSON.stringify(data)
    }),
    getMyAppeals: () => request(`${API_BASE.TASKS}/appeals/getMyActualAppeals`),
    getAllAppeals: () => request(`${API_BASE.TASKS}/appeals/getAllActualAppeals`),
    closeAppeal: (appealId) => request(`${API_BASE.TASKS}/appeals/closeAppeal?appealId=${appealId}`, { method: 'POST' })
};

window.API = { auth, users, tasks, Storage };