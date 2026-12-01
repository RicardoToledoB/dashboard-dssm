# Integración CGI-SSM PAC R01 en RRFF-SSM (Java 17)

## Qué se integró

- Una sola aplicación Spring Boot (cl.dssm.rrff.RrffApplication); el PAC no crea un servidor ni autenticador JWT independiente.
- `cl.dssm.cgi.pac`: 12 entidades JPA, repositorios, importador Apache POI, consultas, controlador REST y manejador de errores acotado a PAC.
- `pom.xml`: añade Apache POI 5.4.1 manteniendo Spring Boot 3.5.16, Java 17, Springdoc 2.10.1.
- `V5__cgi_pac_schema.sql`, `V6__cgi_pac_read_model.sql`: nuevas migraciones; **V1–V4 no modificadas**.
- API: `/api/v1/pac/**` usando el emisor institucional HS256 y el login `/api/v1/auth/login` ya disponible.
- **Seguridad conservadora:** solo usuarios JWT con `ROLE_ADMIN` pueden leer PAC R01. Para importaciones, además se exige `app.features.pac-imports-enabled=true`. No asignar permisos por establecimiento sin implementar restricciones a nivel servidor.
- Conserva `app.features.writes-enabled=false` para los demás módulos RRFF: habilitar importación PAC NO habilita escrituras generales.
- Resumen, comparaciones y exportación siguen los contratos de Patricio. Respuestas de listas y montos conservan los nombres `snake_case`; consultar `docs/PAC_CGI_R01/API.md`.

## Cómo integrarlo en el Mac existente sin perder configuración

1. Realizar copia de seguridad de la carpeta local que ya corre correctamente.
2. Sustituir los archivos de código del proyecto por los de este ZIP **sin reemplazar tu `src/main/resources/application.properties` privado**. Ese archivo se excluyó deliberadamente del ZIP.
3. En el `application.properties` existente agregar, en pruebas locales:

   ```properties
   app.features.pac-imports-enabled=false
   spring.servlet.multipart.max-file-size=20MB
   spring.servlet.multipart.max-request-size=21MB
   ```

4. Ejecutar `mvn clean verify` y `mvn spring-boot:run` en el Mac, con MySQL local y `rrff_ssm`. Flyway debe mostrar las migraciones V5 y V6; **tomar respaldo de la base antes de ejecutarlas por primera vez**. No ejecutar sobre producción.
5. Validar `/actuator/health`, `/swagger-ui/index.html`, y login `/api/v1/auth/login`. Obtener token del usuario administrador. Las consultas PAC están protegidas (401 sin JWT; 403 sin ROLE_ADMIN).
6. Tras backup y pruebas locales, habilitar temporalmente `app.features.pac-imports-enabled=true` **solo en el Mac** y reiniciar. Importar el XLSX recibido por Patricio con `POST /api/v1/pac/importaciones` (form-data `file`). Importar una sola vez: la huella SHA-256 repetida devuelve HTTP 409.
7. Consultar `GET /api/v1/pac/planes`, resúmenes y comparaciones por año, conciliar con `docs/PAC_CGI_R01/referencia-excel.json`, y volver a `false` cuando concluya la prueba. No enviar `application.properties` al Git remoto.

## Datos y conciliación

Archivo de referencia aportado: `PAC Actualizado(1).xlsx`. Huella SHA-256 confirmada: `db778864ccc61c16d057f06c00d886ac5f707d78cc68a6c323df5d237509e2bf`.

Expectativas R01: 2026=4659, 2027=4656, 2028=4638, 2029=4632, 2030=4628 líneas; total 23213. La carga crea 12 meses por línea (278556 registros). No se ha ejecutado aquí el importador Java contra MySQL, por lo que **los conteos son metas de aceptación, no resultados certificados**.

## Límites pendientes

- No se ha ejecutado compilación Maven ni MySQL de este paquete en este entorno de generación. Ejecutarlos en Mac antes de Git.
- No hay permisos por ámbito / establecimiento; solo administrador global. Necesita matriz formal de autorización y restricciones en SQL antes de abrir a otras jefaturas.
- No incluye publicación, aprobaciones ni edición de versiones. Todas quedan `IMPORTADO_PENDIENTE`.
- No incluye datos ficticios ni el Excel real en el ZIP / Git.
- Revisar diferencias de reglas de conciliación, fórmulas con valores caché y rendimiento de inserción de >278000 meses. Mantener backup y no ejecutar importación en BD de producción hasta validación.
- Credenciales del antiguo paquete RRFF estuvieron expuestas previamente; rotarlas antes de producción.
