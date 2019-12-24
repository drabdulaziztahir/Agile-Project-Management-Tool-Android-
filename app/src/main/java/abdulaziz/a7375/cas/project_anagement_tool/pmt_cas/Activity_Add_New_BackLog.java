package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;

import de.hdodenhof.circleimageview.CircleImageView;

public class Activity_Add_New_BackLog extends AppCompatActivity  implements  Bottom_Sheet_Assignee.ItemClickListener{
    CircleImageView assignee;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__add__new__back_log);
    assignee = findViewById(R.id.assignee);

    assignee.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            showBottomSheet(v);
        }
    });

    }

    public void showBottomSheet(View view){
        Bottom_Sheet_Assignee assignee = new Bottom_Sheet_Assignee();
        assignee.show(getSupportFragmentManager(),"MyTag");
    }

    @Override
    public void onItemClick(String item) {

    }
}
