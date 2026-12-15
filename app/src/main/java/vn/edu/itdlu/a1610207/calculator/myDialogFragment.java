package vn.edu.itdlu.a1610207.calculator;

import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

public class myDialogFragment extends DialogFragment {
    private String title;
    private String message;
    private String button;

    public myDialogFragment() {
        title = "About...";
        message = "Author: La Quốc Thắng \r\n" +
                "Student ID: 1610207\r\n" +
                "Study at: Dalat University\r\n\n" +
                "Email 1: quocthang0507@gmail.com\r\n" +
                "Email 2: quocthang_0507@yahoo.com.vn\r\n";
        button = "OK, Thank author a lot :)))";
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setButton(String button) {
        this.button = button;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setPositiveButton(button, (dialogInterface, i) -> {
        });
        return builder.create();
    }
}
