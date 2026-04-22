package edu.ntnu.idi.idatt.idatt2106_2026_09.service.game;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public Optional<NewsQuarterTask> findNewsQuarterByLevel(int level) {
        if (level == 1) {
            return Optional.of(new NewsQuarterTask(1, "Nyhetskvartalet", "Finn den ekte!", "#8BEB75",
                    List.of(new NewsArticle("Tittel", "Tekst", "Kilde", false))));
        }
        return Optional.empty();
    }
}