package edu.ntnu.idi.idatt.idatt2106_2026_09.service.leaderboard;

import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.classroom.ClassroomRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.leaderboard.LeaderboardResponse;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.classroom.ClassroomNotFoundException;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.classroom.Classroom;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 *  Leaderboard backend for calculating average classroom scores
 * 
 */
@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final ClassroomRepository classroomRepository;
   
    /**
     *  Get all pupils in a classroom
     * 
     * @param classromId Classroom Id
     * @return List of all registed pupils in a classroom
     */
    @Transactional
    public List<User> getPupils(UUID classromId) {
        Classroom classroom = getClassromById(classromId);
        return classroom.getPupils().stream().sorted((a, b) -> a.getUsername()
        .compareToIgnoreCase(b.getUsername())).toList();
    }

    /**
     *  Get all registed classrooms
     * 
     * @return List of all registed classrooms
     */
    @Transactional
    public List<Classroom> getClassrooms() {
        return classroomRepository.findAllByOrderByTitleAsc().stream().sorted((a, b) -> a.getTitle()
        .compareToIgnoreCase(b.getTitle())).toList();
    }

    /**
     *  Retrieves a classroom by ID
     * 
     * @param classromId Id of classroom to be found
     * @return Classroom object
     */
    public Classroom getClassromById(UUID classromId) {
        return classroomRepository.findById(classromId)
            .orElseThrow(() -> new ClassroomNotFoundException(classromId));
    }

    /**
     *  Calculates the average score of all registed classrooms
     * 
     * @return List of classrooms and average scores
     */
    @Transactional
    public List<LeaderboardResponse> getScores() {
        List<LeaderboardResponse> list = new ArrayList<>();
        List<Classroom> classroomList = getClassrooms();

        for(Classroom classroom : classroomList) {
            List<User> pupList = getPupils(classroom.getId());
            int classSize = pupList.size();

            if(classSize == 0){
                list.add(new LeaderboardResponse(classroom.getTitle(), 0));
                continue;
            }

            int score = 0;

            for(User user : pupList) {
                score+= user.getScore();
            }

            list.add(new LeaderboardResponse(classroom.getTitle(), (score/classSize)));
        }
        return list;
    }

    /**
     *  Finds title of the classroom a spesific user is registed to
     * 
     *  @param name Name of user
     *  @return Title of classroom if found, if not returns deafult name
     */
    @Transactional
    public String findClassroom(String name) {
        List<Classroom> classList = classroomRepository.findAllByPupilUsername(name);

        return classList.stream().map(Classroom::getTitle).collect(Collectors.joining(","));
    }


}
