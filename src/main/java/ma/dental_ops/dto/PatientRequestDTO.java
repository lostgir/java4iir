package ma.dental_ops.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Données saisies dans le formulaire patient (entrée du service).
 * id : null à la création, renseigné pour une modification.
 * medecinId : médecin référent du dossier médical, utilisé seulement à la création.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientRequestDTO {
    private Long id;
    private String nom;
    private String prenom;
    private String telephone;
    private String email;
    private Long medecinId;
}
