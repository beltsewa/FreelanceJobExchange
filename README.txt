Как развернуть docker?
1) командная строка от имени администратора
2) cd <директория с папками сервисов>
3) docker rmi tasks-service
4) docker rmi user-service
3) docker build --tag backend-services ./users_management_service
4) docker build --tag backend-services ./tasks_and_responses_management
5) docker-compose up