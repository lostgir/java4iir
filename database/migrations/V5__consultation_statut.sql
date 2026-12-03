-- À exécuter une seule fois sur les bases existantes, avant le démarrage de US-08.
-- Les anciennes consultations restent modifiables tant qu'un médecin ne les clôture pas.
ALTER TABLE consultation
    ADD COLUMN statut ENUM('EN_COURS', 'VALIDEE') NOT NULL DEFAULT 'EN_COURS';
