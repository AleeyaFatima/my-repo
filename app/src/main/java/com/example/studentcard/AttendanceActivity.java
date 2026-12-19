package com.example.studentcard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;

/**
 * Attendance screen displaying per-course attendance statistics derived from CourseData.
 */
public class AttendanceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        MaterialToolbar toolbar = findViewById(R.id.toolbarAttendance);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        LinearLayout container = findViewById(R.id.attendanceContainer);
        LayoutInflater inflater = LayoutInflater.from(this);

        ArrayList<Course> courses = new DatabaseHelper(this).getAllCourses();
        int[] attendedSamples = {28, 27, 29, 28, 14, 13, 26, 28, 14};
        int[] totalSamples = {30, 30, 30, 30, 15, 15, 30, 30, 15};

        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            int attended = attendedSamples[i % attendedSamples.length];
            int totalClasses = totalSamples[i % totalSamples.length];
            int percent = (attended * 100) / totalClasses;

            View itemView = inflater.inflate(R.layout.item_attendance, container, false);
            TextView tvCode = itemView.findViewById(R.id.tvAttendanceCode);
            TextView tvCourse = itemView.findViewById(R.id.tvAttendanceCourse);
            TextView tvClasses = itemView.findViewById(R.id.tvAttendanceClasses);
            TextView tvPercent = itemView.findViewById(R.id.tvAttendancePercent);

            tvCode.setText(course.getCourseCode());
            tvCourse.setText(course.getCourseName());
            tvClasses.setText("Attended: " + attended + " / " + totalClasses + " classes");
            tvPercent.setText(percent + "%");

            container.addView(itemView);
        }
    }
}
