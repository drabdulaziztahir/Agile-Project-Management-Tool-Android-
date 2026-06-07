package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_Comments;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Comments;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

import static abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity.projectName;

public class Activity_All_Comments extends AppCompatActivity {
    List<Model_Comments> commentslist;
    RecyclerView rvComments;
    Adapter_All_Comments adapter_all_comments;
    TextView tvBackLogName;
    EditText etComment;
    ImageView ivPost;
    String backlogid;
    ConstraintLayout postCommentContainer;
    ProgressBar pgbAllShowComment;


    @Override
    public boolean onContextItemSelected(@NonNull final MenuItem item) {
        super.onContextItemSelected(item);
        if (item.getItemId() == adapter_all_comments.ID_DELETE_COMMENT) {
            Model_Comments comment = commentslist.get(item.getOrder());
            Log.d("bbbbbbbbbbbbb", "Comment clicked" + comment.getComment());
            Toast.makeText(this, "Comment clicked" + comment.getComment(), Toast.LENGTH_SHORT).show();
            MyFireBase.getCommentRefOnBackLog(backlogid).child(commentslist.get(item.getOrder()).getId()).removeValue().addOnSuccessListener(new OnSuccessListener<Void>() {
                @Override
                public void onSuccess(Void aVoid) {
                    Toast.makeText(Activity_All_Comments.this, "Deleted.", Toast.LENGTH_SHORT).show();
                }
            });
            return true;
        } else {
            return false;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__all__comments);

        //Setting Project name on Appbar.
        getSupportActionBar().setTitle(projectName);

        pgbAllShowComment = findViewById(R.id.pgbAllShowComment);
        commentslist = new ArrayList<>();
        rvComments = findViewById(R.id.rv_all_comments);
        ivPost = findViewById(R.id.all_comments_btn_post);
        etComment = findViewById(R.id.all_comments_et_comment);
        tvBackLogName = findViewById(R.id.all_comments_tvBackLogName);

        rvComments.setHasFixedSize(true);
        rvComments.setLayoutManager(new LinearLayoutManager(this));
        adapter_all_comments = new Adapter_All_Comments(commentslist);
        rvComments.setAdapter(adapter_all_comments);

        postCommentContainer = findViewById(R.id.post_comment_container);
        if (!MainActivity.isCurrentUserAdmin) {
            postCommentContainer.setVisibility(View.GONE);
        }

        Intent intent = getIntent();
        backlogid = intent.getStringExtra("BackLogId");
        String backLogName = intent.getStringExtra("BackLogName");
        tvBackLogName.setText(backLogName);

        Log.d("ooooooooo", "BackLog Id......" + backlogid);

        ivPost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String commentText = etComment.getText().toString();
                if (!commentText.isEmpty()) {
                    //Databse reference
                    DatabaseReference ref = MyFireBase.getCommentRefOnBackLog(backlogid).push();

                    //Getting current date and time
                    Calendar c = Calendar.getInstance();
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm");
                    String date = simpleDateFormat.format(c.getTime());

                    //Preparing comment
                    Model_Comments comment_model = new Model_Comments();
                    comment_model.setId(ref.getKey());
                    comment_model.setCommentedById(Activity_All_Companies.currentUserKey);
                    comment_model.setComment(commentText);
                    comment_model.setPostedDate(date);

                    ref.setValue(comment_model).addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void aVoid) {
                            Toast.makeText(Activity_All_Comments.this, "Commented successfully", Toast.LENGTH_SHORT).show();
                        }
                    });
                    etComment.setText("");

                }
            }


        });

        MyFireBase.getCommentRefOnBackLog(backlogid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                commentslist.clear();
                pgbAllShowComment.setVisibility(View.GONE);
                Log.d("ooooooooo", "Data snapshot before loop........" + dataSnapshot.toString());
//                Log.d("ooooooooo","Snapshot......."+snapshot.toString());

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Log.d("ooooooooo", "Data snapshot........" + dataSnapshot.getChildren().toString());
                    Log.d("ooooooooo", "Snapshot......." + snapshot.toString());
                    Model_Comments comment = snapshot.getValue(Model_Comments.class);
                    commentslist.add(comment);
                }
                adapter_all_comments.notifyDataSetChanged();

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

    }
}
