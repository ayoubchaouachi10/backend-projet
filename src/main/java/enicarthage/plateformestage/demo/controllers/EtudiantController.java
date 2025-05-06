package enicarthage.plateformestage.demo.controllers;

import enicarthage.plateformestage.demo.dto.EtudiantUpdateDTO;
import enicarthage.plateformestage.demo.entities.Etudiant;
import enicarthage.plateformestage.demo.security.JwtAuthenticationFilter;
import enicarthage.plateformestage.demo.services.EtudiantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.extern.log4j.Log4j2;
import java.util.List;
import java.util.Optional;
@Log4j2
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/etudiants")
@RequiredArgsConstructor
public class EtudiantController {

    private final EtudiantService etudiantService;

    // 1. Récupérer tous les étudiants
    @GetMapping
    public List<Etudiant> getAllEtudiants() {
        return etudiantService.getAllEtudiants();
    }

    // 2. Récupérer un étudiant par ID
    @GetMapping("/{id}")
    public ResponseEntity<Etudiant> getEtudiantById(@PathVariable Long id) {
        return etudiantService.getEtudiantById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
        
    }

    // 3. Ajouter un nouvel étudiant
    @PostMapping
    public Etudiant createEtudiant(@Valid @RequestBody Etudiant etudiant) {
        return etudiantService.createEtudiant(etudiant);
        
    }

    // 4. Mettre à jour un étudiant (mises à jour partielles)
    @PatchMapping("/{id}")
    public ResponseEntity<Etudiant> updateEtudiant(@PathVariable Long id, @Valid @RequestBody EtudiantUpdateDTO updates) {
    	log.debug("Requête PATCH reçue pour ID: {}", id);
    	log.debug("Données reçues: {}", updates);
        try {
            Etudiant updatedEtudiant = etudiantService.updateEtudiant(id, updates);
            return ResponseEntity.ok(updatedEtudiant);
        } catch (RuntimeException e) {
        	log.error("Erreur dans updateEtudiant: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    // 5. Supprimer un étudiant
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEtudiant(@PathVariable Long id) {
        try {
            etudiantService.deleteEtudiant(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // 6. Trouver par spécialité
    @GetMapping("/specialite/{specialite}")
    public List<Etudiant> getBySpecialite(@PathVariable String specialite) {
        return etudiantService.getBySpecialite(specialite);
    }
}