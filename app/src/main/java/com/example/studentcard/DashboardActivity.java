package com.example.studentcard;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ViewPager2 viewPager;

    private String studentName;
    private String regNo;
    private String uniName;
    private String fatherName;
    private String program;
    private String phone;
    private String emergencyPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Retrieve student data from Intent (with defaults)
        studentName = nonNullOrDefault(getIntent().getStringExtra("STUDENT_NAME"), "Aleeya Fatima");
        regNo = nonNullOrDefault(getIntent().getStringExtra("REG_NO"), "24108108");
        uniName = nonNullOrDefault(getIntent().getStringExtra("UNI_NAME"), "SZABIST ISLAMABAD");
        fatherName = nonNullOrDefault(getIntent().getStringExtra("FATHER_NAME"), "Muhammad Altaf Khan");
        program = nonNullOrDefault(getIntent().getStringExtra("PROGRAM"), "BS AI (Artificial Intelligence)");
        phone = nonNullOrDefault(getIntent().getStringExtra("PHONE"), "0301-6668865");
        emergencyPhone = nonNullOrDefault(getIntent().getStringExtra("EMERGENCY_PHONE"), "0345-5633510");

        // Setup Toolbar & Navigation Drawer
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.nav_drawer_open, R.string.nav_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Populate Navigation Drawer Header
        View headerView = navigationView.getHeaderView(0);
        TextView tvNavName = headerView.findViewById(R.id.tvNavHeaderName);
        TextView tvNavEmail = headerView.findViewById(R.id.tvNavHeaderEmail);
        tvNavName.setText(studentName);
        tvNavEmail.setText(buildStudentEmail(studentName));

        // Setup ViewPager2 & TabLayout (Home, Courses, Results)
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        DashboardPagerAdapter pagerAdapter = new DashboardPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("Home");
                    break;
                case 1:
                    tab.setText("Courses");
                    break;
                case 2:
                    tab.setText("Results");
                    break;
            }
        }).attach();

        // Sync drawer checked item with selected tab
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                if (position == 0) {
                    navigationView.setCheckedItem(R.id.nav_dashboard);
                } else if (position == 1) {
                    navigationView.setCheckedItem(R.id.nav_courses);
                } else if (position == 2) {
                    navigationView.setCheckedItem(R.id.nav_results);
                }
            }
        });
        navigationView.setCheckedItem(R.id.nav_dashboard);

        // Close drawer first on back press
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        } else if (id == R.id.action_logout) {
            performLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_dashboard) {
            selectTab(0);
        } else if (id == R.id.nav_courses) {
            selectTab(1);
        } else if (id == R.id.nav_attendance) {
            startActivity(new Intent(this, AttendanceActivity.class));
        } else if (id == R.id.nav_results) {
            selectTab(2);
        } else if (id == R.id.nav_announcements) {
            startActivity(new Intent(this, AnnouncementsActivity.class));
        } else if (id == R.id.nav_web_portal) {
            startActivity(new Intent(this, WebPortalActivity.class));
        } else if (id == R.id.nav_campus_location) {
            startActivity(new Intent(this, CampusLocationActivity.class));
        } else if (id == R.id.nav_ocr_scanner) {
            startActivity(new Intent(this, OcrScannerActivity.class));
        } else if (id == R.id.nav_profile) {
            openProfile();
        } else if (id == R.id.nav_student_card) {
            openStudentCard();
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.nav_logout) {
            performLogout();
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    public void selectTab(int index) {
        if (viewPager != null && index >= 0 && index < 3) {
            viewPager.setCurrentItem(index, true);
        }
    }

    public void openProfile() {
        Intent intent = new Intent(this, ProfileActivity.class);
        putStudentExtras(intent);
        startActivity(intent);
    }

    public void openStudentCard() {
        Intent intent = new Intent(this, CardActivity.class);
        putStudentExtras(intent);
        startActivity(intent);
    }

    public void performLogout() {
        new SessionManager(this).clearSession();

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("About SZABIST Student Portal")
                .setMessage("SZABIST Student Portal v2.0\n\n"
                        + "Shaheed Zulfikar Ali Bhutto Institute of Science & Technology (Islamabad Campus)\n\n"
                        + "Manage your enrolled courses, attendance records, academic results, student profile, and digital student ID card.")
                .setPositiveButton("OK", null)
                .show();
    }

    private void putStudentExtras(Intent intent) {
        intent.putExtra("STUDENT_NAME", studentName);
        intent.putExtra("REG_NO", regNo);
        intent.putExtra("UNI_NAME", uniName);
        intent.putExtra("FATHER_NAME", fatherName);
        intent.putExtra("PROGRAM", program);
        intent.putExtra("PHONE", phone);
        intent.putExtra("EMERGENCY_PHONE", emergencyPhone);
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentProgram() {
        return program;
    }

    private String buildStudentEmail(String name) {
        String slug = name.toLowerCase().trim().replaceAll("\\s+", ".");
        return slug + "@szabist.edu.pk";
    }

    private String nonNullOrDefault(String value, String fallback) {
        return value != null && !value.isEmpty() ? value : fallback;
    }
}
