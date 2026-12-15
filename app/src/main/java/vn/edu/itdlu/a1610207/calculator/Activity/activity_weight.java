package vn.edu.itdlu.a1610207.calculator.Activity;

import vn.edu.itdlu.a1610207.calculator.R;

public class activity_weight extends BaseUnitConverterActivity {
    @Override
    protected int getLayoutResId() {
        return R.layout.activity_weight;
    }

    @Override
    protected int getSpinner1Id() {
        return R.id.spinner_weight_1;
    }

    @Override
    protected int getSpinner2Id() {
        return R.id.spinner_weight_2;
    }

    @Override
    protected int getEditText1Id() {
        return R.id.et_weight_1;
    }

    @Override
    protected int getEditText2Id() {
        return R.id.et_weight_2;
    }

    @Override
    protected String[] getUnitArray() {
        return functions.Weight_Mass;
    }
}
