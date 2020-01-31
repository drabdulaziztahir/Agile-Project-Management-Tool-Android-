package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.OnBoard;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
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

        final PaperOnboardingFragment onBoardingFragment = PaperOnboardingFragment.newInstance(getDataForOnboarding());

        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.add(R.id.fragment_container, onBoardingFragment);
        fragmentTransaction.commit();

        onBoardingFragment.setOnRightOutListener(new PaperOnboardingOnRightOutListener() {
            @Override
            public void onRightOut() {
                Intent intent = new Intent(getApplicationContext(), Activity_SignUp.class);

                startActivity(intent);
            }
        });
    }

    private ArrayList<PaperOnboardingPage> getDataForOnboarding() {
        // prepare data


        PaperOnboardingPage scr1 = new PaperOnboardingPage("Company", "Create your own company & Add your projects to it. ",
                Color.parseColor("#678FB4"), R.drawable.company_pic, R.drawable.key);
        PaperOnboardingPage scr2 = new PaperOnboardingPage("Tasks Management", "Tasks of project can bee added and its Status is monitored thoroughly.",
                Color.parseColor("#65B0B4"), R.drawable.projects, R.drawable.key);
        PaperOnboardingPage scr3 = new PaperOnboardingPage("Assign Tasks to Developers", "You can assign tasks to any developer included in that project",
                Color.parseColor("#9B90BC"), R.drawable.task, R.drawable.key);

        PaperOnboardingPage scr4 = new PaperOnboardingPage("Sprint", "Add your Sprint and Customize it the way you want.",
                Color.parseColor("#9B90EA"), R.drawable.sprint, R.drawable.key);

        PaperOnboardingPage scr5 = new PaperOnboardingPage("Time Estimation", "You can monitor and Estimate remaining time of current Project",
                Color.parseColor("#7A8AF8"), R.drawable.person, R.drawable.key);

        ArrayList<PaperOnboardingPage> elements = new ArrayList<>();
        elements.add(scr1);
        elements.add(scr2);
        elements.add(scr3);
        elements.add(scr4);
        elements.add(scr5);
        return elements;
    }
}
