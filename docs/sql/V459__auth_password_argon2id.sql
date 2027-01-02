-- Contraseñas de usuario en Argon2id.
--
-- Los hashes nuevos usan Argon2id (PHC string `$argon2id$v=19$m=65536,t=3,p=1$...`,
-- ~97 caracteres). Los hashes SHA-256 históricos (64 hex) se aceptan sólo para verificar
-- y se reemplazan por Argon2id en el próximo login exitoso (no hay backfill masivo).
-- Se amplía la columna a VARCHAR(255) si es más corta, preservando su nulabilidad.
-- Base: tesium. Idempotente. DDL externo (ddl-auto: none).

SET @largo := (
  SELECT CHARACTER_MAXIMUM_LENGTH FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME   = 'usuario'
    AND COLUMN_NAME  = 'password'
);
SET @nulabilidad := (
  SELECT IS_NULLABLE FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME   = 'usuario'
    AND COLUMN_NAME  = 'password'
);
SET @ddl := IF(@largo IS NOT NULL AND @largo < 255,
  CONCAT('ALTER TABLE `usuario` MODIFY COLUMN `password` VARCHAR(255) ',
         IF(@nulabilidad = 'NO', 'NOT NULL', 'NULL')),
  'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
