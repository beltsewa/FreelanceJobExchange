const API_CONFIG = {
    AUTH_SERVICE: '',
    TASKS_SERVICE: ''
};

// Управление токеном
function getToken() {
    return localStorage.getItem('access_token');
}

function setToken(token) {
    localStorage.setItem('access_token', token);
}

function removeToken() {
    localStorage.removeItem('access_token');
    localStorage.removeItem('user');
}

function getUser() {
    const userStr = localStorage.getItem('user');
    return userStr ? JSON.parse(userStr) : null;
}

function setUser(user) {
    localStorage.setItem('user', JSON.stringify(user));
}

window.API_CONFIG = API_CONFIG;
window.AuthStorage = {
    getToken,
    setToken,
    removeToken,
    getUser,
    setUser
};