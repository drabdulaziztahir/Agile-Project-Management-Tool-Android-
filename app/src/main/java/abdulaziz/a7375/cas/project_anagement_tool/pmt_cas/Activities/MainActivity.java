package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.facebook.login.LoginManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment.Fragment_Admin_Profile;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment.Fragment_BackLogs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment.Fragment_Developers;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment.Fragment_Developer_Profile;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment.Fragment_Project;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment.Fragment_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

public class MainActivity extends AppCompatActivity {
    Toolbar toolbar;
    BottomNavigationView bottomNavigationView;
    FrameLayout frameLayout;
    FragmentManager fragmentManager;
    FragmentTransaction fragmentTransaction;
    FirebaseAuth mAuth;

    //from intent
    public static String projectKey;


    //getting from shared preference
    public static boolean isCurrentUserAdmin, isCurrentUserSubAdmin;
    public static String currentCompanyKey;
    public String currentUserId;
    public static String companyName;
    public static String companyKey;

    //for notifications
    private FrameLayout redCircleNotification;
    private TextView countTextViewNotification;
    private int alertCountNotification = 0;

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Fragment_Developer_Profile.REQUEST_CODE_PICK_DEVELOPER_IMAGE && resultCode == RESULT_OK) {
            Fragment_Developer_Profile.setDeveloperImage(data);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mAuth = FirebaseAuth.getInstance();

        Intent intent = getIntent();

        projectKey = intent.getStringExtra("projectKey");
        companyName = intent.getStringExtra("CompanyName");
        companyKey = intent.getStringExtra("CompanyKey");
        //isCurrentUserAdmin = Activity_All_Companies.isCurrentUserAdmin;

        SharedPreferences preferences = this.getSharedPreferences(getString(R.string.Shared_Preferences), MODE_PRIVATE);
        currentUserId = preferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_User), "");
        isCurrentUserAdmin = preferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), false);
        isCurrentUserSubAdmin = preferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Sub_Admin), false);
        currentCompanyKey = preferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_Company_ID), "");

        Toast.makeText(this, "Project Key" + projectKey + "\nIsAdmin " + isCurrentUserAdmin, Toast.LENGTH_LONG).show();


        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        fragmentManager = getSupportFragmentManager();
        fragmentTransaction = fragmentManager.beginTransaction();

        Fragment_BackLogs fragment_backLogs = new Fragment_BackLogs();
        fragmentTransaction.add(R.id.developer_profile_container, fragment_backLogs);
        fragmentTransaction.commit();

        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
                Log.d("aaaaaaaaaaaaa", "Selection" + menuItem.getItemId());

                switch (menuItem.getItemId()) {
                    case R.id.item_backlogs:
                        //bottomNavigationView.setSelectedItemId(R.id.item_backlogs);
                        Toast.makeText(MainActivity.this, "BackLogs", Toast.LENGTH_SHORT).show();
                        fragmentTransaction = fragmentManager.beginTransaction();
                        Fragment_BackLogs fragment_backLogs = new Fragment_BackLogs();
                        fragmentTransaction.replace(R.id.developer_profile_container, fragment_backLogs, "BackLogs");
                        fragmentTransaction.commit();

                        break;
                    case R.id.item_sprint:
                        //bottomNavigationView.setSelectedItemId(R.id.item_sprint);
                        Toast.makeText(MainActivity.this, "Sprint", Toast.LENGTH_SHORT).show();
                        fragmentTransaction = fragmentManager.beginTransaction();
                        Fragment_Sprint fragment_sprint = new Fragment_Sprint();
                        fragmentTransaction.replace(R.id.developer_profile_container, fragment_sprint, "Sprint");
                        fragmentTransaction.commit();

                        break;
                    case R.id.item_developers:
                        //bottomNavigationView.setSelectedItemId(R.id.item_developers);
                        Toast.makeText(MainActivity.this, "Developers", Toast.LENGTH_SHORT).show();
                        fragmentTransaction = fragmentManager.beginTransaction();
                        Fragment_Developers fragment_developers = new Fragment_Developers();
                        fragmentTransaction.replace(R.id.developer_profile_container, fragment_developers, "Developers");
                        fragmentTransaction.commit();
                        break;

                    case R.id.item_project:

                        Toast.makeText(MainActivity.this, "Project", Toast.LENGTH_SHORT).show();
                        fragmentTransaction = fragmentManager.beginTransaction();
                        Fragment_Project project = new Fragment_Project();
                        fragmentTransaction.replace(R.id.developer_profile_container, project, "Developers");
                        fragmentTransaction.commit();
                        break;

                    case R.id.item_account:

                        fragmentTransaction = fragmentManager.beginTransaction();
                        if (Activity_All_Companies.isCurrentUserAdmin) {
                            Fragment_Admin_Profile profile = new Fragment_Admin_Profile();
                            fragmentTransaction.replace(R.id.developer_profile_container, profile, "Profile_Fragment");
                        } else {
                            Fragment_Developer_Profile profile = new Fragment_Developer_Profile(Activity_All_Companies.currentUserKey);
                            fragmentTransaction.replace(R.id.developer_profile_container, profile, "Profile_Fragment");
                        }
                        fragmentTransaction.commit();
                        break;

                    default:
                        Toast.makeText(MainActivity.this, "None selected", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);


        return true;
    }


    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {

        final MenuItem alertMenuItem = menu.findItem(R.id.notificationsItemm);
        FrameLayout rootView = (FrameLayout) alertMenuItem.getActionView();
        redCircleNotification = (FrameLayout) rootView.findViewById(R.id.view_alert_red_circlee);
        countTextViewNotification = (TextView) rootView.findViewById(R.id.view_alert_count_textvieww);
        rootView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //   Toast.makeText(MainActivity.this, "clickedddd", Toast.LENGTH_SHORT).show();

                if ((isCurrentUserAdmin || isCurrentUserSubAdmin) && !currentCompanyKey.isEmpty()) {
                    alertCountNotification = (alertCountNotification + 1) % 11;
                    Intent intent = new Intent(MainActivity.this, Activity_Notifications_Admin_sub_Admin.class);
                    intent.putExtra("companyKey", currentCompanyKey);
                    intent.putExtra("CompanyName", MainActivity.companyName);
                    startActivity(intent);
                    updateAlertIcon();
                } else if (!isCurrentUserAdmin && !currentCompanyKey.isEmpty()) {

                    Toast.makeText(MainActivity.this, "You Are A Developer", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MainActivity.this, Activity_Notifications_For_Developers.class);


                }

            }
        });

        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        switch (item.getItemId()) {

            case R.id.item_tab_view:
                Toast.makeText(this, "Nothing", Toast.LENGTH_SHORT).show();
                break;

            case R.id.item_create_sprint:
                if (Activity_All_Companies.isCurrentUserAdmin) {
                    startActivity(new Intent(MainActivity.this, Activity_Create_Sprint1.class));
                } else {
                    Toast.makeText(this, "Developers are not allowed to create Sprint", Toast.LENGTH_SHORT).show();
                }

                break;

            case R.id.logOut:
                if (mAuth != null) {
                    mAuth.signOut();
                    LoginManager.getInstance().logOut();
                    SharedPreferences sharedPreferences = this.getSharedPreferences(getString(R.string.Shared_Preferences), Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putBoolean(getString(R.string.Shared_Preferences_Key_Initial_Setup_Complete), false);
                    editor.putBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), false);
                    editor.putBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Sub_Admin), false);
                    editor.putBoolean(getString(R.string.Shared_Preferences_Key_Is_Developer_Waiting), false);
                    editor.putString(getString(R.string.Shared_Preferences_Key_Developer_Waiting_CompanyId), null);
                    editor.putString(getString(R.string.Shared_Preferences_Key_Get_Current_UserName), null);
                    editor.apply();
                    Activity_All_Companies.isCurrentUserSubAdmin = false;
                    Activity_All_Companies.isCurrentUserAdmin = false;
                    Activity_All_Companies.currentUserKey = null;
                    startActivity(new Intent(MainActivity.this, Activity_SignIn.class));
                    finish();
                }

                break;

        }
        return true;
    }

    private void updateAlertIcon() {

        // if alert count extends into two digits, just show the red circle
        if (alertCountNotification > 0 && alertCountNotification <= 10) {
            countTextViewNotification.setText(String.valueOf(alertCountNotification));
        } else {
            countTextViewNotification.setText("");
        }
        redCircleNotification.setVisibility((alertCountNotification > 0) ? VISIBLE : GONE);
    }

}