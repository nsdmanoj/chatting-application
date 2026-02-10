FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY . .

RUN javac -d out src/chatting/application/*.java \
    && cp -r src/icons out/icons

EXPOSE 6001

CMD ["java", "-cp", "out", "chatting.application.Server"]
