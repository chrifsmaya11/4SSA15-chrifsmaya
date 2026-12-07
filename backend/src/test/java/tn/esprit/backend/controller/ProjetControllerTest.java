package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.dto.ProjetDto;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetControllerTest {

    @Mock
    IProjetService projetService;

    @InjectMocks
    ProjetController controller;

    @Test
    void addProjetUtiliseLeSujetDuDto() {
        when(projetService.addProjet(any(Projet.class))).thenAnswer(i -> i.getArgument(0));
        Projet result = controller.addProjet(new ProjetDto(null, "DevOps"));
        assertEquals("DevOps", result.getSujet());
    }

    @Test
    void updateProjetConserveLId() {
        when(projetService.updateProjet(any(Projet.class))).thenAnswer(i -> i.getArgument(0));
        Projet result = controller.updateProjet(new ProjetDto(5L, "Nouveau"));
        assertEquals(5L, result.getId());
    }

    @Test
    void getAllRenvoieLaListe() {
        when(projetService.getAllProjets()).thenReturn(List.of(new Projet()));
        assertEquals(1, controller.getAllProjets().size());
    }

    @Test
    void deleteAppelleLeService() {
        controller.deleteProjet(3L);
        verify(projetService).deleteProjet(3L);
    }
}
