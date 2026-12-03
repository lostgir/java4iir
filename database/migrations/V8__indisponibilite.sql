USE dental_ops_db;

-- US-04 / CA-16 : indisponibilités du médecin (début inclus, fin exclue).
CREATE TABLE IF NOT EXISTS indisponibilite (
    id_indisponibilite BIGINT AUTO_INCREMENT PRIMARY KEY,
    medecin_id BIGINT NOT NULL,
    debut DATETIME NOT NULL,
    fin DATETIME NOT NULL,
    motif VARCHAR(255),
    CONSTRAINT fk_indisponibilite_medecin FOREIGN KEY (medecin_id) REFERENCES utilisateur(id_utilisateur),
    CONSTRAINT chk_indisponibilite_periode CHECK (fin > debut),
    INDEX idx_indisponibilite_periode (debut, fin)
);
