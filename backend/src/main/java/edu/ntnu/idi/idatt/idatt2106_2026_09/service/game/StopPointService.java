package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.stopPoint.StopPointResponseStripped;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.CompletedStopRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.game.StopPointRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StopPointService {

  private final StopPointRepository pathStopRepository;
  private final CompletedStopRepository completedStopRepository;

  public List<StopPointResponseStripped> getPathStops(String username) {
    Set<UUID> completedStopIds = completedStopRepository.findByIdUsername(username)
            .stream()
            .map(completedStop -> completedStop.getStop().getId())
            .collect(Collectors.toSet());

    return pathStopRepository.findAll()
            .stream()
            .map(pathStop -> new StopPointResponseStripped(
                    pathStop.getTitle(),
                    pathStop.getAssetUrl(),
                    completedStopIds.contains(pathStop.getId())
            ))
            .toList();
  }
}
