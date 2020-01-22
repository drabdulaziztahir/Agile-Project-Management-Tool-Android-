package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Add_Attachments;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Show_Attachment_Details extends AppCompatActivity {

    private RecyclerView rvShowAttachmentDetails;
    private Adapter_Add_Attachments adapter_add_attachments;
    private List<Bitmap> bitmapList;
    private DatabaseReference mRef;
    private ChildEventListener childEventListener;

    private String backLogkey, projectKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__show__attachment__details);

        backLogkey = getIntent().getStringExtra("backLogKey");
        projectKey = getIntent().getStringExtra("projectKey");

        mRef = FirebaseDatabase.getInstance().getReference("PMT_CAS");
        initViews();


        bitmapList = new ArrayList<>();
        adapter_add_attachments = new Adapter_Add_Attachments(bitmapList);
        rvShowAttachmentDetails.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        rvShowAttachmentDetails.setAdapter(adapter_add_attachments);
        rvShowAttachmentDetails.setHasFixedSize(true);
        adapter_add_attachments.notifyDataSetChanged();

        attachChildListener();
    }

    private void attachChildListener() {
        childEventListener = new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {

                String url = dataSnapshot.getValue(String.class);
                Glide.with(Activity_Show_Attachment_Details.this)
                        .asBitmap()
                        .load(url)
                        .into(new CustomTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@Nullable Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                bitmapList.add(resource);
                                adapter_add_attachments.notifyDataSetChanged();
                                Log.d("mytaggg", "thread of glide ::" + Thread.currentThread().getName());
                                Log.d("mytaggg", resource.toString());

                            }

                            @Override
                            public void onLoadCleared(@Nullable Drawable placeholder) {
                            }
                        });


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
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        mRef.removeEventListener(childEventListener);
    }
}
