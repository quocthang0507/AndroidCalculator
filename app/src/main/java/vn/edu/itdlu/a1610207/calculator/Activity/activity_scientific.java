package vn.edu.itdlu.a1610207.calculator.Activity;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import vn.edu.itdlu.a1610207.calculator.Core.CoreFunctions;
import vn.edu.itdlu.a1610207.calculator.Core.PolishNotation;
import vn.edu.itdlu.a1610207.calculator.Core.UiUtils;
import vn.edu.itdlu.a1610207.calculator.Database.Calculation;
import vn.edu.itdlu.a1610207.calculator.Database.Database;
import vn.edu.itdlu.a1610207.calculator.R;

public class activity_scientific extends AppCompatActivity {
    private static final String MISSING_CLOSE = "Missing \")\"";
    private static final String MISSING_OPEN = "Missing \"(\"";
    private static final String ERROR_TEXT = "Error";
    private static final String DIV_ZERO_TEXT = "Cannot divide by zero";

    private TextView tv_exp, tv_result;
    private Button btn_angle_mode, btn_shift;
    private final PolishNotation notation = new PolishNotation();
    private final CoreFunctions functions = new CoreFunctions();
    private Database db;
    private Vibrator vibrator;
    private boolean completed = false;
    private boolean degreeMode = true;
    private boolean shiftActive = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.i(getResources().getString(R.string.tag), "Opening activity_scientific...");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scientific);
        UiUtils.applySystemBarInsets(this, findViewById(android.R.id.content));
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        db = new Database(this);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        tv_exp = findViewById(R.id.formula);
        tv_result = findViewById(R.id.result);
        btn_angle_mode = findViewById(R.id.btn_angle_mode);
        btn_shift = findViewById(R.id.btn_shift);
        bindButtons();
    }

    private void bindButtons() {
        int[] digitIds = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9
        };
        for (int id : digitIds) {
            findViewById(id).setOnClickListener(this::onDigitClick);
        }

        findViewById(R.id.btn_dot).setOnClickListener(v -> onDotClick());
        findViewById(R.id.btn_pi).setOnClickListener(v -> onConstantClick("π"));
        findViewById(R.id.btn_neg).setOnClickListener(v -> onNegateClick());
        findViewById(R.id.btn_open).setOnClickListener(v -> onOpenParenClick());
        findViewById(R.id.btn_close).setOnClickListener(v -> onCloseParenClick());

        findViewById(R.id.btn_plus).setOnClickListener(v -> onBinaryOperatorClick("+"));
        findViewById(R.id.btn_sub).setOnClickListener(v -> onBinaryOperatorClick("-"));
        findViewById(R.id.btn_mul).setOnClickListener(v -> onBinaryOperatorClick("×"));
        findViewById(R.id.btn_div).setOnClickListener(v -> onBinaryOperatorClick("÷"));
        findViewById(R.id.btn_pow).setOnClickListener(v -> onBinaryOperatorClick("^"));
        findViewById(R.id.btn_mod).setOnClickListener(v -> onBinaryOperatorClick("Mod"));
        findViewById(R.id.btn_nroot).setOnClickListener(v -> onBinaryOperatorClick("y√"));
        findViewById(R.id.btn_exp).setOnClickListener(v -> onExpClick());

        findViewById(R.id.btn_square).setOnClickListener(v -> onSuffixClick("²"));
        findViewById(R.id.btn_cubic).setOnClickListener(v -> onSuffixClick("³"));
        findViewById(R.id.btn_factorial).setOnClickListener(v -> onSuffixClick("!"));
        findViewById(R.id.btn_inverse).setOnClickListener(v -> onSuffixClick("⁻¹"));

        findViewById(R.id.btn_sqrt).setOnClickListener(v -> onPrefixFunctionClick("√"));
        findViewById(R.id.btn_10x).setOnClickListener(v -> onPrefixFunctionClick("10^"));
        findViewById(R.id.btn_ex).setOnClickListener(v -> onPrefixFunctionClick("e^"));
        findViewById(R.id.btn_sin).setOnClickListener(v -> onPrefixFunctionClick("sin"));
        findViewById(R.id.btn_cos).setOnClickListener(v -> onPrefixFunctionClick("cos"));
        findViewById(R.id.btn_tan).setOnClickListener(v -> onPrefixFunctionClick("tan"));
        findViewById(R.id.btn_asin).setOnClickListener(v -> onPrefixFunctionClick("asin"));
        findViewById(R.id.btn_acos).setOnClickListener(v -> onPrefixFunctionClick("acos"));
        findViewById(R.id.btn_atan).setOnClickListener(v -> onPrefixFunctionClick("atan"));
        findViewById(R.id.btn_log).setOnClickListener(v -> onPrefixFunctionClick("log"));
        findViewById(R.id.btn_ln).setOnClickListener(v -> onPrefixFunctionClick("ln"));
        findViewById(R.id.btn_dms).setOnClickListener(v -> onPrefixFunctionClick("dms"));
        findViewById(R.id.btn_deg).setOnClickListener(v -> onPrefixFunctionClick("deg"));

        findViewById(R.id.btn_CE).setOnClickListener(v -> onClearEntryClick());
        findViewById(R.id.btn_C).setOnClickListener(v -> onClearAllClick());
        findViewById(R.id.btn_back).setOnClickListener(v -> onBackspaceClick());
        findViewById(R.id.btn_equal).setOnClickListener(v -> onEqualClick());
    }

    public void btn_Shift_onClick(View v) {
        LinearLayout layout1 = findViewById(R.id.row1_shift1);
        LinearLayout layout2 = findViewById(R.id.row2_shift1);
        LinearLayout layout3 = findViewById(R.id.row1_shift2);
        LinearLayout layout4 = findViewById(R.id.row2_shift2);
        if (layout1.getVisibility() == View.GONE) {
            layout1.setVisibility(View.VISIBLE);
            layout2.setVisibility(View.VISIBLE);
            layout3.setVisibility(View.GONE);
            layout4.setVisibility(View.GONE);
            shiftActive = false;
        } else {
            layout1.setVisibility(View.GONE);
            layout2.setVisibility(View.GONE);
            layout3.setVisibility(View.VISIBLE);
            layout4.setVisibility(View.VISIBLE);
            shiftActive = true;
        }
        btn_shift.setTypeface(shiftActive ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
    }

    public void btn_angleMode_OnClick(View v) {
        degreeMode = !degreeMode;
        btn_angle_mode.setText(degreeMode ? "DEG" : "RAD");
    }

    public void backToMainScreen_OnClick(View v) {
        finish();
    }

    private boolean isErrorState(String text) {
        return ERROR_TEXT.equals(text) || DIV_ZERO_TEXT.equals(text) || text.contains("Infinity");
    }

    private boolean isBinaryOperatorToken(String text) {
        return "+".equals(text) || "-".equals(text) || "×".equals(text)
                || "÷".equals(text) || "^".equals(text) || "Mod".equals(text) || "y√".equals(text);
    }

    private boolean hasValue(String text) {
        return !text.isEmpty() && !isBinaryOperatorToken(text) && !isErrorState(text);
    }

    private void onDigitClick(View v) {
        String digit = ((Button) v).getText().toString();
        String input = tv_result.getText().toString();
        String expression = tv_exp.getText().toString();

        if (completed || isErrorState(input)) {
            expression = "";
            input = "";
            completed = false;
            notation.release();
        }
        if ("0".equals(input) || "π".equals(input)) {
            input = "";
        } else if (isBinaryOperatorToken(input) || "(".equals(input)) {
            expression += input;
            input = "";
        } else if (")".equals(input) || input.endsWith("²") || input.endsWith("³")
                || input.endsWith("!") || input.endsWith("⁻¹")) {
            expression += input + "×";
            input = "";
        }
        tv_result.setText(input + digit);
        tv_exp.setText(expression);
    }

    private void onDotClick() {
        String input = tv_result.getText().toString();
        if (completed || isErrorState(input)) {
            tv_exp.setText("");
            tv_result.setText("0.");
            completed = false;
            notation.release();
            return;
        }
        if (isBinaryOperatorToken(input) || "(".equals(input)) {
            tv_exp.setText(tv_exp.getText().toString() + input);
            tv_result.setText("0.");
            return;
        }
        if (!input.contains(".") && !input.contains("π") && !input.endsWith(")")) {
            tv_result.setText(input + ".");
        }
    }

    private void onExpClick() {
        String input = tv_result.getText().toString();
        if (completed || isErrorState(input) || isBinaryOperatorToken(input)) {
            return;
        }
        if (!input.contains("E") && !input.contains("e") && !input.isEmpty()) {
            tv_result.setText(input + "E");
        }
    }

    private void onConstantClick(String constant) {
        String input = tv_result.getText().toString();
        String expression = tv_exp.getText().toString();
        if (completed || isErrorState(input)) {
            expression = "";
            completed = false;
            notation.release();
        } else if (isBinaryOperatorToken(input) || "(".equals(input)) {
            expression += input;
        } else if (!"0".equals(input)) {
            expression += input + "×";
        }
        tv_exp.setText(expression);
        tv_result.setText(constant);
    }

    private void onNegateClick() {
        String input = tv_result.getText().toString();
        if (isErrorState(input) || "0".equals(input) || isBinaryOperatorToken(input)) {
            return;
        }
        if (completed) {
            tv_exp.setText("");
            completed = false;
            notation.release();
        }
        if (input.endsWith("E")) {
            tv_result.setText(input + "-");
            return;
        }
        if (input.startsWith("-(") && input.endsWith(")")) {
            tv_result.setText(input.substring(2, input.length() - 1));
        } else if (input.startsWith("-")) {
            tv_result.setText(input.substring(1));
        } else {
            tv_result.setText("-(" + input + ")");
        }
    }

    private void onOpenParenClick() {
        String input = tv_result.getText().toString();
        String expression = tv_exp.getText().toString();
        if (completed || isErrorState(input)) {
            tv_exp.setText("");
            tv_result.setText("(");
            completed = false;
            notation.release();
            return;
        }
        if ("0".equals(input)) {
            tv_result.setText("(");
        } else if (isBinaryOperatorToken(input) || "(".equals(input)) {
            tv_exp.setText(expression + input);
            tv_result.setText("(");
        } else {
            tv_exp.setText(expression + input + "×");
            tv_result.setText("(");
        }
    }

    private void onCloseParenClick() {
        String input = tv_result.getText().toString();
        String expression = tv_exp.getText().toString();
        if (completed || isErrorState(input)) {
            return;
        }
        int openCount = countChar(expression + (hasValue(input) ? input : ""), '(');
        int closeCount = countChar(expression + (hasValue(input) ? input : ""), ')');
        if (openCount <= closeCount) {
            return;
        }
        if (hasValue(input) && !"(".equals(input)) {
            tv_exp.setText(expression + input);
            tv_result.setText(")");
        }
    }

    private void onBinaryOperatorClick(String op) {
        String input = tv_result.getText().toString();
        String expression = tv_exp.getText().toString();
        if (isErrorState(input)) {
            onClearAllClick();
            return;
        }
        if (completed) {
            expression = "";
            completed = false;
            notation.release();
        }
        if (hasValue(input)) {
            expression += input;
        }
        tv_exp.setText(expression);
        tv_result.setText(op);
    }

    private void onSuffixClick(String suffix) {
        String input = tv_result.getText().toString();
        if (isErrorState(input) || isBinaryOperatorToken(input) || "(".equals(input)) {
            return;
        }
        if (completed) {
            tv_exp.setText("");
            completed = false;
            notation.release();
        }
        if (input.endsWith("²") || input.endsWith("³") || input.endsWith("!") || input.endsWith("⁻¹")) {
            tv_result.setText("(" + input + ")" + suffix);
        } else {
            tv_result.setText(input + suffix);
        }
    }

    private void onPrefixFunctionClick(String fn) {
        String input = tv_result.getText().toString();
        if (isErrorState(input) || isBinaryOperatorToken(input) || "(".equals(input)) {
            return;
        }
        if (completed) {
            tv_exp.setText("");
            completed = false;
            notation.release();
        }
        if ("10^".equals(fn) || "e^".equals(fn)) {
            tv_result.setText(fn + "(" + input + ")");
        } else {
            tv_result.setText(fn + "(" + input + ")");
        }
    }

    private void onClearEntryClick() {
        if (completed || isErrorState(tv_result.getText().toString())) {
            onClearAllClick();
        } else {
            tv_result.setText("0");
        }
    }

    private void onClearAllClick() {
        tv_exp.setText("");
        tv_result.setText("0");
        completed = false;
        notation.release();
    }

    private void onBackspaceClick() {
        if (completed) {
            return;
        }
        String input = tv_result.getText().toString();
        if (isErrorState(input) || input.length() <= 1 || (input.length() == 2 && input.startsWith("-"))) {
            tv_result.setText("0");
            return;
        }
        if (input.endsWith("⁻¹")) {
            input = input.substring(0, input.length() - 2);
        } else {
            input = input.substring(0, input.length() - 1);
        }
        if (input.isEmpty() || "-".equals(input)) {
            input = "0";
        }
        tv_result.setText(input);
    }

    private void onEqualClick() {
        if (completed) {
            return;
        }
        String input = tv_result.getText().toString();
        String expression = tv_exp.getText().toString();
        if (isErrorState(input)) {
            return;
        }
        if (hasValue(input)) {
            expression += input;
        }
        if (expression.isEmpty()) {
            return;
        }
        String prepared = prepareScientificExpression(expression);
        notation.release();
        notation.setExpression(prepared);
        int flag = notation.checkExpression();
        if (flag == -1) {
            Toast.makeText(getApplicationContext(), MISSING_CLOSE, Toast.LENGTH_LONG).show();
        } else if (flag == -2) {
            Toast.makeText(getApplicationContext(), MISSING_OPEN, Toast.LENGTH_LONG).show();
        } else {
            try {
                double resultVal = notation.computeDouble(prepared, degreeMode);
                String formatted = functions.formatDisplay(resultVal);
                vibrateFeedback();
                completed = true;
                tv_exp.setText(expression);
                tv_result.setText(formatted);
                if (!isErrorState(formatted)) {
                    db.add(new Calculation(expression, formatted));
                }
            } catch (ArithmeticException e) {
                completed = true;
                tv_exp.setText(expression);
                tv_result.setText(e.getMessage() != null && e.getMessage().contains("zero") ? DIV_ZERO_TEXT : ERROR_TEXT);
            } catch (Exception e) {
                completed = true;
                tv_exp.setText(expression);
                tv_result.setText(ERROR_TEXT);
            }
        }
    }

    static String prepareScientificExpression(String expr) {
        String s = expr;
        s = s.replace("Mod", "%");
        s = s.replace("y√", " nroot ");
        s = s.replace("²", "^^2");
        s = s.replace("³", "^^3");
        s = s.replace("⁻¹", "^^(-1)");
        s = s.replace('×', '*');
        s = s.replace('÷', '/');
        s = s.replace("√", "sqrt");
        s = s.replace("^", "^^");
        // Avoid quadrupling carets if any ^^ already existed
        while (s.contains("^^^^")) {
            s = s.replace("^^^^", "^^");
        }
        return s;
    }

    private void vibrateFeedback() {
        if (vibrator == null || !vibrator.hasVibrator()) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(50);
        }
    }

    private int countChar(String str, char target) {
        int count = 0;
        for (int i = 0; i < str.length(); i++) {
            if (str.charAt(i) == target) {
                count++;
            }
        }
        return count;
    }
}
