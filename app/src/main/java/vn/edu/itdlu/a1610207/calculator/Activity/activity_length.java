package vn.edu.itdlu.a1610207.calculator.Activity;

import vn.edu.itdlu.a1610207.calculator.R;

public class activity_length extends BaseUnitConverterActivity {
    @Override
    protected int getLayoutResId() {
        return R.layout.activity_length;
    }

    @Override
    protected int getSpinner1Id() {
        return R.id.spinner_length_1;
    }

    @Override
    protected int getSpinner2Id() {
        return R.id.spinner_length_2;
    }

    @Override
    protected int getEditText1Id() {
        return R.id.et_length_1;
    }

    @Override
    protected int getEditText2Id() {
        return R.id.et_length_2;
    }

    @Override
    protected String[] getUnitArray() {
        return functions.Length;
    }
}
