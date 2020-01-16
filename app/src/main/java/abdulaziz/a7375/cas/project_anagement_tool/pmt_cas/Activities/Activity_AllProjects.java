package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_Projects;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Project;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_AllProjects extends AppCompatActivity {

    RecyclerView recyclerView;
    List<Model_Project> projectsList = new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__all_projects);

        getSupportActionBar().hide();
        FloatingActionButton fabAddProject = findViewById(R.id.fab_add_project);
        fabAddProject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialog dialog = new Dialog(Activity_AllProjects.this);
                dialog.setContentView(R.layout.dialog_add_project);
                final EditText etProjectName = dialog.findViewById(R.id.et_project_name);
                final EditText etProjectDescription = dialog.findViewById(R.id.et_project_description);
                Button btnCreateProject = dialog.findViewById(R.id.btn_create_project);
                btnCreateProject.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String name = etProjectName.getText().toString();
                        String description = etProjectDescription.getText().toString();

                        if (!name.isEmpty()){
                            if (!description.isEmpty()){
                                createProject(name, description);
                            }
                        }
                    }
                });
            }
        });

//        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
//                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        //recyclerView.setLayoutManager(new GridLayoutManager(Activity_AllProjects.this,2));
        setStatusBarGradiant(this);

        projectsList = generateData();
        recyclerView = findViewById(R.id.rvProjects);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(Activity_AllProjects.this, LinearLayoutManager.VERTICAL, false));
        recyclerView.setAdapter(new Adapter_All_Projects(projectsList));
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
    public void createProject(String name, String description){
        Toast.makeText(this, "Project Created..", Toast.LENGTH_SHORT).show();
        projectsList.add(new Model_Project(getResources().getDrawable(R.drawable.ic_android_black_24dp), name,description,"One day left"));
    }
}
