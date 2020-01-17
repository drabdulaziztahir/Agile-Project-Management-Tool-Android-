package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.facebook.all.All;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_Projects;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.All_Projects_Model;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Project;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;

public class Activity_AllProjects extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton fabAddProject;

    static List<All_Projects_Model> all_projects_modelsList = new ArrayList<>();

    static Adapter_All_Projects adapter_all_projects;
    DatabaseReference mRef;
    static int toBeUpdateAdapterPos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__all_projects);
//firebase
        mRef = MyFireBase.rootReference;

        recyclerView = findViewById(R.id.rvProjects);
        recyclerView.setLayoutManager(new LinearLayoutManager(Activity_AllProjects.this, LinearLayoutManager.VERTICAL, false));
        all_projects_modelsList = getDataFromFireBase();
        adapter_all_projects = new Adapter_All_Projects(all_projects_modelsList);
        recyclerView.setAdapter(adapter_all_projects);
        recyclerView.setHasFixedSize(true);
        adapter_all_projects.notifyDataSetChanged();
        //getComapny key From intent while creatin new company
        Intent intent = getIntent();
        if (!intent.getBooleanExtra("isUserNameInserted", false)){
            startActivity(new Intent(Activity_AllProjects.this, Activity_SignUp_Step2.class));
        }
        getSupportActionBar().hide();

        fabAddProject = findViewById(R.id.fab_add_project);
        fabAddProject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Dialog dialog = new Dialog(Activity_AllProjects.this);

                dialog.setContentView(R.layout.dialog_add_project);

                final EditText etProjectName = dialog.findViewById(R.id.et_project_name);
                final EditText etProjectDescription = dialog.findViewById(R.id.et_project_description);
                     EditText projectId=dialog.findViewById(R.id.et_project_id);
/////////////////....to be continue

                Button btnCreateProject = dialog.findViewById(R.id.btn_create_project);
                btnCreateProject.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        String name = etProjectName.getText().toString();
                        String description = etProjectDescription.getText().toString();


                        if (!name.isEmpty()) {
                            if (!description.isEmpty()) {
                                createProject(name, description, "companykey", "estTime", "imagePath");
                                dialog.dismiss();
                            }
                        }
                    }
                });
                dialog.create();
                dialog.show();
            }

        });

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        setStatusBarGradiant(this);


    }

    //createProject in fireBase
    private void createProject(final String name, String description, String companykey, String estTime, String imagePath) {

        final All_Projects_Model all_projects_model = new All_Projects_Model();

        all_projects_model.setProjectDescription(description);
        all_projects_model.setProjectEstimatedTime(estTime);
        all_projects_model.setProjectImages(imagePath);
        all_projects_model.setProjectName(name);

        mRef.child("Projects").child("companykey").child(name).setValue(all_projects_model).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {

                if (task.isSuccessful()) {

                    Toast.makeText(Activity_AllProjects.this, "project added succssfully::" + name, Toast.LENGTH_SHORT).show();
                    all_projects_modelsList.add(all_projects_model);
                    adapter_all_projects.notifyDataSetChanged();


                } else {
                    Toast.makeText(Activity_AllProjects.this, "failed to add project :" + task.getException().getLocalizedMessage(), Toast.LENGTH_SHORT).show();

                }
            }
        });

    }

    //get dataFromFireBase add listeners here
    private List<All_Projects_Model> getDataFromFireBase() {

        mRef.child("Projects").child("companykey").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                Toast.makeText(Activity_AllProjects.this, "onDataChangeCalled", Toast.LENGTH_SHORT).show();
                for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                    All_Projects_Model project = userSnapshot.getValue(All_Projects_Model.class);
                    Log.d("mytag", "onDataChangeCalled");
                    all_projects_modelsList.add(userSnapshot.getValue(All_Projects_Model.class));

                }
                adapter_all_projects.notifyDataSetChanged();

//                All_Projects_Model all_projects_model = dataSnapshot.getValue(All_Projects_Model.class);
//               Log.d("mytag", all_projects_model.getProjectName() + "\n" + all_projects_model.getProjectDescription() + "\n" + all_projects_model.getProjectImages() + "\n");
//                all_projects_modelsList.add(all_projects_model);
//                adapter_all_projects.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


//        mRef.child("Projects").child("companykey").addChildEventListener(new ChildEventListener() {
//            @Override
//            public void onChildAdded(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {
////                Toast.makeText(Activity_AllProjects.this, " " + dataSnapshot.getChildrenCount(), Toast.LENGTH_SHORT).show();
////                for (DataSnapshot psnap : dataSnapshot.getChildren()) {
////                Log.d("mytaag", dataSnapshot.getKey());
////                Toast.makeText(Activity_AllProjects.this, "on child added called ", Toast.LENGTH_SHORT).show();
////                All_Projects_Model all_projects_model = dataSnapshot.getValue(All_Projects_Model.class);
////                Log.d("mytag", all_projects_model.getProjectName() + "\n" + all_projects_model.getProjectDescription() + "\n" + all_projects_model.getProjectImages() + "\n");
////                all_projects_modelsList.add(all_projects_model);
////                adapter_all_projects.notifyDataSetChanged();
////
////                }
//
//            }
//
//            @Override
//            public void onChildChanged(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {
//
//                Toast.makeText(Activity_AllProjects.this, "child changed called: ", Toast.LENGTH_SHORT).show();
////                all_projects_modelsList.set(toBeUpdateAdapterPos, dataSnapshot.getValue(All_Projects_Model.class));
////                adapter_all_projects.notifyDataSetChanged();
////                Toast.makeText(Activity_AllProjects.this, "updation successfully", Toast.LENGTH_SHORT).show();
////                Log.d("listsizeee", all_projects_modelsList.size() + "  list size");
//
//            }
//
//            @Override
//            public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {
//
//                Toast.makeText(Activity_AllProjects.this, "onChildRemoved called", Toast.LENGTH_SHORT).show();
//
//            }
//
//            @Override
//            public void onChildMoved(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {
//                Toast.makeText(Activity_AllProjects.this, "onChildMoved called", Toast.LENGTH_SHORT).show();
//
//            }
//
//            @Override
//            public void onCancelled(@NonNull DatabaseError databaseError) {
//                Toast.makeText(Activity_AllProjects.this, "onCancelled called", Toast.LENGTH_SHORT).show();
//
//            }
//        });

        return all_projects_modelsList;
    }


    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {


        switch (item.getItemId()) {

            case 0:
                //delete adapter position is item.getGroupId()
                final All_Projects_Model all_projects_model = all_projects_modelsList.get(item.getGroupId());
                Log.d("delete", all_projects_model.getProjectName());
                mRef.child("projects").child("companykey").child(all_projects_model.getProjectName()).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {

                            Toast.makeText(Activity_AllProjects.this, "project removed", Toast.LENGTH_SHORT).show();
                            all_projects_modelsList.remove(all_projects_model);
                            adapter_all_projects.notifyDataSetChanged();
                        } else {
                            Toast.makeText(Activity_AllProjects.this, "project removed failed " + task.getException().getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
                break;

            case 1: //update

                toBeUpdateAdapterPos = item.getGroupId();
                Intent intent = new Intent(Activity_AllProjects.this, Activity_ProjectSetting.class);
                //set intent extrasss and start setting activity
                intent.putExtra("companyKey", "companykey");
                intent.putExtra("updateKey", all_projects_modelsList.get(item.getGroupId()).getProjectName());
                intent.putExtra("adapterPosition", item.getGroupId());
                startActivity(intent);


                break;
            case 2: //cancel

                break;
            default:
                break;

        }
        return super.onContextItemSelected(item);
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    public static void setStatusBarGradiant(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = activity.getWindow();
            Drawable background = activity.getResources().getDrawable(R.drawable.all_projects_gradient);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(activity.getResources().getColor(android.R.color.transparent));
            window.setNavigationBarColor(activity.getResources().getColor(android.R.color.transparent));
            window.setBackgroundDrawable(background);
        }
    }


}
