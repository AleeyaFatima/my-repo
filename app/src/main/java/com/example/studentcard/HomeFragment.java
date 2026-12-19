package com.example.studentcard;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

/**
 * Home tab fragment displaying welcome header, live dashboard statistics,
 * and quick-access module cards.
 */
public class HomeFragment extends Fragment {

    private TextView tvStatCourses;
    private TextView tvStatCredits;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        DashboardActivity activity = (DashboardActivity) requireActivity();
        dbHelper = new DatabaseHelper(requireContext());

        TextView tvDashboardName = view.findViewById(R.id.tvDashboardName);
        TextView tvDashboardProgram = view.findViewById(R.id.tvDashboardProgram);
        tvStatCourses = view.findViewById(R.id.tvStatCourses);
        tvStatCredits = view.findViewById(R.id.tvStatCredits);

        tvDashboardName.setText(activity.getStudentName());
        tvDashboardProgram.setText(activity.getStudentProgram());
        refreshStats();

        MaterialCardView cardCourses = view.findViewById(R.id.cardCourses);
        MaterialCardView cardAttendance = view.findViewById(R.id.cardAttendance);
        MaterialCardView cardResults = view.findViewById(R.id.cardResults);
        MaterialCardView cardProfile = view.findViewById(R.id.cardProfile);
        MaterialCardView cardStudentCard = view.findViewById(R.id.cardStudentCard);
        MaterialButton btnLogout = view.findViewById(R.id.btnDashboardLogout);

        cardCourses.setOnClickListener(v -> activity.selectTab(1));

        cardAttendance.setOnClickListener(v ->
                startActivity(new Intent(activity, AttendanceActivity.class)));

        cardResults.setOnClickListener(v -> activity.selectTab(2));

        cardProfile.setOnClickListener(v -> activity.openProfile());

        cardStudentCard.setOnClickListener(v -> activity.openStudentCard());

        btnLogout.setOnClickListener(v -> activity.performLogout());
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshStats();
    }

    private void refreshStats() {
        if (dbHelper == null) return;
        if (tvStatCourses != null) {
            tvStatCourses.setText(String.valueOf(dbHelper.getAllCourses().size()));
        }
        if (tvStatCredits != null) {
            tvStatCredits.setText(String.valueOf(dbHelper.getTotalCreditHours()));
        }
    }
}
