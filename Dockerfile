FROM gradle:8.12.1-jdk17

WORKDIR /opt/app

COPY ./build/libs/dance-academy-0.0.1-SNAPSHOT.jar ./

ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar dance-academy-0.0.1-SNAPSHOT.jar"]
