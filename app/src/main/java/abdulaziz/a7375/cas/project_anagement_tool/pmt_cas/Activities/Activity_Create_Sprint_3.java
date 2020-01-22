package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.Display;
import android.view.View;
import android.widget.Button;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_Developers;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Create_Sprint_3 extends AppCompatActivity {
    //Activity For Selecting Developers for Sprint.........

    Button btn_finish;
    RecyclerView rv_select_developers;
    List<Model_Developer> list;
    Adapter_All_Developers adapterAllDevelopers;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__create__sprint_3);

        btn_finish = findViewById(R.id.btn_next3);
        list = new ArrayList<>();
        btn_finish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                startActivity(new Intent(Activity_Create_Sprint_3.this, Activity_Create_Sprint_4.class));
            }
        });

        rv_select_developers = findViewById(R.id.rv_select_developers_for_sprint);
        rv_select_developers.setHasFixedSize(true);
        rv_select_developers.setLayoutManager(new LinearLayoutManager(this));
        adapterAllDevelopers = new Adapter_All_Developers(generateDevelopers(), new Adapter_All_Developers.DeveloperOnClick() {
            @Override
            public void developerOnClick(int position, String id) {
                // Go to activity that shows details of developer
                Intent intent = new Intent(Activity_Create_Sprint_3.this, Activity_Profile.class);
                intent.putExtra("DeveloperId",id);
                startActivity(intent);
            }
        });
        rv_select_developers.setAdapter(adapterAllDevelopers);
        rv_select_developers.addItemDecoration(new DividerItemDecoration(this,DividerItemDecoration.VERTICAL));
    }


    private List<Model_Developer> generateDevelopers() {

        MyFireBase.DEVELOPERS_REFERENCE.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot snapshot : dataSnapshot.getChildren()){
                    Model_Developer developer = snapshot.getValue(Model_Developer.class);
                    if (!developer.getUid().isEmpty()){
                        list.add(developer);
                    }
                }
                adapterAllDevelopers.notifyDataSetChanged();

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
        return list;

        //        List<Model_Developer> list = new ArrayList<>();
//        list.add(new Model_Developer("Ali", "HardWorking",  false));
//        list.add(new Model_Developer("Raza", "HardWorking",  false));
//        list.add(new Model_Developer("Noman", "HardWorking",  false));
//        list.add(new Model_Developer("Salman", "HardWorking",  false));
//        list.add(new Model_Developer("Masood",  "HardWorking",  false));
//        list.add(new Model_Developer("Daniyal", "HardWorking",  false));
//        list.add(new Model_Developer("Muddassir", "HardWorking",  false));
//        return list;
    }
}
