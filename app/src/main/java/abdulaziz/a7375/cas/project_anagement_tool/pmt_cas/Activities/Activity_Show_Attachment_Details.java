package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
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
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets.Bottom_Sheet_Attachment;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.ModelAttachments;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Show_Attachment_Details extends AppCompatActivity implements Bottom_Sheet_Attachment.ItemAttachmentClickListener {

    private RecyclerView rvShowAttachmentDetails;
    private Adapter_Add_Attachments adapter_add_attachments;

    private List<ModelAttachments> attachmentsList;
    private DatabaseReference mRef;
    private ChildEventListener childEventListener;
    private String backLogkey, projectKey, assigneeId;
    private FloatingActionButton fabAddNewAttachment;
    private ProgressDialog progressDialog;
    private ProgressBar pgbAttachmentDetail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__show__attachment__details);

        pgbAttachmentDetail = findViewById(R.id.pgbAttachmentDetail);


        //progress dialog for uploading attachments and images
        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("please wait");
        progressDialog.setCanceledOnTouchOutside(false);


        backLogkey = getIntent().getStringExtra("backLogKey");
        projectKey = getIntent().getStringExtra("projectKey");
        assigneeId = getIntent().getStringExtra("assigneeId");

        mRef = FirebaseDatabase.getInstance().getReference("PMT_CAS");
        initViews();

        attachmentsList = new ArrayList<>();

        adapter_add_attachments = new Adapter_Add_Attachments(true, attachmentsList);
        rvShowAttachmentDetails.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvShowAttachmentDetails.setAdapter(adapter_add_attachments);
        rvShowAttachmentDetails.setHasFixedSize(true);
        adapter_add_attachments.notifyDataSetChanged();

        attachChildListener();
        if (MainActivity.currentUserId.equals(assigneeId) || MainActivity.isCurrentUserAdmin || MainActivity.isCurrentUserSubAdmin) {
            registerForContextMenu(rvShowAttachmentDetails);

            fabAddNewAttachment.setVisibility(View.VISIBLE);
            fabAddNewAttachment.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Bottom_Sheet_Attachment bottomSheetAttachment = new Bottom_Sheet_Attachment();
                    bottomSheetAttachment.show(getSupportFragmentManager(), Bottom_Sheet_Attachment.TAG);
                }
            });
        } else {
            fabAddNewAttachment.setVisibility(View.GONE);
        }
    }


    private void attachChildListener() {
        pgbAttachmentDetail.setVisibility(View.GONE);
        childEventListener = new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {

                attachmentsList.add(dataSnapshot.getValue(ModelAttachments.class));
                Log.d("mytaag", "attachmentIddd:: " + dataSnapshot.getValue());
                pgbAttachmentDetail.setVisibility(View.GONE);
                adapter_add_attachments.notifyDataSetChanged();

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
        };
        mRef.child("BackLogs").child(projectKey).child(backLogkey).child("Attachments").addChildEventListener(childEventListener);
    }


    private void initViews() {

        rvShowAttachmentDetails = findViewById(R.id.rv_show_Attachmet_details);
        fabAddNewAttachment = findViewById(R.id.fabAddnewAttachment);
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        mRef.removeEventListener(childEventListener);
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
                        progressDialog.setMessage(e.getLocalizedMessage());
                    }
                    break;
                case Bottom_Sheet_Attachment.REQUEST_CODE_PICK_FILE:
                    Toast.makeText(this, "not yet implemented this feature", Toast.LENGTH_SHORT).show();
                    break;
            }

            if (bitmap != null) {

                //upload to fireStorage


                String picId = mRef.child("BackLogs").child(projectKey).child(backLogkey).child("Attachments").push().getKey();
                uploadImageToFirStorage(picId, bitmap);
            }

        }
    }


    private void uploadImageToFirStorage(final String attachmentId, final Bitmap bitmap) {
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.setMessage("please wait");
        progressDialog.show();


        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
        byte[] data = baos.toByteArray();
        final StorageReference firebaseStorageRef = FirebaseStorage.getInstance().getReference("PMT_CAS").child("BackLogs").child(backLogkey).child("Attachments").child(attachmentId);
        UploadTask uploadTask = firebaseStorageRef.putBytes(data);
        uploadTask.addOnCompleteListener(new OnCompleteListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<UploadTask.TaskSnapshot> task) {
                firebaseStorageRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    @Override
                    public void onSuccess(Uri uri) {
                        Log.d("downloadurlll", Thread.currentThread().getName() + "");


                        Map<String, Object> map = new HashMap<>();
                        map.put("attachmentId", attachmentId);
                        map.put("url", uri.toString());

                        mRef.child("BackLogs").child(projectKey).child(backLogkey).child("Attachments").child(attachmentId).setValue(map).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void aVoid) {
                                progressDialog.dismiss();

                                Toast.makeText(Activity_Show_Attachment_Details.this, "Uploaded Attachment", Toast.LENGTH_SHORT).show();
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                progressDialog.dismiss();
                                Toast.makeText(Activity_Show_Attachment_Details.this, "Attachment Upload Failed\n " + e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });


                        Log.d("downloadurlll", " url is ok ::" + uri.toString());
                        progressDialog.setMessage("image uploaded " + attachmentId);
                        setFinishOnTouchOutside(true);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        progressDialog.setMessage(" upload failed " + e.getLocalizedMessage());
                        Log.d("downloadurlll", "faileddd");
                        setFinishOnTouchOutside(true);
                    }
                });
            }
        });
    }


    @Override
    public void onAttachmentItemClick(String item) {

    }

    @Override
    public boolean onContextItemSelected(@NonNull final MenuItem item) {


        switch (item.getItemId()) {


            case 0: //delete
                progressDialog.show();
                progressDialog.setCanceledOnTouchOutside(false);
                progressDialog.setMessage("please wait");
                Log.d("mytaag", "list size:: " + attachmentsList.size());
                Log.d("mytaaag", "groupId in act show blLLL::::" + item.getGroupId());
                Log.d("mytaaag", "attachhment id===" + attachmentsList.get(item.getGroupId()).getAttachmentid());

                StorageReference storageReference = FirebaseStorage.getInstance().getReferenceFromUrl(attachmentsList.get(item.getGroupId()).getUrl());
                storageReference.delete().addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Log.d("mytaaag", "attachement id:::" + attachmentsList.get(item.getGroupId()).getAttachmentid());
                            mRef.child("BackLogs").child(projectKey).child(backLogkey).child("Attachments").child(attachmentsList.get(item.getGroupId()).getAttachmentid()).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {
                                    if (task.isSuccessful()) {
                                        progressDialog.dismiss();
                                        Toast.makeText(Activity_Show_Attachment_Details.this, "Attachment Deleted", Toast.LENGTH_SHORT).show();
                                        attachmentsList.remove(item.getGroupId());
                                        adapter_add_attachments.notifyDataSetChanged();

                                    } else {
                                        Toast.makeText(Activity_Show_Attachment_Details.this, "Deletion Error " + task.getException().getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                                        progressDialog.dismiss();
                                    }
                                }
                            });
                        } else {

                            Toast.makeText(Activity_Show_Attachment_Details.this, "Attachment Deletion Failed \n" + task.getException().getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                            progressDialog.dismiss();
                        }
                    }
                });

                break;
            case 1: //update


                break;


        }


        return super.onContextItemSelected(item);
    }
}
