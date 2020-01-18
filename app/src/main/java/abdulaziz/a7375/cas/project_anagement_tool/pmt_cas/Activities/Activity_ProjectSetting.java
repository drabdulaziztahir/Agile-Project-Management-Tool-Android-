package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.All_Projects_Model;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_ProjectSetting extends AppCompatActivity {
    String projectUpdateKey;
    String companyKey;
    static String updateImageUrl;

    ImageView ivUpdateImage;
    TextView tvUpdateImage;
    TextInputEditText etEditProjectName;
    Button btnUpdateProject;

    FirebaseDatabase database;
    DatabaseReference mRef;

    static int adapterPosition;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__project_setting);

        database = FirebaseDatabase.getInstance();
        mRef = database.getReference("PMT_CAS");

        updateImageUrl = "";
        initViews();

        Intent intent = getIntent();

        projectUpdateKey = intent.getStringExtra("updateKey");
        companyKey = intent.getStringExtra("companyKey");
        adapterPosition = intent.getIntExtra("adapterPosition", -1);

       // Log.d("mytag", "pkey to update  " + Activity_AllProjects.all_projects_modelsList.get(adapterPosition).getProjectId()+ "   cKey:  " + companyKey+" adapterpos: "+adapterPosition);

        tvUpdateImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //intent to gallery pick
                //pick image and update to firestorage and get its download url and set it to imageurl string

            }
        });

        btnUpdateProject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String updatedProjectDes = etEditProjectName.getText().toString();

                if (!updatedProjectDes.equals("")) {


                    final All_Projects_Model updatedModel = new All_Projects_Model();
                    updatedModel.setProjectName("updatedName");
                    updatedModel.setProjectDescription("updated Des");
                    updatedModel.setProjectEstimatedTime("updated etsTime");
                    updatedModel.setProjectImages("update img");

                    Map updateMap = new HashMap();
                    updateMap.put(projectUpdateKey, updatedModel);

                    mRef.child("Projects").child(companyKey).updateChildren(updateMap).addOnCompleteListener(new OnCompleteListener() {
                        @Override
                        public void onComplete(@NonNull Task task) {
                            if (task.isSuccessful()) {
                                //updation successful
                                Toast.makeText(Activity_ProjectSetting.this, "updation Successful", Toast.LENGTH_SHORT).show();
         //                       Log.d("updation success", adapterPosition + "  listsize=" + Activity_AllProjects.all_projects_modelsList.size());
                                //Activity_AllProjects.all_projects_modelsList.set(adapterPosition, updatedModel);
                                //Activity_AllProjects.adapter_all_projects.notifyDataSetChanged();
                                Intent backIntent = new Intent(Activity_ProjectSetting.this, Activity_AllProjects.class);
                                startActivity(backIntent);
                                finish();
                            } else {

                                //updation failed
                                Toast.makeText(Activity_ProjectSetting.this, "updation Failed", Toast.LENGTH_SHORT).show();

                            }
                        }
                    });
                } else {


                    Toast.makeText(Activity_ProjectSetting.this, "enter in all fields", Toast.LENGTH_SHORT).show();
                }

            }
        });


    }

    private void initViews() {
        ivUpdateImage = findViewById(R.id.ivImageUpdateProject);
        tvUpdateImage = findViewById(R.id.tvUpdateImageUpdateProject);
        etEditProjectName = findViewById(R.id.etChangeProjectNameUpdateProject);
        btnUpdateProject = findViewById(R.id.btnUpdateUpdateProject);
    }
}
