package com.example.studentcard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/**
 * Results tab fragment displaying semester GPA summary and Fall 2026 BSAI 5 - Section A results.
 */
public class ResultsFragment extends Fragment {

    private static class SampleResult {
        final String code;
        final String name;
        final int creditHours;
        final int marks;
        final String grade;
        final String gpa;

        SampleResult(String code, String name, int creditHours, int marks, String grade, String gpa) {
            this.code = code;
            this.name = name;
            this.creditHours = creditHours;
            this.marks = marks;
            this.grade = grade;
            this.gpa = gpa;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_results, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        LinearLayout container = view.findViewById(R.id.resultsContainer);
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        SampleResult[] sampleResults = new SampleResult[]{
                new SampleResult("AIC 3501", "Artificial Neural Networks", 2, 91, "A", "4.00"),
                new SampleResult("AIC 3502", "Knowledge Representation and Reasoning", 3, 86, "A-", "3.70"),
                new SampleResult("AIC 3503", "Machine Learning", 2, 89, "A", "4.00"),
                new SampleResult("AIC 4713", "Mobile Application Development", 3, 94, "A", "4.00"),
                new SampleResult("AICL 3501", "Lab: Artificial Neural Networks", 1, 90, "A", "4.00"),
                new SampleResult("AICL 3503", "Lab: Machine Learning", 1, 88, "A", "4.00"),
                new SampleResult("CSC 3107", "Operating Systems", 2, 82, "B+", "3.30"),
                new SampleResult("CSC 3111", "Entrepreneurship", 2, 87, "A-", "3.70"),
                new SampleResult("CSCL 3107", "Lab: Operating Systems", 1, 85, "A-", "3.70")
        };

        for (SampleResult res : sampleResults) {
            View itemView = inflater.inflate(R.layout.item_result, container, false);
            TextView tvCode = itemView.findViewById(R.id.tvResultCode);
            TextView tvName = itemView.findViewById(R.id.tvResultCourseName);
            TextView tvDetails = itemView.findViewById(R.id.tvResultDetails);
            TextView tvGrade = itemView.findViewById(R.id.tvResultGrade);

            tvCode.setText(res.code);
            tvName.setText(res.name);
            tvDetails.setText(res.creditHours + " Cr. Hrs • Marks: " + res.marks + "/100 • GPA: " + res.gpa);
            tvGrade.setText(res.grade);

            container.addView(itemView);
        }
    }
}
