package com.example.studentcard;

import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Custom RecyclerView Adapter for displaying SZABIST courses with search filtering,
 * click handling, Context Menu (long-press), and Popup Menu (three-dot icon) support.
 */
public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    public interface OnCourseActionListener {
        void onCourseClick(Course course, int position);
        void onViewDetails(Course course, int position);
        void onEditCourse(Course course, int position);
        void onDeleteCourse(Course course, int position);
    }

    private final ArrayList<Course> allCourses;
    private final ArrayList<Course> displayedCourses;
    private final OnCourseActionListener listener;
    private String currentQuery = "";
    private int selectedPosition = RecyclerView.NO_POSITION;

    public CourseAdapter(ArrayList<Course> courseList, OnCourseActionListener listener) {
        this.allCourses = courseList;
        this.displayedCourses = new ArrayList<>(courseList);
        this.listener = listener;
    }

    public int getSelectedPosition() {
        return selectedPosition;
    }

    public Course getCourseAt(int position) {
        if (position >= 0 && position < displayedCourses.size()) {
            return displayedCourses.get(position);
        }
        return null;
    }

    /**
     * Filters displayed courses by course name, course code, or instructor name.
     */
    public void filter(String query) {
        currentQuery = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        displayedCourses.clear();
        if (currentQuery.isEmpty()) {
            displayedCourses.addAll(allCourses);
        } else {
            for (Course c : allCourses) {
                if (c.getCourseName().toLowerCase(Locale.ROOT).contains(currentQuery)
                        || c.getCourseCode().toLowerCase(Locale.ROOT).contains(currentQuery)
                        || c.getInstructorName().toLowerCase(Locale.ROOT).contains(currentQuery)) {
                    displayedCourses.add(c);
                }
            }
        }
        notifyDataSetChanged();
    }

    /**
     * Replaces all courses in the adapter (e.g., when reloading from SQLite).
     */
    public void replaceCourses(ArrayList<Course> newCourses) {
        allCourses.clear();
        allCourses.addAll(newCourses);
        filter(currentQuery);
    }

    /**
     * Adds a new course to the underlying ArrayList and refreshes the RecyclerView.
     */
    public void addCourse(Course course) {
        allCourses.add(course);
        filter(currentQuery);
    }

    /**
     * Updates an existing course at the given displayed position and refreshes the item.
     */
    public void updateCourse(int position, Course updatedCourse) {
        if (position >= 0 && position < displayedCourses.size()) {
            Course oldCourse = displayedCourses.get(position);
            int masterIndex = allCourses.indexOf(oldCourse);
            if (masterIndex != -1) {
                allCourses.set(masterIndex, updatedCourse);
            }
            displayedCourses.set(position, updatedCourse);
            notifyItemChanged(position);
        }
    }

    /**
     * Removes a course at the given displayed position and returns its index in allCourses.
     */
    public int removeCourse(int position) {
        if (position >= 0 && position < displayedCourses.size()) {
            Course removed = displayedCourses.remove(position);
            int masterIndex = allCourses.indexOf(removed);
            if (masterIndex != -1) {
                allCourses.remove(masterIndex);
            }
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, displayedCourses.size());
            return masterIndex;
        }
        return -1;
    }

    /**
     * Restores a previously deleted course at its original master index (used for Undo).
     */
    public void restoreCourse(Course course, int masterIndex) {
        if (masterIndex >= 0 && masterIndex <= allCourses.size()) {
            allCourses.add(masterIndex, course);
        } else {
            allCourses.add(course);
        }
        filter(currentQuery);
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_course, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        Course course = displayedCourses.get(position);
        holder.tvCourseName.setText(course.getCourseName());
        holder.tvCourseCode.setText(course.getCourseCode());
        holder.tvCourseInstructor.setText("Instructor: " + course.getInstructorName());
        holder.tvCreditHours.setText(course.getCreditHours() + " Cr. Hrs");

        // Individual course click
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null) {
                listener.onCourseClick(displayedCourses.get(pos), pos);
            }
        });

        // Long-press tracks selected position for Context Menu
        holder.itemView.setOnLongClickListener(v -> {
            selectedPosition = holder.getAdapterPosition();
            return false;
        });

        // Context Menu creation on long-press
        holder.itemView.setOnCreateContextMenuListener((menu, v, menuInfo) -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                selectedPosition = pos;
                new MenuInflater(v.getContext()).inflate(R.menu.menu_course_context, menu);
                menu.setHeaderTitle(displayedCourses.get(pos).getCourseName());
            }
        });

        // Three-dot icon Popup Menu
        holder.btnMore.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) {
                return;
            }
            PopupMenu popupMenu = new PopupMenu(v.getContext(), v);
            popupMenu.getMenuInflater().inflate(R.menu.menu_course_popup, popupMenu.getMenu());
            popupMenu.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                Course currentCourse = displayedCourses.get(pos);
                if (itemId == R.id.popup_view_details) {
                    if (listener != null) listener.onViewDetails(currentCourse, pos);
                    return true;
                } else if (itemId == R.id.popup_edit_course) {
                    if (listener != null) listener.onEditCourse(currentCourse, pos);
                    return true;
                } else if (itemId == R.id.popup_delete_course) {
                    if (listener != null) listener.onDeleteCourse(currentCourse, pos);
                    return true;
                }
                return false;
            });
            popupMenu.show();
        });
    }

    @Override
    public int getItemCount() {
        return displayedCourses.size();
    }

    static class CourseViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCourseCode;
        final TextView tvCreditHours;
        final TextView tvCourseName;
        final TextView tvCourseInstructor;
        final ImageButton btnMore;

        CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCourseCode = itemView.findViewById(R.id.tvCourseCode);
            tvCreditHours = itemView.findViewById(R.id.tvCreditHours);
            tvCourseName = itemView.findViewById(R.id.tvCourseName);
            tvCourseInstructor = itemView.findViewById(R.id.tvCourseInstructor);
            btnMore = itemView.findViewById(R.id.btnCourseMore);
        }
    }
}
