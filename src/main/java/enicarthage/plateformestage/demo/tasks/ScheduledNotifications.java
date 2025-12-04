/*package enicarthage.plateformestage.demo.tasks;

import enicarthage.plateformestage.demo.entities.NotificationType;
import enicarthage.plateformestage.demo.services.*;
import lombok.RequiredArgsConstructor;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class ScheduledNotifications {
    private final NotificationService notificationService;

    @Scheduled(cron = "0 0 9 * * ?") // Tous les jours à 9h
    public void envoyerRappelsStages() {
        LocalDate aujourdhui = LocalDate.now();
           notificationService.trouverEtudiantsAvecStageBientotTermine(
            aujourdhui,
            aujourdhui.plusDays(3) // 3 jours à l'avance
        ).forEach(etudiant -> {
            notificationService.creerNotification(
                etudiant.getId(),
                "Rappel de fin de stage",
                "Votre stage se termine le " + etudiant.getDateFinStage(),
                NotificationType.RAPPEL
            );
        });
    }
}
*/