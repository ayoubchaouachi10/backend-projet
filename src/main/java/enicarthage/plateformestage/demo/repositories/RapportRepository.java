
package enicarthage.plateformestage.demo.repositories;

import enicarthage.plateformestage.demo.entities.Rapport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RapportRepository extends JpaRepository<Rapport, Long> {
    List<Rapport> findByEtudiantId(Long etudiantId);
    List<Rapport> findByStatut(Rapport.StatutRapport statut);
}