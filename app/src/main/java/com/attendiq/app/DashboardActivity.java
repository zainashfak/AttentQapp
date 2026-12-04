package com.attendiq.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private Toolbar toolbar;
    private ViewPagerAdapter viewPagerAdapter;
    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        sessionManager = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);

        // Setup Drawer Toggle Button
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.app_name, R.string.app_name);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        // Update Navigation Header Text
        View headerView = navigationView.getHeaderView(0);
        if (headerView != null) {
            TextView tvNavName = headerView.findViewById(R.id.tvNavName);
            TextView tvNavEmail = headerView.findViewById(R.id.tvNavEmail);
            if (tvNavName != null) tvNavName.setText(sessionManager.getName());
            if (tvNavEmail != null) tvNavEmail.setText(sessionManager.getEmail());
        }

        // Setup ViewPager2 & TabLayout
        viewPagerAdapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(viewPagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("Home");
                    tab.setIcon(R.drawable.ic_home);
                    break;
                case 1:
                    tab.setText("Mark");
                    tab.setIcon(R.drawable.ic_check);
                    break;
                case 2:
                    tab.setText("History");
                    tab.setIcon(R.drawable.ic_history);
                    break;
                case 3:
                    tab.setText("Profile");
                    tab.setIcon(R.drawable.ic_person);
                    break;
            }
        }).attach();
    }

    public void selectTab(int position) {
        if (viewPager != null && position >= 0 && position < 4) {
            viewPager.setCurrentItem(position, true);
        }
    }

    public void notifyDataChanged() {
        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            if (fragment instanceof HomeFragment) {
                ((HomeFragment) fragment).refreshStats();
            } else if (fragment instanceof HistoryFragment) {
                ((HistoryFragment) fragment).loadData();
            } else if (fragment instanceof ProfileFragment) {
                ((ProfileFragment) fragment).loadProfileStats();
            }
        }
    }

    // Options Menu Implementation
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_refresh) {
            notifyDataChanged();
            Toast.makeText(this, "Data refreshed from SQLite database", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_filter) {
            selectTab(2); // Jump to History Tab
            Toast.makeText(this, "Use filter dropdown in History tab", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_clear) {
            confirmClearData();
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

    private void confirmClearData() {
        new AlertDialog.Builder(this)
                .setTitle("Clear All Records")
                .setMessage("Are you sure you want to clear all attendance records stored in SQLite?")
                .setPositiveButton("Clear", (dialog, which) -> {
                    dbHelper.clearAll();
                    notifyDataChanged();
                    Toast.makeText(this, "All records cleared from database", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("About AttendIQ")
                .setMessage("AttendIQ - Smart Attendance Tracking App\n" +
                        "Assignment 3 Extension\n\n" +
                        "Features Implemented:\n" +
                        "• Navigation Drawer & Tab Navigation\n" +
                        "• SQLite Data Integration (DatabaseHelper)\n" +
                        "• Custom RecyclerView Adapter (AttendanceAdapter)\n" +
                        "• Options Menu, Context Menu & Popup Menu\n" +
                        "• Pure Java + XML Architecture")
                .setPositiveButton("OK", null)
                .show();
    }

    private void performLogout() {
        sessionManager.logout();
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    // Navigation Drawer Item Selection
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_home) {
            selectTab(0);
        } else if (id == R.id.nav_mark) {
            selectTab(1);
        } else if (id == R.id.nav_history) {
            selectTab(2);
        } else if (id == R.id.nav_profile) {
            selectTab(3);
        } else if (id == R.id.nav_logout) {
            performLogout();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
