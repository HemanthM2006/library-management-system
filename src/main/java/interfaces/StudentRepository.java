package interfaces;

import model.Student;

import java.util.List;
import java.util.Optional;

/**
 * Abstraction for student persistence operations.
 */
public interface StudentRepository {

    boolean addStudent(Student student);

    Optional<Student> findById(String studentId);

    boolean updateStudent(Student student);

    boolean deleteStudent(String studentId);

    List<Student> findAll();

    boolean existsById(String studentId);

    List<Student> searchStudents(String term);
}
