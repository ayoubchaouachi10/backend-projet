package enicarthage.plateformestage.demo.controllers;

import enicarthage.plateformestage.demo.entities.*;
import enicarthage.plateformestage.demo.services.*;
import lombok.Data;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Log4j2
@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:3000")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public Notification envoyerNotification(@RequestBody NotificationRequest request) {
        log.info("Création d'une notification pour l'étudiant ID: {}, type: {}", request.getEtudiantId(), request.getType());
        Notification notification = notificationService.creerNotification(
            request.getEtudiantId(), 
            request.getTitre(), 
            request.getMessage(), 
            request.getType()
        );
        log.info("Notification créée avec succès, ID: {}", notification.getId());
        return notification;
    }

    @Data
    static class NotificationRequest {
        private Long etudiantId;
        private String titre;
        private String message;
        private NotificationType type;
    }

    @GetMapping("/etudiant/{etudiantId}")
    public List<Notification> getNotifications(
            @PathVariable Long etudiantId,
            @RequestParam(required = false) Boolean nonLuesOnly) {
        log.debug("Récupération des notifications pour l'étudiant ID: {}, non lues uniquement: {}", etudiantId, nonLuesOnly);
        List<Notification> notifications = Boolean.TRUE.equals(nonLuesOnly) ?
            notificationService.getNotificationsNonLues(etudiantId) :
            notificationService.getNotificationsParEtudiant(etudiantId);
        log.info("Nombre de notifications récupérées pour l'étudiant ID: {}: {}", etudiantId, notifications.size());
        return notifications;
    }

    @PatchMapping("/{id}/marquer-lue")
    public Notification marquerCommeLue(@PathVariable Long id) {
        log.info("Marquage de la notification ID: {} comme lue", id);
        Notification notification = notificationService.marquerCommeLue(id);
        log.info("Notification ID: {} marquée comme lue", id);
        return notification;
    }
}