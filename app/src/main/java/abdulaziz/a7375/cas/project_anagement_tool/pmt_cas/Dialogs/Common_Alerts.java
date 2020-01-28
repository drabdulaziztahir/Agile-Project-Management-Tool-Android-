package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Dialogs;

import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.icu.text.CaseMap;

import androidx.annotation.Nullable;

public class Common_Alerts {
  public   static AlertDialog alertDialog;
 public    static ProgressDialog progressDialog;

    public static void ShowAlertDialog(Context context, String title, String message) {

        alertDialog = new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.dismiss();
                    }
                }).create();
        alertDialog.show();

    }

    public static void ShowProgressDialog(Context context, String title, @Nullable String message) {

        progressDialog = new ProgressDialog(context);
        progressDialog.setTitle(title);
        progressDialog.setMessage(message);
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.setButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
            }
        });
        progressDialog.create();
        progressDialog.show();
    }

}
