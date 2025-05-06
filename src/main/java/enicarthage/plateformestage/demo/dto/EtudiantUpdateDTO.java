package enicarthage.plateformestage.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class EtudiantUpdateDTO {
    private String statut;
    private String typeStage;
    private String niveau;
    private LocalDate dateDebutStage;
    private LocalDate dateFinStage;
    @Size(max = 100, message = "Le nom de l'entreprise ne doit pas dépasser 100 caractères")
    private String nomEntreprise;
    @Size(max = 100, message = "Le nom du tuteur ne doit pas dépasser 100 caractères")
    private String tuteurEntreprise;
    @Email(message = "L'email du tuteur doit être valide")
    private String emailTuteur;
    @Pattern(regexp = "\\d{8}", message = "Le téléphone doit contenir exactement 8 chiffres")
    private String telephone; // Champ ajouté
}