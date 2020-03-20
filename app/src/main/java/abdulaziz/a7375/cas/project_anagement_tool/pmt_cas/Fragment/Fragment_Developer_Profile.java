package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.theartofdev.edmodo.cropper.CropImage;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_All_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import id.zelory.compressor.Compressor;

import static android.app.Activity.RESULT_OK;

public class Fragment_Developer_Profile extends Fragment {
    private String name, id;
    private Button btnEdit;
    private TextView tvName, tvDoneTasks, tvAllTasks, tvRemainingTasks, tvEmail, tvPhoneNo, tvExperience, tvSkills;
    private Model_Developer developer;
    private static ImageView ivDeveloperImage;
    public static final int REQUEST_CODE_PICK_DEVELOPER_IMAGE = 101;
    private StorageReference firebaseStorage;
    public String imageUrl = "";
    public String thumbImg = "";

    private ValueEventListener valueEventListenerOfDeveloper;

    public Fragment_Developer_Profile(String id) {
        this.id = id;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull final LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.developer_profile, null);
        PieChart pieChart = (PieChart) v.findViewById(R.id.pieChart);

        tvName = v.findViewById(R.id.tv_profile_dev_name);
        tvAllTasks = v.findViewById(R.id.tv_all_tasks);
        tvDoneTasks = v.findViewById(R.id.tv_done_tasks);
        tvRemainingTasks = v.findViewById(R.id.tv_remaining_tasks);
        tvEmail = v.findViewById(R.id.tv_developer_email);
        tvPhoneNo = v.findViewById(R.id.tv_developer_phoneNo);
        btnEdit = v.findViewById(R.id.btnEdit);
        tvExperience = v.findViewById(R.id.tv_experience_developer);
        tvSkills = v.findViewById(R.id.tv_skills_developer);
        ivDeveloperImage = v.findViewById(R.id.iv_developer_image);

        firebaseStorage = FirebaseStorage.getInstance().getReference("PMT_CAS");


        Log.d("llllll", FirebaseAuth.getInstance().getUid() + ":::current user by auth");
        Log.d("llllll", id + ":::current id");

        if (!FirebaseAuth.getInstance().getCurrentUser().getUid().equals(id)) {
            btnEdit.setVisibility(View.GONE);
            ivDeveloperImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(getContext(), "You are not authorized to update image of developer", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            btnEdit.setVisibility(View.VISIBLE);
            btnEdit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final Dialog dialog = new Dialog(getContext());
                    dialog.setContentView(R.layout.dialog_edit_developer_profile);
                    final EditText etusername = dialog.findViewById(R.id.et_update_username_developer);
                    final EditText etPhoneNumber = dialog.findViewById(R.id.et_phone_number_developer);
                    final EditText etEmail = dialog.findViewById(R.id.et_update_email_develper);
                    final EditText etSkills = dialog.findViewById(R.id.et_update_skills_develper);
                    final EditText etExperience = dialog.findViewById(R.id.et_update_experience_develper);
                    Button btnUpdate = dialog.findViewById(R.id.btn_update_developer);

                    etusername.setText(tvName.getText().toString());
                    etPhoneNumber.setText(tvPhoneNo.getText().toString());
                    etEmail.setText(tvEmail.getText().toString());
                    etSkills.setText(tvSkills.getText().toString());
                    etExperience.setText(tvExperience.getText().toString());


                    btnUpdate.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            String username, phonenumber, email, skills, experience;
                            username = etusername.getText().toString();
                            phonenumber = etPhoneNumber.getText().toString();
                            email = etEmail.getText().toString();
                            skills = etSkills.getText().toString();
                            experience = etExperience.getText().toString();

                            HashMap<String, Object> map = new HashMap<String, Object>();
                            map.put("name", username);
                            map.put("phoneNumber", phonenumber);
                            map.put("email", email);
                            map.put("skills", skills);
                            map.put("experience", experience);

                            MyFireBase.DEVELOPERS_REFERENCE.child(id).updateChildren(map).addOnCompleteListener(new OnCompleteListener() {
                                @Override
                                public void onComplete(@NonNull Task task) {
                                    if (task.isSuccessful()) {
                                        Toast.makeText(getActivity(), "Updation Successful.", Toast.LENGTH_SHORT).show();
                                        attachListener();
                                        dialog.dismiss();
                                    } else {
                                        Toast.makeText(getActivity(), "Updation UnSuccessful.", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
                        }
                    });
                    dialog.show();
                }
            });

            ivDeveloperImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(Intent.ACTION_PICK);
                    intent.setType("image/*");
                    startActivityForResult(intent, REQUEST_CODE_PICK_DEVELOPER_IMAGE);
                }
            });

        }


        ArrayList<PieEntry> NoOfEmp = new ArrayList<>();
        NoOfEmp.add(new PieEntry(945f, 0));
        NoOfEmp.add(new PieEntry(1040f, 1));
        NoOfEmp.add(new PieEntry(1133f, 2));
        NoOfEmp.add(new PieEntry(1240f, 3));
        NoOfEmp.add(new PieEntry(1369f, 4));
        NoOfEmp.add(new PieEntry(1487f, 5));
        NoOfEmp.add(new PieEntry(1501f, 6));
        NoOfEmp.add(new PieEntry(1645f, 7));
        NoOfEmp.add(new PieEntry(1578f, 8));
        NoOfEmp.add(new PieEntry(1695f, 9));

        ArrayList<String> year = new ArrayList<>();
        year.add("2008");
        year.add("2009");
        year.add("2010");
        year.add("2011");
        year.add("2012");
        year.add("2013");
        year.add("2014");
        year.add("2015");
        year.add("2016");
        year.add("2017");

        PieDataSet dataSet = new PieDataSet(NoOfEmp, "Number Of Employees");
        PieData data = new PieData();
        data.addDataSet(dataSet);
        pieChart.setData(data);
        dataSet.setColors(ColorTemplate.COLORFUL_COLORS);
        pieChart.animateXY(1000, 1000);
        attachListener();
        updateTasksValues();

        return v;
    }

    private void attachListener() {

        valueEventListenerOfDeveloper = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                Log.d("zxzxzxzxzx", "Datasnapshot" + dataSnapshot.toString());
                developer = dataSnapshot.getValue(Model_Developer.class);
                Log.d("zxzxzxzxzx", "Developer...." + developer.getUid());
                tvName.setText(developer.getName());

                //tvAllTasks.setText();
                if (developer.getEmail() != null) {
                    tvEmail.setText(developer.getEmail());
                } else {
                    tvEmail.setText("No email added.");
                }
                if (developer.getPhoneNumber() != null) {
                    tvPhoneNo.setText(developer.getPhoneNumber());
                } else {
                    tvPhoneNo.setText("No Phone Number added.");
                }
                if (developer.getExperience() != null) {
                    tvExperience.setText(developer.getExperience());
                } else {
                    tvExperience.setText("No Experience added.");
                }
                if (developer.getSkills() != null) {
                    tvSkills.setText(developer.getSkills());
                } else {
                    tvExperience.setText("No Skills added.");
                }
                if (!developer.getDeveloperThumbnail().isEmpty()) {
                    try {
                        Glide.with(getActivity())
                                .load(developer.getDeveloperThumbnail())
                                //.apply(RequestOptions.placeholderOf(R.drawable.ic_project).error(R.drawable.arrow))
                                .into(ivDeveloperImage);
                    } catch (Exception e) {
                        Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }


                int doneTasks = (developer.getDoneTasks());
                int allTasks = developer.getAssignedTasks();
                int remainingTasks = allTasks - doneTasks;
                tvDoneTasks.setText(String.valueOf(doneTasks));
                tvAllTasks.setText(String.valueOf(allTasks));
                tvRemainingTasks.setText(String.valueOf(remainingTasks));

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        };

        MyFireBase.DEVELOPERS_REFERENCE.child(id).addListenerForSingleValueEvent(valueEventListenerOfDeveloper);

    }

    public static void setDeveloperImage(Intent data) {
        Uri uri = data.getData();
        ivDeveloperImage.setImageURI(uri);
//        --------------------------------------------UPLOAD THIS IMAGE OT FIREBASE------------------------------------------------
    }


    @Override
    public void onResume() {
        //  attachListener();
        //   updateTasksValues();
        super.onResume();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        //  MyFireBase.DEVELOPERS_REFERENCE.child(id).removeEventListener(valueEventListenerOfDeveloper);
    }

    ///tasks of company
    private void updateTasksValues() {

//        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Projects").child(MainActivity.currentCompanyKey).addListenerForSingleValueEvent(new ValueEventListener() {
//            @Override
//            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
//                ///keys of all projects back  logs of company
//                if (dataSnapshot.hasChildren())
//                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
//                        getBackLogsOfProjects(snapshot.getKey());
//                        Log.d("KLKLKLKK", "projects keys");
//                    }
//            }
//
//            @Override
//            public void onCancelled(@NonNull DatabaseError databaseError) {
//
//            }
//        });


        getBackLogsOfProjects(MainActivity.projectKey);
    }


    private void getBackLogsOfProjects(String projectkey) {

        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("BackLogs").child(projectkey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                int totalTasksAssigned = 0, doneTasks = 0, inProgressTasks = 0;

              //  /getting all backLogs of project of company
                if (dataSnapshot.hasChildren())
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {

                        if (id.equals(snapshot.child("BackLogProfile").child("assignee_id").getValue(String.class))) {

                            Log.d("KLKLKLKK",snapshot.getValue()+"::::::: asssigned bl");
                            totalTasksAssigned++;

                            String statusOfBackLog = snapshot.child("BackLogProfile").child("currentStatus").getValue(String.class);
                            switch (statusOfBackLog) {
                                case "Done":
                                    doneTasks++;
                                    break;
                                case "Todo":

                                    break;
                                case "InProgress":

                                    break;
                            }

                        }

                    }
//                end foreach


                Log.d("KLKLKLKK", totalTasksAssigned + ":::+" + doneTasks + ":::: asssigned kjbl");

                inProgressTasks = totalTasksAssigned - doneTasks;
                tvAllTasks.setText(totalTasksAssigned + "");
                tvDoneTasks.setText(doneTasks + "");
                tvRemainingTasks.setText(inProgressTasks + "");

                finallyUpdateNodesOfDeveloper(inProgressTasks, totalTasksAssigned, doneTasks);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

    }

    private void finallyUpdateNodesOfDeveloper(int inProgressTasks, final int totalTasksAssigned, int doneTasks) {


        Map<String, Object> map = new HashMap<>();
        map.put("assignedTasks", totalTasksAssigned);
        map.put("doneTasks", doneTasks);

        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Users").child("Developers").child(id).updateChildren(map).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {


                    Toast.makeText(getContext(), "Tasks List got updated " + totalTasksAssigned, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Tasks Information is not Up-To-Date", Toast.LENGTH_SHORT).show();
                }
            }
        });

    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_CODE_PICK_DEVELOPER_IMAGE) {
                ivDeveloperImage.setImageURI(data.getData());
                Uri imageUri = data.getData();
                //start crop image activity
                CropImage.activity(imageUri).setAspectRatio(1, 1).start(getContext(), this);
            }
        }
        if (requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE) {
            Log.d("sssssssssssssss", "result code crop image");
            CropImage.ActivityResult result = CropImage.getActivityResult(data);
            final ProgressDialog dialog = new ProgressDialog(getContext());
            dialog.setTitle("Uploading image");
            dialog.show();
            if (resultCode == RESULT_OK) {
                Uri resultUri = result.getUri();
                //file path for saving image cropped //it will be projectKey to identity it
                final File actualImageFile = new File(resultUri.getPath());
                Bitmap bitmap = new Compressor(getContext())
                        .setMaxHeight(200)
                        .setMaxWidth(200)
                        .setQuality(50)
                        .compressToBitmap(actualImageFile);

                final StorageReference filePath = firebaseStorage.child("Users").child("Developers").child(developer.getUid() + ".jpg");
                filePath.putFile(resultUri).addOnCompleteListener(new OnCompleteListener<UploadTask.TaskSnapshot>() {
                    @Override
                    public void onComplete(@NonNull final Task<UploadTask.TaskSnapshot> task) {
                        Log.d("sssssssssssssss", task.isSuccessful() + "Is task successful");
                        Log.d("sssssssssssssss", "Is task successful" + "Image path" + filePath);
                        //    firebaseStorage
                        if (task.isSuccessful()) {
                            final Map<String, Object> mapImage = new HashMap<>();

                            filePath.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                @Override
                                public void onSuccess(Uri uri) {
                                    mapImage.put("developerThumbnail", uri.toString());
                                    MyFireBase.DEVELOPERS_REFERENCE.child(developer.getUid()).updateChildren(mapImage).addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void aVoid) {
                                            dialog.dismiss();
                                            Log.d("sssssssssssssss", "Image updated in developer id." + developer.getUid());

                                        }
                                    });
                                }
                            });

                        }
                    }
                });
            }
        } else if (resultCode == CropImage.CROP_IMAGE_ACTIVITY_RESULT_ERROR_CODE) {
            Toast.makeText(getContext(), "error crop image activity", Toast.LENGTH_LONG).show();
        }
    }


}
