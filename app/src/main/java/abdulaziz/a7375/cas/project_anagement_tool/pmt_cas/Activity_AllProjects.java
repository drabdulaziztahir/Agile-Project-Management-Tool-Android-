package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.TargetApi;
import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

public class Activity_AllProjects extends AppCompatActivity {



    RecyclerView recyclerView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__all_projects);

//        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
//                WindowManager.LayoutParams.FLAG_FULLSCREEN);
//
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        //recyclerView.setLayoutManager(new GridLayoutManager(Activity_AllProjects.this,2));
        setStatusBarGradiant(this);
        recyclerView = findViewById(R.id.rvProjects);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(Activity_AllProjects.this, LinearLayoutManager.VERTICAL, false));
        recyclerView.setAdapter(new Adapter_All_Projects(generateData()));

    }
    public List<Model_Project> generateData(){
        List<Model_Project> list = new ArrayList<>();
        list.add(new Model_Project(getResources().getDrawable(R.drawable.ic_android_black_24dp), "Project 1","Description is here","One day left"));

        list.add(new Model_Project(getResources().getDrawable(R.drawable.ic_android_black_24dp), "Project 2","Description is here","One day left"));

        list.add(new Model_Project(getResources().getDrawable(R.drawable.ic_android_black_24dp), "Project 3","Description is here","One day left"));

        list.add(new Model_Project(getResources().getDrawable(R.drawable.ic_android_black_24dp), "Project 4","Description is here","One day left"));

        list.add(new Model_Project(getResources().getDrawable(R.drawable.ic_android_black_24dp), "Project 5","Description is here","One day left"));

        list.add(new Model_Project(getResources().getDrawable(R.drawable.ic_android_black_24dp), "Project 6","Description is here","One day left"));
        return list;
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    public static void setStatusBarGradiant(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = activity.getWindow();
            Drawable background = activity.getResources().getDrawable(R.drawable.all_projects_gradient);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(activity.getResources().getColor(android.R.color.transparent));
            window.setNavigationBarColor(activity.getResources().getColor(android.R.color.transparent));
            window.setBackgroundDrawable(background);
        }
    }
}
