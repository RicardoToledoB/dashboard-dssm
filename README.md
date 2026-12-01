# RRFF-SSM — Backend completo para Ubuntu y Java 17

**Un solo proyecto Maven**, sin instaladores, sin Docker ni cambios de Java.

Incluye Spring Boot 3.5.16, REST, JWT, Swagger UI, JPA, Flyway V1–V4, MySQL y el módulo 7.2 Carta Gantt con los datos R04.

## Inicio rápido (base `rrff_ssm` ya creada)

1. Descomprime este ZIP **en `/home/ricardo/`**, NO bajo `/var/www/html/`, porque lleva una configuración de prueba con credenciales.
2. Abre una terminal en el directorio `rrff-ssm-backend`:

```bash
cd /home/ricardo/rrff-ssm-backend
mvn clean verify
mvn spring-boot:run
```

3. Desde el mismo servidor, abre `http://127.0.0.1:8097/actuator/health` y `http://127.0.0.1:8097/swagger-ui/index.html`.

La conexión ya apunta a MySQL local `rrff_ssm` usando el usuario `rrff_app` y la misma clave empleada en el script SQL del paquete anterior. **No necesitas volver a crear la base ni editar el `pom.xml` o `application.properties`.**

### Archivos importantes

- `pom.xml`: Java 17 y dependencias completas.
- `src/main/resources/application.properties`: configuración para instalación de prueba (privada).
- `src/main/resources/db/migration/`: cuatro migraciones Flyway automáticas.
- `src/main/resources/static/docs/`: contrato R05 de referencia.
- `ACCESO_INICIAL.txt`: usuario y contraseña iniciales del backend. No publicar ni incorporar a Git.
- `docs/`: detalles API, límites funcionales y pruebas de Gantt.
- `postman/`: colecciones de prueba.

### Precauciones

- Configurado para escuchar solamente en `127.0.0.1:8097`. No está publicado mediante Apache ni configurado como servicio `systemd`.
- La contraseña de MySQL fue incluida anteriormente en un repositorio público. **Debe cambiarse antes de exponer el servicio a la red**. Este paquete sigue esa contraseña provisional exclusivamente para evitar tareas adicionales en esta instalación de prueba.
- No subas este ZIP completo a GitHub ni ubiques el código fuente dentro del DocumentRoot de Apache: contiene secretos de instalación.
- La escritura institucional del módulo 7.2 continúa deshabilitada por configuración; los usuarios provisionales R04 no son cuentas activas.
- El arranque y la carga en **tu Ubuntu** deben comprobarse allí; la estructura del ZIP no sustituye esa prueba.


## Modulo CGI-SSM PAC R01 integrado
Consultar `docs/PAC_CGI_R01/INTEGRACION_RRFF.md`. Los permisos PAC son solo ROLE_ADMIN; la importacion esta apagada por defecto.
# dashboard-dssm
