package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Create_Sprint;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Calendar;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activity_Create_Sprint1;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activity_Create_Sprint2;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Dialog_Add_Developers_To_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Create_New_Sprint extends AppCompatActivity {
    FloatingActionButton floatingActionButton;
    View startDate, endDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__create__new__sprint);

        floatingActionButton = findViewById(R.id.floatingActionButton);
        startDate = findViewById(R.id.start_date_sprint);
        endDate = findViewById(R.id.end_date_sprint);

        floatingActionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Dialog_Add_Developers_To_Sprint dialog = new Dialog_Add_Developers_To_Sprint();
                //FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
                //dialog.show(fragmentTransaction, Dialog_Add_Developers_To_Sprint.TAG);
                startActivity(new Intent(Activity_Create_New_Sprint.this, Activity_Create_Sprint1.class));
            }
        });

        final DatePickerDialog.OnDateSetListener listener = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {

            }
        };
        startDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar calendar = Calendar.getInstance();
                //new DatePickerDialog(Activity_Create_New_Sprint.this);
                DatePickerDialog pickerDialog = new DatePickerDialog(Activity_Create_New_Sprint.this,listener, 2019, 12, 30);
                pickerDialog.show();
            }
        });

        endDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar calendar = Calendar.getInstance();
                //new DatePickerDialog(Activity_Create_New_Sprint.this);
                DatePickerDialog pickerDialog = new DatePickerDialog(Activity_Create_New_Sprint.this,listener, 2019, 12, 30);
                pickerDialog.show();
            }
        });
    }
}