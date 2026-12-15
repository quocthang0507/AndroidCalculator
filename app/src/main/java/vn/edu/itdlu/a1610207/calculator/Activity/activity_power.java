package vn.edu.itdlu.a1610207.calculator.Activity;

import vn.edu.itdlu.a1610207.calculator.R;

public class activity_power extends BaseUnitConverterActivity {
    @Override
    protected int getLayoutResId() {
        return R.layout.activity_power;
    }

    @Override
    protected int getSpinner1Id() {
        return R.id.spinner_power_1;
    }

    @Override
    protected int getSpinner2Id() {
        return R.id.spinner_power_2;
    }

    @Override
    protected int getEditText1Id() {
        return R.id.et_power_1;
    }

    @Override
    protected int getEditText2Id() {
        return R.id.et_power_2;
    }

    @Override
    protected String[] getUnitArray() {
        return functions.Power;
    }
}
