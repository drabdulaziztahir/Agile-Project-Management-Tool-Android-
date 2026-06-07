package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Add_Attachments;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Sub_BackLogs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_sub_back_logs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Show_BackLog_detail extends AppCompatActivity {
    //LottieAnimationView nothing_to_show;

    RecyclerView rv_attachment_list, rv_Sub_Bl;
    Adapter_Sub_BackLogs adapter_sub_backLogs;
    Adapter_Add_Attachments adapterAddAttachments;
    List<Model_sub_back_logs> model_sub_back_logsList;
    List<Bitmap> attachMentsList;
    TextView tv_subtasks_details, tv_attachments_details, tv_no_attachments_added;
    TextView tvName, tvDescription, tvStatus, tvCommetns, tvAsBtnAttachmentDetails, tvTaskAssignedToActBlDetail, tv_no_subtask_added;
    ImageView ivAssigne;
    String backLogKey, projectKey;
    DatabaseReference mRef;
    ProgressBar pgbShowBacklogDetail;
    ProgressDialog progressDialog;
    Button btnBackLogComment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_backlog_details);
        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Please wait");
        progressDialog.setCancelable(false);
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.create();
        pgbShowBacklogDetail = findViewById(R.id.pgbShowBacklogDetail);

        initViews();
        mRef = FirebaseDatabase.getInstance().getReference("PMT_CAS");
        //Getting Intent

        Intent intent = getIntent();
        backLogKey = intent.getStringExtra("backLogKey");
        projectKey = MainActivity.projectKey;

        Log.d("mytag", "BackLogKey in showblDetails ::" + backLogKey);
        getSupportActionBar().setTitle("Task Details");

//        nothing_to_show.setAnimation(R.raw.nothing_to_show);
//        nothing_to_show.playAnimation();
        tv_subtasks_details = findViewById(R.id.tv_subtasks_details);
        tv_attachments_details = findViewById(R.id.tv_attachments_details);
        tv_no_attachments_added = findViewById(R.id.tv_no_attachments_added);
        tv_no_subtask_added = findViewById(R.id.tv_no_subtask_added);

        //  sub backLogs RecyclerView setup
        tv_subtasks_details.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(Activity_Show_BackLog_detail.this, Activity_Sub_BackLogs.class);
                intent.putExtra("backLogKey", backLogKey);
                intent.putExtra("projectKey", MainActivity.projectKey);
                startActivity(intent);
            }
        });

////subBackLogs
        model_sub_back_logsList = new ArrayList<>();
        rv_Sub_Bl.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        adapter_sub_backLogs = new Adapter_Sub_BackLogs(this, model_sub_back_logsList, false);
        rv_Sub_Bl.setAdapter(adapter_sub_backLogs);
        adapter_sub_backLogs.notifyDataSetChanged();
        rv_Sub_Bl.setHasFixedSize(true);


        ///// attachments
        attachMentsList = new ArrayList<>();
        rv_attachment_list.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        adapterAddAttachments = new Adapter_Add_Attachments(attachMentsList);
        rv_attachment_list.setAdapter(adapterAddAttachments);
        rv_attachment_list.setHasFixedSize(true);
        adapterAddAttachments.notifyDataSetChanged();

        tvAsBtnAttachmentDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //activity to show details
                Intent intent = new Intent(Activity_Show_BackLog_detail.this, Activity_Show_Attachment_Details.class);
                intent.putExtra("backLogKey", backLogKey);
                intent.putExtra("projectKey", projectKey);
                startActivity(intent);
            }
        });

        btnBackLogComment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Activity_Show_BackLog_detail.this, Activity_All_Comments.class);
                intent.putExtra("BackLogId", backLogKey);
                intent.putExtra("BackLogName", tvName.getText().toString());
                startActivity(intent);
            }
        });

    }

    private void initViews() {
        //Finding Objects
        tvTaskAssignedToActBlDetail = findViewById(R.id.tvTaskAssignedToActBlDetail);
        tvAsBtnAttachmentDetails = findViewById(R.id.tv_attachments_details);
        tvName = findViewById(R.id.backlog_name);
        tvDescription = findViewById(R.id.backlog_description_show_bl_details);
        tvStatus = findViewById(R.id.tv_bl_status_act_show_details);
        tvCommetns = findViewById(R.id.textView27);
        ivAssigne = findViewById(R.id.iv_act_show_bl_details);
//        nothing_to_show = findViewById(R.id.lottie_nothing_to_show);
        rv_attachment_list = findViewById(R.id.attachments_list_show_backLog_detail);
        rv_Sub_Bl = findViewById(R.id.rv_subtasks_act_show_bl_details);
        btnBackLogComment = findViewById(R.id.btnBackLogComment);
    }


    @Override
    protected void onResume() {
        super.onResume();

        //get Profile
        getBackLogProfile();

//getBackLogs
        model_sub_back_logsList.clear();
        model_sub_back_logsList = getSubBackLogs();
        if (!model_sub_back_logsList.isEmpty()) {
            rv_Sub_Bl.setVisibility(View.VISIBLE);
        }

//getAttachments
        attachMentsList.clear();
        attachMentsList = getAttachments();
        Log.d("mytaggg", "list size in Onresume " + attachMentsList.size());
    }

    private void getBackLogProfile() {

        mRef.child("BackLogs").child(projectKey).child(backLogKey).child("BackLogProfile").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                Log.d("mytaygg", dataSnapshot.getValue() + "");
                tvName.setText(dataSnapshot.child("backLogName").getValue(String.class));
                tvDescription.setText(dataSnapshot.child("description").getValue(String.class));
                tvStatus.setText(dataSnapshot.child("currentStatus").getValue(String.class));

                if (!dataSnapshot.child("assignee_id").getValue(String.class).equals("")) {

                    mRef.child("Users").child("Developers").child(Objects.requireNonNull(dataSnapshot.child("assignee_id").getValue(String.class))).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                            if (dataSnapshot.hasChildren()) {
                                String developerName = Objects.requireNonNull(dataSnapshot.child("name").getValue()).toString();
                                String developerImg = Objects.requireNonNull(dataSnapshot.child("developerThumbnail").getValue()).toString();
                                tvTaskAssignedToActBlDetail.setText(developerName);

                                if (!developerImg.equals("")) { //assinee has image
                                    Glide.with(Activity_Show_BackLog_detail.this)
                                            .load(developerImg)
                                            .apply(RequestOptions.placeholderOf(R.drawable.person).error(R.drawable.ic_error_outline_black_24dp))
                                            .into(ivAssigne);
                                    //ivAssigne.setBorderColor(Color.GREEN);
                                } else {
                                    //assingee has no image
                                    ivAssigne.setImageResource(R.drawable.person);
                                    //ivAssigne.setBorderColor(Color.GREEN);

                                }

                            }

                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {

                        }
                    });
                } else {
                    // when no one was assigned to task
                    ivAssigne.setImageResource(R.drawable.person);
                    //ivAssigne.setBorderColor(Color.RED);

                }

                //getting comments to load in last comment textView
                mRef.child("BackLogs").child(projectKey).child(backLogKey).child("Comments").orderByKey().limitToLast(1).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        Log.d("commetnss", dataSnapshot + "");

                        if (dataSnapshot.hasChildren()) {
                            for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                                //tvCommetns.setText(snapshot.child("comment").getValue(String.class));
                            }
                        } else {
                            //tvCommetns.setText("No Comments Added");
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {

                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

    }

    private List<Model_sub_back_logs> getSubBackLogs() {
        //get data with backLogKey
        pgbShowBacklogDetail.setVisibility(View.GONE);
        mRef.child("BackLogs").child(projectKey).child(backLogKey).child("SubBackLogs").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (dataSnapshot.hasChildren()) {
                    rv_Sub_Bl.setVisibility(View.VISIBLE);
                    progressDialog.show();
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Log.d("mytag", "subbacklogs in details:: " + snapshot);
                        model_sub_back_logsList.add(snapshot.getValue(Model_sub_back_logs.class));
                    }
                    adapter_sub_backLogs.notifyDataSetChanged();
                    progressDialog.dismiss();
                    tv_subtasks_details.setVisibility(View.VISIBLE);
                }else{
                    tv_no_subtask_added.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                progressDialog.dismiss();
            }
        });


        return model_sub_back_logsList;
    }

    private List<Bitmap> getAttachments() {

        mRef.child("BackLogs").child(projectKey).child(backLogKey).child("Attachments").addListenerForSingleValueEvent(new ValueEventListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (dataSnapshot.hasChildren()) {
//                    nothing_to_show.setVisibility(View.GONE);
                    rv_attachment_list.setVisibility(View.VISIBLE);
                    tv_attachments_details.setVisibility(View.VISIBLE);
                    tvAsBtnAttachmentDetails.setText("Show Details");
                    progressDialog.show();
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {

                        String url = snapshot.child("url").getValue(String.class);
                        Log.d("mytaggg", "attachemts url in details act::: " + url);

                        Glide.with(Activity_Show_BackLog_detail.this)
                                .asBitmap()
                                .load(url)
                                .into(new CustomTarget<Bitmap>() {
                                    @Override
                                    public void onResourceReady(@Nullable Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                        attachMentsList.add(resource);
                                        adapterAddAttachments.notifyDataSetChanged();
                                        Log.d("mytaggg", "thread of glide ::" + Thread.currentThread().getName());
                                        Log.d("mytaggg", "resource ::" + resource.toString());
                                        Log.d("mytaggg", "list size in resource ready " + attachMentsList.size());

                                    }

                                    @Override
                                    public void onLoadCleared(@Nullable Drawable placeholder) {
                                        Log.d("mytagg", "loadcleared  ::" + placeholder);


                                    }
                                });
                    }
                    Log.d("mytaggg", "list size in getattachments " + attachMentsList.size());


                    adapterAddAttachments.notifyDataSetChanged();
                    progressDialog.dismiss();
                }else{
                    tv_no_attachments_added.setVisibility(View.VISIBLE);
                }
//                if (attachMentsList.isEmpty()) {
//
//                }else{
//                    tv_no_attachments_added.setVisibility(View.GONE);
//                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                progressDialog.dismiss();
            }
        });


        return attachMentsList;
    }


}
