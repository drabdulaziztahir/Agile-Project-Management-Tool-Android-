package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.OnBoard;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import java.util.ArrayList;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_SignUp;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.listeners.PaperOnboardingOnRightOutListener;

public class FragmentsActivity extends AppCompatActivity {

    private FragmentManager fragmentManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragments_activity_layout);
        fragmentManager = getSupportFragmentManager();


        //getActionBar().hide();
        getSupportActionBar().hide();
        // setStatusBarGradiant(this);

        SharedPreferences.Editor editor = this.getSharedPreferences(getString(R.string.Shared_Preferences), MODE_PRIVATE).edit();
        editor.putBoolean(getString(R.string.Shared_Preferences_First_Time_Setup_Complete), true);
        editor.apply();

        final PaperOnboardingFragment onBoardingFragment = PaperOnboardingFragment.newInstance(getDataForOnboarding());

        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.add(R.id.fragment_container, onBoardingFragment);
        fragmentTransaction.commit();

        onBoardingFragment.setOnRightOutListener(new PaperOnboardingOnRightOutListener() {
            @Override
            public void onRightOut() {

                Intent intent = new Intent(getApplicationContext(), Activity_SignUp.class);
                startActivity(intent);
                finish();
            }
        });


    }

//
//    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
//    public static void setStatusBarGradiant(Activity activity) {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//            Window window = activity.getWindow();
//            // Drawable background = activity.getResources().getDrawable(R.drawable.all_projects_gradient);
//            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
//            window.setStatusBarColor(activity.getResources().getColor(android.R.color.transparent));
//            window.setNavigationBarColor(activity.getResources().getColor(android.R.color.transparent));
//            // window.setBackgroundDrawable(background);
//        }
//    }

    private ArrayList<ModelPaperOnboardingPage> getDataForOnboarding() {
        // prepare data


        ModelPaperOnboardingPage scr1 = new ModelPaperOnboardingPage("Company", "Create your own company & Add your projects to it. ",
                Color.parseColor("#678FB4"), R.drawable.companyy, R.drawable.key);
        ModelPaperOnboardingPage scr2 = new ModelPaperOnboardingPage("Tasks Management", "Tasks of project can bee added and its Status is monitored thoroughly.",
                Color.parseColor("#65B0B4"), R.drawable.taskk, R.drawable.key);
        ModelPaperOnboardingPage scr3 = new ModelPaperOnboardingPage("Assign Tasks to Developers", "You can assign tasks to any developer included in that project",
                Color.parseColor("#9B90BC"), R.drawable.task_assigned_to, R.drawable.key);

        ModelPaperOnboardingPage scr4 = new ModelPaperOnboardingPage("Sprints", "Add your Sprint and Customize it the way you want.",
                Color.parseColor("#9B90EA"), R.drawable.sprintnew_min, R.drawable.key);

        ModelPaperOnboardingPage scr5 = new ModelPaperOnboardingPage("Real Time Collaboration", "You can monitor and get real time updates of what going on in the company",
                Color.parseColor("#7A8AF8"), R.drawable.notification, R.drawable.key);

        ArrayList<ModelPaperOnboardingPage> elements = new ArrayList<>();
        elements.add(scr1);
        elements.add(scr2);
        elements.add(scr3);
        elements.add(scr4);
        elements.add(scr5);
        return elements;
    }
}
