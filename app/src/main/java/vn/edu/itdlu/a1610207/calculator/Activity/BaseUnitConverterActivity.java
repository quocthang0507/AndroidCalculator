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

import vn.edu.itdlu.a1610207.calculator.Core.CoreFunctions;
import vn.edu.itdlu.a1610207.calculator.Core.UiUtils;
import vn.edu.itdlu.a1610207.calculator.R;

/**
 * Shared base activity for unit converters that delegate linear conversions to {@link CoreFunctions}.
 */
public abstract class BaseUnitConverterActivity extends AppCompatActivity implements View.OnClickListener {
    protected Spinner spinner1, spinner2;
    protected EditText editText1, editText2;
    protected ImageButton button1, button2;
    protected final CoreFunctions functions = new CoreFunctions();
    private boolean lastDirectionDown = true;

    protected abstract int getLayoutResId();

    protected abstract int getSpinner1Id();

    protected abstract int getSpinner2Id();

    protected abstract int getEditText1Id();

    protected abstract int getEditText2Id();

    protected abstract String[] getUnitArray();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.i(getResources().getString(R.string.tag), "Opening " + getClass().getSimpleName() + "...");
        super.onCreate(savedInstanceState);
        setContentView(getLayoutResId());
        UiUtils.applySystemBarInsets(this, findViewById(android.R.id.content));
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        mapViews();
        loadSpinners();
        addListeners();
    }

    private void mapViews() {
        spinner1 = findViewById(getSpinner1Id());
        spinner2 = findViewById(getSpinner2Id());
        editText1 = findViewById(getEditText1Id());
        editText2 = findViewById(getEditText2Id());
        button1 = findViewById(R.id.btn_down);
        button2 = findViewById(R.id.btn_up);
    }

    private void loadSpinners() {
        String[] units = getUnitArray();
        ArrayList<String> unitNames = new ArrayList<>();
        for (int i = 0; i < units.length; i += 2) {
            unitNames.add(units[i]);
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_row, unitNames);
        spinner1.setAdapter(adapter);
        spinner2.setAdapter(adapter);
        if (unitNames.size() > 1) {
            spinner2.setSelection(1);
        }
    }

    private void addListeners() {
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
        int viewId = view.getId();
        if (viewId == R.id.btn_down) {
            lastDirectionDown = true;
            convert(true);
        } else if (viewId == R.id.btn_up) {
            lastDirectionDown = false;
            convert(false);
        }
    }

    private void convert(boolean down) {
        String[] units = getUnitArray();
        String str1 = spinner1.getSelectedItem().toString();
        String str2 = spinner2.getSelectedItem().toString();
        int id1 = functions.findIndexInArray(units, str1);
        int id2 = functions.findIndexInArray(units, str2);
        if (down) {
            double val = functions.convertToDouble(editText1.getText().toString());
            editText2.setText(functions.otherConverter(units, id1, val, id2).toString());
        } else {
            double val = functions.convertToDouble(editText2.getText().toString());
            editText1.setText(functions.otherConverter(units, id2, val, id1).toString());
        }
    }
}
