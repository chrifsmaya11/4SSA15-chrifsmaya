package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.dto.EntrepriseDto;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntrepriseControllerTest {

    @Mock
    IEntrepriseService entrepriseService;

    @InjectMocks
    EntrepriseController controller;

    @Test
    void addEntrepriseUtiliseLesChampsDuDto() {
        when(entrepriseService.addEntreprise(any(Entreprise.class))).thenAnswer(i -> i.getArgument(0));
        Entreprise result = controller.addEntreprise(new EntrepriseDto(null, "ESPRIT", "Tunis"));
        assertEquals("ESPRIT", result.getNom());
        assertEquals("Tunis", result.getAdresse());
    }

    @Test
    void updateEntrepriseMetAJourLesChamps() {
        Entreprise existante = new Entreprise();
        existante.setId(5L);
        lenient().when(entrepriseService.getEntrepriseById(5L)).thenReturn(existante);
        when(entrepriseService.updateEntreprise(any(Entreprise.class))).thenAnswer(i -> i.getArgument(0));
        Entreprise result = controller.updateEntreprise(new EntrepriseDto(5L, "Nouveau", "Sfax"));
        assertEquals("Nouveau", result.getNom());
        assertEquals("Sfax", result.getAdresse());
    }
}
