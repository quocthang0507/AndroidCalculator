package vn.edu.itdlu.a1610207.calculator.Activity;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import java.util.ArrayList;
import java.util.List;

import vn.edu.itdlu.a1610207.calculator.Core.CoreFunctions;
import vn.edu.itdlu.a1610207.calculator.Core.PolishNotation;
import vn.edu.itdlu.a1610207.calculator.Core.UiUtils;
import vn.edu.itdlu.a1610207.calculator.Database.Calculation;
import vn.edu.itdlu.a1610207.calculator.Database.CustomAdapter;
import vn.edu.itdlu.a1610207.calculator.Database.Database;
import vn.edu.itdlu.a1610207.calculator.R;

public class activity_standard extends AppCompatActivity implements AdapterView.OnItemClickListener {
    private static final String MISSING_CLOSE = "Missing \")\"";
    private static final String MISSING_OPEN = "Missing \"(\"";
    private static final String ALERT = "Are you sure want to delete?";
    private static final String ERROR_TEXT = "Error";
    private static final String DIV_ZERO_TEXT = "Cannot divide by zero";
    private static final int MENU_ITEM_SELECT = 111;
    private static final int MENU_ITEM_DELETE = 222;
    private static final int MENU_ITEM_DELETE_OTHERS = 333;
    private static final int MENU_ITEM_DELETE_ALL = 444;

    private TextView tv_result, tv_exp;
    private final String operators = "[+×÷]";
    private final String special = "[%²⁻¹)]";
    private final PolishNotation notation = new PolishNotation();
    private final CoreFunctions functions = new CoreFunctions();
    private boolean completed = false;
    private ListView listView;
    private final List<Calculation> listCalculations = new ArrayList<>();
    private CustomAdapter adapter;
    private DrawerLayout drawerLayout;
    private Vibrator vibrator;
    private Database db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.i(getResources().getString(R.string.tag), "Opening activity_standard...");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_standard);
        UiUtils.applySystemBarInsets(this, findViewById(R.id.standard_content_frame));
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        db = new Database(this);
        map();
        loadDB2ListView();
        registerForContextMenu(listView);
    }

    void map() {
        tv_result = findViewById(R.id.result);
        tv_exp = findViewById(R.id.formula);
        listView = findViewById(R.id.list_history);
        listView.setOnItemClickListener(this);
        drawerLayout = findViewById(R.id.layout_history);
        vibrator = (Vibrator) this.getSystemService(Context.VIBRATOR_SERVICE);
        adapter = new CustomAdapter(getApplicationContext(), listCalculations);
        listView.setAdapter(adapter);
    }

    void loadDB2ListView() {
        listCalculations.clear();
        listCalculations.addAll(db.getAll());
        adapter.notifyDataSetChanged();
    }

    public void backToMainScreen_OnClick(View v) {
        finish();
    }

    static String prepareExpression(String str) {
        String s = str.replace("%", "/100");
        s = s.replace("²", "^^2");
        s = s.replace("⁻¹", "^^(-1)");
        s = s.replace('×', '*');
        s = s.replace('÷', '/');
        s = s.replace("√", "sqrt");
        return s;
    }

    boolean isErrorState(String str) {
        return ERROR_TEXT.equals(str) || DIV_ZERO_TEXT.equals(str) || str.contains("Infinity");
    }

    boolean containDigit(String str) {
        return !str.isEmpty() && !str.matches(operators) && !"-".equals(str) && !isErrorState(str);
    }

    boolean endWithSpecial(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        if (str.endsWith("⁻¹")) {
            return true;
        }
        String last = str.substring(str.length() - 1);
        return last.matches(special);
    }

    public void btn_number_OnClick(View v) {
        String input = tv_result.getText().toString();
        String expression = tv_exp.getText().toString();
        if (completed || isErrorState(input)) {
            expression = "";
            input = "";
            completed = false;
            notation.release();
        }
        if ("0".equals(input) || endWithSpecial(input)) {
            input = "";
        } else if (input.matches(operators) || "-".equals(input)) {
            expression += input;
            input = "";
        }
        input += ((Button) v).getText().toString();
        tv_result.setText(input);
        tv_exp.setText(expression);
    }

    public void btn_neg_OnClick(View v) {
        String input = tv_result.getText().toString();
        if (isErrorState(input) || "0".equals(input)) {
            return;
        }
        if (completed) {
            tv_exp.setText("");
            completed = false;
            notation.release();
        }
        if (containDigit(input)) {
            if (input.startsWith("-(") && input.endsWith(")")) {
                input = input.substring(2, input.length() - 1);
            } else if (input.startsWith("-")) {
                input = input.substring(1);
            } else {
                input = "-(" + input + ")";
            }
            tv_result.setText(input);
        }
    }

    public void btn_dot_OnClick(View v) {
        String input = tv_result.getText().toString();
        if (completed || isErrorState(input)) {
            tv_exp.setText("");
            tv_result.setText("0.");
            completed = false;
            notation.release();
            return;
        }
        if (input.matches(operators) || "-".equals(input)) {
            tv_exp.setText(tv_exp.getText().toString() + input);
            tv_result.setText("0.");
            return;
        }
        if (!input.isEmpty() && Character.isDigit(input.charAt(input.length() - 1)) && !input.contains(".")) {
            tv_result.setText(input + ".");
        }
    }

    public void btn_equal_OnClick(View v) {
        if (completed) {
            return;
        }
        String exp = tv_exp.getText().toString();
        String input = tv_result.getText().toString();
        if (isErrorState(input)) {
            return;
        }
        if (containDigit(input)) {
            exp += input;
        }
        if (exp.isEmpty()) {
            return;
        }
        String prepared = prepareExpression(exp);
        notation.release();
        notation.setExpression(prepared);
        int flag = notation.checkExpression();
        if (flag == -1) {
            Toast.makeText(getApplicationContext(), MISSING_CLOSE, Toast.LENGTH_LONG).show();
        } else if (flag == -2) {
            Toast.makeText(getApplicationContext(), MISSING_OPEN, Toast.LENGTH_LONG).show();
        } else {
            try {
                double evaluated = notation.computeDouble(prepared, true);
                String formatted = functions.formatDisplay(evaluated);
                triggerFeedbackVibration();
                completed = true;
                tv_result.setText(formatted);
                tv_exp.setText(exp);
                if (!isErrorState(formatted)) {
                    Calculation newItem = new Calculation(exp, formatted);
                    db.add(newItem);
                    listCalculations.add(0, newItem);
                    adapter.notifyDataSetChanged();
                }
            } catch (ArithmeticException e) {
                completed = true;
                tv_exp.setText(exp);
                tv_result.setText(e.getMessage() != null && e.getMessage().contains("zero") ? DIV_ZERO_TEXT : ERROR_TEXT);
            } catch (Exception e) {
                completed = true;
                tv_exp.setText(exp);
                tv_result.setText(ERROR_TEXT);
            }
        }
    }

    private void triggerFeedbackVibration() {
        if (vibrator == null || !vibrator.hasVibrator()) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(50);
        }
    }

    public void btn_opr_OnClick(View v) {
        String input = tv_result.getText().toString();
        String expression = tv_exp.getText().toString();
        if (isErrorState(input)) {
            btn_deleteAll_OnClick(v);
            return;
        }
        if (completed) {
            expression = "";
            completed = false;
            notation.release();
        }
        if (containDigit(input)) {
            expression += input;
        }
        int id = v.getId();
        if (id == R.id.btn_plus) {
            input = "+";
        } else if (id == R.id.btn_mul) {
            input = "×";
        } else if (id == R.id.btn_sub) {
            input = "-";
        } else {
            input = "÷";
        }
        tv_exp.setText(expression);
        tv_result.setText(input);
    }

    public void btn_deleteAll_OnClick(View v) {
        tv_exp.setText("");
        tv_result.setText("0");
        notation.release();
        completed = false;
    }

    public void btn_delete_OnClick(View v) {
        if (completed || isErrorState(tv_result.getText().toString())) {
            btn_deleteAll_OnClick(v);
        } else {
            tv_result.setText("0");
        }
    }

    public void btn_backspace_OnClick(View v) {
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

    public void btn_sqrt_OnClick(View v) {
        String input = tv_result.getText().toString();
        if (isErrorState(input)) {
            return;
        }
        if (completed) {
            tv_exp.setText("");
            completed = false;
            notation.release();
        }
        if (containDigit(input)) {
            tv_result.setText("√(" + input + ")");
        }
    }

    public void btn_percent_OnClick(View v) {
        String input = tv_result.getText().toString();
        if (isErrorState(input)) {
            return;
        }
        if (completed) {
            tv_exp.setText("");
            completed = false;
            notation.release();
        }
        if (endWithSpecial(input)) {
            input = "(" + input + ")%";
        } else if (containDigit(input)) {
            input += "%";
        }
        tv_result.setText(input);
    }

    public void btn_square_OnClick(View v) {
        String input = tv_result.getText().toString();
        if (isErrorState(input)) {
            return;
        }
        if (completed) {
            tv_exp.setText("");
            completed = false;
            notation.release();
        }
        if (endWithSpecial(input)) {
            input = "(" + input + ")²";
        } else if (containDigit(input)) {
            input += "²";
        }
        tv_result.setText(input);
    }

    public void btn_reverse_OnClick(View v) {
        String input = tv_result.getText().toString();
        if (isErrorState(input)) {
            return;
        }
        if (completed) {
            tv_exp.setText("");
            completed = false;
            notation.release();
        }
        if (endWithSpecial(input)) {
            input = "(" + input + ")⁻¹";
        } else if (containDigit(input)) {
            input += "⁻¹";
        }
        tv_result.setText(input);
    }

    public void btn_history_OnClick(View v) {
        drawerLayout.openDrawer(GravityCompat.END);
    }

    @Override
    public void onItemClick(final AdapterView<?> list, final View v, final int position, final long id) {
        selectItem(listCalculations.get(position));
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View view, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, view, menuInfo);
        menu.setHeaderTitle(R.string.title_context_menu);
        menu.add(0, MENU_ITEM_SELECT, 0, R.string.context_menu_select);
        menu.add(0, MENU_ITEM_DELETE, 1, R.string.context_menu_delete);
        menu.add(0, MENU_ITEM_DELETE_ALL, 2, R.string.context_menu_delete_all);
        menu.add(0, MENU_ITEM_DELETE_OTHERS, 3, R.string.context_menu_delete_but_others);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info == null) {
            return false;
        }
        final Calculation calc = (Calculation) this.listView.getItemAtPosition(info.position);
        switch (item.getItemId()) {
            case MENU_ITEM_SELECT:
                selectItem(calc);
                break;
            case MENU_ITEM_DELETE:
                confirmAndRun(() -> deleteItem(calc));
                break;
            case MENU_ITEM_DELETE_ALL:
                confirmAndRun(this::deleteAll);
                break;
            case MENU_ITEM_DELETE_OTHERS:
                confirmAndRun(() -> deleteOthers(calc));
                break;
            default:
                return false;
        }
        return true;
    }

    private void confirmAndRun(Runnable action) {
        new AlertDialog.Builder(this)
                .setMessage(ALERT)
                .setCancelable(false)
                .setPositiveButton("Yes", (dialog, which) -> action.run())
                .setNegativeButton("No", null)
                .show();
    }

    void selectItem(Calculation calc) {
        tv_exp.setText(calc.getExpression());
        tv_result.setText(calc.getResult());
        completed = true;
        notation.release();
        drawerLayout.closeDrawers();
    }

    void deleteItem(Calculation calc) {
        db.delete(calc);
        loadDB2ListView();
    }

    void deleteAll() {
        db.deleteAll();
        loadDB2ListView();
    }

    void deleteOthers(Calculation calc) {
        db.deleteOthers(calc);
        loadDB2ListView();
    }
}
