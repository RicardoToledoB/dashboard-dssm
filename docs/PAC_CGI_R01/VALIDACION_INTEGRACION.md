# Validación de integración RRFF + CGI-SSM PAC R01

Fecha: 27/11/2026

## Comprobaciones realizadas sobre archivos

- SHA-256 del XLSX adjunto coincide exactamente con `docs/PAC_CGI_R01/referencia-excel.json`.
- Se inspeccionaron los datos de `PAC Actualizado(1).xlsx`: hojas anuales 2026–2030; hojas no utilizadas TD, Hoja2, TIC ACTUALIZADA. El conteo independiente de filas con columnas A y F informadas es 4659, 4656, 4638, 4632 y 4628 respectivamente, total 23213.
- Mantiene los cuatro SQL existentes V1–V4 **idénticos byte por byte**. Agrega V5 (12 tablas) y V6 (2 vistas) del módulo PAC.
- Los 12 modelos PAC, 12 repositorios y 15 mappings REST originales se conservaron; se adaptó autenticación a `ROLE_ADMIN` del JWT real y se integraron component scan, entity scan y repository scan.
- Se quitó el `@SpringBootApplication` y el `SecurityFilterChain` independientes de Patricio; se mantiene la autenticación original RRFF mediante `/api/v1/auth/login`.
- La importación requiere `ROLE_ADMIN` y `app.features.pac-imports-enabled=true`, que queda deshabilitada por defecto. La bandera `app.features.writes-enabled` del resto de RRFF no se modifica.
- Se añadió `poi-ooxml` 5.4.1 y se mantiene Java 17, Boot 3.5.16, Springdoc 2.10.1.
- 88 archivos Java (incluyendo tests) analizados sintácticamente mediante `JavacTask.parse()` con `--release 17`: 0 errores de sintaxis.
- `pom.xml` parseado como XML; documentos JSON parseados; el ZIP excluye application.properties real, ACCESO_INICIAL.txt, script de base con password y Excel original.

## NO se ha comprobado todavía

- No hay Maven / MySQL disponible en el entorno de integración; `mvn clean verify` y prueba real JDBC/Hibernate/Flyway se deben ejecutar en el Mac antes de publicar a Git.
- La carga efectiva de las 23213 líneas y 278556 registros mensuales **no se ha ejecutado** aquí; esos son valores de aceptación basados en el Excel.
- La conciliación de montos agregados, rendimiento, importación repetida, tolerancias de redondeo y respuestas HTTP con JWT real aún requieren las pruebas del Mac.
- Patricio no suministró reglas autorizadas de acceso por establecimiento/programa; el módulo se dejó solo para `ROLE_ADMIN`. No extender a perfiles parciales sin filtros de seguridad de servidor.
- R01 no implementa flujos de publicación, aprobación o edición de versiones; conserva estado `IMPORTADO_PENDIENTE`.

## Criterio de aprobación antes del `git push`

1. `mvn clean verify` -> BUILD SUCCESS.
2. `mvn spring-boot:run` -> Flyway valida y aplica V5/V6, Hibernate inicializa, `/actuator/health` UP.
3. Swagger incluye `/api/v1/pac/**` junto a `/api/v1/rrff/**` y `/api/v1/auth/login`.
4. 401 sin token, 403 rol no ADMIN, 403 importación si flag apagada; activar bandera local para carga con JWT ADMIN.
5. Importar XLSX una vez: se crean cinco versiones y conteos 2026=4659, 2027=4656, 2028=4638, 2029=4632, 2030=4628; 278556 meses. Mismo archivo repetido: 409 sin duplicar.
6. Validar montos, indicadores, auditoría, estados y conservación de original contra el JSON de referencia y el Excel.
7. Cambiar bandera de importación nuevamente a false antes de subir a servidor. Excluir credenciales del Git.
