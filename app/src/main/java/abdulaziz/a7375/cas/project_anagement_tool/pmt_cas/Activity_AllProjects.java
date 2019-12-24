package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;

import java.util.ArrayList;
import java.util.List;

public class Activity_AllProjects extends AppCompatActivity {

    RecyclerView recyclerView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__all_projects);
        recyclerView = findViewById(R.id.rvProjects);
        recyclerView.setLayoutManager(new GridLayoutManager(Activity_AllProjects.this,2));
        recyclerView.setAdapter(new Adapter_All_Projects(generateData()));
        recyclerView.setHasFixedSize(true);
        //rv_all_backLogs.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

    }
    public List<ModelClass> generateData(){
        List<ModelClass> list = new ArrayList<>();
        list.add(new ModelClass(getResources().getDrawable(R.drawable.ic_android_black_24dp), "Project 1"));

        list.add(new ModelClass(getResources().getDrawable(R.drawable.ic_android_black_24dp), "Project 2"));

        list.add(new ModelClass(getResources().getDrawable(R.drawable.ic_android_black_24dp), "Project 3"));

        list.add(new ModelClass(getResources().getDrawable(R.drawable.ic_android_black_24dp), "Project 4"));

        list.add(new ModelClass(getResources().getDrawable(R.drawable.ic_android_black_24dp), "Project 5"));

        list.add(new ModelClass(getResources().getDrawable(R.drawable.ic_android_black_24dp), "Project 6"));
        return list;
    }
}
