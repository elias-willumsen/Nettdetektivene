package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.stopPoint.StopPointResponseStripped;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.enums.SystemRole;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop.StopPointStripped;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.CompletedStopRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.StopPointRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Collectors;

/**
 * Service to fulfill the API request to get what stops a player has unlocked.
 * This also takes into account, that stops that are added before an already completed stop,
 * also is unlocked, and the fact that the start, also is unlocked.
 */
@Service
@RequiredArgsConstructor
public class StopPointService {

  private final StopPointRepository pathStopRepository;
  private final CompletedStopRepository completedStopRepository;

  /**
   * Method to fulfill the API request to get what stops a player has unlocked.
   * This also takes into account, that stops that are added before an already completed stop,
   * also is unlocked, and the fact that the start, also is unlocked.
   */
  public List<StopPointResponseStripped> getPathStops(User user) {
    List<StopPointStripped> orderedStops = pathStopRepository.findAllByOrderBySortOrderAsc();

    if (user.getRole() == SystemRole.TEACHER) {
      return orderedStops.stream()
              .map(pathStop -> new StopPointResponseStripped(
                      pathStop.getTitle(),
                      pathStop.getAssetUrl(),
                      false
              ))
              .toList();
    }

    String username = user.getUsername();
    Set<UUID> completedStopIds = completedStopRepository.findByIdUsername(username)
            .stream()
            .map(completedStop -> completedStop.getStop().getId())
            .collect(Collectors.toSet());
    int highestCompletedIndex = -1;

    for (int i = 0; i < orderedStops.size(); i++) {
      if (completedStopIds.contains(orderedStops.get(i).getId())) {
        highestCompletedIndex = i;
      }
    }

    int unlockedThroughIndex = highestCompletedIndex + 1;

    return IntStream.range(0, orderedStops.size())
            .mapToObj(stopIndex -> {
              StopPointStripped pathStop = orderedStops.get(stopIndex);
              boolean locked = stopIndex > unlockedThroughIndex;

              return new StopPointResponseStripped(
                      pathStop.getTitle(),
                      pathStop.getAssetUrl(),
                      locked
              );
            })
            .toList();
  }
}
