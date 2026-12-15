package vn.edu.itdlu.a1610207.calculator.Activity;

import vn.edu.itdlu.a1610207.calculator.R;

public class activity_angle extends BaseUnitConverterActivity {
    @Override
    protected int getLayoutResId() {
        return R.layout.activity_angle;
    }

    @Override
    protected int getSpinner1Id() {
        return R.id.spinner_angle_1;
    }

    @Override
    protected int getSpinner2Id() {
        return R.id.spinner_angle_2;
    }

    @Override
    protected int getEditText1Id() {
        return R.id.et_angle_1;
    }

    @Override
    protected int getEditText2Id() {
        return R.id.et_angle_2;
    }

    @Override
    protected String[] getUnitArray() {
        return functions.Angle;
    }
}
