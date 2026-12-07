USE dental_ops_db;

-- SCRUM-150 : acte inactif refusé, ordonnance émise non modifiable,
-- période de repos d'un certificat (la fin ne peut pas précéder le début).
ALTER TABLE acte ADD COLUMN actif BOOLEAN NOT NULL DEFAULT TRUE;

ALTER TABLE ordonnance
    ADD COLUMN statut ENUM('BROUILLON', 'EMISE') NOT NULL DEFAULT 'BROUILLON';

ALTER TABLE certificat_medical
    ADD COLUMN date_debut DATE,
    ADD COLUMN date_fin DATE,
    ADD CONSTRAINT chk_certificat_periode
        CHECK (date_debut IS NULL OR date_fin IS NULL OR date_fin >= date_debut);

-- =====================================================
-- Règles actes, ordonnances et certificats (SCRUM-150)
-- =====================================================
DELIMITER $$
CREATE TRIGGER consultation_acte_actif BEFORE INSERT ON consultation_acte FOR EACH ROW
BEGIN
    IF EXISTS (SELECT 1 FROM acte WHERE id_acte = NEW.acte_id AND actif = FALSE) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Acte inactif : il ne peut plus etre utilise';
    END IF;
END$$
CREATE TRIGGER ordonnance_emise_update BEFORE UPDATE ON ordonnance FOR EACH ROW
BEGIN
    IF OLD.statut = 'EMISE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ordonnance emise : modification impossible';
    END IF;
END$$
CREATE TRIGGER ordonnance_emise_delete BEFORE DELETE ON ordonnance FOR EACH ROW
BEGIN
    IF OLD.statut = 'EMISE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ordonnance emise : suppression impossible';
    END IF;
END$$
CREATE TRIGGER ordonnance_ligne_insert BEFORE INSERT ON ordonnance_medicament FOR EACH ROW
BEGIN
    IF EXISTS (SELECT 1 FROM ordonnance WHERE id_ordonnance = NEW.ordonnance_id AND statut = 'EMISE') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ordonnance emise : modification impossible';
    END IF;
END$$
CREATE TRIGGER ordonnance_ligne_update BEFORE UPDATE ON ordonnance_medicament FOR EACH ROW
BEGIN
    IF EXISTS (SELECT 1 FROM ordonnance WHERE id_ordonnance IN (OLD.ordonnance_id, NEW.ordonnance_id) AND statut = 'EMISE') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ordonnance emise : modification impossible';
    END IF;
END$$
CREATE TRIGGER ordonnance_ligne_delete BEFORE DELETE ON ordonnance_medicament FOR EACH ROW
BEGIN
    IF EXISTS (SELECT 1 FROM ordonnance WHERE id_ordonnance = OLD.ordonnance_id AND statut = 'EMISE') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ordonnance emise : modification impossible';
    END IF;
END$$
DELIMITER ;
