package com.example.studentcard;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;

/**
 * Courses tab fragment displaying the SQLite-backed RecyclerView list of enrolled courses
 * with live search, Add Course FAB, Context Menu (long-press), Popup Menu (three-dot icon),
 * and Undo Snackbar on deletion.
 */
public class CoursesFragment extends Fragment implements CourseAdapter.OnCourseActionListener {

    private DatabaseHelper dbHelper;
    private ArrayList<Course> courses;
    private CourseAdapter adapter;
    private RecyclerView rvCourses;
    private TextView tvCoursesSummary;
    private TextView tvEmptyCourses;
    private TextInputEditText etSearchCourse;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_courses, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvCourses = view.findViewById(R.id.rvCourses);
        tvCoursesSummary = view.findViewById(R.id.tvCoursesSummary);
        tvEmptyCourses = view.findViewById(R.id.tvEmptyCourses);
        etSearchCourse = view.findViewById(R.id.etSearchCourse);
        FloatingActionButton fabAddCourse = view.findViewById(R.id.fabAddCourse);

        dbHelper = new DatabaseHelper(requireContext());
        courses = dbHelper.getAllCourses();
        adapter = new CourseAdapter(courses, this);

        rvCourses.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCourses.setAdapter(adapter);
        updateSummary();

        etSearchCourse.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s != null ? s.toString() : "");
                updateSummary();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        fabAddCourse.setOnClickListener(v -> showAddCourseDialog());
    }

    @Override
    public void onResume() {
        super.onResume();
        if (dbHelper != null && adapter != null) {
            adapter.replaceCourses(dbHelper.getAllCourses());
            updateSummary();
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int position = adapter.getSelectedPosition();
        Course course = adapter.getCourseAt(position);
        if (course == null) {
            return super.onContextItemSelected(item);
        }

        int itemId = item.getItemId();
        if (itemId == R.id.context_view_details) {
            onViewDetails(course, position);
            return true;
        } else if (itemId == R.id.context_edit_course) {
            onEditCourse(course, position);
            return true;
        } else if (itemId == R.id.context_delete_course) {
            onDeleteCourse(course, position);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    public void onCourseClick(Course course, int position) {
        showCourseDetailsDialog(course);
    }

    @Override
    public void onViewDetails(Course course, int position) {
        showCourseDetailsDialog(course);
    }

    @Override
    public void onEditCourse(Course course, int position) {
        showEditCourseDialog(course, position);
    }

    @Override
    public void onDeleteCourse(Course course, int position) {
        showDeleteConfirmationDialog(course, position);
    }

    private void showCourseDetailsDialog(Course course) {
        String message = "Course Code: " + course.getCourseCode()
                + "\nInstructor: " + course.getInstructorName()
                + "\nCredit Hours: " + course.getCreditHours()
                + "\n\nDescription:\n" + course.getCourseDescription();

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(course.getCourseName())
                .setMessage(message)
                .setPositiveButton("Close", null)
                .show();
    }

    private void showAddCourseDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_edit_course, null);

        TextInputEditText etName = dialogView.findViewById(R.id.etEditCourseName);
        TextInputEditText etCode = dialogView.findViewById(R.id.etEditCourseCode);
        TextInputEditText etInstructor = dialogView.findViewById(R.id.etEditInstructor);
        TextInputEditText etCredits = dialogView.findViewById(R.id.etEditCreditHours);
        TextInputEditText etDescription = dialogView.findViewById(R.id.etEditDescription);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Add New Course")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Add", (dialog, which) -> {
                    String name = getTrimmedText(etName);
                    String code = getTrimmedText(etCode);
                    String instructor = getTrimmedText(etInstructor);
                    String creditsStr = getTrimmedText(etCredits);
                    String description = getTrimmedText(etDescription);

                    if (name.isEmpty() || code.isEmpty() || instructor.isEmpty() || creditsStr.isEmpty()) {
                        Toast.makeText(requireContext(), "Please fill in all required fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int credits;
                    try {
                        credits = Integer.parseInt(creditsStr);
                        if (credits < 1 || credits > 6) {
                            Toast.makeText(requireContext(), "Credit hours must be between 1 and 6", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), "Invalid credit hours", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Course newCourse = new Course(name, code, instructor, credits,
                            description.isEmpty() ? "Course description not provided." : description);
                    dbHelper.insertCourse(newCourse);
                    adapter.addCourse(newCourse);
                    updateSummary();
                    if (adapter.getItemCount() > 0) {
                        rvCourses.smoothScrollToPosition(adapter.getItemCount() - 1);
                    }
                    Toast.makeText(requireContext(), name + " saved to SQLite", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void showEditCourseDialog(Course course, int position) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_edit_course, null);

        TextInputEditText etName = dialogView.findViewById(R.id.etEditCourseName);
        TextInputEditText etCode = dialogView.findViewById(R.id.etEditCourseCode);
        TextInputEditText etInstructor = dialogView.findViewById(R.id.etEditInstructor);
        TextInputEditText etCredits = dialogView.findViewById(R.id.etEditCreditHours);
        TextInputEditText etDescription = dialogView.findViewById(R.id.etEditDescription);

        etName.setText(course.getCourseName());
        etCode.setText(course.getCourseCode());
        etInstructor.setText(course.getInstructorName());
        etCredits.setText(String.valueOf(course.getCreditHours()));
        etDescription.setText(course.getCourseDescription());

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Edit Course")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = getTrimmedText(etName);
                    String code = getTrimmedText(etCode);
                    String instructor = getTrimmedText(etInstructor);
                    String creditsStr = getTrimmedText(etCredits);
                    String description = getTrimmedText(etDescription);

                    if (name.isEmpty() || code.isEmpty() || instructor.isEmpty() || creditsStr.isEmpty()) {
                        Toast.makeText(requireContext(), "Please fill in all required fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int credits;
                    try {
                        credits = Integer.parseInt(creditsStr);
                        if (credits < 1 || credits > 6) {
                            Toast.makeText(requireContext(), "Credit hours must be between 1 and 6", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), "Invalid credit hours", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Course updated = new Course(
                            course.getId(),
                            name,
                            code,
                            instructor,
                            credits,
                            description.isEmpty() ? course.getCourseDescription() : description
                    );
                    dbHelper.updateCourse(updated);
                    adapter.updateCourse(position, updated);
                    updateSummary();
                    Toast.makeText(requireContext(), "Course updated in SQLite", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void showDeleteConfirmationDialog(Course course, int position) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Course")
                .setMessage("Are you sure you want to delete \"" + course.getCourseName() + "\" (" + course.getCourseCode() + ")?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteCourse(course.getId());
                    int masterIndex = adapter.removeCourse(position);
                    updateSummary();
                    if (getView() != null) {
                        Snackbar.make(getView(), course.getCourseName() + " deleted", Snackbar.LENGTH_LONG)
                                .setAction("UNDO", v -> {
                                    dbHelper.insertCourse(course);
                                    adapter.restoreCourse(course, masterIndex);
                                    updateSummary();
                                })
                                .show();
                    }
                })
                .show();
    }

    private void updateSummary() {
        int totalCount = courses.size();
        int totalCredits = dbHelper.getTotalCreditHours();
        tvCoursesSummary.setText("Fall 2026 BSAI 5 - Section A • " + totalCount + " Courses • " + totalCredits + " Cr. Hrs");

        if (adapter.getItemCount() == 0) {
            rvCourses.setVisibility(View.GONE);
            tvEmptyCourses.setVisibility(View.VISIBLE);
        } else {
            rvCourses.setVisibility(View.VISIBLE);
            tvEmptyCourses.setVisibility(View.GONE);
        }
    }

    private String getTrimmedText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }
}
