/*package enicarthage.plateformestage.demo.services;

import enicarthage.plateformestage.demo.entities.Etudiant;
import enicarthage.plateformestage.demo.entities.Notification;
import enicarthage.plateformestage.demo.entities.NotificationType;
import enicarthage.plateformestage.demo.entities.Rapport;
import enicarthage.plateformestage.demo.repositories.EtudiantRepository;
import enicarthage.plateformestage.demo.repositories.NotificationRepository;
import enicarthage.plateformestage.demo.repositories.RapportRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceTests {

    @Mock
    private EtudiantRepository etudiantRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private RapportRepository rapportRepository;

    @InjectMocks
    private EtudiantService etudiantService;

    @InjectMocks
    private NotificationService notificationService;

    @InjectMocks
    private FileStorageService fileStorageService;

    @Test
    void testCreateEtudiant() {
        // Arrange
        Etudiant etudiant = Etudiant.builder()
                .numeroInscription("INS123")
                .fullName("Jean Dupont")
                .specialite("Informatique")
                .niveau("3")
                .statut("en cours")
                .email("jean.dupont@example.com")
                .build();
        when(etudiantRepository.save(any(Etudiant.class))).thenReturn(etudiant);

        // Act
        Etudiant savedEtudiant = etudiantService.createEtudiant(etudiant);

        // Assert
        assertNotNull(savedEtudiant);
        assertEquals("INS123", savedEtudiant.getNumeroInscription());
        assertEquals("Jean Dupont", savedEtudiant.getFullName());
        verify(etudiantRepository, times(1)).save(etudiant);
    }

    @Test
    void testCreerNotification() {
        // Arrange
        Etudiant etudiant = Etudiant.builder()
                .id(1L)
                .email("jean.dupont@example.com")
                .build();
        Notification notification = Notification.builder()
                .titre("Rappel")
                .message("Soumettez votre rapport")
                .type(NotificationType.RAPPEL)
                .etudiant(etudiant)
                .build();
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(etudiant));
        when(notificationRepository.save(any(Notification.class))).thenReturn(notification);

        // Act
        Notification createdNotification = notificationService.creerNotification(
                1L, "Rappel", "Soumettez votre rapport", NotificationType.RAPPEL);

        // Assert
        assertNotNull(createdNotification);
        assertEquals("Rappel", createdNotification.getTitre());
        assertEquals(NotificationType.RAPPEL, createdNotification.getType());
        verify(etudiantRepository, times(1)).findById(1L);
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    @Test
    void testStoreFile() throws IOException {
        // Arrange
        Etudiant etudiant = Etudiant.builder()
                .id(1L)
                .email("jean.dupont@example.com")
                .build();
        MultipartFile file = new MockMultipartFile(
                "file", "rapport.pdf", "application/pdf", "Contenu du fichier".getBytes());
        Rapport rapport = Rapport.builder()
                .nomFichier("rapport.pdf")
                .typeFichier("application/pdf")
                .tailleFichier(file.getSize())
                .data(file.getBytes())
                .etudiant(etudiant)
                .build();
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(etudiant));
        when(rapportRepository.save(any(Rapport.class))).thenReturn(rapport);

        // Act
        Rapport storedRapport = fileStorageService.storeFile(file, 1L);

        // Assert
        assertNotNull(storedRapport);
        assertEquals("rapport.pdf", storedRapport.getNomFichier());
        assertEquals("application/pdf", storedRapport.getTypeFichier());
        verify(etudiantRepository, times(1)).findById(1L);
        verify(rapportRepository, times(1)).save(any(Rapport.class));
    }
} */