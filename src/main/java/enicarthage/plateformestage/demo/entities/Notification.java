package enicarthage.plateformestage.demo.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.LocalDateTime;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    private String titre;
    
    @NotBlank @Column(columnDefinition = "TEXT")
    private String message;
    
    private LocalDateTime dateEnvoi = LocalDateTime.now();
    private boolean estLue = false;
    
    @Enumerated(EnumType.STRING)
    private NotificationType type;
    
    @ManyToOne
    @JoinColumn(name = "etudiant_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE) // ← Ajoutez cette ligne
    private Etudiant etudiant;
}