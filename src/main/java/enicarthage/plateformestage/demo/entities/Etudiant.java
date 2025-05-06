package enicarthage.plateformestage.demo.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "etudiant")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Etudiant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_inscription", unique = true, nullable = false)
    @NotBlank(message = "Le numéro d'inscription est obligatoire")
    private String numeroInscription;

    @Column(name = "full_name", nullable = false)
    @NotBlank(message = "Le nom complet est obligatoire")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    private String fullName;

    @Column(nullable = false)
    @NotBlank(message = "La spécialité est obligatoire")
    private String specialite;

    @Column(nullable = false)
    @Pattern(regexp = "[1-3]", message = "Le niveau doit être 1, 2 ou 3")
    private String niveau;

    @Column(name = "type_stage")
    private String typeStage;

    @Column(nullable = false)
    @NotBlank(message = "Le statut est obligatoire")
    @Pattern(regexp = "validé|en cours|en retard|terminé|proposition soumise|à rechercher|non trouvé|annulé", 
             message = "Statut invalide")
    private String statut;

    @Column(name = "date_debut_stage")
    private LocalDate dateDebutStage;

    @Column(name = "date_fin_stage")
    private LocalDate dateFinStage;

    @Column(name = "date_naissance")
    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateNaissance;

    @Column(unique = true)
    @Email(message = "Email invalide")
    @NotBlank(message = "L'email est obligatoire")
    private String email;

    @Pattern(regexp = "\\d{8}", message = "Le téléphone doit contenir exactement 8 chiffres")
    private String telephone;

    @Column(name = "nom_entreprise")
    @Size(max = 100, message = "Le nom de l'entreprise ne doit pas dépasser 100 caractères")
    private String nomEntreprise;

    @Column(name = "tuteur_entreprise")
    @Size(max = 100, message = "Le nom du tuteur ne doit pas dépasser 100 caractères")
    private String tuteurEntreprise;

    @Column(name = "email_tuteur")
    @Email(message = "Email du tuteur invalide")
    private String emailTuteur;

    // Validation améliorée des dates de stage
    @AssertTrue(message = "La date de fin doit être après la date de début")
    public boolean isDateFinAfterDateDebut() {
        if (dateDebutStage == null || dateFinStage == null) {
            return true; // La validation null est gérée par @NotNull si besoin
        }
        return dateFinStage.isAfter(dateDebutStage);
    }

    // Méthode utilitaire pour vérifier si le stage est en cours
    public boolean isStageEnCours() {
        return "en cours".equalsIgnoreCase(this.statut);
    }

    // Méthode pour valider la cohérence des dates de stage
    public boolean areDatesStageValides() {
        if (dateDebutStage == null || dateFinStage == null) {
            return false;
        }
        return !dateDebutStage.isAfter(dateFinStage);
    }

    // Méthode pour calculer la durée du stage en jours
    @Transient
    public Long getDureeStage() {
        if (dateDebutStage == null || dateFinStage == null) {
            return null;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(dateDebutStage, dateFinStage);
    }
}