# Image du back MenuSwipe, en deux étapes :
#  1. compilation du jar avec le JDK et le wrapper Gradle du projet ;
#  2. exécution sur un simple JRE, sans les sources ni Gradle (image plus légère).

FROM eclipse-temurin:21-jdk AS compilation
WORKDIR /projet
# le wrapper d'abord : les dépendances Gradle restent en cache tant qu'il ne change pas
COPY gradlew settings.gradle build.gradle gradle.properties ./
COPY gradle gradle
# un gradlew enregistré avec des fins de ligne Windows ne s'exécute pas sous Linux
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew && ./gradlew --no-daemon dependencies > /dev/null
COPY src src
# les tests tournent dans la CI ; ici on ne fait que construire le jar
RUN ./gradlew --no-daemon bootJar -x test

FROM eclipse-temurin:21-jre
WORKDIR /app
# ne pas tourner en root dans le conteneur
RUN useradd --system menuswipe
USER menuswipe
COPY --from=compilation /projet/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
