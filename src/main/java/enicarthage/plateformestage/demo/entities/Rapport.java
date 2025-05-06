
package enicarthage.plateformestage.demo.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rapport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String nomFichier;
    private String typeFichier;
    private long tailleFichier;
    
    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] data;
    
    @CreationTimestamp
    private Date dateSoumission;
    
    @Enumerated(EnumType.STRING)
    private StatutRapport statut = StatutRapport.SOUMIS;
    
    @ManyToOne
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;
    
    public enum StatutRapport {
        SOUMIS, VALIDE, REJETE, A_CORRIGER
    }
}