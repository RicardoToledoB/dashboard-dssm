CREATE VIEW pac_v_detalle_base AS
SELECT d.*, m.monthly_amount, m.invalid_months,
       CASE WHEN EXISTS (SELECT 1 FROM pac_inconsistencias i WHERE i.detail_id=d.id) THEN 1 ELSE 0 END AS has_issue,
       CASE WHEN EXISTS (SELECT 1 FROM pac_inconsistencias i WHERE i.detail_id=d.id AND i.rule_code='ERROR_EXCEL' AND LEFT(i.source_cell,1) IN ('G','H')) THEN 1 ELSE 0 END AS source_error,
       CASE WHEN ABS(COALESCE(m.monthly_amount,0)-COALESCE(d.total_am_source,0))>0.01 THEN 1 ELSE 0 END AS dashboard_difference
FROM pac_detalles d
JOIN (SELECT detail_id, SUM(amount_source) AS monthly_amount,
             SUM(CASE WHEN amount_source IS NULL THEN 1 ELSE 0 END) AS invalid_months
      FROM pac_programacion_mensual GROUP BY detail_id) m ON m.detail_id=d.id;

CREATE VIEW pac_v_detalle AS
SELECT b.*, CASE WHEN b.total_am_source IS NULL OR b.invalid_months>0 OR b.dashboard_difference=1 OR b.source_error=1
  OR b.erp_code_source IS NULL OR b.classification_source IS NULL OR b.subtitle_source IS NULL OR b.item_source IS NULL
  THEN 1 ELSE 0 END AS dashboard_issue
FROM pac_v_detalle_base b;
