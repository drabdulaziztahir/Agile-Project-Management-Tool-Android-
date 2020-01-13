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
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.airbnb.lottie.LottieAnimationView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class Activity_Add_New_BackLog extends AppCompatActivity{

    LottieAnimationView nothing_to_show;
    RecyclerView rv_attachment_list, rv_Sub_Bl;
    Adapter_Sub_BackLogs adapter_sub_backLogs;
    List<Model_sub_back_logs> model_sub_back_logsList;
    Button btnSubBackLogs;
    String name, description, status;
    TextView tvName, tvDescription, tvStatus;
    ImageView ivAssigne;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__show__back_log_detail);
        initViews();

        //Getting Intent
        Intent intent = getIntent();
        name = intent.getStringExtra("name");
        description = intent.getStringExtra("description");
        status = intent.getStringExtra("status");

        getSupportActionBar().setTitle("BackLog Detail");
//        tvName.setText(name);
//        tvDescription.setText(description);
//        tvStatus.setText(status);

        nothing_to_show.setAnimation(R.raw.nothing_to_show);
        nothing_to_show.playAnimation();
        btnSubBackLogs = findViewById(R.id.btnSubAct_act_show_bl_details);
        //  sub backLogs RecyclerView setup
        btnSubBackLogs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Activity_Add_New_BackLog.this, Activity_Sub_BackLogs.class));
            }
        });


        model_sub_back_logsList = new ArrayList<>();
        rv_Sub_Bl.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        adapter_sub_backLogs = new Adapter_Sub_BackLogs(this, generateDate());
        rv_Sub_Bl.setAdapter(adapter_sub_backLogs);
        adapter_sub_backLogs.notifyDataSetChanged();
        rv_Sub_Bl.setHasFixedSize(true);
    }

    private void initViews() {
        //Finding Objects
        tvName = findViewById(R.id.backlog_name);
        tvDescription = findViewById(R.id.backlog_description_show_bl_details);
        tvStatus = findViewById(R.id.tv_bl_status_act_show_details);
        ivAssigne = findViewById(R.id.iv_act_show_bl_details);
        nothing_to_show = findViewById(R.id.lottie_nothing_to_show);
        rv_attachment_list = findViewById(R.id.attachments_list_show_backLog_detail);
        rv_Sub_Bl = findViewById(R.id.rv_subtasks_act_show_bl_details);
    }

    private List<Model_sub_back_logs> generateDate() {
        model_sub_back_logsList.add(new Model_sub_back_logs(1, "ttile", "desc", "start"));
        model_sub_back_logsList.add(new Model_sub_back_logs(1, "ttile", "desc", "start"));
        model_sub_back_logsList.add(new Model_sub_back_logs(1, "ttile", "desc", "start"));
        model_sub_back_logsList.add(new Model_sub_back_logs(1, "ttile", "desc", "start"));

        return model_sub_back_logsList;
    }
}
