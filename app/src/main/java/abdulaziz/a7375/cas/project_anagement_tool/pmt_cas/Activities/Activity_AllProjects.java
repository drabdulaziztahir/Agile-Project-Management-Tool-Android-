package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_Projects;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Project;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import id.zelory.compressor.Compressor;

public class Activity_AllProjects extends AppCompatActivity {

    private static final int REQUEST_CODE = 13;    ///image pic request code from gallery intent
    private static final int REQUEST_CODE_SELECT_IMAGW = 13579;
    RecyclerView recyclerView;
    FloatingActionButton fabAddProject;
    List<Model_Project> all_projects_modelsList;
    Adapter_All_Projects adapter_all_projects;
    DatabaseReference mRef;
    public static String companyKey;
    ///firestorge
    private StorageReference firebaseStorage;
    public static String projectPushKey;           ///used to update to create a project and its image for updation and creation
    public String imageUrl = "";
    public String thumbImg = "";
    ValueEventListener ValueEventListener;
    String currentUserId;
    ProgressBar progressBar;
    ProgressDialog progressDialog;
    de.hdodenhof.circleimageview.CircleImageView circleImageView;    //of Dialouge
    public int selectedImage = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__all_projects);
        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("uploading image");
        progressDialog.setMessage("uploading image please wait");
        progressDialog.setCanceledOnTouchOutside(false);
        progressBar = findViewById(R.id.pgbAllProjects);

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
        adapter_all_projects.notifyDataSetChanged();

        Intent intent = getIntent();
        companyKey = intent.getStringExtra("companyKey");
        SharedPreferences sharedPreferences = this.getSharedPreferences(getString(R.string.Shared_Preferences), Context.MODE_PRIVATE);
        currentUserId = sharedPreferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_User), null);
        sharedPreferences.edit().putString(getString(R.string.Shared_Preferences_Key_Get_Current_Company_ID), companyKey).apply();
        Log.d("ggggggggggg", "Getting developer id from shared preferences" + sharedPreferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_User), null), null);
        getSupportActionBar().hide();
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
                    final EditText etEstimatedTime = dialog.findViewById(R.id.et_estimated_time);
                    ///upload image to firebase and get its download url
                    TextView tvAddPic = dialog.findViewById(R.id.tvAddProjectImgDilgAddProject);
                    circleImageView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent i = new Intent(Activity_AllProjects.this, Activity_Select_Image_For_Project.class);
                            startActivityForResult(i, REQUEST_CODE_SELECT_IMAGW);
                            /* Intent gallaryIntent = new Intent();
                            gallaryIntent.setType("image/*");
                            gallaryIntent.setAction(Intent.ACTION_GET_CONTENT);
                            startActivityForResult(Intent.createChooser(gallaryIntent, "Select Image"), REQUEST_CODE);*/
                        }
                    });

                    Button btnCreateProject = dialog.findViewById(R.id.btn_create_project);
                    btnCreateProject.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (selectedImage != 0) {
                                String name = etProjectName.getText().toString();
                                String description = etProjectDescription.getText().toString();
                                String estimatedTIme = etEstimatedTime.getText().toString();

                                if (!name.isEmpty()) {
                                    if (!description.isEmpty()) {
                                        createProject(projectPushKey, name, description, estimatedTIme, selectedImage);
                                        dialog.dismiss();
                                    }
                                }
                            } else {
                                Toast.makeText(Activity_AllProjects.this, "Select Image first.", Toast.LENGTH_SHORT).show();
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

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        setStatusBarGradiant(this);

        //attaching listener
        attachListener(sharedPreferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), false));

    }

    private void createProject(String projectPushKey, final String name, String description, String estimatedTIme, int selectedImage) {

        Model_Project all_projects_model = new Model_Project();

        all_projects_model.setProjectId(projectPushKey);
        all_projects_model.setProjectName(name);
        all_projects_model.setProjectImageThumb(thumbImg);
        all_projects_model.setProjectDescription(description);
        all_projects_model.setProjectImages(imageUrl);
        all_projects_model.setProjectEstimatedTime(estimatedTIme);
        all_projects_model.setProjectAdmin("adminKey");

        mRef.child("Projects").child(companyKey).child(projectPushKey).setValue(all_projects_model).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    Toast.makeText(Activity_AllProjects.this, "Project created successfully: " + name, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(Activity_AllProjects.this, "Failed to create Project" + Objects.requireNonNull(task.getException()).getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void attachListener(boolean isAdmin) {
        DatabaseReference reference = MyFireBase.PROJECTS_REFERENCE.child(companyKey);
        if (isAdmin) {

            ValueEventListener = new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    all_projects_modelsList.clear();

                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Model_Project project = snapshot.getValue(Model_Project.class);
                        all_projects_modelsList.add(project);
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

                            //delete its Picture In fireStorage too and attachments too
                            if (!all_projects_model.getProjectImages().equals("")) {

                                if (!all_projects_model.getProjectImageThumb().equals("")) {

                                    //delete its thumbs
                                    StorageReference imgToDelete = FirebaseStorage.getInstance().getReferenceFromUrl(all_projects_model.getProjectImageThumb());

                                    imgToDelete.delete().addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {

                                            if (task.isSuccessful()) {
                                                Toast.makeText(Activity_AllProjects.this, "Deleted Images Too", Toast.LENGTH_SHORT).show();
                                            } else {
                                                Toast.makeText(Activity_AllProjects.this, "Deletion Thumbs Error", Toast.LENGTH_SHORT).show();

                                            }
                                        }
                                    });
                                } else {
                                    Log.d("mytag", "deleted thumbs");
                                }

                                //delete its images
                                StorageReference imgToDelete = FirebaseStorage.getInstance().getReferenceFromUrl(all_projects_model.getProjectImages());
                                imgToDelete.delete().addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {
                                        Toast.makeText(Activity_AllProjects.this, "Projects Images Deleted", Toast.LENGTH_SHORT).show();
                                    }
                                });

                                Log.d("mytag", imgToDelete.toString());


                            } else {
                                Log.d("mytag", "deleted images");
                            }
                            //deleteItsBackLogsToo
                            deleteitsBackLogs(all_projects_model.getProjectId());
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
                /////delete their files too in fileStorage

                final Model_Project projects_model = all_projects_modelsList.get(item.getGroupId());
                projectPushKey = projects_model.getProjectId();
                Log.d("mytag", projects_model.getProjectId() + " adapter pos:: " + item.getGroupId() + "listsize:: " + all_projects_modelsList.size());

                final Dialog dialog = new Dialog(Activity_AllProjects.this);
                dialog.setContentView(R.layout.dialog_add_project);
                circleImageView = dialog.findViewById(R.id.projecIvDilgAddProject);

                Glide.with(Activity_AllProjects.this)
                        .load(projects_model.getProjectImageThumb())
                        .apply(RequestOptions.placeholderOf(R.drawable.ic_project).error(R.drawable.arrow))
                        .into(circleImageView);

                final EditText etProjectName = dialog.findViewById(R.id.et_project_name);
                etProjectName.setText(projects_model.getProjectName());

                final EditText etProjectDescription = dialog.findViewById(R.id.et_project_description);
                etProjectDescription.setText(projects_model.getProjectDescription());

                final EditText etEstimatedTime = dialog.findViewById(R.id.et_estimated_time);
                etEstimatedTime.setText(projects_model.getProjectEstimatedTime());


                Button btnCreateProject = dialog.findViewById(R.id.btn_create_project);
                btnCreateProject.setText("Update");

                ///upload image to firebase and get its download url
                TextView tvAddPic = dialog.findViewById(R.id.tvAddProjectImgDilgAddProject);
                tvAddPic.setText("Update images?");

                circleImageView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
//                        Intent gallaryIntent = new Intent();
//                        gallaryIntent.setType("image/*");
//                        gallaryIntent.setAction(Intent.ACTION_GET_CONTENT);
//                        startActivityForResult(Intent.createChooser(gallaryIntent, "Select Image"), REQUEST_CODE);
                        startActivityForResult(new Intent(Activity_AllProjects.this,Activity_Select_Image_For_Project.class),REQUEST_CODE_SELECT_IMAGW);
                    }
                });

                btnCreateProject.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        String id = projects_model.getProjectId();
                        String name = etProjectName.getText().toString();
                        String description = etProjectDescription.getText().toString();
                        String estimatedTIme = etEstimatedTime.getText().toString();

                        projects_model.setProjectId(id);
                        projects_model.setProjectName(name);
                        projects_model.setProjectImages(imageUrl);
                        projects_model.setProjectImageThumb(thumbImg);
                        projects_model.setProjectDescription(description);
                        projects_model.setProjectEstimatedTime(estimatedTIme);
                        Map<String, Object> map = new HashMap<String, Object>();
                        map.put(id, projects_model);

                        Log.d("mytag", "c update " + "key " + id + ",, " + map);
                        mRef.child("Projects").child("companyKey").updateChildren(map).addOnCompleteListener(new OnCompleteListener() {
                            @Override
                            public void onComplete(@NonNull Task task) {
                                if (task.isSuccessful()) {
                                    all_projects_modelsList.set(item.getGroupId(), projects_model);
                                    adapter_all_projects.notifyDataSetChanged();
                                    Toast.makeText(Activity_AllProjects.this, "updation successfull", Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                } else {

                                    Toast.makeText(Activity_AllProjects.this, "updation error" + task.getException().getLocalizedMessage(), Toast.LENGTH_SHORT).show();

                                    Log.d("mytag", task.getException().getLocalizedMessage());
                                }
                            }
                        });

                    }
                });
                dialog.create();
                dialog.show();
                break;

            case 2: //cancel

                break;
        }
        return super.onContextItemSelected(item);
    }

    //called when deleteing projects ,,to delete its backlogs too
    private void deleteitsBackLogs(final String projectId) {
        //delete backlogs attachments then backLog itself
        Log.d("parentsnap", " in deleting backlogs");
        mRef.child("BackLogs").child(projectId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.hasChildren()) {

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
                    deleteBackLogsOfThis(projectId);
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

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
    protected void onDestroy() {
        super.onDestroy();
        ValueEventListener = null;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        //Setting image id which is selcted for that project.
        if (requestCode == REQUEST_CODE_SELECT_IMAGW && resultCode == RESULT_OK) {
            selectedImage = data.getIntExtra("SELECTED_IMAGE", 0);
            Toast.makeText(this,data.getIntExtra("SELECTED_IMAGE", 0) + "", Toast.LENGTH_SHORT).show();
        }

        if (requestCode == REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            //start crop image activity
            CropImage.activity(imageUri).setAspectRatio(1, 1).start(this);
        }
        progressDialog.show();

        if (requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE) {
            CropImage.ActivityResult result = CropImage.getActivityResult(data);
            if (resultCode == RESULT_OK) {
                Uri resultUri = result.getUri();
                //file path for saving image cropped //it will be projectKey to identity it
                final File actualImageFile = new File(resultUri.getPath());
                Bitmap bitmap = new Compressor(this)
                        .setMaxHeight(200)
                        .setMaxWidth(200)
                        .setQuality(50)
                        .compressToBitmap(actualImageFile);
                //converting to thumb bit map
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                //commpressing bitmap into output stream
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream);
                //output stream into byte array
                final byte[] thumbsbytesarray = outputStream.toByteArray();
                //reference in storage
                final StorageReference filePath = firebaseStorage.child("Projects_images").child(projectPushKey + ".jpg");
                final StorageReference filePathforthumbs = firebaseStorage.child("Projects_images").child("thumbs").child(projectPushKey + ".jpg");

                filePath.putFile(resultUri).addOnCompleteListener(new OnCompleteListener<UploadTask.TaskSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<UploadTask.TaskSnapshot> task) {
                        if (task.isSuccessful()) {
                            //getting download link for image
                            filePath.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                @Override
                                public void onSuccess(Uri uri) {
                                    imageUrl = uri.toString();
//                                    Map<String, Object> updateurlmapforimage = new HashMap<String, Object>();
//                                    updateurlmapforimage.put("projectImages", dowloadlinkforimage);
//                                    mRef.child("Projects").child(companyKey).child(projectPushKey).updateChildren(updateurlmapforimage);
                                }
                            });
                            //putting thumbail
                            UploadTask uploadTask = filePathforthumbs.putBytes(thumbsbytesarray);
                            uploadTask.addOnCompleteListener(new OnCompleteListener<UploadTask.TaskSnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<UploadTask.TaskSnapshot> task) {
                                    //thumbnail download url
                                    filePathforthumbs.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                                                                                @Override
                                                                                                public void onSuccess(Uri uri) {
                                                                                                    thumbImg = uri.toString();
//                                                                                                    Map<String, Object> updateurlmapforthumb = new HashMap<>();
//                                                                                                    updateurlmapforthumb.put("projectImageThumb", downloadurlforThumbnail);

                                                                                                    Glide.with(Activity_AllProjects.this)
                                                                                                            .load(thumbImg)
                                                                                                            .apply(RequestOptions.placeholderOf(R.drawable.ic_project).error(R.drawable.arrow))
                                                                                                            .into(circleImageView);

                                                                                                    progressDialog.dismiss();
                                                                                                }
                                                                                            }
                                    );
                                }
                            });
                        }
                    }
                });
            }
        } else if (resultCode == CropImage.CROP_IMAGE_ACTIVITY_RESULT_ERROR_CODE) {
            Toast.makeText(Activity_AllProjects.this, "error crop image activity", Toast.LENGTH_LONG).show();
        }
    } //end onactresult

}//end main
