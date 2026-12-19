package com.example.studentcard;

/**
 * Model class representing a university course in the SZABIST Student Portal.
 */
public class Course {
    private long id;
    private String courseName;
    private String courseCode;
    private String instructorName;
    private int creditHours;
    private String courseDescription;

    public Course(String courseName, String courseCode, String instructorName, int creditHours, String courseDescription) {
        this(-1, courseName, courseCode, instructorName, creditHours, courseDescription);
    }

    public Course(long id, String courseName, String courseCode, String instructorName, int creditHours, String courseDescription) {
        this.id = id;
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.instructorName = instructorName;
        this.creditHours = creditHours;
        this.courseDescription = courseDescription;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public void setInstructorName(String instructorName) {
        this.instructorName = instructorName;
    }

    public int getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(int creditHours) {
        this.creditHours = creditHours;
    }

    public String getCourseDescription() {
        return courseDescription;
    }

    public void setCourseDescription(String courseDescription) {
        this.courseDescription = courseDescription;
    }
}
