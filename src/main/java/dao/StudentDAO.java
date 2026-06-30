package dao;

import interfaces.StudentRepository;
import model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link StudentRepository}.
 * Uses PreparedStatement for all queries to prevent SQL injection.
 */
public class StudentDAO extends AbstractDAO implements StudentRepository {

    private static final String INSERT_STUDENT =
            "INSERT INTO students (student_id, name, password, email, department, member_type) VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_ID =
            "SELECT student_id, name, password, email, department, member_type FROM students WHERE student_id = ?";

    private static final String UPDATE_STUDENT =
            "UPDATE students SET name = ?, password = ?, email = ?, department = ?, member_type = ? WHERE student_id = ?";

    private static final String DELETE_STUDENT =
            "DELETE FROM students WHERE student_id = ?";

    private static final String SELECT_ALL =
            "SELECT student_id, name, password, email, department, member_type FROM students ORDER BY student_id";

    private static final String COUNT_BY_ID =
            "SELECT COUNT(*) FROM students WHERE student_id = ?";

    private static final String SEARCH_STUDENTS =
            "SELECT student_id, name, password, email, department, member_type FROM students " +
                    "WHERE student_id LIKE ? OR name LIKE ? ORDER BY student_id";

    @Override
    public boolean addStudent(Student student) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_STUDENT)) {

            statement.setString(1, student.getStudentId());
            statement.setString(2, student.getName());
            statement.setString(3, student.getPassword());
            statement.setString(4, student.getEmail());
            statement.setString(5, student.getDepartment());
            statement.setString(6, student.getMemberType());

            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to add student: " + student.getStudentId(), ex);
        }
    }

    @Override
    public Optional<Student> findById(String studentId) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID)) {

            statement.setString(1, studentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRowToStudent(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to find student: " + studentId, ex);
        }
    }

    @Override
    public boolean updateStudent(Student student) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_STUDENT)) {

            statement.setString(1, student.getName());
            statement.setString(2, student.getPassword());
            statement.setString(3, student.getEmail());
            statement.setString(4, student.getDepartment());
            statement.setString(5, student.getMemberType());
            statement.setString(6, student.getStudentId());

            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to update student: " + student.getStudentId(), ex);
        }
    }

    @Override
    public boolean deleteStudent(String studentId) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_STUDENT)) {

            statement.setString(1, studentId);
            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to delete student: " + studentId, ex);
        }
    }

    @Override
    public List<Student> findAll() {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            return mapResultSetToList(resultSet);
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to retrieve all students", ex);
        }
    }

    @Override
    public boolean existsById(String studentId) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(COUNT_BY_ID)) {

            statement.setString(1, studentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to check student existence: " + studentId, ex);
        }
    }

    @Override
    public List<Student> searchStudents(String term) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SEARCH_STUDENTS)) {

            String wildcard = "%" + term + "%";
            statement.setString(1, wildcard);
            statement.setString(2, wildcard);

            try (ResultSet resultSet = statement.executeQuery()) {
                return mapResultSetToList(resultSet);
            }
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to search students for: " + term, ex);
        }
    }

    private Student mapRowToStudent(ResultSet resultSet) throws SQLException {
        return new Student(
                resultSet.getString("student_id"),
                resultSet.getString("name"),
                resultSet.getString("password"),
                resultSet.getString("email"),
                resultSet.getString("department"),
                resultSet.getString("member_type")
        );
    }

    private List<Student> mapResultSetToList(ResultSet resultSet) throws SQLException {
        List<Student> students = new ArrayList<>();
        while (resultSet.next()) {
            students.add(mapRowToStudent(resultSet));
        }
        return students;
    }
}
