document.addEventListener('DOMContentLoaded', () => {
    let myTasks = [
        { id: 1, title: "Разработка сайта-визитки", category: "Сайты", budget: 15000, deadline: "25.04.2026", customer: "Анна С.", status: "in-progress", progress: 60 },
        { id: 2, title: "Написание статей для блога", category: "Тексты", budget: 8000, deadline: "20.04.2026", customer: "Михаил Д.", status: "review", progress: 100 }
    ];
    
    let completedTasks = [
        { id: 3, title: "Настройка рекламы", category: "Маркетинг", budget: 10000, completedDate: "10.03