package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.vivekkaushik.datepicker.DatePickerTimeline;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_Projects;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Project;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_AllProjects extends AppCompatActivity {

    private static final int REQUEST_CODE = 13;    ///image pic request code from gallery intent
    RecyclerView recyclerView;
    FloatingActionButton fabAddProject;
    List<Model_Project> all_projects_modelsList;
    Adapter_All_Projects adapter_all_projects;
    DatabaseReference mRef;
    ///firestorge
    private StorageReference firebaseStorage;
    public static String projectPushKey;           ///used to update to create a project and its image for updation and creation

    ValueEventListener ValueEventListener;
    String currentUserId;
    ProgressBar progressBar;
    ProgressDialog progressDialog;
    de.hdodenhof.circleimageview.CircleImageView circleImageView;    //of Dialouge
    DatabaseReference reference;
    int selectedImage = 0;
    ImageView ivBackGroud;
    Calendar cldr;
    public static String companyKey;
    public static String companyName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__all_projects);
        getSupportActionBar().setTitle("All Projects");
        cldr = Calendar.getInstance();

        ivBackGroud = findViewById(R.id.imageView7);
        ivBackGroud.setVisibility(View.GONE);
        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("uploading image");
        progressDialog.setMessage("uploading image please wait");
        progressDialog.setCanceledOnTouchOutside(false);
        progressBar = findViewById(R.id.pgbAllProjects);

        Intent intent = getIntent();
        companyKey = intent.getStringExtra("companyKey");
        companyName = intent.getStringExtra("CompanyName");

        //firebase
        mRef = MyFireBase.ROOT_REFERENCE;
        all_projects_modelsList = new ArrayList<>();
        mRef = MyFireBase.ROOT_REFERENCE;

        //    firebaseStorage
        firebaseStorage = FirebaseStorage.getInstance().getReference("PMT_CAS");

        mRef.keepSynced(true);
        all_projects_modelsList = new ArrayList<>();
        recyclerView = findViewById(R.id.rvProjects);
        recyclerView.setLayoutManager(new LinearLayoutManager(Activity_AllProjects.this, LinearLayoutManager.VERTICAL, false));

        adapter_all_projects = new Adapter_All_Projects(all_projects_modelsList);

        recyclerView.setAdapter(adapter_all_projects);
        recyclerView.setHasFixedSize(true);

        SharedPreferences sharedPreferences = this.getSharedPreferences(getString(R.string.Shared_Preferences), Context.MODE_PRIVATE);
        currentUserId = sharedPreferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_User), null);
        sharedPreferences.edit().putString(getString(R.string.Shared_Preferences_Key_Get_Current_Company_ID), companyKey).apply();
        Log.d("ggggggggggg", "Getting developer id from shared preferences" + sharedPreferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_User), null), null);

        //add new project
        fabAddProject = findViewById(R.id.fab_add_project);
        if (Activity_All_Companies.isCurrentUserAdmin) {

            fabAddProject.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    projectPushKey = mRef.child("Projects").child(companyKey).push().getKey();
                    final Dialog dialog = new Dialog(Activity_AllProjects.this);
                    dialog.setContentView(R.layout.dialog_add_project);
                    circleImageView = dialog.findViewById(R.id.projecIvDilgAddProject);
                    final EditText etProjectName = dialog.findViewById(R.id.et_project_name);
                    final EditText etProjectDescription = dialog.findViewById(R.id.et_project_description);
                    final TextView tvEstimatedTime = dialog.findViewById(R.id.et_estimated_time);

                    tvEstimatedTime.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            DatePickerDialog datePickerDialog = new DatePickerDialog(Activity_AllProjects.this, new DatePickerDialog.OnDateSetListener() {
                                @Override
                                public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {

                                    tvEstimatedTime.setText(dayOfMonth + "/" + month + "/" + year);

                                }
                            }, cldr.get(Calendar.YEAR), cldr.get(Calendar.MONTH), cldr.get(Calendar.DAY_OF_MONTH));
                            datePickerDialog.show();
                        }
                    });

                    circleImageView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            chooseProjectIcon();
                        }
                    });

                    Button btnCreateProject = dialog.findViewById(R.id.btn_create_project);
                    btnCreateProject.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            String name = etProjectName.getText().toString();
                            String description = etProjectDescription.getText().toString();
                            String estimatedTIme = tvEstimatedTime.getText().toString();

                            if (!name.isEmpty()) {
                                if (!description.isEmpty()) {
                                    if (selectedImage != 0) {
                                        if (!tvEstimatedTime.getText().toString().equals("")) {

                                            createProject(projectPushKey, name, description, estimatedTIme);
                                            dialog.dismiss();

                                        } else {

                                            Toast.makeText(Activity_AllProjects.this, "Select Estimated Time", Toast.LENGTH_SHORT).show();
                                        }
                                    } else {
                                        Toast.makeText(Activity_AllProjects.this, "Select Project Image.", Toast.LENGTH_SHORT).show();
                                    }
                                } else {
                                    etProjectDescription.setError("Enter Description.");
                                }
                            } else {
                                etProjectName.setError("Enter Name.");
                            }
                        }
                    });
                    dialog.create();
                    dialog.show();
                }

            });

        } else {
            fabAddProject.hide();
        }

        //attaching listener
        attachListener(Activity_All_Companies.isCurrentUserAdmin);

    }

    private void chooseProjectIcon() {
        Intent intentToPickIcon = new Intent(this, Activity_Select_Image_For_Project.class);
        startActivityForResult(intentToPickIcon, REQUEST_CODE);
    }

    private void createProject(String projectPushKey, final String name, String description, String estimatedTIme) {
        Model_Project project = new Model_Project();

        project.setProjectCreationTime(cldr.get(Calendar.DAY_OF_MONTH) + "/" + cldr.get(Calendar.MONTH) + "/" + cldr.get(Calendar.YEAR));
        project.setProjectId(projectPushKey);
        project.setProjectName(name);
        project.setProjectDescription(description);
        project.setProjectDrawableId(selectedImage);
        project.setProjectEstimatedTime(estimatedTIme);
        project.setProjectAdmin(Activity_All_Companies.currentUserKey);
        project.setProjectStatus("Running");

        mRef.child("Projects").child(companyKey).child(projectPushKey).setValue(project).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {

                if (task.isSuccessful()) {
                    selectedImage = 0;
                    ivBackGroud.setVisibility(View.GONE);
                    Toast.makeText(Activity_AllProjects.this, "Project created successfully: " + name, Toast.LENGTH_SHORT).show();

                } else {
                    Toast.makeText(Activity_AllProjects.this, "Failed to create Project" + Objects.requireNonNull(task.getException()).getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });

    }

    private void attachListener(boolean isAdmin) {
        reference = MyFireBase.PROJECTS_REFERENCE.child(companyKey);
        if (isAdmin) {
            ValueEventListener = new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    all_projects_modelsList.clear();

                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Model_Project project = snapshot.getValue(Model_Project.class);
                        all_projects_modelsList.add(project);
                    }

                    if (all_projects_modelsList.isEmpty()) {
                        ivBackGroud.setVisibility(View.VISIBLE);
                    }
                    progressBar.setVisibility(View.GONE);
                    adapter_all_projects.notifyDataSetChanged();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            };
            reference.addValueEventListener(ValueEventListener);

        } else {
            ValueEventListener = new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    all_projects_modelsList.clear();
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Model_Project project = snapshot.getValue(Model_Project.class);
                        if (snapshot.child("Developers").hasChild(currentUserId)) {
                            all_projects_modelsList.add(project);
                        }
                    }

                    if (all_projects_modelsList.isEmpty()) {
                        ivBackGroud.setVisibility(View.VISIBLE);
                    }
                    progressBar.setVisibility(View.GONE);
                    adapter_all_projects.notifyDataSetChanged();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            };
            reference.addValueEventListener(ValueEventListener);
        }

    }

    @Override
    public boolean onContextItemSelected(@NonNull final MenuItem item) {

        switch (item.getItemId()) {

            case 0:
                //delete adapter position is item.getGroupId()
                final Model_Project all_projects_model = all_projects_modelsList.get(item.getGroupId());
                Log.d("delete", all_projects_model.getProjectId());
                mRef.child("Projects").child(companyKey).child(all_projects_model.getProjectId()).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(Activity_AllProjects.this, "project removed", Toast.LENGTH_SHORT).show();
                            //deleteItsBackLogsToo
                            deleteBackLogsAttachments(all_projects_model.getProjectId());
                            all_projects_modelsList.remove(all_projects_model);
                            adapter_all_projects.notifyDataSetChanged();
                        } else {
                            Toast.makeText(Activity_AllProjects.this, "project removed failed " + task.getException().getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
                break;


            case 1:
                //update
                //delete their files too in fileStorage
                final Model_Project model_project = all_projects_modelsList.get(item.getGroupId());
                projectPushKey = model_project.getProjectId();

                final Dialog dialog = new Dialog(Activity_AllProjects.this);
                dialog.setContentView(R.layout.dialog_add_project);

                circleImageView = dialog.findViewById(R.id.projecIvDilgAddProject);
                circleImageView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        chooseProjectIcon();
                    }
                });

                final EditText etProjectName = dialog.findViewById(R.id.et_project_name);
                etProjectName.setText(model_project.getProjectName());
                final EditText etProjectDescription = dialog.findViewById(R.id.et_project_description);
                etProjectDescription.setText(model_project.getProjectDescription());
                final TextView tvEstimatedTime = dialog.findViewById(R.id.et_estimated_time);
                tvEstimatedTime.setText(model_project.getProjectEstimatedTime());
                tvEstimatedTime.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        final Calendar cldr = Calendar.getInstance();
                        int day = cldr.get(Calendar.DAY_OF_MONTH);
                        int month = cldr.get(Calendar.MONTH);
                        int year = cldr.get(Calendar.YEAR);
                        DatePickerDialog datePickerDialog = new DatePickerDialog(Activity_AllProjects.this, new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {

                                tvEstimatedTime.setText(dayOfMonth + "/" + month + "/" + year);

                            }
                        }, year, month, day);
                        datePickerDialog.show();
                    }
                });


                Button btnCreateProject = dialog.findViewById(R.id.btn_create_project);
                btnCreateProject.setText("Update");

                btnCreateProject.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        String name = etProjectName.getText().toString();
                        String description = etProjectDescription.getText().toString();
                        String estimatedTIme = tvEstimatedTime.getText().toString();

                        if (selectedImage != 0) {
                            Map<String, Object> map = new HashMap<String, Object>();
                            map.put("projectName", name);
                            map.put("projectId", model_project.getProjectId());
                            map.put("projectDescription", description);
                            map.put("projectDrawableId", selectedImage);
                            map.put("projectEstimatedTime", estimatedTIme);

                            MyFireBase.PROJECTS_REFERENCE.child(companyKey).child(model_project.getProjectId()).updateChildren(map).addOnCompleteListener(new OnCompleteListener() {
                                @Override
                                public void onComplete(@NonNull Task task) {
                                    if (task.isSuccessful()) {
                                        all_projects_modelsList.set(item.getGroupId(), model_project);
                                        Toast.makeText(Activity_AllProjects.this, "Updation successful", Toast.LENGTH_SHORT).show();
                                        selectedImage = 0;
                                        attachListener(Activity_All_Companies.isCurrentUserAdmin);
                                        dialog.dismiss();
                                    } else {
                                        Toast.makeText(Activity_AllProjects.this, "updation error" + task.getException().getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                                        Log.d("mytag", task.getException().getLocalizedMessage());
                                    }
                                }
                            });
                        } else {
                            Toast.makeText(Activity_AllProjects.this, "Select any project Image.", Toast.LENGTH_SHORT).show();
                        }

                    }
                });
                dialog.create();
                dialog.show();
                break;

            default:
                break;

        }
        return super.onContextItemSelected(item);
    }

    //called when deleteing projects ,,to delete its backlogs too
    private void deleteBackLogsAttachments(final String projectId) {


        //delete backlogs attachments then backLog itself
        Log.d("parentsnap", " in deleting backlogs");
        mRef.child("BackLogs").child(projectId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.hasChildren()) {


                    //it will delete all attachments in firestorage
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        if (snapshot.hasChild("Attachments")) {
                            for (DataSnapshot attachmentSnapShot : snapshot.child("Attachments").getChildren()) {
                                if (attachmentSnapShot.hasChildren()) {
                                    Log.d("mytagggg", attachmentSnapShot.child("url").getValue() + " :::::::::");
                                    StorageReference deleteAttachmentRef = FirebaseStorage.getInstance().getReferenceFromUrl(attachmentSnapShot.child("url").getValue().toString());
                                    deleteAttachmentRef.delete().addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            Toast.makeText(Activity_AllProjects.this, "Attachments Deleted", Toast.LENGTH_SHORT).show();
                                        }
                                    });

                                }

                            }
                        }


                    }
                    //it will delete all backLogs in backLog node
                    deleteBackLogsOfThis(projectId);
                    //delete sprints of this project
                    deleteSprintsOfThis(projectId);

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

    }

    private void deleteSprintsOfThis(String projectId) {
        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Sprints").child(projectId).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    Toast.makeText(Activity_AllProjects.this, "Sprints Deleted Too", Toast.LENGTH_SHORT).show();

                }
            }
        });

    }

    private void deleteBackLogsOfThis(String projectId) {
        mRef.child("BackLogs").child(projectId).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {

                    Toast.makeText(Activity_AllProjects.this, "BackLogs Deleted ", Toast.LENGTH_SHORT).show();
                } else {

                    Toast.makeText(Activity_AllProjects.this, "BackLogs Deletion Failed", Toast.LENGTH_SHORT).show();
                }

            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        reference.removeEventListener(ValueEventListener);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE) {

            if (resultCode == RESULT_OK) {
                selectedImage = data.getIntExtra("SELECTED_IMAGE", 0);
                switch (selectedImage) {
                    case 1:
                        selectedImage = 1;
                        circleImageView.setImageResource(R.drawable.project_icon_1);
                        break;
                    case 2:
                        selectedImage = 2;
                        circleImageView.setImageResource(R.drawable.project_icon_2);
                        break;
                    case 3:
                        selectedImage = 3;
                        circleImageView.setImageResource(R.drawable.project_icon_3);
                        break;
                    case 4:
                        selectedImage = 4;
                        circleImageView.setImageResource(R.drawable.project_icon_4);
                        break;
                    case 5:
                        selectedImage = 5;
                        circleImageView.setImageResource(R.drawable.project_icon_5);
                        break;
                    case 6:
                        selectedImage = 6;
                        circleImageView.setImageResource(R.drawable.project_icon_6);
                        break;
                    case 7:
                        selectedImage = 7;
                        circleImageView.setImageResource(R.drawable.project_icon_7);
                        break;
                    case 8:
                        selectedImage = 8;
                        circleImageView.setImageResource(R.drawable.project_icon_8);
                        break;
                    default:
                        circleImageView.setImageResource(R.drawable.project_icon_3);
                }
            }

        }
    } //end onactresult

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (Activity_All_Companies.isCurrentUserSubAdmin) {
            Activity_All_Companies.isCurrentUserAdmin = false;
        }
    }
}//end main