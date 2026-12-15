package vn.edu.itdlu.a1610207.calculator.Activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.Arrays;

import vn.edu.itdlu.a1610207.calculator.Core.CoreFunctions;
import vn.edu.itdlu.a1610207.calculator.Core.UiUtils;
import vn.edu.itdlu.a1610207.calculator.R;

public class activity_temperature extends AppCompatActivity implements View.OnClickListener {
    private Spinner spinner1, spinner2;
    private EditText editText1, editText2;
    private ImageButton button1, button2;
    private final CoreFunctions functions = new CoreFunctions();
    private boolean lastDirectionDown = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.i(getResources().getString(R.string.tag), "Opening activity_temperature...");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_temperature);
        UiUtils.applySystemBarInsets(this, findViewById(android.R.id.content));
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        map();
        loadSpinner();
        addOnClickListener();
    }

    void map() {
        spinner1 = findViewById(R.id.spinner_temperature_1);
        spinner2 = findViewById(R.id.spinner_temperature_2);
        editText1 = findViewById(R.id.et_temperature_1);
        editText2 = findViewById(R.id.et_temperature_2);
        button1 = findViewById(R.id.btn_down);
        button2 = findViewById(R.id.btn_up);
    }

    void addOnClickListener() {
        button1.setOnClickListener(this);
        button2.setOnClickListener(this);
        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                convert(lastDirectionDown);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        spinner1.setOnItemSelectedListener(listener);
        spinner2.setOnItemSelectedListener(listener);
    }

    public void backToMainScreen_OnClick(View v) {
        finish();
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btn_down) {
            lastDirectionDown = true;
            convert(true);
        } else if (id == R.id.btn_up) {
            lastDirectionDown = false;
            convert(false);
        }
    }

    private void convert(boolean down) {
        int id1 = functions.findIndexInArray(functions.Temperature, spinner1.getSelectedItem().toString());
        int id2 = functions.findIndexInArray(functions.Temperature, spinner2.getSelectedItem().toString());
        if (down) {
            double value = functions.convertToDouble(editText1.getText().toString());
            editText2.setText(functions.temperatureConverter(id1, value, id2).toString());
        } else {
            double value = functions.convertToDouble(editText2.getText().toString());
            editText1.setText(functions.temperatureConverter(id2, value, id1).toString());
        }
    }

    void loadSpinner() {
        ArrayList<String> listTemperature = new ArrayList<>(Arrays.asList(functions.Temperature));
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_row, listTemperature);
        spinner1.setAdapter(adapter);
        spinner2.setAdapter(adapter);
        if (listTemperature.size() > 1) {
            spinner2.setSelection(1);
        }
    }
}
