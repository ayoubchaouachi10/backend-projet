package enicarthage.plateformestage.demo.repositories;

import enicarthage.plateformestage.demo.entities.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
    List<Etudiant> findBySpecialite(String specialite);
    List<Etudiant> findByNiveau(String niveau);
    List<Etudiant> findByStatut(String statut);
    
    @Query("SELECT e FROM Etudiant e WHERE e.dateFinStage BETWEEN :start AND :end")
    List<Etudiant> findByDateFinStageBetween(
        @Param("start") LocalDate start,
        @Param("end") LocalDate end
    );

    Optional<Etudiant> findByEmail(String email);
}