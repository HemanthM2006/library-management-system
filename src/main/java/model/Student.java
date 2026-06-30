package model;

/**
 * Domain entity representing a student or teacher (member) in the library database.
 * Extends {@link LibraryEntity} for shared identity behavior.
 */
public class Student extends LibraryEntity {

    private String studentId;
    private String name;
    private String password;
    private String email;
    private String department;
    private String memberType; // "STUDENT" or "TEACHER"

    public Student() {
        this.memberType = "STUDENT";
    }

    public Student(String studentId, String name, String password, String email, String department) {
        this(studentId, name, password, email, department, "STUDENT");
    }

    public Student(String studentId, String name, String password, String email, String department, String memberType) {
        this.studentId = studentId;
        this.name = name;
        this.password = password;
        this.email = email;
        this.department = department;
        this.memberType = memberType != null ? memberType : "STUDENT";
    }

    @Override
    public String getId() {
        return studentId;
    }

    @Override
    public String getDisplayName() {
        return name;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getMemberType() {
        return memberType;
    }

    public void setMemberType(String memberType) {
        this.memberType = memberType;
    }

    @Override
    public String toString() {
        return String.format("Member{id='%s', name='%s', type='%s', dept='%s'}", studentId, name, memberType, department);
    }
}
