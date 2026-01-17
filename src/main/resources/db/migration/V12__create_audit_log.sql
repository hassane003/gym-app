-- Migration Flyway : Création table audit_log pour traçabilité
-- Date: 2026-01-11
-- Description: Ajoute une table d'audit pour tracer toutes les actions sensibles

CREATE TABLE audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) COMMENT 'Utilisateur ayant effectué l action',
    action VARCHAR(50) NOT NULL COMMENT 'Type d action: CREATE, UPDATE, DELETE, LOGIN, LOGOUT',
    entity_type VARCHAR(100) COMMENT 'Type d entité concernée: MEMBER, COACH, PAYMENT, etc.',
    entity_id BIGINT COMMENT 'ID de l entité concernée',
    details VARCHAR(1000) COMMENT 'Détails supplémentaires de l action',
    ip_address VARCHAR(45) COMMENT 'Adresse IP de l utilisateur',
    timestamp DATETIME NOT NULL COMMENT 'Date et heure de l action',
    success BOOLEAN DEFAULT TRUE COMMENT 'Succès ou échec de l action',

    INDEX idx_username (username),
    INDEX idx_timestamp (timestamp),
    INDEX idx_action (action),
    INDEX idx_entity_type (entity_type),
    INDEX idx_success (success)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Table d audit pour traçabilité des actions';

