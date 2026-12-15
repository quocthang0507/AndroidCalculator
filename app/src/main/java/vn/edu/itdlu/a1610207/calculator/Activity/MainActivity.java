package vn.edu.itdlu.a1610207.calculator.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

import vn.edu.itdlu.a1610207.calculator.Core.UiUtils;
import vn.edu.itdlu.a1610207.calculator.R;
import vn.edu.itdlu.a1610207.calculator.myDialogFragment;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    private static final String ABOUT = "about";
    private static final String ANGLE_CONVERTER_MODE = "Angle Converter Mode";
    private static final String PRESSURE_CONVERTER_MODE = "Pressure Converter Mode";
    private static final String DATA_CONVERTER_MODE = "Data Converter Mode";
    private static final String POWER_CONVERTER_MODE = "Power Converter Mode";
    private static final String TIME_CONVERTER_MODE = "Time Converter Mode";
    private static final String SPEED_CONVERTER_MODE = "Speed Converter Mode";
    private static final String AREA_CONVERTER_MODE = "Area Converter Mode";
    private static final String ENERGY_CONVERTER_MODE = "Energy Converter Mode";
    private static final String TEMPERATURE_CONVERTER_MODE = "Temperature Converter Mode";
    private static final String WEIGHT_AND_MASS_CONVERTER_MODE = "Weight and Mass Converter Mode";
    private static final String LENGTH_CONVERTER_MODE = "Length Converter Mode";
    private static final String VOLUME_CONVERTER_MODE = "Volume Converter Mode";
    private static final String CURRENCY_CONVERTER_MODE = "Currency Converter Mode";
    private static final String DATE_CALCULATION_MODE = "Date Calculation Mode";
    private static final String PROGRAMMER_MODE = "Programmer Mode";
    private static final String SCIENTIFIC_MODE = "Scientific Mode";
    private static final String STANDARD_MODE = "Standard Mode";

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.i(getResources().getString(R.string.tag), "Opening MainActivity...");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_activity);
        UiUtils.applySystemBarInsets(this, findViewById(R.id.content_frame));
        map();
        addEventListener();
        setToolbar();
    }

    @Override
    public void onResume() {
        super.onResume();
        int length = navigationView.getMenu().size();
        for (int i = 0; i < length; i++) {
            MenuItem item = navigationView.getMenu().getItem(i);
            if (item.isChecked()) {
                item.setChecked(false);
            }
        }
    }

    void map() {
        drawerLayout = findViewById(R.id.main);
        navigationView = findViewById(R.id.nav_view);
        toolbar = findViewById(R.id.toolbar);
    }

    void addEventListener() {
        navigationView.setNavigationItemSelectedListener(this);
        findViewById(R.id.card_standard).setOnClickListener(v -> launchActivity(STANDARD_MODE, activity_standard.class));
        findViewById(R.id.card_scientific).setOnClickListener(v -> launchActivity(SCIENTIFIC_MODE, activity_scientific.class));
        findViewById(R.id.card_programmer).setOnClickListener(v -> launchActivity(PROGRAMMER_MODE, activity_programmer.class));
        findViewById(R.id.card_date).setOnClickListener(v -> launchActivity(DATE_CALCULATION_MODE, activity_date.class));
        findViewById(R.id.card_currency).setOnClickListener(v -> launchActivity(CURRENCY_CONVERTER_MODE, activity_currency.class));
        findViewById(R.id.card_length).setOnClickListener(v -> launchActivity(LENGTH_CONVERTER_MODE, activity_length.class));
        findViewById(R.id.card_weight).setOnClickListener(v -> launchActivity(WEIGHT_AND_MASS_CONVERTER_MODE, activity_weight.class));
        findViewById(R.id.card_temperature).setOnClickListener(v -> launchActivity(TEMPERATURE_CONVERTER_MODE, activity_temperature.class));
        findViewById(R.id.card_area).setOnClickListener(v -> launchActivity(AREA_CONVERTER_MODE, activity_area.class));
        findViewById(R.id.card_volume).setOnClickListener(v -> launchActivity(VOLUME_CONVERTER_MODE, activity_volume.class));
        findViewById(R.id.card_data).setOnClickListener(v -> launchActivity(DATA_CONVERTER_MODE, activity_data.class));
        findViewById(R.id.card_speed).setOnClickListener(v -> launchActivity(SPEED_CONVERTER_MODE, activity_speed.class));
        findViewById(R.id.tv_more_converters).setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
    }

    /**
     * Set the toolbar as the action bar and add nav drawer button
     */
    void setToolbar() {
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setHomeAsUpIndicator(R.drawable.ic_menu);
        }
    }

    /**
     * Handle navigation click events
     */
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
        menuItem.setChecked(true);
        drawerLayout.closeDrawers();
        int itemId = menuItem.getItemId();
        if (itemId == R.id.cal_standard) {
            launchActivity(STANDARD_MODE, activity_standard.class);
        } else if (itemId == R.id.cal_scientific) {
            launchActivity(SCIENTIFIC_MODE, activity_scientific.class);
        } else if (itemId == R.id.cal_programmer) {
            launchActivity(PROGRAMMER_MODE, activity_programmer.class);
        } else if (itemId == R.id.cal_date) {
            launchActivity(DATE_CALCULATION_MODE, activity_date.class);
        } else if (itemId == R.id.con_currency) {
            launchActivity(CURRENCY_CONVERTER_MODE, activity_currency.class);
        } else if (itemId == R.id.con_volume) {
            launchActivity(VOLUME_CONVERTER_MODE, activity_volume.class);
        } else if (itemId == R.id.con_length) {
            launchActivity(LENGTH_CONVERTER_MODE, activity_length.class);
        } else if (itemId == R.id.con_weight) {
            launchActivity(WEIGHT_AND_MASS_CONVERTER_MODE, activity_weight.class);
        } else if (itemId == R.id.con_temperature) {
            launchActivity(TEMPERATURE_CONVERTER_MODE, activity_temperature.class);
        } else if (itemId == R.id.con_energy) {
            launchActivity(ENERGY_CONVERTER_MODE, activity_energy.class);
        } else if (itemId == R.id.con_area) {
            launchActivity(AREA_CONVERTER_MODE, activity_area.class);
        } else if (itemId == R.id.con_speed) {
            launchActivity(SPEED_CONVERTER_MODE, activity_speed.class);
        } else if (itemId == R.id.con_time) {
            launchActivity(TIME_CONVERTER_MODE, activity_time.class);
        } else if (itemId == R.id.con_power) {
            launchActivity(POWER_CONVERTER_MODE, activity_power.class);
        } else if (itemId == R.id.con_data) {
            launchActivity(DATA_CONVERTER_MODE, activity_data.class);
        } else if (itemId == R.id.con_pressure) {
            launchActivity(PRESSURE_CONVERTER_MODE, activity_pressure.class);
        } else if (itemId == R.id.con_angle) {
            launchActivity(ANGLE_CONVERTER_MODE, activity_angle.class);
        } else if (itemId == R.id.about) {
            myDialogFragment dialogFragment = new myDialogFragment();
            dialogFragment.show(getSupportFragmentManager(), ABOUT);
        } else {
            return false;
        }
        return true;
    }

    private void launchActivity(String message, Class<?> targetClass) {
        setToast(message, Toast.LENGTH_SHORT);
        startActivity(new Intent(MainActivity.this, targetClass));
    }

    /**
     * Open the drawer when the button is tapped
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == android.R.id.home) {
            drawerLayout.openDrawer(GravityCompat.START);
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    /**
     * Display the toast notification within the duration
     */
    void setToast(String string, int length) {
        Toast.makeText(getApplicationContext(), string, length).show();
    }
}
