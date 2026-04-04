// api/tasks-api.js
const TASKS_API_URL = '';

// Базовый fetch с авторизацией
async function tasksApiRequest(url, options = {}) {
    const token = AuthStorage.getToken();
    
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
            AuthStorage.removeToken();
            if (!window.location.pathname.includes('login')) {
                window.location.href = '../login/login.html';
            }
            throw new Error('Сессия истекла');
        }

        if (response.status === 204) return [];

        let data;
        const contentType = response.headers.get('content-type');
        const text = await response.text();

        if (text && contentType && contentType.includes('application/json')) {
            try { data = JSON.parse(text); } catch(e) { data = text; }
        } else {
            data = text;
        }

        if (!response.ok) {
            throw new Error((data && data.message) || (data && data.error) || data || `Ошибка ${response.status}`);
        }

        return data || {};
        
    } catch (error) {
        console.error('Tasks API Error:', error);
        throw error;
    }
}

// ============= ЗАДАНИЯ (TASKS) =============

// Получение всех актуальных задач (для всех пользователей)
// GET /tasks/getAllActualTasks
async function getAllActualTasks() {
    return tasksApiRequest(`${TASKS_API_URL}/tasks/getAllActualTasks`);
}

// Получение всех актуальных задач заказчика (только для CUSTOMER)
// GET /tasks/getAllActualCustomersTasks
async function getMyActualTasks() {
    return tasksApiRequest(`${TASKS_API_URL}/tasks/getAllActualCustomersTasks`);
}

// Получение всех закрытых задач заказчика (только для CUSTOMER)
// GET /tasks/getAllClosedCustomersTasks
async function getMyClosedTasks() {
    return tasksApiRequest(`${TASKS_API_URL}/tasks/getAllClosedCustomersTasks`);
}

// Создание задачи (только для CUSTOMER)
// POST /tasks/addTask
async function createTask(taskData) {
    // taskData: { name, description, cost }
    return tasksApiRequest(`${TASKS_API_URL}/tasks/addTask`, {
        method: 'POST',
        body: JSON.stringify(taskData)
    });
}

// Изменение задачи (только для CUSTOMER)
// PUT /tasks/editTask?taskId={id}
async function editTask(taskId, taskData) {
    return tasksApiRequest(`${TASKS_API_URL}/tasks/editTask?taskId=${taskId}`, {
        method: 'PUT',
        body: JSON.stringify(taskData)
    });
}

// Закрыть задачу (только для CUSTOMER)
// PUT /tasks/closeTask?taskId={id}
async function closeTask(taskId) {
    return tasksApiRequest(`${TASKS_API_URL}/tasks/closeTask?taskId=${taskId}`, {
        method: 'PUT'
    });
}

// Возобновление закрытой задачи (только для CUSTOMER)
// PUT /tasks/resumeTask?taskId={id}
async function resumeTask(taskId) {
    return tasksApiRequest(`${TASKS_API_URL}/tasks/resumeTask?taskId=${taskId}`, {
        method: 'PUT'
    });
}

// Блокировка задачи (только для ADMIN)
// POST /tasks/blockTask?taskId={id}
async function blockTask(taskId) {
    return tasksApiRequest(`${TASKS_API_URL}/tasks/blockTask?taskId=${taskId}`, {
        method: 'POST'
    });
}

// ============= ОТКЛИКИ (RESPONSES) =============

// Создание отклика на задачу (только для CONTRACTOR)
// POST /responses/addResponseToTask
async function addResponseToTask(responseData) {
    // responseData: { taskId, comment }
    return tasksApiRequest(`${TASKS_API_URL}/responses/addResponseToTask`, {
        method: 'POST',
        body: JSON.stringify(responseData)
    });
}

// Получение всех откликов на задачу (только для CUSTOMER)
// GET /responses/getAllResponsesToTask?taskId={id}
async function getResponsesToTask(taskId) {
    return tasksApiRequest(`${TASKS_API_URL}/responses/getAllResponsesToTask?taskId=${taskId}`);
}

// Получение всех откликов на все задачи заказчика (только для CUSTOMER)
// GET /responses/getAllResponsesToAllCustomersTasks
async function getAllMyResponses() {
    return tasksApiRequest(`${TASKS_API_URL}/responses/getAllResponsesToAllCustomersTasks`);
}

// Получение всех откликов исполнителя (только для CONTRACTOR)
// GET /responses/getAllContractorsTasksResponses
async function getMyResponses() {
    return tasksApiRequest(`${TASKS_API_URL}/responses/getAllContractorsTasksResponses`);
}

// Отметить отклик как выполненный (только для CUSTOMER)
// PUT /responses/markTaskResponseAsDone?responseId={id}
async function markResponseAsDone(responseId) {
    return tasksApiRequest(`${TASKS_API_URL}/responses/markTaskResponseAsDone?responseId=${responseId}`, {
        method: 'PUT'
    });
}

// Отмена отклика (только для CONTRACTOR)
// PUT /responses/cancelResponse?responseId={id}
async function cancelResponse(responseId) {
    return tasksApiRequest(`${TASKS_API_URL}/responses/cancelResponse?responseId=${responseId}`, {
        method: 'PUT'
    });
}

// ============= ОБРАЩЕНИЯ (APPEALS) =============

// Создание обращения (только для CUSTOMER или CONTRACTOR)
// POST /appeals/addAppeal
async function addAppeal(appealData) {
    // appealData: { theme, description }
    return tasksApiRequest(`${TASKS_API_URL}/appeals/addAppeal`, {
        method: 'POST',
        body: JSON.stringify(appealData)
    });
}

// Получение всех актуальных обращений пользователя (только для CUSTOMER или CONTRACTOR)
// GET /appeals/getMyActualAppeals
async function getMyActualAppeals() {
    return tasksApiRequest(`${TASKS_API_URL}/appeals/getMyActualAppeals`);
}

// Получение всех текущих обращений (только для ADMIN)
// GET /appeals/getAllActualAppeals
async function getAllActualAppeals() {
    return tasksApiRequest(`${TASKS_API_URL}/appeals/getAllActualAppeals`);
}

// Закрытие обращения без ответа (только для ADMIN)
// POST /appeals/closeAppeal?appealId={id}
async function closeAppeal(appealId) {
    return tasksApiRequest(`${TASKS_API_URL}/appeals/closeAppeal?appealId=${appealId}`, {
        method: 'POST'
    });
}

// Создание ответа на обращение (только для ADMIN)
// POST /responses/addResponseToAppeal
async function addResponseToAppeal(responseData) {
    // responseData: { appealId, comment }
    return tasksApiRequest(`${TASKS_API_URL}/responses/addResponseToAppeal`, {
        method: 'POST',
        body: JSON.stringify(responseData)
    });
}

// Пометить ответ на обращение как завершённый (только для ADMIN)
// PUT /responses/closeAppealResponse?responseId={id}
async function closeAppealResponse(responseId) {
    return tasksApiRequest(`${TASKS_API_URL}/responses/closeAppealResponse?responseId=${responseId}`, {
        method: 'PUT'
    });
}

// Получение всех обращений, сделанных пользователем (только для CONTRACTOR)
// GET /responses/getAllUsersAppealsResponses
async function getAllUsersAppealsResponses() {
    return tasksApiRequest(`${TASKS_API_URL}/responses/getAllUsersAppealsResponses`);
}

// ============= ЭКСПОРТ =============
window.TasksAPI = {
    // Задания
    getAllActualTasks,
    getMyActualTasks,
    getMyClosedTasks,
    createTask,
    editTask,
    closeTask,
    resumeTask,
    blockTask,
    
    // Отклики
    addResponseToTask,
    getResponsesToTask,
    getAllMyResponses,
    getMyResponses,
    markResponseAsDone,
    cancelResponse,
    
    // Обращения
    addAppeal,
    getMyActualAppeals,
    getAllActualAppeals,
    closeAppeal,
    addResponseToAppeal,
    closeAppealResponse,
    getAllUsersAppealsResponses
};