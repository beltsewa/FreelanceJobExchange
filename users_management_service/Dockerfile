FROM niceos/openjdk25:25.0.0
MAINTAINER baeldung.com
#RUN mkdir /app
COPY target/users_management-0.0.1.jar docker_users_management-0.0.1.jar
#COPY out/artifacts/users_management_jar/users_management.jar docker_users_management-0.0.1.jar
#WORKDIR /app
#RUN jar cfm docker_users_management-0.0.1.jar MANIFEST.MF classes/
ENTRYPOINT ["java","-jar","docker_users_management-0.0.1.jar"]