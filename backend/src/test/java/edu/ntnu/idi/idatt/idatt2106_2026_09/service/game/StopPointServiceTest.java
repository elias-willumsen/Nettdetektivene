package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.stopPoint.StopPointResponseStripped;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop.CompletedStop;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop.CompletedStopPointStripped;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop.StopPointStripped;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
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
        User user = user("pupil", SystemRole.PUPIL);
        when(stopPointRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());
        when(completedStopRepository.findByIdUsername("pupil")).thenReturn(List.of());

        List<StopPointResponseStripped> result = stopPointService.getPathStops(user);

        assertTrue(result.isEmpty());
        verify(stopPointRepository).findAllByOrderBySortOrderAsc();
        verify(completedStopRepository).findByIdUsername("pupil");
    }

    @Test
    void getPathStops_shouldUnlockCompletedStopsAndTheNextStop() {
        User user = user("pupil", SystemRole.PUPIL);
        UUID completedStopId = UUID.randomUUID();
        UUID remainingStopId = UUID.randomUUID();

        StopPointStripped completedStop = stopPoint(completedStopId, "Stop 1", "/assets/stop-1.png", 1);
        StopPointStripped remainingStop = stopPoint(remainingStopId, "Stop 2", "/assets/stop-2.png", 2);

        when(stopPointRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of(completedStop, remainingStop));
        when(completedStopRepository.findByIdUsername("pupil")).thenReturn(List.of(
                completedStop("pupil", completedStop)
        ));

        List<StopPointResponseStripped> result = stopPointService.getPathStops(user);

        assertEquals(2, result.size());
        assertEquals(new StopPointResponseStripped("Stop 1", "/assets/stop-1.png", false), result.get(0));
        assertEquals(new StopPointResponseStripped("Stop 2", "/assets/stop-2.png", false), result.get(1));
    }

    @Test
    void getPathStops_shouldKeepInsertedStopsBeforeProgressUnlocked() {
        User user = user("pupil", SystemRole.PUPIL);
        StopPointStripped firstStop = stopPoint(UUID.randomUUID(), "Stop 1", "/assets/stop-1.png", 1);
        StopPointStripped insertedStop = stopPoint(UUID.randomUUID(), "Inserted Stop", "/assets/stop-inserted.png", 2);
        StopPointStripped completedStop = stopPoint(UUID.randomUUID(), "Stop 2", "/assets/stop-2.png", 3);
        StopPointStripped nextStop = stopPoint(UUID.randomUUID(), "Stop 3", "/assets/stop-3.png", 4);
        StopPointStripped lockedStop = stopPoint(UUID.randomUUID(), "Stop 4", "/assets/stop-4.png", 5);

        when(stopPointRepository.findAllByOrderBySortOrderAsc()).thenReturn(
                List.of(firstStop, insertedStop, completedStop, nextStop, lockedStop)
        );
        when(completedStopRepository.findByIdUsername("pupil")).thenReturn(List.of(
                completedStop("pupil", firstStop),
                completedStop("pupil", completedStop)
        ));

        List<StopPointResponseStripped> result = stopPointService.getPathStops(user);

        assertEquals(List.of(
                new StopPointResponseStripped("Stop 1", "/assets/stop-1.png", false),
                new StopPointResponseStripped("Inserted Stop", "/assets/stop-inserted.png", false),
                new StopPointResponseStripped("Stop 2", "/assets/stop-2.png", false),
                new StopPointResponseStripped("Stop 3", "/assets/stop-3.png", false),
                new StopPointResponseStripped("Stop 4", "/assets/stop-4.png", true)
        ), result);
    }

    private StopPointStripped stopPoint(UUID id, String title, String assetUrl, int sortOrder) {
        return new StopPointStripped(id, title, assetUrl, sortOrder);
    }

    private CompletedStopPointStripped completedStop(String username, StopPointStripped stopPoint) {
        CompletedStopPointStripped completedStop = new CompletedStopPointStripped();
        completedStop.setId(new CompletedStop(username, stopPoint.getId()));
        completedStop.setStop(stopPoint);
        return completedStop;
    }

    private User user(String username, SystemRole role) {
        User user = new User();
        user.setUsername(username);
        user.setRole(role);
        return user;
    }
}