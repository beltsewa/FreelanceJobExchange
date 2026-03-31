docker rmi tasks-service
docker rmi user-service

cd "B:\freelance job exchange\users_management_service"
mvn package
docker build --tag backend-services .

cd "B:\freelance job exchange\tasks_and_responses_management"
mvn package
docker build --tag backend-services .

#cd "B:\freelance job exchange\"
#docker-compose up 