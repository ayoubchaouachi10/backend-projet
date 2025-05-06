package enicarthage.plateformestage.demo.repositories;

import enicarthage.plateformestage.demo.entities.Notification;
import enicarthage.plateformestage.demo.entities.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByEtudiantId(Long etudiantId);
    List<Notification> findByEtudiantIdAndEstLueFalse(Long etudiantId);
    List<Notification> findByType(NotificationType type);
    
    @Query("SELECT n FROM Notification n WHERE n.etudiant.id = :etudiantId ORDER BY n.dateEnvoi DESC")
    List<Notification> findLatestByEtudiantId(@Param("etudiantId") Long etudiantId);
}