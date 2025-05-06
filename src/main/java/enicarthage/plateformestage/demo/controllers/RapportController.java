package enicarthage.plateformestage.demo.controllers;

import enicarthage.plateformestage.demo.entities.Rapport;
import enicarthage.plateformestage.demo.services.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Log4j2
@RestController
@RequestMapping("/api/rapports")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class RapportController {
    private final FileStorageService fileStorageService;

    @PostMapping("/upload/{etudiantId}")
    public Rapport uploadFile(
            @RequestParam("file") MultipartFile file,
            @PathVariable Long etudiantId) throws IOException {
        log.debug("Tentative d'upload pour étudiant ID: {}", etudiantId);
        Rapport rapport = fileStorageService.storeFile(file, etudiantId);
        log.info("Rapport téléversé avec succès, ID: {}, pour étudiant ID: {}", rapport.getId(), etudiantId);
        return rapport;
    }

    @GetMapping("/download/{fileId}")
    public ResponseEntity<ByteArrayResource> downloadFile(@PathVariable Long fileId) {
        log.debug("Téléchargement du rapport ID: {}", fileId);
        try {
            Rapport rapport = fileStorageService.getFile(fileId);
            log.info("Rapport téléchargé avec succès, ID: {}", fileId);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(rapport.getTypeFichier()))
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + rapport.getNomFichier() + "\"")
                    .body(new ByteArrayResource(rapport.getData()));
        } catch (RuntimeException e) {
            log.error("Échec du téléchargement du rapport ID: {}, erreur: {}", fileId, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @GetMapping("/etudiant/{etudiantId}")
    public ResponseEntity<?> getRapportsByEtudiant(@PathVariable Long etudiantId) {
        log.debug("Récupération des rapports pour l'étudiant ID: {}", etudiantId);
        try {
            List<Rapport> rapports = fileStorageService.getRapportsByEtudiant(etudiantId);
            if (rapports.isEmpty()) {
                log.warn("Aucun rapport trouvé pour l'étudiant ID: {}", etudiantId);
                return ResponseEntity.status(HttpStatus.NO_CONTENT).body("Aucun rapport trouvé");
            }
            log.info("Nombre de rapports récupérés pour l'étudiant ID: {}: {}", etudiantId, rapports.size());
            return ResponseEntity.ok(rapports);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des rapports pour l'étudiant ID: {}, erreur: {}", etudiantId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur serveur: " + e.getMessage());
        }
    }

    @PatchMapping("/{rapportId}/statut")
    public Rapport updateStatutRapport(
            @PathVariable Long rapportId,
            @RequestParam Rapport.StatutRapport statut) {
        log.info("Mise à jour du statut du rapport ID: {} à {}", rapportId, statut);
        Rapport updatedRapport = fileStorageService.updateStatutRapport(rapportId, statut);
        log.info("Statut du rapport ID: {} mis à jour avec succès", rapportId);
        return updatedRapport;
    }
}