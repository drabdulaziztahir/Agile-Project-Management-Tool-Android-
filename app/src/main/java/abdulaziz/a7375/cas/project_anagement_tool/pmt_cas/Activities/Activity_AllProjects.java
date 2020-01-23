package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.LoginFilter;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.GlideBuilder;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.theartofdev.edmodo.cropper.CropImage;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_Projects;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets.Bottom_Sheet_Attachment;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.All_Projects_Model;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import id.zelory.compressor.Compressor;

public class Activity_AllProjects extends AppCompatActivity implements Bottom_Sheet_Attachment.ItemAttachmentClickListener {


    RecyclerView recyclerView;
    FloatingActionButton fabAddProject;
    List<All_Projects_Model> all_projects_modelsList;
    Adapter_All_Projects adapter_all_projects;
    DatabaseReference mRef;
    public static String companyKey;
    ///firestorge
    public static String projectPushKey;           ///used to update to create a project and its image for updation and creation

    public String thumbImg = "";

    ProgressDialog progressDialog;
    de.hdodenhof.circleimageview.CircleImageView circleImageView;    //of Dialouge
    private Bitmap projectBitmap;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__all_projects);

        Intent intent = getIntent();
        companyKey = intent.getStringExtra("companyKey");
        SharedPreferences sharedPreferences = this.getSharedPreferences(getString(R.string.Shared_Preferences), Context.MODE_PRIVATE);
        sharedPreferences.edit().putString(getString(R.string.Shared_Preferences_Key_Get_Current_Company_ID), companyKey).apply();

        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("uploading image");
        progressDialog.setMessage("uploading image please wait");
        progressDialog.setCanceledOnTouchOutside(false);

        //firebase

        mRef = MyFireBase.ROOT_REFERENCE;
        mRef.keepSynced(true);
        all_projects_modelsList = new ArrayList<>();
        recyclerView = findViewById(R.id.rvProjects);
        adapter_all_projects = new Adapter_All_Projects(all_projects_modelsList);
        recyclerView.setAdapter(adapter_all_projects);
        recyclerView.setLayoutManager(new LinearLayoutManager(Activity_AllProjects.this, LinearLayoutManager.VERTICAL, false));
        recyclerView.setHasFixedSize(true);


        getSupportActionBar().hide();
        //add new project
        fabAddProject = findViewById(R.id.fab_add_project);
        fabAddProject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                projectPushKey = mRef.child("Projects").child(companyKey).push().getKey();
                final Dialog dialog = new Dialog(Activity_AllProjects.this);
                dialog.setContentView(R.layout.dialog_add_project);
                circleImageView = dialog.findViewById(R.id.projecIvDilgAddProject);
                final EditText etProjectName = dialog.findViewById(R.id.et_project_name);
                final EditText etProjectDescription = dialog.findViewById(R.id.et_project_description);
                final EditText etEstimatedTime = dialog.findViewById(R.id.et_estimated_time);
                ///upload image to firebase and get its download url
                TextView tvAddPic = dialog.findViewById(R.id.tvAddProjectImgDilgAddProject);
                tvAddPic.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        projectBitmap = null;
                        Bottom_Sheet_Attachment bottomSheetAttachment = new Bottom_Sheet_Attachment();
                        bottomSheetAttachment.show(getSupportFragmentManager(), "add project images");
                    }
                });

                Button btnCreateProject = dialog.findViewById(R.id.btn_create_project);
                btnCreateProject.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String name = etProjectName.getText().toString();
                        String description = etProjectDescription.getText().toString();
                        String estimatedTIme = etEstimatedTime.getText().toString();

                        if (!name.isEmpty()) {
                            if (!description.isEmpty()) {

                                createProject(projectPushKey, name, description, estimatedTIme, projectBitmap);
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

    private void createProject(final String projectPushKey, final String name, String description, String estimatedTIme, final Bitmap projectBitmap) {

        All_Projects_Model all_projects_model = new All_Projects_Model();
        all_projects_model.setProjectId(projectPushKey);
        all_projects_model.setProjectName(name);
        all_projects_model.setProjectImageThumb("");
        all_projects_model.setProjectDescription(description);
        all_projects_model.setProjectEstimatedTime(estimatedTIme);
        all_projects_model.setProjectAdmin("adminKey");

        mRef.child("Projects").child(companyKey).child(projectPushKey).setValue(all_projects_model).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {

                if (task.isSuccessful()) {

                    if (projectBitmap != null) {
                        uploadProjectImage(projectPushKey, projectBitmap);
                    }


                    //listenChanges
                    all_projects_modelsList.clear();
                    attachChildListener();
                    Toast.makeText(Activity_AllProjects.this, "Project Added : " + name, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(Activity_AllProjects.this, "failed" + Objects.requireNonNull(task.getException()).getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });

    }

    private void uploadProjectImage(final String projectPushKey, Bitmap projectBitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        projectBitmap.compress(Bitmap.CompressFormat.JPEG, 10, baos);
        byte[] data = baos.toByteArray();
        final StorageReference mStorageRef = FirebaseStorage.getInstance().getReference("PMT_CAS").child("ProjectImages").child(companyKey).child(projectPushKey);
        mStorageRef.putBytes(data).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                mStorageRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    @Override
                    public void onSuccess(Uri uri) {
                        String thumbUrl = uri.toString();

                        mRef.child("Projects").child(companyKey).child(projectPushKey).child("projectImageThumb").setValue(thumbUrl).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void aVoid) {
                               //listenChanges
                                all_projects_modelsList.clear();
                                attachChildListener();
                                progressDialog.dismiss();

                            }
                        });
                        Log.d("mytagg", thumbUrl + "   added too");
                    }
                });
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(Activity_AllProjects.this, "Project Logo Add Failed", Toast.LENGTH_SHORT).show();
                progressDialog.dismiss();
            }
        });


    }

    private void attachChildListener() {


        mRef.child("Projects").child(companyKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Log.d("projectsss", snapshot.getValue() + "");
                    all_projects_modelsList.add(snapshot.getValue(All_Projects_Model.class));
                    adapter_all_projects.notifyDataSetChanged();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
    }
    //create project in firebase

    @Override
    public boolean onContextItemSelected(@NonNull final MenuItem item) {


        switch (item.getItemId()) {

            case 0:
                //delete adapter position is item.getGroupId()
                final All_Projects_Model all_projects_model = all_projects_modelsList.get(item.getGroupId());

                Log.d("delete", all_projects_model.getProjectId());
                mRef.child("Projects").child(companyKey).child(all_projects_model.getProjectId()).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(Activity_AllProjects.this, "project removed", Toast.LENGTH_SHORT).show();

                            if (!all_projects_model.getProjectImageThumb().equals("")) {

//delete its thumbs
                                StorageReference imgThumbsToDelete = FirebaseStorage.getInstance().getReferenceFromUrl(all_projects_model.getProjectImageThumb());
                                imgThumbsToDelete.delete().addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {

                                        if (task.isSuccessful()) {

                                            Toast.makeText(Activity_AllProjects.this, "Deleted Thumb Images", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                });
                            } else {
                                Log.d("mytag", "deleted thumbs error no thumb");
                            }
//delete its images

                        } else {
                            Log.d("mytag", "deleted images error no img");
                        }
                        //deleteItsBackLogsToo
                        deleteitsBackLogs(all_projects_model.getProjectId());

                        //listenChanges
                        all_projects_modelsList.clear();
                        attachChildListener();

                    }

                });
                break;


            case 1: //update
/////delete their files too in fileStorage


                final All_Projects_Model projects_model = all_projects_modelsList.get(item.getGroupId());
                projectPushKey = projects_model.getProjectId();
                Log.d("mytag", projects_model.getProjectId() + " adapter pos:: " + item.getGroupId() + "listsize:: " + all_projects_modelsList.size());
                final Dialog dialog = new Dialog(Activity_AllProjects.this);
                dialog.setContentView(R.layout.dialog_add_project);

                circleImageView = dialog.findViewById(R.id.projecIvDilgAddProject);
                if (!projects_model.getProjectImageThumb().equals("")) {
                    Glide.with(Activity_AllProjects.this)
                            .load(projects_model.getProjectImageThumb())
                            .apply(RequestOptions.placeholderOf(R.drawable.ic_project).error(R.drawable.ic_error_outline_black_24dp))
                            .into(circleImageView);
                }

                final EditText etProjectName = dialog.findViewById(R.id.et_project_name);
                etProjectName.setText(projects_model.getProjectName());

                final EditText etProjectDescription = dialog.findViewById(R.id.et_project_description);
                etProjectDescription.setText(projects_model.getProjectDescription());

                final EditText etEstimatedTime = dialog.findViewById(R.id.et_estimated_time);
                etEstimatedTime.setText(projects_model.getProjectEstimatedTime());


                Button btnCreateProject = dialog.findViewById(R.id.btn_create_project);
                btnCreateProject.setText("update");

                ///upload image to firebase and get its download url
                TextView tvAddPic = dialog.findViewById(R.id.tvAddProjectImgDilgAddProject);
                tvAddPic.setText("update images?");

                tvAddPic.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        projectBitmap = null;
                        Bottom_Sheet_Attachment bottomSheetAttachment = new Bottom_Sheet_Attachment();
                        bottomSheetAttachment.show(getSupportFragmentManager(), "add project images");

                    }
                });


                btnCreateProject.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        final String id = projects_model.getProjectId();
                        String name = etProjectName.getText().toString();
                        String description = etProjectDescription.getText().toString();
                        String estimatedTIme = etEstimatedTime.getText().toString();
                        projects_model.setProjectId(id);
                        projects_model.setProjectName(name);
                        projects_model.setProjectImageThumb("");
                        projects_model.setProjectDescription(description);
                        projects_model.setProjectEstimatedTime(estimatedTIme);
                        Map<String, Object> map = new HashMap<String, Object>();
                        map.put(id, projects_model);

                        Log.d("mytag", "c update " + "key " + id + ",, " + map);
                        mRef.child("Projects").child(companyKey).updateChildren(map).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void aVoid) {

                                if (projectBitmap != null) {
                                    uploadProjectImage(id, projectBitmap);
                                }

                                //listenChanges
                                all_projects_modelsList.clear();
                                attachChildListener();

                                Toast.makeText(Activity_AllProjects.this, "updation successfull", Toast.LENGTH_SHORT).show();
                                dialog.dismiss();


                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Toast.makeText(Activity_AllProjects.this, "updation error" + e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();

                                Log.d("mytag", e.getLocalizedMessage());
                            }
                        });

                    }
                });
                dialog.create();
                dialog.show();
                break;
            case 2: //cancel


                break;
            default:
                break;

        }
        return super.

                onContextItemSelected(item);

    }

    //called when deleteing projects ,,to delete its backlogs too
    private void deleteitsBackLogs(String projectId) {

        mRef.child("BackLogs").child(projectId).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {

                    Toast.makeText(Activity_AllProjects.this, "its backlog deleted too ", Toast.LENGTH_SHORT).show();
                } else {

                    Toast.makeText(Activity_AllProjects.this, "its backlogs deletion failed", Toast.LENGTH_SHORT).show();
                }

            }
        });

    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    public static void setStatusBarGradiant(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = activity.getWindow();
            // Drawable background = activity.getResources().getDrawable(R.drawable.all_projects_gradient);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(activity.getResources().getColor(android.R.color.transparent));
            window.setNavigationBarColor(activity.getResources().getColor(android.R.color.transparent));
            // window.setBackgroundDrawable(background);
        }
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            Log.d("bitmappp", "request code ok");
            Bitmap bitmap = null;
            switch (requestCode) {
                case Bottom_Sheet_Attachment.REQUEST_CODE_CAMERA:
                    Log.d("bitmappp", "bitmap camera");
                    bitmap = (Bitmap) data.getExtras().get("data");
                    break;
                case Bottom_Sheet_Attachment.REQUEST_CODE_GALLERY:
                    Log.d("bitmappp", "bitmap gallary");
                    Uri imageUri = data.getData();
                    try {
                        bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                    } catch (IOException e) {
                        e.printStackTrace();
                        //       progressDialog.setMessage(e.getLocalizedMessage());
                    }
                    break;
                case Bottom_Sheet_Attachment.REQUEST_CODE_PICK_FILE:
                    Toast.makeText(this, "not yet implemented this feature", Toast.LENGTH_SHORT).show();
                    break;
            }

            if (bitmap != null) {
                projectBitmap = bitmap;
                circleImageView.setImageBitmap(projectBitmap);
            }
        }

    } //end onactresult


    @Override
    public void onAttachmentItemClick(String item) {

    }

    @Override
    protected void onResume() {
        //attaching listener
        Log.d("innnnn", "onpuseee");
        //attachlistener
        all_projects_modelsList.clear();
        attachChildListener();

        super.onResume();
    }


}//end main
