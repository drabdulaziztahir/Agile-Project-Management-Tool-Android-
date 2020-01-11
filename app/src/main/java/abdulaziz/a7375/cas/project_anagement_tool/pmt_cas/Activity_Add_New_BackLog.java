package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class Activity_Add_New_BackLog extends AppCompatActivity implements Bottom_Sheet_Assignee.ItemClickListener, Bottom_Sheet_Attachment.ItemAttachmentClickListener {
    Button add_attachment, btnCreate, btnSubTasks;
    RecyclerView recyclerView;
    Adapter_Add_Attachments adapter_attachments;
    List<Bitmap> bitmapList;
//    EditText etComment;
  //  Toolbar toolbarrr;
    ConstraintLayout cl_comment_container;
    EditText etCommentInitial,etDescription,etBackLogTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__add__new__back_log);

         add_attachment = findViewById(R.id.btn_add_attachment);
//        etComment = findViewById(R.id.etComments);
//        btnPost = findViewById(R.id.btnPostComment);
        cl_comment_container = findViewById(R.id.cl_comment_container);
     //   cl_comment_container.setVisibility(View.GONE);
        btnSubTasks = findViewById(R.id.btn_sub_task_Add_new_Bl_);

        etCommentInitial = findViewById(R.id.etCommenInitial_act_add_new_Bl);
   etDescription=findViewById(R.id.etBackLogDescription);
etBackLogTitle=findViewById(R.id.etBackLogTitle);
btnCreate=findViewById(R.id.btnCreateBl_act_add_new_bl);
        btnCreate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //get object

                String title,description,initialComment;
                title=etCommentInitial.getText().toString();
                description=etDescription.getText().toString();
                initialComment=etBackLogTitle.getText().toString();





                //add  to firebase


            }
        });



        getSupportActionBar().setTitle("Add New BackLog");
        //toolbar = findViewById(R.id.toolbar);
        //setSupportActionBar(toolbar);

        bitmapList = new ArrayList<>();
        recyclerView = findViewById(R.id.attachments_list);
        recyclerView.setHasFixedSize(true);
        adapter_attachments = new Adapter_Add_Attachments(bitmapList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        recyclerView.setAdapter(adapter_attachments);


        btnSubTasks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Activity_Add_New_BackLog.this, Activity_Sub_BackLogs.class));
            }
        });

//        assignee.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Bottom_Sheet_Assignee assignee = new Bottom_Sheet_Assignee();
//                assignee.show(getSupportFragmentManager(), "Bottom_Assignee_Sheet");
//            }
//        });

        add_attachment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Bottom_Sheet_Attachment attachment = new Bottom_Sheet_Attachment();
                attachment.show(getSupportFragmentManager(), "Attachment_Bottom_Sheet");
            }
        });

//        btnPost.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                if (!etComment.getText().toString().isEmpty()) {
//                    cl_comment_container.setVisibility(View.VISIBLE);
//                    tvComment.setText(etComment.getText().toString());
//                }
//            }
//        });
    }

    @Override
    public void onItemClick(String item) {
        Toast.makeText(this, "Item " + item + "", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onAttachmentItemClick(String item) {
        Toast.makeText(this, "Item " + item + "", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Toast.makeText(this, "On Activity Result" + "req code" + requestCode + "response code" + resultCode, Toast.LENGTH_SHORT).show();

        if (resultCode == RESULT_OK) {
            final Button btnUpload, btnReselect;
            Dialog dialog = new Dialog(Activity_Add_New_BackLog.this);
            dialog.setContentView(R.layout.dialog_pick_image);
            btnUpload = dialog.findViewById(R.id.btn_dialog_upload);
            btnReselect = dialog.findViewById(R.id.btn_dialog_reselect);
            btnUpload.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                }
            });
            btnReselect.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                }
            });
            dialog.show();

            if (requestCode == Bottom_Sheet_Attachment.REQUEST_CODE_GALLERY) {
                Uri uri = data.getData();
                Bitmap bitmap = null;
                try {
                    bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
                    bitmapList.add(bitmap);
                    Log.d("aaaaaaaaaaa", "bitmap" + bitmap.toString());
                    recyclerView.setVisibility(View.VISIBLE);
                    recyclerView.setAdapter(new Adapter_Add_Attachments(bitmapList));
                    //recyclerView.notifyAll();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            if (requestCode == Bottom_Sheet_Attachment.REQUEST_CODE_CAMERA) {
                //   Log.d("aaaaaaaaaaa", "bitmap" + bitmap.toString());
                Bundle extra = data.getExtras();
                Bitmap img = (Bitmap) extra.get("data");
                bitmapList.add(img);
                recyclerView.setVisibility(View.VISIBLE);
                recyclerView.setAdapter(new Adapter_Add_Attachments(bitmapList));
                //recyclerView.notifyAll();
            }

            if (requestCode == Bottom_Sheet_Attachment.REQUEST_CODE_PICK_FILE) {
                Log.d("aaaaaaaaaaa", "bitmap" + data.getData().toString());
            }
        }
    }
}