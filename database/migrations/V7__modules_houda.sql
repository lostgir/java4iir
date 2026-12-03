
-- Modules intégrés de Houda : antécédents et certificats médicaux.
CREATE TABLE IF NOT EXISTS antecedent_medical (
    id_antecedent BIGINT AUTO_INCREMENT PRIMARY KEY,
    dossier_id BIGINT NOT NULL,
    type_antecedent VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    date_debut DATE,
    observations TEXT,
    date_enregistrement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_antecedent_dossier FOREIGN KEY (dossier_id)
        REFERENCES dossier_medical(id_dossier) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS certificat_medical (
    id_certificat BIGINT AUTO_INCREMENT PRIMARY KEY,
    consultation_id BIGINT NOT NULL,
    date_certificat DATE NOT NULL,
    motif TEXT NOT NULL,
    duree_repos INT,
    observations TEXT,
    CONSTRAINT fk_certificat_consultation FOREIGN KEY (consultation_id)
        REFERENCES consultation(id_consultation),
    CONSTRAINT chk_certificat_repos CHECK (duree_repos IS NULL OR duree_repos >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
