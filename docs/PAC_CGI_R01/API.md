# API PAC R01 — contrato propuesto implementado en fuentes
Prefijo candidato `/api/v1/pac`. No afirmar que estas rutas existen en el backend institucional hasta su despliegue. Autorización: A = scope `pac.admin`; L = `pac.read.all` o administrador. La restricción institucional por ámbito todavía no está implementada: no asignar scopes globales a usuarios de ámbito limitado.

| Método y ruta relativa | Scope | Respuesta |
|---|---|---|
| POST /importaciones | A | 201 {importId,sha256,status,years:[{planId,year,version,lines,issues}]} |
| GET /importaciones | A | Lista de importaciones con actor, fecha, huella y estado, sin BLOB |
| GET /importaciones/{id}/original | A | XLSX original íntegro |
| GET /planes | L | Lista de planes y versiones, id, year, version, status, import_id, file_name, sha256, imported_at |
| GET /planes/{id}/resumen | L | planId, lines, monthly_total, am_total, z_total, difference, issue_lines, technical_issue_lines, invalid_months, missing_am, financialSourceUnfiltered |
| GET /planes/{id}/mensual | L | [{month,amount,missing}] |
| GET /planes/{id}/detalles | L | {items,total,page,size}; campos originales y agregados de cada detalle |
| GET /planes/{id}/detalles/{detailId} | L | Detalle; months [{month,quantity,amount_source}]; issues con evidencia |
| GET /planes/{id}/dimensiones | L | Objeto con arrays por dimensión |
| GET /planes/{id}/grupos | L | [{name,lines,total}]; group por dimensión permitida |
| GET /planes/{id}/calidad | L | Evidencias técnicas por detalle, paginadas |
| GET /planes/{id}/calidad/resumen | L | [{rule,lines}] para las 8 reglas históricas |
| GET /planes/{id}/calidad-hoja | L | Observaciones sin detalle asociado en hoja anual |
| GET /planes/{id}/exportacion | L | CSV UTF-8 BOM, separado por ;, campos originales y 12 cantidades/montos; máximo 50000 líneas |
| GET /comparacion | L | Resúmenes por año; `planIds=1&planIds=2` (IDs ilustrativos) |

## Filtros compartidos
`establishment`, `program`, `subdirection`, `department`, `classification`, `subtitle`, `item`, `erp`: valores de origen exactos, no IDs inventados. `q`: búsqueda por producto, ERP o ítem. `establishmentIn`: selección múltiple, repetir parámetro. `month`: 1 a 12, filtra líneas con monto no nulo y distinto de cero en ese mes; la tarjeta y serie siguen sumando los doce meses de las líneas seleccionadas, como en el frontend estudiado. `metric=am`: AM no nulo. `onlyIssues=true`: ocho reglas históricas del dashboard; `onlyTechnicalIssues=true`: evidencia técnica ampliada. `rule=all|am|monthly|difference|source|erp|type|subtitle|item`. `group` admite las ocho dimensiones. `page` base 0, `size` 1..500. `financialSourceUnfiltered` no cambia con filtros; se etiqueta como fuente anual declarada. `dimensiones` aplica otros filtros y omite el filtro simple de su propia dimensión; puede requerir adaptar el comportamiento exacto de cascada de Angular (la versión estudiada solo usa cuatro filtros para las opciones). La consulta de dimensiones limita 10.000 valores por dimensión.

Los agregados SQL conservan NULL cuando no hay valores disponibles; la UI debe representar ese caso, no asumir cero. Los nombres de campos SQL se devuelven snake_case en mapas; el frontend deberá mapearlos a su modelo TypeScript o el backend podrá añadir DTO explícitos al integrar. `monthly_amount` se obtiene de la suma almacenada AA:AL, `difference` del resumen es meses menos AM en el universo seleccionado. `issue_lines` intenta reproducir las ocho reglas de `pac-analysis.ts` (error origen G/H, faltantes y comparación histórica); `technical_issue_lines` añade controles de calidad ampliados. El resultado exacto debe verificarse con el archivo de referencia. Para diferencias por fila solo se emite evidencia MESES_VS_AM/Z si todos los meses y el comparador están disponibles; la comparación histórica del tablero utiliza cero para faltantes, y se distingue de esta regla estricta.

No hay PUT/PATCH/DELETE de líneas, cierre/publicación ni catálogo CRUD: corresponde a fase posterior. No se incluyen datos ficticios en la API; solo referencias de prueba en documentación. HTTP: 201 al importar; 200 consulta; 400 parámetros/formato inválidos; 401 sin JWT válido; 403 sin scope; 404 plan/detalle inexistente; 409 duplicidad/conflicto de integridad; 413 tamaño de carga. Errores inesperados no exponen stack trace. Los endpoints y modelos OpenAPI se generarán en ejecución mediante springdoc; `openapi-propuesta.json` es un borrador estático de rutas/parámetros, no un Swagger de producción ni contiene todos los esquemas de respuesta.
