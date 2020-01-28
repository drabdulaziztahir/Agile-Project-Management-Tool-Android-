package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.textfield.TextInputEditText;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Create_Sprint1 extends AppCompatActivity {
    Button btn_next1;
    TextInputEditText tietHeading, tietDescription;
    String heading, description;
    static Model_Sprint sprintToCreate;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__create__sprint1);

        btn_next1 = findViewById(R.id.btn_next1);
        tietHeading = findViewById(R.id.tiet_sprint_heading);
        tietDescription = findViewById(R.id.tiet_description);

        btn_next1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
        heading = tietHeading.getText().toString();
        description = tietDescription.getText().toString();
                if (!heading.isEmpty()){
                    if (!description.isEmpty()){
                        if (!(heading.length()<5)){
                            sprintToCreate = new Model_Sprint();
                            sprintToCreate.setHeading(heading);
                            sprintToCreate.setDescription(description);
                            Intent intent = new Intent(Activity_Create_Sprint1.this, Activity_Create_Sprint2.class);
                            intent.putExtra("Heading",heading);
                            intent.putExtra("Description", description);
                            startActivity(intent);
                        }else{
                            tietHeading.setError("Should greater than 5 characters.");
                        }
                    }else{
                        tietDescription.setError("Required");
                    }
                }else{
                    tietHeading.setError("Required");
                }
                //Deleted these two lines after testing..
                sprintToCreate = new Model_Sprint();
                startActivity(new Intent(Activity_Create_Sprint1.this, Activity_Create_Sprint2.class));
            }
        });
    }
}
