package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Add_Attachments;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Sub_BackLogs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets.Bottom_Sheet_Assignee;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets.Bottom_Sheet_Attachment;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_sub_back_logs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FirebaseMessaging.PushNotification;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Add_New_BackLog extends AppCompatActivity implements Bottom_Sheet_Assignee.ItemClickListener, Bottom_Sheet_Attachment.ItemAttachmentClickListener {

    FirebaseDatabase database;
    DatabaseReference mRef;

    LottieAnimationView nothing_to_show;
    RecyclerView rv_attachment_list, rv_Sub_Bl;

    Adapter_Add_Attachments adapter_add_attachments;

    List<Bitmap> attachMentList;

    Adapter_Sub_BackLogs adapter_sub_backLogs;

    private List<Model_sub_back_logs> model_sub_back_logsList;

    Button btnSubBackLogs, btnCreateNewBLFinal;

    EditText etBackLogName, etBackLogDescription;

    TextView tvStatus, tvAddNewAttchMent, tvTaskAssignedToActBlDetail;

    ImageView ivAssigne;

    static String projectKey;
    static String backLogKey;

    public static String downloadUrlForImage;
    Bottom_Sheet_Assignee bottomSheetAssignee;
    ProgressDialog progressDialog;
    private static String assignee_id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__add__new__back_log);
        getSupportActionBar().setTitle("Add new BackLog");
        database = FirebaseDatabase.getInstance();
        mRef = database.getReference("PMT_CAS");
        initViews();


        //progress dialog for uploading attachments and images
        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("uploading image");
        progressDialog.setMessage("uploading image please wait");
        progressDialog.setCanceledOnTouchOutside(false);

        //attachment recycler view
        attachMentList = new ArrayList<>();
        adapter_add_attachments = new Adapter_Add_Attachments(attachMentList);
        rv_attachment_list.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rv_attachment_list.setHasFixedSize(true);
        rv_attachment_list.setAdapter(adapter_add_attachments);
        adapter_add_attachments.notifyDataSetChanged();
        //getDataFromFireBase and add it into list then notify to adapter

        //subBacklog recycler view
        //dont open keyboard auto
        Intent intent = getIntent();
        projectKey = intent.getStringExtra("projectKey");
        //////////////////////////////////backlog id getting early so that we can create subbackLog along it....////////////
        backLogKey = mRef.child("BackLogs").child(projectKey).push().getKey();

        Log.d("mytag", "projectKey in creatBl " + projectKey);
        Log.d("mytag", "backLogKey in creatBl " + projectKey);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

        tvAddNewAttchMent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // set lottie visibility gone and rvAttachement visible and set Attachmetns in adapter and upload it to firebase and add it into recyclerView
                Toast.makeText(Activity_Add_New_BackLog.this, "add new Attachment via intent to gallery", Toast.LENGTH_SHORT).show();
                Bottom_Sheet_Attachment bottomSheetAttachment = new Bottom_Sheet_Attachment();
                bottomSheetAttachment.show(getSupportFragmentManager(), Bottom_Sheet_Attachment.TAG);
            }
        });

        ivAssigne.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //assign new developer
                Toast.makeText(Activity_Add_New_BackLog.this, "assign developer", Toast.LENGTH_SHORT).show();
                bottomSheetAssignee.show(getSupportFragmentManager(), Bottom_Sheet_Assignee.TAG);
            }
        });
        //if no attachment available show lottie animation  and set gone rvAttachments else show attachments
        nothing_to_show.setAnimation(R.raw.nothing_to_show);
        nothing_to_show.playAnimation();

        //add sub backLogs
        btnSubBackLogs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //create BackLogObject and put it in fireBase pass it back and update it in list

                final Dialog dialogAddNewSubBL = new Dialog(Activity_Add_New_BackLog.this);
                dialogAddNewSubBL.setContentView(R.layout.dialogue_add_sub_backlogs);
                final EditText etTitle = dialogAddNewSubBL.findViewById(R.id.etTitle_dialogue_add_new_sub_Bl);
                final EditText etDescription = dialogAddNewSubBL.findViewById(R.id.etDescription_dialogue_add_new_sub_Bl);
                EditText etStatusSpinner = dialogAddNewSubBL.findViewById(R.id.et_Status_dialogue_add_new_sub_Bl);
                etStatusSpinner.setText("Todo");
                etStatusSpinner.setEnabled(false);

                Button btnAdd = dialogAddNewSubBL.findViewById(R.id.btnAdd_dialogue_add_new_sub_Bl);
                Button btnCancel = dialogAddNewSubBL.findViewById(R.id.btnCancel_dialogue_add_new_sub_Bl);

                btnAdd.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        String pushId = mRef.child("BackLogs").child(projectKey).child(backLogKey).child("SubBackLogs").push().getKey();

                        Model_sub_back_logs subBackLogs = new Model_sub_back_logs();
                        subBackLogs.setId(pushId);
                        subBackLogs.setStatus("todo");
                        subBackLogs.setTitle(etTitle.getText().toString());
                        subBackLogs.setDescription(etDescription.getText().toString());

                        model_sub_back_logsList.add(subBackLogs);
                        adapter_sub_backLogs.notifyDataSetChanged();

                        Toast.makeText(Activity_Add_New_BackLog.this, "sub backLog added", Toast.LENGTH_SHORT).show();
                        if (!model_sub_back_logsList.isEmpty()) {

                            rv_Sub_Bl.setVisibility(View.VISIBLE);
                        }
                        dialogAddNewSubBL.dismiss();
                    }
                });
                btnCancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialogAddNewSubBL.dismiss();
                    }
                });
                dialogAddNewSubBL.create();
                dialogAddNewSubBL.show();
            }
        });

        btnCreateNewBLFinal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //create model and set in firebase
                if (!etBackLogName.getText().toString().equals("")) {

                    if (!etBackLogDescription.getText().toString().equals("")) {

                        if (assignee_id != null) {


                            progressDialog.create();
                            progressDialog.setCancelable(false);
                            progressDialog.show();
                            progressDialog.setMessage("please wait Uploading");
                            //    ProgressDialog.show(Activity_Add_New_BackLog.this,"please wait","uploading Images",false,false);


                            //updating node for backLog Profile
                            progressDialog.setMessage("uploading backLog Profile");

                            Map<String, Object> backLogProfileMap = new HashMap<>();
                            backLogProfileMap.put("backLogId", backLogKey);
                            backLogProfileMap.put("isSelected", false);
                            backLogProfileMap.put("assignee_id", assignee_id);
                            backLogProfileMap.put("currentStatus", "Todo");
                            backLogProfileMap.put("backLogName", etBackLogName.getText().toString());
                            backLogProfileMap.put("description", etBackLogDescription.getText().toString());
                            mRef.child("BackLogs").child(projectKey).child(backLogKey).child("BackLogProfile").updateChildren(backLogProfileMap).addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {
                                    if (task.isSuccessful()) {
                                        Toast.makeText(Activity_Add_New_BackLog.this, "backLog added successful", Toast.LENGTH_SHORT).show();
                                        //   Fragment_BackLogs.backLogsList.add(model_backLog);
                                        // Fragment_BackLogs.mBackLogAdapter.notifyDataSetChanged();
                                        Log.d("downloadurlll", "upload db finished");
                                        progressDialog.setMessage("task created");
                                        progressDialog.dismiss();
                                        //finish();

                                        //uploading sub Tasks First
                                        if (model_sub_back_logsList.size() != 0) {
                                            progressDialog.setMessage("uploading SubBackLog");
                                            uploadSubTasks(model_sub_back_logsList);
                                        }

                                        //updating node for  AttachMents
                                        if (attachMentList.size() != 0) {
                                            progressDialog.setMessage("uploading Attachments");
                                            generataMetaDataOfImageUpload();
                                        }


                                        InitsendNotificationToAssigne(etBackLogName.getText().toString(), assignee_id, projectKey, MainActivity.currentCompanyKey);
                                        //  assignee_id = null;

                                        finish();
                                    } else {
                                        Toast.makeText(Activity_Add_New_BackLog.this, "backLogAdded failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                        progressDialog.setMessage("task creation failed");
                                        progressDialog.setCancelable(true);
                                    }
                                }
                            });
                        } else {
                            Toast.makeText(Activity_Add_New_BackLog.this, "Assign this Task first.", Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        Toast.makeText(Activity_Add_New_BackLog.this, "Enter BackLog Description", Toast.LENGTH_SHORT).show();
                    }

                } else {
                    Toast.makeText(Activity_Add_New_BackLog.this, "Enter BackLog Name", Toast.LENGTH_SHORT).show();
                }


            }
        });
        //if no subTask gone rv sub logs else show details
        model_sub_back_logsList = new ArrayList<>();
        rv_Sub_Bl.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        adapter_sub_backLogs = new Adapter_Sub_BackLogs(this, model_sub_back_logsList, false);
        rv_Sub_Bl.setAdapter(adapter_sub_backLogs);
        adapter_sub_backLogs.notifyDataSetChanged();
        rv_Sub_Bl.setHasFixedSize(true);

        bottomSheetAssignee = new Bottom_Sheet_Assignee(backLogKey, new Bottom_Sheet_Assignee.TaskAssignedListener() {
            @Override
            public void onTaskAssigned(String backLogKey, String assigneeId, String developerThumbnail, String name) {
                assignee_id = assigneeId;
                tvTaskAssignedToActBlDetail.setText(name);
                if (!developerThumbnail.isEmpty()) {
                    Glide.with(Activity_Add_New_BackLog.this)
                            .load(developerThumbnail)
                            .into(ivAssigne);
                } else {
                    ivAssigne.setImageResource(R.drawable.ic_person);
                }
            }
        }, false);
    }


    //sending notification to Assigne that he got assigned a task
    private void InitsendNotificationToAssigne(final String backLogName, final String assignee_id, final String projectKey, final String currentCompanyKey) {

        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Projects").child(currentCompanyKey).child(projectKey).child("projectName").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {


                String projectName = dataSnapshot.getValue(String.class);
                if (!projectKey.isEmpty()) {
                    prepareSendNotificationToAssigne(backLogName, assignee_id, projectName, currentCompanyKey);
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


    }

    private void prepareSendNotificationToAssigne(final String backLogName, final String assignee_id, final String projectName, String currentCompanyKey) {

        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Company").child(currentCompanyKey).child("CompanyDetails").child("name").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                String companyName = dataSnapshot.getValue(String.class);
                if (!companyName.isEmpty()) {

                    sendNotificationToAssignee(backLogName, projectName, companyName, assignee_id);
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


    }


    //sending notification finally to assignee
    private void sendNotificationToAssignee(final String backLogName, final String projectName, final String companyName, final String assignee_id) {

        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Users").child("Developers").child(assignee_id).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                String assigneName;
                final String assgineToken;

                if (dataSnapshot.hasChildren()) {
                    Log.d("sendnotiToAssigne", dataSnapshot + "");
                    assigneName = dataSnapshot.child("name").getValue(String.class);
                    assgineToken = dataSnapshot.child("deviceTokenId").getValue(String.class);

                    if (!assgineToken.isEmpty()) {

                        final String title = "BACKLOG ASSIGNED";
                        final String body = "hi," + assigneName + " you were assigned backlog of project " + projectName + " in a company " + companyName;

                        //create notifications in notification nodes
                        DatabaseReference developerNotificationRef = FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Notifications").child("Users").child("Developers").child(assignee_id);
                        String notificationId = developerNotificationRef.push().getKey();
                        Map<String, Object> map = new HashMap<String, Object>();
                        map.put("title", title);
                        map.put("body", body);
                        map.put("flag", false);
                        map.put("NotificationKey", notificationId);

                        assert notificationId != null;
                        developerNotificationRef.child(notificationId).updateChildren(map).addOnCompleteListener(new OnCompleteListener() {
                            @Override
                            public void onComplete(@NonNull Task task) {
                                if (task.isSuccessful()) {

                                    PushNotification.sendPushNotificationByandTo(title, body, assgineToken);


                                } else {

                                    Toast.makeText(Activity_Add_New_BackLog.this, "Sending Notification Failed", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });

                    }

                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


    }


    private void uploadSubTasks(List<Model_sub_back_logs> model_sub_back_logsList) {

        Log.d("mytag", "static subBl list size::: " + model_sub_back_logsList.size() + "");
        Log.d("mytag", "uploading subBAckLogs via create new backLog");

        for (Model_sub_back_logs subBackLogs : model_sub_back_logsList) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", subBackLogs.getId());
            map.put("title", subBackLogs.getTitle());
            map.put("description", subBackLogs.getDescription());
            map.put("status", subBackLogs.getStatus());
            mRef.child("BackLogs").child(projectKey).child(backLogKey).child("SubBackLogs").child(subBackLogs.getId()).updateChildren(map);

        }

    }

    private void generataMetaDataOfImageUpload() {
        for (int i = 0; i < attachMentList.size(); i++) {
            String attachmentId = mRef.child("BackLogs").child(projectKey).child(backLogKey).child("Attachments").push().getKey();
            progressDialog.setMessage("uploading attachment " + attachmentId);
            //get each download urls and upload them into list
            //upload to fireStorage here
            uploadImageToFirStorage(attachmentId, attachMentList.get(i));
        }
    }

    private void uploadImageToFirStorage(final String attachmentId, Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
        byte[] data = baos.toByteArray();
        final StorageReference firebaseStorageRef = FirebaseStorage.getInstance().getReference("PMT_CAS").child("BackLogs").child(backLogKey).child("Attachments").child(attachmentId);
        UploadTask uploadTask = firebaseStorageRef.putBytes(data);
        uploadTask.addOnCompleteListener(new OnCompleteListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<UploadTask.TaskSnapshot> task) {
                firebaseStorageRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    @Override
                    public void onSuccess(Uri uri) {
                        Log.d("downloadurlll", Thread.currentThread().getName() + "");
                        // downloadUrlForImage = uri.toString();

                        Map<String, Object> map = new HashMap<>();
                        map.put("url", uri.toString());
                        map.put("attachmentId", attachmentId);
                        mRef.child("BackLogs").child(projectKey).child(backLogKey).child("Attachments").child(attachmentId).updateChildren(map);
                        Log.d("downloadurlll", " url is ok ::" + downloadUrlForImage);
                        progressDialog.setMessage("image uploaded " + attachmentId);
                        //isAttachmentUploadingDone = true;
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        progressDialog.setMessage(" upload failed " + e.getLocalizedMessage());
                        Log.d("downloadurlll", "faileddd");
                        // isAttachmentUploadingDone = true;
                    }
                });
            }
        });
    }

    private void initViews() {
        //Finding Objects

        etBackLogName = findViewById(R.id.backlog_name_add_new_bl);
        etBackLogDescription = findViewById(R.id.backlog_description_add_new_bl);

        btnCreateNewBLFinal = findViewById(R.id.btnCreateNewBLFinal);
        btnSubBackLogs = findViewById(R.id.btnSubAct__add_new_bl);
        tvAddNewAttchMent = findViewById(R.id.tvAddNewAttachMntBl_add_new_bl);
        tvAddNewAttchMent.setPaintFlags(tvAddNewAttchMent.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        tvAddNewAttchMent.setTextColor(Color.BLUE);

        tvStatus = findViewById(R.id.tv_bl_status_add_new_bl);
        ivAssigne = findViewById(R.id.iv_act_add_new_Bl);
        nothing_to_show = findViewById(R.id.lottie_nothing_to_show_act_add_newBl);
        rv_attachment_list = findViewById(R.id.rv_attachments_list__add_new_bl);
        rv_Sub_Bl = findViewById(R.id.rv_subtasks__add_new_bl);

        tvTaskAssignedToActBlDetail = findViewById(R.id.tvTaskAssignedToActBlDetail);
    }

    private List<Model_sub_back_logs> generateDate() {

        mRef.child("BackLogs").child(projectKey).child(backLogKey).addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {

                    if (dataSnapshot.child("SubBackLogs").exists()) {

                        Model_sub_back_logs subBackLogs = snapshot.child("SubBackLogs").getValue(Model_sub_back_logs.class);
                        model_sub_back_logsList.add(subBackLogs);
                        Log.d("subBackLogs", subBackLogs.getTitle() + "  added");
                    }

                }
                adapter_sub_backLogs.notifyDataSetChanged();


            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {

            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {

            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


        return model_sub_back_logsList;
    }

    @Override
    public void onItemClick(String itemId) {
        //
        Toast.makeText(this, itemId + "  clicked::", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onAttachmentItemClick(String item) {
        Toast.makeText(this, item + " clicked", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            Log.d("bitmappp", "request code ok");
            Bitmap bitmap = null;
            switch (requestCode) {

                //for attachments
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
                        progressDialog.setMessage(e.getLocalizedMessage());
                    }
                    break;
                case Bottom_Sheet_Attachment.REQUEST_CODE_PICK_FILE:
                    Toast.makeText(this, "Not yet implemented this feature", Toast.LENGTH_SHORT).show();
                    break;
            }
            if (null != bitmap) {
                tvAddNewAttchMent.setText("Add More Attachments");
                nothing_to_show.setVisibility(View.GONE);
                rv_attachment_list.setVisibility(View.VISIBLE);
                attachMentList.add(bitmap);
                adapter_add_attachments.notifyDataSetChanged();
                progressDialog.dismiss();
            } else {
                Log.d("bitmappp", "bitmap null");
            }
        }
    }
}
