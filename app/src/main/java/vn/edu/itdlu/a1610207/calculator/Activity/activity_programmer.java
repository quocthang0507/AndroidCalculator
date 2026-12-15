package vn.edu.itdlu.a1610207.calculator.Activity;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

import vn.edu.itdlu.a1610207.calculator.Core.CoreFunctions;
import vn.edu.itdlu.a1610207.calculator.Core.PolishNotation;
import vn.edu.itdlu.a1610207.calculator.Core.UiUtils;
import vn.edu.itdlu.a1610207.calculator.R;

public class activity_programmer extends AppCompatActivity implements TextWatcher {
    private static final String RO_R = "RoR(";
    private static final String RO_L = "RoL(";
    private static final String MISSING_CLOSE = "Missing \")\"";
    private static final String MISSING_OPEN = "Missing \"(\"";
    private static final String RSH = "Rsh";
    private static final String LSH = "Lsh";
    private static final String AND = "And";
    private static final String XOR = "Xor";
    private static final String OR = "Or";
    private static final String OCT = "OCT";
    private static final String HEX = "HEX";
    private static final String DEC = "DEC";
    private static final String BIN = "BIN";
    private static final String ERROR_TEXT = "Error";

    private Button btn_hex, btn_dec, btn_bin, btn_oct;
    private String currentBase = "";
    private int _currentBase = 10;
    private TextView result, exp, tv_dec, tv_oct, tv_hex, tv_bin, temp;
    private final PolishNotation notation = new PolishNotation();
    private boolean completed = false;
    private final List<Integer> listID = new ArrayList<>();
    private final CoreFunctions functions = new CoreFunctions();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.i(getResources().getString(R.string.tag), "Opening activity_programmer...");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_programmer);
        UiUtils.applySystemBarInsets(this, findViewById(android.R.id.content));
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        map();
        getAllNumberButtons();
        findViewById(R.id.btn_dec).performClick();
    }

    void map() {
        btn_bin = findViewById(R.id.btn_bin);
        btn_dec = findViewById(R.id.btn_dec);
        btn_hex = findViewById(R.id.btn_hex);
        btn_oct = findViewById(R.id.btn_oct);
        result = findViewById(R.id.tv_result);
        exp = findViewById(R.id.tv_exp);
        tv_bin = findViewById(R.id.tv_bin);
        tv_dec = findViewById(R.id.tv_dec);
        tv_hex = findViewById(R.id.tv_hex);
        tv_oct = findViewById(R.id.tv_oct);
    }

    public void backToMainScreen_OnClick(View v) {
        finish();
    }

    void resetMode() {
        Button[] baseBtns = {btn_bin, btn_oct, btn_hex, btn_dec};
        int inactiveColor = ContextCompat.getColor(this, R.color.text_secondary);
        for (Button btn : baseBtns) {
            btn.setTypeface(Typeface.DEFAULT);
            btn.setBackgroundResource(android.R.color.transparent);
            btn.setTextColor(inactiveColor);
        }
        tv_oct.removeTextChangedListener(this);
        tv_hex.removeTextChangedListener(this);
        tv_dec.removeTextChangedListener(this);
        tv_bin.removeTextChangedListener(this);
    }

    public void btn_base_OnClick(View v) {
        resetMode();
        Button button = findViewById(v.getId());
        currentBase = button.getText().toString();
        if (DEC.equals(currentBase)) {
            _currentBase = 10;
        } else if (HEX.equals(currentBase)) {
            _currentBase = 16;
        } else if (OCT.equals(currentBase)) {
            _currentBase = 8;
        } else {
            _currentBase = 2;
        }
        changeStatusButtons(currentBase);
    }

    void getAllNumberButtons() {
        LinearLayout row1 = findViewById(R.id.row_1);
        LinearLayout row2 = findViewById(R.id.row_2);
        LinearLayout row3 = findViewById(R.id.row_3);
        int len = row1.getChildCount();
        for (int i = 0; i < len; i++) {
            listID.add(row1.getChildAt(i).getId());
            listID.add(row2.getChildAt(i).getId());
            listID.add(row3.getChildAt(i).getId());
        }
    }

    void makeAllNumberButtonsDisable() {
        for (int id : listID) {
            View view = findViewById(id);
            view.setEnabled(false);
            view.setAlpha(0.3f);
        }
    }

    private void setActiveBaseStyle(Button activeBtn) {
        activeBtn.setTypeface(Typeface.DEFAULT_BOLD);
        activeBtn.setBackgroundResource(R.drawable.bg_pill);
        activeBtn.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));
    }

    void changeStatusButtons(String stt) {
        makeAllNumberButtonsDisable();
        Button button;
        switch (stt) {
            case DEC:
                setActiveBaseStyle(btn_dec);
                temp = tv_dec;
                for (int id : listID) {
                    button = findViewById(id);
                    char ch = button.getText().charAt(0);
                    if (ch >= '0' && ch <= '9') {
                        button.setAlpha(1f);
                        button.setEnabled(true);
                    }
                }
                break;
            case HEX:
                setActiveBaseStyle(btn_hex);
                temp = tv_hex;
                for (int id : listID) {
                    button = findViewById(id);
                    button.setEnabled(true);
                    button.setAlpha(1f);
                }
                break;
            case OCT:
                setActiveBaseStyle(btn_oct);
                temp = tv_oct;
                for (int id : listID) {
                    button = findViewById(id);
                    char ch = button.getText().charAt(0);
                    if (ch >= '0' && ch <= '7') {
                        button.setAlpha(1f);
                        button.setEnabled(true);
                    }
                }
                break;
            case BIN:
                setActiveBaseStyle(btn_bin);
                temp = tv_bin;
                Button btn_0 = findViewById(R.id.btn_0);
                Button btn_1 = findViewById(R.id.btn_1);
                btn_0.setAlpha(1f);
                btn_1.setAlpha(1f);
                btn_0.setEnabled(true);
                btn_1.setEnabled(true);
                break;
            default:
                break;
        }
        String currentDisplayed = result.getText().toString();
        if (containDigit(currentDisplayed) || ERROR_TEXT.equals(currentDisplayed)) {
            result.setText(temp.getText());
        }
        temp.addTextChangedListener(this);
    }

    public void btn_number_OnClick(View v) {
        String input = result.getText().toString();
        String expression = exp.getText().toString();
        if (completed || ERROR_TEXT.equals(input)) {
            completed = false;
            expression = "";
            input = "";
            notation.release();
        }
        if ("0".equals(input)) {
            input = "";
        } else if (!containDigit(input)) {
            expression += input;
            input = "";
        }
        String digit = ((Button) v).getText().toString();
        String candidate = input + digit;
        try {
            functions.parseLongInBase(candidate, _currentBase);
            result.setText(candidate);
            temp.setText(candidate);
            exp.setText(expression);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "64-bit integer limit reached", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
    }

    @Override
    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        String number = temp.getText().toString().trim();
        if (number.isEmpty() || !containDigit(number)) {
            return;
        }
        try {
            long val = functions.parseLongInBase(number, _currentBase);
            if (!DEC.equals(currentBase)) {
                tv_dec.setText(functions.formatLongInBase(val, 10));
            }
            if (!HEX.equals(currentBase)) {
                tv_hex.setText(functions.formatLongInBase(val, 16));
            }
            if (!OCT.equals(currentBase)) {
                tv_oct.setText(functions.formatLongInBase(val, 8));
            }
            if (!BIN.equals(currentBase)) {
                tv_bin.setText(functions.formatLongInBase(val, 2));
            }
        } catch (NumberFormatException ignored) {
        }
    }

    @Override
    public void afterTextChanged(Editable editable) {
    }

    boolean containDigit(String str) {
        if (str == null || str.isEmpty() || ERROR_TEXT.equals(str)) {
            return false;
        }
        int start = 0;
        if (str.charAt(0) == '-') {
            if (str.length() == 1) {
                return false;
            }
            start = 1;
        }
        for (int i = start; i < str.length(); i++) {
            char ch = str.charAt(i);
            if (!Character.isDigit(ch) && (ch < 'A' || ch > 'F')) {
                return false;
            }
        }
        return true;
    }

    public void btn_opr_OnClick(View v) {
        String input = result.getText().toString();
        String expression = exp.getText().toString();
        if (ERROR_TEXT.equals(input)) {
            btn_delete_onClick(v);
            return;
        }
        if (completed) {
            completed = false;
            expression = input;
        } else if (containDigit(input) || input.contains(")")) {
            expression += input;
        }
        int id = v.getId();
        String op;
        if (id == R.id.btn_plus) {
            op = "+";
        } else if (id == R.id.btn_sub) {
            op = "-";
        } else if (id == R.id.btn_mul) {
            op = "*";
        } else if (id == R.id.btn_div) {
            op = "/";
        } else {
            String name = ((Button) v).getText().toString();
            if (OR.equals(name)) {
                op = "|";
            } else if (XOR.equals(name)) {
                op = "^";
            } else if (AND.equals(name)) {
                op = "&";
            } else if (LSH.equals(name)) {
                op = "<<";
            } else if (RSH.equals(name)) {
                op = ">>";
            } else {
                op = name;
            }
        }
        exp.setText(expression);
        result.setText(op);
    }

    public void btn_equal_OnClick(View v) {
        if (completed) {
            return;
        }
        String input = result.getText().toString();
        String expression = exp.getText().toString();
        if (ERROR_TEXT.equals(input)) {
            return;
        }
        if (containDigit(input) || ")".equals(input)) {
            expression += input;
        }
        if (expression.isEmpty()) {
            return;
        }

        notation.release();
        notation.setExpression(expression);
        int flag = notation.checkExpression();
        if (flag == -1) {
            Toast.makeText(getApplicationContext(), MISSING_CLOSE, Toast.LENGTH_LONG).show();
        } else if (flag == -2) {
            Toast.makeText(getApplicationContext(), MISSING_OPEN, Toast.LENGTH_LONG).show();
        } else {
            try {
                long evaluated = notation.computeInteger(expression, _currentBase);
                String formatted = functions.formatLongInBase(evaluated, _currentBase);
                exp.setText(expression);
                completed = true;
                result.setText(formatted);
                temp.setText(formatted);
            } catch (ArithmeticException e) {
                completed = true;
                exp.setText(expression);
                result.setText(ERROR_TEXT);
                Toast.makeText(getApplicationContext(), "Cannot divide by zero", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                completed = true;
                exp.setText(expression);
                result.setText(ERROR_TEXT);
            }
        }
    }

    public void btn_delete_onClick(View v) {
        completed = false;
        result.setText("0");
        tv_dec.setText("0");
        tv_hex.setText("0");
        tv_oct.setText("0");
        tv_bin.setText("0");
        exp.setText("");
        notation.release();
    }

    public void btn_backspace_onClick(View v) {
        if (completed) {
            return;
        }
        String input = result.getText().toString();
        if (ERROR_TEXT.equals(input) || input.length() <= 1 || (input.length() == 2 && input.startsWith("-"))) {
            result.setText("0");
            temp.setText("0");
            return;
        }
        if (containDigit(input)) {
            input = input.substring(0, input.length() - 1);
            result.setText(input);
            temp.setText(input);
        } else {
            result.setText("0");
            temp.setText("0");
        }
    }

    public void btn_not_onClick(View v) {
        applyUnaryIntegerOp("~", n -> ~n);
    }

    public void btn_neg_onClick(View v) {
        applyUnaryIntegerOp("-", n -> -n);
    }

    public void btn_rotateLeft_onClick(View v) {
        applyUnaryIntegerOp(RO_L.replace("(", ""), n -> Long.rotateLeft(n, 1));
    }

    public void btn_rotateRight_onClick(View v) {
        applyUnaryIntegerOp(RO_R.replace("(", ""), n -> Long.rotateRight(n, 1));
    }

    private interface LongUnaryOp {
        long apply(long value);
    }

    private void applyUnaryIntegerOp(String opLabel, LongUnaryOp op) {
        String expression = exp.getText().toString();
        String input = result.getText().toString();
        if (!containDigit(input)) {
            return;
        }
        try {
            long value = functions.parseLongInBase(input, _currentBase);
            long updated = op.apply(value);
            String formatted = functions.formatLongInBase(updated, _currentBase);
            if (completed) {
                exp.setText(opLabel + "(" + expression + ")");
            }
            result.setText(formatted);
            temp.setText(formatted);
        } catch (NumberFormatException ignored) {
        }
    }

    public void btn_parenthesis_onClick(View v) {
        String input = result.getText().toString();
        String expression = exp.getText().toString();
        String paren = ((Button) v).getText().toString();
        if (completed) {
            if ("(".equals(paren)) {
                completed = false;
                exp.setText("");
                result.setText("(");
                notation.release();
            }
            return;
        }
        if ("(".equals(paren)) {
            if ("0".equals(input)) {
                result.setText("(");
            } else if (!containDigit(input)) {
                exp.setText(expression + input);
                result.setText("(");
            }
        } else if (")".equals(paren) && countChar(expression, '(') > countChar(expression, ')')) {
            if (containDigit(input) || ")".equals(input)) {
                exp.setText(expression + input);
                result.setText(")");
            }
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
