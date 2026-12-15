package vn.edu.itdlu.a1610207.calculator.Activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;

import vn.edu.itdlu.a1610207.calculator.Core.CoreFunctions;
import vn.edu.itdlu.a1610207.calculator.Core.CurrencyService;
import vn.edu.itdlu.a1610207.calculator.Core.UiUtils;
import vn.edu.itdlu.a1610207.calculator.R;

public class activity_currency extends AppCompatActivity implements View.OnClickListener {
    private ArrayList<String> listCurrency;
    private final CoreFunctions functions = new CoreFunctions();
    private final CurrencyService currencyService = new CurrencyService();
    private Spinner spinner1, spinner2;
    private EditText editText1, editText2;
    private TextView textView;
    private ImageButton button1, button2;
    private String str1, str2;
    private boolean lastDirectionDown = true;
    private final DecimalFormat rateFormat = new DecimalFormat("#,##0.######");
    private final DecimalFormat amountFormat = new DecimalFormat("0.####");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.i(getResources().getString(R.string.tag), "Opening activity_currency...");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_currency);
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        currencyService.shutdown();
    }

    void map() {
        spinner1 = findViewById(R.id.spinner_currency_1);
        spinner2 = findViewById(R.id.spinner_currency_2);
        editText1 = findViewById(R.id.et_currency_1);
        editText2 = findViewById(R.id.et_currency_2);
        button1 = findViewById(R.id.btn_down);
        button2 = findViewById(R.id.btn_up);
        textView = findViewById(R.id.textView_exchange);
    }

    void loadSpinner() {
        listCurrency = new ArrayList<>(Arrays.asList(functions.Currency));
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_row, listCurrency);
        spinner1.setAdapter(adapter);
        spinner2.setAdapter(adapter);

        int usdIndex = findCurrencyIndex("USD");
        int vndIndex = findCurrencyIndex("VND");
        if (usdIndex >= 0) {
            spinner1.setSelection(usdIndex);
        }
        if (vndIndex >= 0) {
            spinner2.setSelection(vndIndex);
        }

        AdapterView.OnItemSelectedListener selectionListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                convert(lastDirectionDown);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        spinner1.setOnItemSelectedListener(selectionListener);
        spinner2.setOnItemSelectedListener(selectionListener);
    }

    private int findCurrencyIndex(String code) {
        for (int i = 0; i < listCurrency.size(); i++) {
            if (listCurrency.get(i).startsWith(code)) {
                return i;
            }
        }
        return -1;
    }

    public void backToMainScreen_OnClick(View v) {
        finish();
    }

    void addOnClickListener() {
        button1.setOnClickListener(this);
        button2.setOnClickListener(this);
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
        getSpinner();
        final String fromCode = down ? str1 : str2;
        final String toCode = down ? str2 : str1;
        final EditText sourceField = down ? editText1 : editText2;
        final EditText targetField = down ? editText2 : editText1;
        final double amount = functions.convertToDouble(sourceField.getText().toString());

        textView.setText("Loading...");
        currencyService.getExchangeRate(this, fromCode, toCode, new CurrencyService.Callback() {
            @Override
            public void onResult(CurrencyService.ExchangeRateResult result) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                String sourceLabel = "";
                if (result.source == CurrencyService.Source.CACHED) {
                    sourceLabel = " (Cached)";
                } else if (result.source == CurrencyService.Source.OFFLINE_REFERENCE) {
                    sourceLabel = " (Offline ref)";
                }
                textView.setText("1 " + fromCode + " = " + rateFormat.format(result.rate) + " " + toCode + sourceLabel);
                targetField.setText(amountFormat.format(amount * result.rate));
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                textView.setText("Rate unavailable");
                Toast.makeText(activity_currency.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Extracts 3-letter ISO currency codes from both spinners.
     */
    void getSpinner() {
        str1 = extractCode(spinner1.getSelectedItem().toString());
        str2 = extractCode(spinner2.getSelectedItem().toString());
    }

    private String extractCode(String item) {
        return item.contains(" ") ? item.split(" ")[0] : item;
    }
}
