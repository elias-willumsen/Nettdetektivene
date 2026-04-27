package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.stopPoint.StopPointResponseStripped;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop.CompletedStopId;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop.CompletedStopPointStripped;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop.StopPointStripped;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.CompletedStopRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.StopPointRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StopPointServiceTest {

    private StopPointRepository stopPointRepository;
    private CompletedStopRepository completedStopRepository;
    private StopPointService stopPointService;

    @BeforeEach
    void setUp() {
        stopPointRepository = mock(StopPointRepository.class);
        completedStopRepository = mock(CompletedStopRepository.class);
        stopPointService = new StopPointService(stopPointRepository, completedStopRepository);
    }

    @Test
    void getPathStops_shouldReturnEmptyListWhenNoStopsExist() {
        when(stopPointRepository.findAll()).thenReturn(List.of());
        when(completedStopRepository.findByIdUsername("pupil")).thenReturn(List.of());

        List<StopPointResponseStripped> result = stopPointService.getPathStops("pupil");

        assertTrue(result.isEmpty());
        verify(stopPointRepository).findAll();
        verify(completedStopRepository).findByIdUsername("pupil");
    }

    @Test
    void getPathStops_shouldMapMultipleStopsAndMarkCompletedOnesAsLocked() {
        UUID completedStopId = UUID.randomUUID();
        UUID remainingStopId = UUID.randomUUID();

        StopPointStripped completedStop = stopPoint(completedStopId, "Stop 1", "/assets/stop-1.png");
        StopPointStripped remainingStop = stopPoint(remainingStopId, "Stop 2", "/assets/stop-2.png");

        when(stopPointRepository.findAll()).thenReturn(List.of(completedStop, remainingStop));
        when(completedStopRepository.findByIdUsername("pupil")).thenReturn(List.of(
                completedStop("pupil", completedStop)
        ));

        List<StopPointResponseStripped> result = stopPointService.getPathStops("pupil");

        assertEquals(2, result.size());
        assertEquals(new StopPointResponseStripped("Stop 1", "/assets/stop-1.png", true), result.get(0));
        assertEquals(new StopPointResponseStripped("Stop 2", "/assets/stop-2.png", false), result.get(1));
    }

    private StopPointStripped stopPoint(UUID id, String title, String assetUrl) {
        return new StopPointStripped(id, title, assetUrl);
    }

    private CompletedStopPointStripped completedStop(String username, StopPointStripped stopPoint) {
        CompletedStopPointStripped completedStop = new CompletedStopPointStripped();
        completedStop.setId(new CompletedStopId(username, stopPoint.getId()));
        completedStop.setStop(stopPoint);
        return completedStop;
    }
}
