-- V6 : exécuter une fois, après V5, sur une base sauvegardée.
-- L'index UNIQUE refuse les doublons historiques, qui doivent être examinés avant migration.
ALTER TABLE facture
    ADD UNIQUE KEY uk_facture_consultation (consultation_id),
    ADD COLUMN numero VARCHAR(14) NULL,
    ADD COLUMN patient_nom VARCHAR(255) NULL,
    ADD COLUMN motif_annulation VARCHAR(500) NULL,
    ADD COLUMN date_validation DATETIME NULL,
    MODIFY COLUMN statut ENUM('EN_ATTENTE','VALIDEE','PAYEE','ANNULEE') NOT NULL DEFAULT 'EN_ATTENTE';

-- Conserver les factures historiques et leurs totaux en attribuant leurs numéros dans l'ordre.
CREATE TEMPORARY TABLE migration_numeros_factures AS
SELECT id_facture, CONCAT('FAC-', YEAR(date_facture), '-',
       LPAD(ROW_NUMBER() OVER (PARTITION BY YEAR(date_facture) ORDER BY id_facture), 5, '0')) AS numero
FROM facture;
UPDATE facture f JOIN migration_numeros_factures n ON n.id_facture = f.id_facture
JOIN patient p ON p.id_patient = f.patient_id
SET f.numero = n.numero, f.patient_nom = CONCAT(p.nom, ' ', p.prenom);
DROP TEMPORARY TABLE migration_numeros_factures;
ALTER TABLE facture MODIFY COLUMN numero VARCHAR(14) NOT NULL,
    MODIFY COLUMN patient_nom VARCHAR(255) NOT NULL, ADD UNIQUE KEY uk_facture_numero (numero);
ALTER TABLE detail_facture ADD COLUMN intervention_id BIGINT NULL,
    ADD UNIQUE KEY uk_facture_intervention (facture_id, intervention_id);
CREATE TABLE facture_sequence (
    annee INT PRIMARY KEY,
    dernier_numero INT NOT NULL DEFAULT 0,
    CONSTRAINT chk_sequence_facture CHECK (dernier_numero BETWEEN 0 AND 99999)
) ENGINE=InnoDB;
INSERT INTO facture_sequence (annee, dernier_numero)
SELECT YEAR(date_facture), MAX(CAST(RIGHT(numero, 5) AS UNSIGNED)) FROM facture GROUP BY YEAR(date_facture);

-- PV-07 : les contrôles applicatifs sont dans FacturationService.
-- Les verrous sur la facture sérialisent aussi annulation et encaissement.
DELIMITER $$
CREATE TRIGGER facture_figee BEFORE UPDATE ON facture FOR EACH ROW
BEGIN
    IF OLD.statut IN ('VALIDEE','PAYEE','ANNULEE') AND (
        NOT (NEW.numero <=> OLD.numero) OR NOT (NEW.patient_id <=> OLD.patient_id)
        OR NOT (NEW.patient_nom <=> OLD.patient_nom) OR NOT (NEW.consultation_id <=> OLD.consultation_id)
        OR NOT (NEW.date_facture <=> OLD.date_facture) OR NOT (NEW.montant_total <=> OLD.montant_total)
        OR NOT (NEW.date_validation <=> OLD.date_validation)) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Les montants et informations de la facture sont figes';
    END IF;
    IF OLD.statut = 'ANNULEE' OR (OLD.statut = 'PAYEE' AND NEW.statut <> 'PAYEE')
       OR (OLD.statut = 'VALIDEE' AND NEW.statut = 'EN_ATTENTE') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Transition de statut de facture interdite';
    END IF;
    IF NEW.statut = 'ANNULEE' AND EXISTS (
        SELECT 1 FROM paiement WHERE facture_id = OLD.id_facture AND statut = 'PAYE') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Annulation impossible avec paiement';
    END IF;
END$$
CREATE TRIGGER facture_ligne_insert BEFORE INSERT ON detail_facture FOR EACH ROW
BEGIN
    DECLARE etat VARCHAR(20);
    SELECT statut INTO etat FROM facture WHERE id_facture = NEW.facture_id FOR UPDATE;
    IF etat <> 'EN_ATTENTE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Les lignes de cette facture sont figees';
    END IF;
END$$
CREATE TRIGGER facture_ligne_update BEFORE UPDATE ON detail_facture FOR EACH ROW
BEGIN
    DECLARE etat VARCHAR(20);
    SELECT statut INTO etat FROM facture WHERE id_facture = OLD.facture_id FOR UPDATE;
    IF etat <> 'EN_ATTENTE' OR NEW.facture_id <> OLD.facture_id THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Les lignes de cette facture sont figees';
    END IF;
END$$
CREATE TRIGGER facture_ligne_delete BEFORE DELETE ON detail_facture FOR EACH ROW
BEGIN
    DECLARE etat VARCHAR(20);
    SELECT statut INTO etat FROM facture WHERE id_facture = OLD.facture_id FOR UPDATE;
    IF etat <> 'EN_ATTENTE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Les lignes de cette facture sont figees';
    END IF;
END$$
CREATE TRIGGER facture_paiement_insert BEFORE INSERT ON paiement FOR EACH ROW
BEGIN
    DECLARE etat VARCHAR(20);
    IF NEW.facture_id IS NOT NULL THEN
        SELECT statut INTO etat FROM facture WHERE id_facture = NEW.facture_id FOR UPDATE;
        IF etat = 'ANNULEE' AND NEW.statut = 'PAYE' THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Paiement refuse sur facture annulee';
        END IF;
    END IF;
END$$
CREATE TRIGGER facture_paiement_update BEFORE UPDATE ON paiement FOR EACH ROW
BEGIN
    DECLARE etat VARCHAR(20);
    IF NEW.facture_id IS NOT NULL THEN
        SELECT statut INTO etat FROM facture WHERE id_facture = NEW.facture_id FOR UPDATE;
        IF etat = 'ANNULEE' AND NEW.statut = 'PAYE' THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Paiement refuse sur facture annulee';
        END IF;
    END IF;
END$$
DELIMITER ;
