package vn.edu.itdlu.a1610207.calculator.Activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import vn.edu.itdlu.a1610207.calculator.Core.CoreFunctions;
import vn.edu.itdlu.a1610207.calculator.Core.UiUtils;
import vn.edu.itdlu.a1610207.calculator.R;

public class activity_date extends AppCompatActivity implements AdapterView.OnItemSelectedListener, View.OnClickListener {
    private static final String FORMAT = "dd/MM/yyyy";
    private static final String ADD = "Add";

    private final SimpleDateFormat simpleDateFormat = new SimpleDateFormat(FORMAT, Locale.US);
    private Spinner spinner;
    private ConstraintLayout constraintLayout1, constraintLayout2;
    private ImageButton btnFromDiff, btnToDiff, btnFromAddSub;
    private Calendar calendar_from, calendar_to, calendar_addsub;
    private TextView tvDiffResult, tvAddSubResult, tvDateFromDiff, tvDateToDiff, tvDateFromAddSub;
    private final CoreFunctions functions = new CoreFunctions();
    private EditText etYear, etMonth, etDay;
    private RadioGroup group;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.i(getResources().getString(R.string.tag), "Opening activity_date...");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_date);
        UiUtils.applySystemBarInsets(this, findViewById(android.R.id.content));
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        map();
        loadSpinner();
        addListeners();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        calculateDifference();
        calculateAddSubtract();
    }

    void map() {
        spinner = findViewById(R.id.spinner_datemode);
        constraintLayout1 = findViewById(R.id.diff_mode);
        constraintLayout2 = findViewById(R.id.addsubtract_mode);
        btnFromDiff = findViewById(R.id.btn_from_diff);
        btnToDiff = findViewById(R.id.btn_to_diff);
        btnFromAddSub = findViewById(R.id.btn_from);
        tvDateFromDiff = findViewById(R.id.tv_date_from_diff);
        tvDateToDiff = findViewById(R.id.tv_date_to_diff);
        tvDateFromAddSub = findViewById(R.id.tv_date_from);
        tvDiffResult = findViewById(R.id.tv_difference_result);
        tvAddSubResult = findViewById(R.id.tv_addsubtract_result);
        etYear = findViewById(R.id.et_years);
        etMonth = findViewById(R.id.et_months);
        etDay = findViewById(R.id.et_days);
        group = findViewById(R.id.radiogroup);

        calendar_from = Calendar.getInstance();
        calendar_to = Calendar.getInstance();
        calendar_addsub = Calendar.getInstance();
        tvDateFromDiff.setText(simpleDateFormat.format(calendar_from.getTime()));
        tvDateToDiff.setText(simpleDateFormat.format(calendar_to.getTime()));
        tvDateFromAddSub.setText(simpleDateFormat.format(calendar_addsub.getTime()));
    }

    void loadSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.dateMode, R.layout.spinner_row);
        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(this);
    }

    void addListeners() {
        btnFromDiff.setOnClickListener(this);
        btnToDiff.setOnClickListener(this);
        btnFromAddSub.setOnClickListener(this);
        findViewById(R.id.textView2).setOnClickListener(this);
        findViewById(R.id.textView7).setOnClickListener(this);
        group.setOnCheckedChangeListener((radioGroup, checkedId) -> calculateAddSubtract());

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateAddSubtract();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
        etYear.addTextChangedListener(watcher);
        etMonth.addTextChangedListener(watcher);
        etDay.addTextChangedListener(watcher);
    }

    public void backToMainScreen_OnClick(View v) {
        finish();
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
        if (pos == 0) {
            constraintLayout1.setVisibility(View.VISIBLE);
            constraintLayout2.setVisibility(View.GONE);
            calculateDifference();
        } else {
            constraintLayout1.setVisibility(View.GONE);
            constraintLayout2.setVisibility(View.VISIBLE);
            calculateAddSubtract();
        }
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btn_from_diff) {
            showDatePicker(calendar_from, tvDateFromDiff, this::calculateDifference);
        } else if (id == R.id.btn_to_diff) {
            showDatePicker(calendar_to, tvDateToDiff, this::calculateDifference);
        } else if (id == R.id.btn_from) {
            showDatePicker(calendar_addsub, tvDateFromAddSub, this::calculateAddSubtract);
        } else if (id == R.id.textView2) {
            calculateDifference();
        } else if (id == R.id.textView7) {
            calculateAddSubtract();
        }
    }

    private void showDatePicker(Calendar targetCal, TextView label, Runnable onPicked) {
        new DatePickerDialog(
                activity_date.this,
                (datePicker, year, month, dayOfMonth) -> {
                    targetCal.set(Calendar.YEAR, year);
                    targetCal.set(Calendar.MONTH, month);
                    targetCal.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    label.setText(simpleDateFormat.format(targetCal.getTime()));
                    onPicked.run();
                },
                targetCal.get(Calendar.YEAR),
                targetCal.get(Calendar.MONTH),
                targetCal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void calculateDifference() {
        String result = functions.different(
                tvDateFromDiff.getText().toString(),
                tvDateToDiff.getText().toString()
        );
        tvDiffResult.setText(result != null ? result : "");
    }

    private void calculateAddSubtract() {
        int checkedId = group.getCheckedRadioButtonId();
        RadioButton checked = findViewById(checkedId);
        char op = (checked != null && ADD.equals(checked.getText().toString())) ? '+' : '-';
        Map<Character, Integer> delta = getDateFromEditTexts();
        if (delta == null) {
            tvAddSubResult.setText("Value out of range");
            return;
        }
        String result = functions.changeDay(tvDateFromAddSub.getText().toString(), delta, op);
        tvAddSubResult.setText(result != null ? result : "");
    }

    Map<Character, Integer> getDateFromEditTexts() {
        Map<Character, Integer> date = new HashMap<>();
        try {
            int y = parseField(etYear);
            int m = parseField(etMonth);
            int d = parseField(etDay);
            date.put('y', y);
            date.put('m', m);
            date.put('d', d);
            return date;
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Number is too large", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private int parseField(EditText et) {
        String text = et.getText().toString().trim();
        if (text.isEmpty()) {
            return 0;
        }
        int val = Integer.parseInt(text);
        if (val > 10000) {
            throw new NumberFormatException("Too large");
        }
        return val;
    }
}
