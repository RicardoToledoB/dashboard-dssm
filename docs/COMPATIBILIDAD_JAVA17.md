# Java 17 — compatibilidad de la entrega

El POM se entrega fijado en `<java.version>17</java.version>`.
Spring Boot 3.5.16, JPA, Spring Security, JWT HS256 y Flyway siguen incluidos.
Los archivos Java se revisaron para no utilizar APIs exclusivas de Java 21.

**No ejecutar `sed`, no instalar una JVM nueva y no cambiar `update-alternatives`.**
La compilacion definitiva con Java 17 y Maven 3.6.3 es una prueba que debe hacerse
sobre Ubuntu con `mvn clean verify`, porque no se dispuso de Maven en el ambiente de empaquetado.

La configuracion privada esta en `$HOME/.config/rrff-ssm/application.properties`.
El arranque se realiza con `./arrancar_rrff.sh`.
