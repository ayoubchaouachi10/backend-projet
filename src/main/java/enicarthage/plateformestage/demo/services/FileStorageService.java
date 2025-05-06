
package enicarthage.plateformestage.demo.services;

import enicarthage.plateformestage.demo.entities.Rapport;
import enicarthage.plateformestage.demo.entities.Etudiant;
import enicarthage.plateformestage.demo.repositories.RapportRepository;
import lombok.RequiredArgsConstructor;
import enicarthage.plateformestage.demo.repositories.EtudiantRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class FileStorageService {
    private final RapportRepository rapportRepository;
    private final EtudiantRepository etudiantRepository;

    public Rapport storeFile(MultipartFile file, Long etudiantId) throws IOException {
        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé"));

        String fileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        
        Rapport rapport = Rapport.builder()
                .nomFichier(fileName)
                .typeFichier(file.getContentType())
                .data(file.getBytes())
                .tailleFichier(file.getSize())
                .etudiant(etudiant)
                .build();
        
        return rapportRepository.save(rapport);
    }

    public Rapport getFile(Long fileId) {
        return rapportRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("Fichier non trouvé avec l'id: " + fileId));
    }
    
    public List<Rapport> getRapportsByEtudiant(Long etudiantId) {
        return rapportRepository.findByEtudiantId(etudiantId);
    }
    
    public Rapport updateStatutRapport(Long rapportId, Rapport.StatutRapport nouveauStatut) {
        Rapport rapport = rapportRepository.findById(rapportId)
                .orElseThrow(() -> new RuntimeException("Rapport non trouvé"));
        rapport.setStatut(nouveauStatut);
        return rapportRepository.save(rapport);
    }
}