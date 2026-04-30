package edu.ntnu.idi.idatt.idatt2106_2026_09.service.leaderboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.leaderboard.LeaderboardResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.classroom.Classroom;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.classroom.ClassroomRepository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class LeaderboardServiceTest {
    
   @Mock
   private ClassroomRepository classroomRepository;

   @InjectMocks
   private LeaderboardService leaderboardService;

    @Test
    void getPupils_shouldReturnListOfUsers() throws Exception {
        UUID id = UUID.randomUUID();
        Classroom classroom = new Classroom();
        classroom.setId(id);

        User user1 = new User();
        user1.setUsername("Pelle");

        User user2 = new User();
        user2.setUsername("Polle");

        classroom.getPupils().add(user1);
        classroom.getPupils().add(user2);

        when(classroomRepository.findById(id)).thenReturn(Optional.of(classroom));

        List<User> result = leaderboardService.getPupils(id);
        assertEquals("Pelle", result.get(0).getUsername());
        assertEquals("Polle", result.get(1).getUsername());
    }

    @Test
    void getClassroms_shouldRetrunListOfClassrooms () throws Exception {
        Classroom classroom1 = new Classroom();
        classroom1.setTitle("Klasse 1A");

        Classroom classroom2 = new Classroom();
        classroom1.setTitle("Klasse 3B");

        when(classroomRepository.findAllByOrderByTitleAsc()).thenReturn(List.of(classroom1,classroom2));

        List<Classroom> result = classroomRepository.findAllByOrderByTitleAsc();
        assertEquals(classroom1, result.get(0));
        assertEquals(classroom2, result.get(1));
    }

    @Test
    void getClassromById_shoudReturnClassroom() throws Exception {
        UUID id = UUID.randomUUID();
        Classroom classroom = new Classroom();
        classroom.setId(id);
        classroom.setTitle("Test");

        when(classroomRepository.findById(id))
        .thenReturn(Optional.of(classroom));

        Classroom result = leaderboardService.getClassromById(id);

        assertEquals("Test", result.getTitle());
    }

    @Test
    void getScores_shoudRetrunListOfLeaderboardResponse() throws Exception {
        User u1 = new User();
        u1.setScore(117);
        u1.setUsername("Pelle");
        User u2 = new User();
        u2.setScore(27);
        u2.setUsername("Polle");

        Classroom classroom = new Classroom();
        classroom.getPupils().add(u1);
        classroom.getPupils().add(u2);

        when(classroomRepository.findAllByOrderByTitleAsc())
        .thenReturn(List.of(classroom));

        when(classroomRepository.findById(classroom.getId()))
        .thenReturn(Optional.of(classroom));

        List<LeaderboardResponse> result = leaderboardService.getScores();

        assertEquals((144/2), result.get(0).score());
    }

    @Test
    void findClassroom_shoudReturnStringClassrooms() throws Exception {
        Classroom c1 = new Classroom();
        c1.setTitle("Klasse 1B");
        Classroom c2 = new Classroom();
        c2.setTitle("Klasse 3A");

        when(classroomRepository.findAllByPupilUsername("Pelle")).thenReturn(List.of(c1, c2));

        String result = leaderboardService.findClassroom("Pelle");

        assertEquals("Klasse 1B,Klasse 3A", result);
    }
}
