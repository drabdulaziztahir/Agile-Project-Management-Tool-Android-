package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;

import com.airbnb.lottie.LottieAnimationView;

public class Activity_Show_BackLog_detail extends AppCompatActivity {
    LottieAnimationView nothing_to_show;
    RecyclerView rv_attachment_list;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__show__back_log_detail);

        getSupportActionBar().setTitle("BackLog Detail");
        nothing_to_show = findViewById(R.id.lottie_nothing_to_show);
        nothing_to_show.setAnimation(R.raw.nothing_to_show);
        nothing_to_show.playAnimation();
        rv_attachment_list = findViewById(R.id.attachments_list_show_backLog_detail);

    }
}
