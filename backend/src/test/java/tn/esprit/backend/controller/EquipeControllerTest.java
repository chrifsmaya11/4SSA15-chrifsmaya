package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.dto.EquipeDto;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipeControllerTest {

    @Mock
    IEquipeService equipeService;

    @InjectMocks
    EquipeController controller;

    @Test
    void addEquipeUtiliseLesChampsDuDto() {
        when(equipeService.addEquipe(any(Equipe.class))).thenAnswer(i -> i.getArgument(0));
        Equipe result = controller.addEquipe(new EquipeDto(null, "Equipe A", "DevOps"));
        assertEquals("Equipe A", result.getNom());
        assertEquals("DevOps", result.getSpecialite());
    }

    @Test
    void updateEquipeModifieLEquipeExistante() {
        Equipe existante = new Equipe();
        when(equipeService.getEquipeById(2L)).thenReturn(existante);
        when(equipeService.updateEquipe(any(Equipe.class))).thenAnswer(i -> i.getArgument(0));
        Equipe result = controller.updateEquipe(new EquipeDto(2L, "Equipe B", "Java"));
        assertEquals("Equipe B", result.getNom());
        assertEquals("Java", result.getSpecialite());
    }

    @Test
    void deleteAppelleLeService() {
        controller.deleteEquipe(3L);
        verify(equipeService).deleteEquipe(3L);
    }

    @Test
    void getByIdEtGetAll() {
        Equipe e = new Equipe();
        when(equipeService.getEquipeById(1L)).thenReturn(e);
        when(equipeService.getAllEquipes()).thenReturn(List.of(e));
        assertEquals(e, controller.getEquipeById(1L));
        assertEquals(1, controller.getAllEquipes().size());
    }

    @Test
    void routesDeRelations() {
        Equipe e = new Equipe();
        when(equipeService.getEquipesByEntreprise(1L)).thenReturn(List.of(e));
        when(equipeService.assignEquipeToEntreprise(2L, 1L)).thenReturn(e);
        when(equipeService.assignEquipeToProjet(2L, 4L)).thenReturn(e);
        assertEquals(1, controller.getEquipesByEntreprise(1L).size());
        assertEquals(e, controller.assignEquipeToEntreprise(2L, 1L));
        assertEquals(e, controller.assignEquipeToProjet(2L, 4L));
    }
}
