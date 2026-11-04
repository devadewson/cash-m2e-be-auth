FROM openjdk:17-jdk-alpine
COPY target/Authentication-*.jar app.jar
ENV TZ="Asia/Jakarta"
EXPOSE 9014
CMD ["java", "-Xms256m", "-Xmx1024m", "-jar", "app.jar"]