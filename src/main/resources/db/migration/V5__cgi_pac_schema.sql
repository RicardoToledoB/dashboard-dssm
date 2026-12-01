-- CGI-SSM PAC R01 integrado en RRFF-SSM: migracion V5 posterior a V1-V4.
-- establishment_id no tiene FK externa hasta homologación institucional.
CREATE TABLE `pac_importaciones` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `file_name` VARCHAR(255) NOT NULL,
  `sha256` CHAR(64) NOT NULL,
  `imported_at` TIMESTAMP NOT NULL,
  `status` VARCHAR(30) NOT NULL,
  `imported_by` VARCHAR(255) NOT NULL,
  `original_file` LONGBLOB NOT NULL,
  UNIQUE KEY uq_pac_sha (sha256)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;

CREATE TABLE `pac_planes` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `import_id` BIGINT NOT NULL,
  `year` SMALLINT NOT NULL,
  `version` INTEGER NOT NULL,
  `status` VARCHAR(30) NOT NULL,
  FOREIGN KEY (`import_id`) REFERENCES `pac_importaciones` (`id`),
  UNIQUE KEY uq_pac_year_version (`year`, `version`),
  UNIQUE KEY uq_pac_import_year (import_id, `year`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;

CREATE TABLE `pac_programas` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(250) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;

CREATE TABLE `pac_productos` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `description` TEXT NOT NULL,
  `erp_code` VARCHAR(80) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;

CREATE TABLE `pac_clasificaciones` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(150) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;

CREATE TABLE `pac_subtitulos` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `code` VARCHAR(30) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;

CREATE TABLE `pac_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `subtitle_id` BIGINT NULL,
  `code` VARCHAR(50) NULL,
  `label` TEXT NOT NULL,
  FOREIGN KEY (`subtitle_id`) REFERENCES `pac_subtitulos` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;

CREATE TABLE `pac_detalles` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `plan_id` BIGINT NOT NULL,
  `source_row` INTEGER NOT NULL,
  `establishment_id` BIGINT NULL,
  `establishment_source` VARCHAR(250) NULL,
  `program_id` BIGINT NULL,
  `program_source` VARCHAR(250) NULL,
  `subdirection_source` VARCHAR(250) NULL,
  `department_source` VARCHAR(250) NULL,
  `requester_source` VARCHAR(250) NULL,
  `product_id` BIGINT NULL,
  `product_source` TEXT NULL,
  `classification_id` BIGINT NULL,
  `classification_source` VARCHAR(150) NULL,
  `erp_code_source` VARCHAR(80) NULL,
  `observation` TEXT NULL,
  `subtitle_id` BIGINT NULL,
  `subtitle_source` VARCHAR(30) NULL,
  `item_id` BIGINT NULL,
  `item_source` TEXT NULL,
  `unit_price` DECIMAL(20,4) NULL,
  `quantity_total_source` DECIMAL(20,6) NULL,
  `total_z_source` DECIMAL(20,4) NULL,
  `total_am_source` DECIMAL(20,4) NULL,
  `difference_source` DECIMAL(20,4) NULL,
  FOREIGN KEY (`plan_id`) REFERENCES `pac_planes` (`id`),
  FOREIGN KEY (`program_id`) REFERENCES `pac_programas` (`id`),
  FOREIGN KEY (`product_id`) REFERENCES `pac_productos` (`id`),
  FOREIGN KEY (`classification_id`) REFERENCES `pac_clasificaciones` (`id`),
  FOREIGN KEY (`subtitle_id`) REFERENCES `pac_subtitulos` (`id`),
  FOREIGN KEY (`item_id`) REFERENCES `pac_items` (`id`),
  UNIQUE KEY uq_pac_source_row (plan_id, source_row),
  KEY ix_pac_establishment (plan_id, establishment_source),
  KEY ix_pac_program (plan_id, program_source)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;

CREATE TABLE `pac_programacion_mensual` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `detail_id` BIGINT NOT NULL,
  `month` SMALLINT NOT NULL,
  `quantity` DECIMAL(20,6) NULL,
  `amount_source` DECIMAL(20,4) NULL,
  FOREIGN KEY (`detail_id`) REFERENCES `pac_detalles` (`id`),
  UNIQUE KEY uq_pac_detail_month (detail_id, `month`),
  CHECK (`month` BETWEEN 1 AND 12)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;

CREATE TABLE `pac_resumen_financiero` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `plan_id` BIGINT NOT NULL,
  `source_cell` VARCHAR(20) NOT NULL,
  `label_source` VARCHAR(100) NOT NULL,
  `amount_source` DECIMAL(20,4) NULL,
  FOREIGN KEY (`plan_id`) REFERENCES `pac_planes` (`id`),
  UNIQUE KEY uq_pac_financial_cell (plan_id, source_cell)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;

CREATE TABLE `pac_inconsistencias` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `import_id` BIGINT NOT NULL,
  `detail_id` BIGINT NULL,
  `source_sheet` VARCHAR(50) NOT NULL,
  `source_cell` VARCHAR(20) NOT NULL,
  `rule_code` VARCHAR(50) NOT NULL,
  `raw_value` TEXT NULL,
  `difference` DECIMAL(20,4) NULL,
  `status` VARCHAR(30) NOT NULL,
  `review_note` TEXT NULL,
  FOREIGN KEY (`import_id`) REFERENCES `pac_importaciones` (`id`),
  FOREIGN KEY (`detail_id`) REFERENCES `pac_detalles` (`id`),
  KEY ix_pac_quality (import_id, source_sheet, rule_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;

CREATE TABLE `pac_auditoria` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `import_id` BIGINT NOT NULL,
  `actor` VARCHAR(255) NOT NULL,
  `action` VARCHAR(50) NOT NULL,
  `occurred_at` TIMESTAMP NOT NULL,
  `detail` TEXT NULL,
  FOREIGN KEY (`import_id`) REFERENCES `pac_importaciones` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
