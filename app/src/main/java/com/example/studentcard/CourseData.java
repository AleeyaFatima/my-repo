package com.example.studentcard;

import java.util.ArrayList;

/**
 * Local data source providing Fall 2026 BSAI 5 - Section A courses via ArrayList.
 */
public class CourseData {

    private static ArrayList<Course> courseList;

    /**
     * Returns the shared in-memory list of enrolled courses, initializing it on first access.
     */
    public static ArrayList<Course> getCourses() {
        if (courseList == null) {
            courseList = createSampleCourses();
        }
        return courseList;
    }

    /**
     * Resets the course list back to the default sample data.
     */
    public static void resetCourses() {
        courseList = createSampleCourses();
    }

    /**
     * Calculates total credit hours across all currently enrolled courses.
     */
    public static int getTotalCreditHours() {
        int total = 0;
        for (Course course : getCourses()) {
            total += course.getCreditHours();
        }
        return total;
    }

    private static ArrayList<Course> createSampleCourses() {
        ArrayList<Course> courses = new ArrayList<>();

        courses.add(new Course(
                "Artificial Neural Networks",
                "AIC 3501",
                "Muhammad Zeeshan",
                2,
                "Perceptrons, multilayer networks, backpropagation, activation functions, regularization, CNNs, and sequence models."
        ));

        courses.add(new Course(
                "Knowledge Representation and Reasoning",
                "AIC 3502",
                "Muhammad Azhar Manzoor",
                3,
                "Propositional and first-order logic, semantic networks, ontologies, description logics, and automated reasoning."
        ));

        courses.add(new Course(
                "Machine Learning",
                "AIC 3503",
                "Nisar Azim",
                2,
                "Supervised and unsupervised learning, regression, SVMs, decision trees, ensemble methods, clustering, and evaluation."
        ));

        courses.add(new Course(
                "Mobile Application Development",
                "AIC 4713",
                "Muhammad Azhar",
                3,
                "Android application development with Java and XML, RecyclerView, Fragments, TabLayout, Navigation Drawer, and menus."
        ));

        courses.add(new Course(
                "Lab: Artificial Neural Networks",
                "AICL 3501",
                "Muhammad Hasaan Mujtaba",
                1,
                "Hands-on implementation of neural networks, backpropagation, and deep learning architectures in Python."
        ));

        courses.add(new Course(
                "Lab: Machine Learning",
                "AICL 3503",
                "Ahsan Abbas",
                1,
                "Practical machine learning experiments covering preprocessing, model training, cross-validation, and tuning."
        ));

        courses.add(new Course(
                "Operating Systems",
                "CSC 3107",
                "Hamza Ahmad",
                2,
                "Processes, threads, CPU scheduling, synchronization, deadlocks, memory management, virtual memory, and file systems."
        ));

        courses.add(new Course(
                "Entrepreneurship",
                "CSC 3111",
                "Muhammad Usama Qureshi",
                2,
                "Opportunity identification, business model canvas, startup validation, pitching, financial planning, and venture growth."
        ));

        courses.add(new Course(
                "Lab: Operating Systems",
                "CSCL 3107",
                "Saba Adnan",
                1,
                "Practical lab sessions on Linux shell scripting, process creation, IPC, multithreading, and scheduling simulations."
        ));

        return courses;
    }
}
