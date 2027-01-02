-- Sesiones con refresh token opaco y rotación de un solo uso (Argon2id/login S1).
--
-- Se guarda sólo el hash SHA-256 del refresh token (nunca el valor crudo).
-- Cada login abre una familia (`family_id`); al rotar se revoca el token anterior y se
-- encadena `replaced_by_token_id`; la reutilización de un token ya rotado revoca toda la
-- familia. Logout y cambio de clave revocan las familias/sesiones activas.
-- `usuario.user_id` es INT(4) en tesium. Base: tesium. Idempotente. DDL externo.

CREATE TABLE IF NOT EXISTS `auth_refresh_token` (
  `auth_refresh_token_id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` INT(4) NOT NULL,
  `token_hash` CHAR(64) NOT NULL,
  `family_id` CHAR(36) NOT NULL,
  `expires_at` DATETIME(6) NOT NULL,
  `revoked_at` DATETIME(6) NULL DEFAULT NULL,
  `replaced_by_token_id` BIGINT NULL DEFAULT NULL,
  `last_used_at` DATETIME(6) NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL,
  `created_ip` VARCHAR(64) NULL DEFAULT NULL,
  `user_agent` VARCHAR(255) NULL DEFAULT NULL,
  PRIMARY KEY (`auth_refresh_token_id`),
  UNIQUE KEY `uk_auth_refresh_token_hash` (`token_hash`),
  KEY `idx_auth_refresh_token_user` (`user_id`),
  KEY `idx_auth_refresh_token_family` (`family_id`),
  CONSTRAINT `fk_auth_refresh_token_usuario` FOREIGN KEY (`user_id`) REFERENCES `usuario` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
