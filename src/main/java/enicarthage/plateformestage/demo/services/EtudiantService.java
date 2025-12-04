package enicarthage.plateformestage.demo.services;

import enicarthage.plateformestage.demo.dto.EtudiantUpdateDTO;
import enicarthage.plateformestage.demo.entities.Etudiant;
import enicarthage.plateformestage.demo.repositories.EtudiantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;

    public List<Etudiant> getAllEtudiants() {
        return etudiantRepository.findAll();
    }

    public Optional<Etudiant> getEtudiantById(Long id) {
        return etudiantRepository.findById(id);
    }

    public Optional<Etudiant> getEtudiantByEmail(String email) {
        return etudiantRepository.findByEmail(email);
    }

    public Etudiant createEtudiant(Etudiant etudiant) {
        return etudiantRepository.save(etudiant);
    }

    public List<Etudiant> getBySpecialite(String specialite) {
        return etudiantRepository.findBySpecialite(specialite);
    }

    // ---- UPDATE par ID (admin) ----
    public Etudiant updateEtudiant(Long id, EtudiantUpdateDTO updates) {
        Etudiant etudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé"));
        applyUpdates(etudiant, updates);
        return etudiantRepository.save(etudiant);
    }

    // ---- UPDATE par Email (étudiant connecté) ----
    public Etudiant updateEtudiantForEmail(String email, EtudiantUpdateDTO updates) {
        Etudiant etudiant = etudiantRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé pour l'email : " + email));
        applyUpdates(etudiant, updates);
        return etudiantRepository.save(etudiant);
    }

    // ---- LOGIQUE COMMUNE ----
    private void applyUpdates(Etudiant etudiant, EtudiantUpdateDTO updates) {

        if (updates.getFullName() != null) {
            etudiant.setFullName(updates.getFullName());
        }

        if (updates.getSpecialite() != null) {
            etudiant.setSpecialite(updates.getSpecialite());
        }

        if (updates.getStatut() != null) {
            etudiant.setStatut(updates.getStatut());
        }

        if (updates.getTypeStage() != null) {
            etudiant.setTypeStage(updates.getTypeStage());
        }

        if (updates.getNiveau() != null) {
            etudiant.setNiveau(updates.getNiveau());
        }

        if (updates.getDateDebutStage() != null) {
            etudiant.setDateDebutStage(updates.getDateDebutStage());
        }

        if (updates.getDateFinStage() != null) {
            etudiant.setDateFinStage(updates.getDateFinStage());
        }

        if (updates.getNomEntreprise() != null) {
            etudiant.setNomEntreprise(updates.getNomEntreprise());
        }

        if (updates.getTuteurEntreprise() != null) {
            etudiant.setTuteurEntreprise(updates.getTuteurEntreprise());
        }

        if (updates.getEmailTuteur() != null) {
            etudiant.setEmailTuteur(updates.getEmailTuteur());
        }

        if (updates.getTelephone() != null) {
            etudiant.setTelephone(updates.getTelephone());
        }
    }

    public void deleteEtudiant(Long id) {
        if (!etudiantRepository.existsById(id)) {
            throw new RuntimeException("Étudiant non trouvé avec l'ID : " + id);
        }
        etudiantRepository.deleteById(id);
    }
}
