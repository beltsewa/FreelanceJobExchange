$localPath = 'B:\freelance job exchange'

docker rmi tasks-service
docker rmi user-service

cd $localPath"\users_management_service"
docker build --tag backend-services .

cd $localPath"\tasks_and_responses_management"
docker build --tag backend-services .

cd $localPath
docker-compose up 