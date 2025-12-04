package enicarthage.plateformestage.demo.controllers;

import enicarthage.plateformestage.demo.dto.EtudiantUpdateDTO;
import enicarthage.plateformestage.demo.entities.Etudiant;
import enicarthage.plateformestage.demo.entities.Notification;
import enicarthage.plateformestage.demo.entities.Rapport;
import enicarthage.plateformestage.demo.repositories.EtudiantRepository;
import enicarthage.plateformestage.demo.services.EtudiantService;
import enicarthage.plateformestage.demo.services.FileStorageService;
import enicarthage.plateformestage.demo.services.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Log4j2
@RestController
@RequestMapping("/api/student")
@CrossOrigin(origins = "*") // plus simple pour dev, tu pourras restreindre après
@RequiredArgsConstructor
public class StudentController {

    private final EtudiantRepository etudiantRepository;
    private final EtudiantService etudiantService;
    private final NotificationService notificationService;
    private final FileStorageService fileStorageService;

    // ================== Tools ==================

    private Etudiant getCurrentEtudiant() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        log.debug("Récupération de l'étudiant courant avec email: {}", email);
        return etudiantRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("Étudiant non trouvé pour l'email: {}", email);
                    return new RuntimeException("Étudiant non trouvé");
                });
    }

    // ================== Profil ==================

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

    // Mise à jour du profil de l’étudiant connecté
    @PatchMapping("/profile")
    public ResponseEntity<Etudiant> updateProfile(@Valid @RequestBody EtudiantUpdateDTO updates) {
        log.debug("Mise à jour du profil de l'étudiant courant");
        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            Etudiant updated = etudiantService.updateEtudiantForEmail(email, updates);
            log.info("Profil mis à jour pour l'étudiant: {}", email);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.error("Échec de la mise à jour du profil: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    // ================== Notifications ==================

    @GetMapping("/notifications")
    public ResponseEntity<List<Notification>> getNotifications(
            @RequestParam(required = false) Boolean nonLuesOnly) {

        Etudiant etudiant = getCurrentEtudiant();
        log.debug("Récupération des notifications pour l'étudiant ID: {}, non lues uniquement: {}",
                etudiant.getId(), nonLuesOnly);

        List<Notification> notifications = Boolean.TRUE.equals(nonLuesOnly) ?
                notificationService.getNotificationsNonLues(etudiant.getId()) :
                notificationService.getNotificationsParEtudiant(etudiant.getId());

        log.info("Nombre de notifications récupérées pour l'étudiant ID: {}: {}",
                etudiant.getId(), notifications.size());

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

    // ================== Rapports ==================

    @PostMapping("/rapports/upload")
    public ResponseEntity<Rapport> uploadRapport(@RequestParam("file") MultipartFile file) {
        Etudiant etudiant = getCurrentEtudiant();
        log.info("Téléversement d'un rapport pour l'étudiant ID: {}", etudiant.getId());
        try {
            Rapport rapport = fileStorageService.storeFile(file, etudiant.getId());
            log.info("Rapport téléversé avec succès, ID: {}, pour l'étudiant ID: {}",
                    rapport.getId(), etudiant.getId());
            return ResponseEntity.ok(rapport);
        } catch (IOException e) {
            log.error("Échec du téléversement du rapport pour l'étudiant ID: {}, erreur: {}",
                    etudiant.getId(), e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/rapports")
    public ResponseEntity<List<Rapport>> getRapports() {
        Etudiant etudiant = getCurrentEtudiant();
        log.debug("Récupération des rapports pour l'étudiant ID: {}", etudiant.getId());
        List<Rapport> rapports = fileStorageService.getRapportsByEtudiant(etudiant.getId());
        log.info("Nombre de rapports récupérés pour l'étudiant ID: {}: {}",
                etudiant.getId(), rapports.size());
        return ResponseEntity.ok(rapports);
    }

    // 🔥 NOUVEAU : téléchargement d’un rapport depuis /api/student/rapports/{id}/download
    @GetMapping("/rapports/{rapportId}/download")
    public ResponseEntity<ByteArrayResource> downloadRapport(@PathVariable Long rapportId) {
        log.debug("Téléchargement du rapport ID: {} pour l'étudiant courant", rapportId);
        try {
            Rapport rapport = fileStorageService.getFile(rapportId);
            log.info("Rapport ID: {} téléchargé avec succès", rapportId);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(rapport.getTypeFichier()))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + rapport.getNomFichier() + "\"")
                    .body(new ByteArrayResource(rapport.getData()));
        } catch (RuntimeException e) {
            log.error("Échec du téléchargement du rapport ID: {}, erreur: {}", rapportId, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }
}

