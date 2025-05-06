package enicarthage.plateformestage.demo.controllers;

import enicarthage.plateformestage.demo.entities.Etudiant;
import enicarthage.plateformestage.demo.entities.Notification;
import enicarthage.plateformestage.demo.entities.Rapport;
import enicarthage.plateformestage.demo.repositories.EtudiantRepository;
import enicarthage.plateformestage.demo.services.FileStorageService;
import enicarthage.plateformestage.demo.services.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Log4j2
@RestController
@RequestMapping("/api/student")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class StudentController {

    private final EtudiantRepository etudiantRepository;
    private final NotificationService notificationService;
    private final FileStorageService fileStorageService;

    private Etudiant getCurrentEtudiant() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        log.debug("Récupération de l'étudiant courant avec email: {}", email);
        return etudiantRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("Étudiant non trouvé pour l'email: {}", email);
                    return new RuntimeException("Étudiant non trouvé");
                });
    }

    @GetMapping("/profile")
    public ResponseEntity<Etudiant> getProfile() {
        log.debug("Récupération du profil de l'étudiant courant");
        try {
            Etudiant etudiant = getCurrentEtudiant();
            log.info("Profil récupéré pour l'étudiant: {}", etudiant.getEmail());
            return ResponseEntity.ok(etudiant);
        } catch (RuntimeException e) {
            log.error("Échec de la récupération du profil: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<Notification>> getNotifications(
            @RequestParam(required = false) Boolean nonLuesOnly) {
        Etudiant etudiant = getCurrentEtudiant();
        log.debug("Récupération des notifications pour l'étudiant ID: {}, non lues uniquement: {}", etudiant.getId(), nonLuesOnly);
        List<Notification> notifications = Boolean.TRUE.equals(nonLuesOnly) ?
                notificationService.getNotificationsNonLues(etudiant.getId()) :
                notificationService.getNotificationsParEtudiant(etudiant.getId());
        log.info("Nombre de notifications récupérées pour l'étudiant ID: {}: {}", etudiant.getId(), notifications.size());
        return ResponseEntity.ok(notifications);
    }

    @PatchMapping("/notifications/{id}/marquer-lue")
    public ResponseEntity<Notification> marquerCommeLue(@PathVariable Long id) {
        log.info("Marquage de la notification ID: {} comme lue pour l'étudiant courant", id);
        try {
            Notification notification = notificationService.marquerCommeLue(id);
            log.info("Notification ID: {} marquée comme lue", id);
            return ResponseEntity.ok(notification);
        } catch (RuntimeException e) {
            log.error("Échec du marquage de la notification ID: {}, erreur: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PostMapping("/rapports/upload")
    public ResponseEntity<Rapport> uploadRapport(@RequestParam("file") MultipartFile file) throws IOException {
        Etudiant etudiant = getCurrentEtudiant();
        log.info("Téléversement d'un rapport pour l'étudiant ID: {}", etudiant.getId());
        try {
            Rapport rapport = fileStorageService.storeFile(file, etudiant.getId());
            log.info("Rapport téléversé avec succès, ID: {}, pour l'étudiant ID: {}", rapport.getId(), etudiant.getId());
            return ResponseEntity.ok(rapport);
        } catch (IOException e) {
            log.error("Échec du téléversement du rapport pour l'étudiant ID: {}, erreur: {}", etudiant.getId(), e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/rapports")
    public ResponseEntity<List<Rapport>> getRapports() {
        Etudiant etudiant = getCurrentEtudiant();
        log.debug("Récupération des rapports pour l'étudiant ID: {}", etudiant.getId());
        List<Rapport> rapports = fileStorageService.getRapportsByEtudiant(etudiant.getId());
        log.info("Nombre de rapports récupérés pour l'étudiant ID: {}: {}", etudiant.getId(), rapports.size());
        return ResponseEntity.ok(rapports);
    }
}