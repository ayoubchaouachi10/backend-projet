package enicarthage.plateformestage.demo.services;

import enicarthage.plateformestage.demo.entities.*;
import enicarthage.plateformestage.demo.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepo;
    private final EtudiantRepository etudiantRepo;

    // Création
    public Notification creerNotification(Long etudiantId, String titre, String message, NotificationType type) {
        Etudiant etudiant = etudiantRepo.findById(etudiantId)
            .orElseThrow(() -> new RuntimeException("Étudiant non trouvé"));
        
        return notificationRepo.save(
            Notification.builder()
                .titre(titre)
                .message(message)
                .type(type)
                .etudiant(etudiant)
                .build()
        );
    }

    // Récupération
    public List<Notification> getNotificationsParEtudiant(Long etudiantId) {
        return notificationRepo.findByEtudiantId(etudiantId);
    }
    
    public List<Notification> getNotificationsNonLues(Long etudiantId) {
        return notificationRepo.findByEtudiantIdAndEstLueFalse(etudiantId);
    }

    // Mise à jour
    public Notification marquerCommeLue(Long notificationId) {
        Notification notification = notificationRepo.findById(notificationId)
            .orElseThrow(() -> new RuntimeException("Notification non trouvée"));
        notification.setEstLue(true);
        return notificationRepo.save(notification);
    }

    // Utilitaires
    public List<Etudiant> trouverEtudiantsAvecStageBientotTermine(LocalDate debut, LocalDate fin) {
        return etudiantRepo.findByDateFinStageBetween(debut, fin);
    }
    
}