package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.annotation.SuppressLint;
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
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Objects;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Notifications;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FirebaseMessaging.PushNotification;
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
    private static final String DEBUG_TAG = "debugtaggg";
    Toolbar toolbar;
    BottomNavigationView bottomNavigationView;
    FrameLayout frameLayout;
    FragmentManager fragmentManager;
    FragmentTransaction fragmentTransaction;
    FirebaseAuth mAuth;
    View viewMain;

    //from intent
    public static String projectKey;
    public static String projectName;

    //getting from shared preference
    public static boolean isCurrentUserAdmin, isCurrentUserSubAdmin;
    public static String currentCompanyKey;
    public static String currentUserId;
    public static String companyName;
    public static String companyKey;
    public static String cureentUserName;

    //for notifications
    public static FrameLayout redCircleNotification;
    public static TextView countTextViewNotification;
    public static long alertCountNotification = 0;


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Fragment_Developer_Profile.REQUEST_CODE_PICK_DEVELOPER_IMAGE && resultCode == RESULT_OK) {
            Fragment_Developer_Profile.setDeveloperImage(data);
        }
    }


    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mAuth = FirebaseAuth.getInstance();

///////////////////////////////////////////////////////////////////////////?????????????check status of project???????//////////////////////////////////


        Intent intent = getIntent();

        projectKey = intent.getStringExtra("projectKey");
        companyName = intent.getStringExtra("CompanyName");
        companyKey = intent.getStringExtra("CompanyKey");
        projectName = intent.getStringExtra("projectName");
        getSupportActionBar().setTitle(projectName);

        //isCurrentUserAdmin = Activity_All_Companies.isCurrentUserAdmin;

        SharedPreferences preferences = this.getSharedPreferences(getString(R.string.Shared_Preferences), MODE_PRIVATE);
        currentUserId = preferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_User), "");
        isCurrentUserAdmin = preferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), false);
        isCurrentUserSubAdmin = preferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Sub_Admin), false);
        currentCompanyKey = preferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_Company_ID), "");
        cureentUserName = preferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_UserName), "");

        if (currentUserId == null) {
            try {
                currentUserId = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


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
                        fragmentTransaction = fragmentManager.beginTransaction();
                        Fragment_BackLogs fragment_backLogs = new Fragment_BackLogs();
                        fragmentTransaction.replace(R.id.developer_profile_container, fragment_backLogs, "Tasks");
                        fragmentTransaction.commit();

                        break;
                    case R.id.item_sprint:
                        //bottomNavigationView.setSelectedItemId(R.id.item_sprint);
                        fragmentTransaction = fragmentManager.beginTransaction();
                        Fragment_Sprint fragment_sprint = new Fragment_Sprint();
                        fragmentTransaction.replace(R.id.developer_profile_container, fragment_sprint, "Sprint");
                        fragmentTransaction.commit();

                        break;
                    case R.id.item_developers:
                        //bottomNavigationView.setSelectedItemId(R.id.item_developers);
                        fragmentTransaction = fragmentManager.beginTransaction();
                        Fragment_Developers fragment_developers = new Fragment_Developers();
                        fragmentTransaction.replace(R.id.developer_profile_container, fragment_developers, "Developers");
                        fragmentTransaction.commit();
                        break;

                    case R.id.item_project:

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
        alertCountNotification = 0;
        updateAlertIcon(isCurrentUserAdmin);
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
                    //goto projects notifications and listen to them for project
                    Intent intent = new Intent(MainActivity.this, Activity_Notifications_For_Developers_and_Projects.class);
                    intent.putExtra("isForProjects", true);
                    startActivity(intent);

                } else {


                    //listen to notifications for developer
                    Intent intent = new Intent(MainActivity.this, Activity_Notifications_For_Developers_and_Projects.class);
                    intent.putExtra("isForProjects", false);
                    startActivity(intent);


                }

            }
        });
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        switch (item.getItemId()) {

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

    private void updateAlertIcon(boolean isCurrentUserAdmin) {

        // if alert count extends into two digits, just show the red circle

        DatabaseReference notiCountRef;
        if (isCurrentUserAdmin) {
            Log.d("countttt", "admin notificaion");
            notiCountRef = FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Notifications").child("Company").child(currentCompanyKey).child("projectsNotifications").child(projectKey);
        } else {
            Log.d("countttt", "dev notificaion");
            notiCountRef = FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Notifications").child("Users").child("Developers").child(currentUserId);
        }

        notiCountRef.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {
                alertCountNotification++;
                Log.d("countttt", alertCountNotification + " :::");
                if (alertCountNotification > 0) {
                    countTextViewNotification.setText(alertCountNotification + "");
                } else {
                    countTextViewNotification.setText("");
                }
                redCircleNotification.setVisibility((alertCountNotification > 0) ? VISIBLE : GONE);

            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {

            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {

            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
    }


    //////////////////////////////////////////////////// sending notifications to  sub admin//////////////////////////////////////////
/////////////////////////////////////////////////////////////sending notification to admin//////////////////////////////////////
    public static void InitSendNotificationToCompanyProject(final String sprintHeading, final boolean isSprintStarted) {

        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Company").child(currentCompanyKey).child("CompanyDetails").child("adminId").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String titlee;
                    String bodyy;
                    if (isSprintStarted) {
                        titlee = "SPRINT STARTED";
                        bodyy = "sprint " + sprintHeading + "has started of project " + projectName + " in company " + companyName;
                    } else {
                        titlee = "SPRINT COMPLETED";
                        bodyy = "sprint " + sprintHeading + "has completed of project " + projectName + " in company " + companyName;
                    }
                    sendNotificationToCompanyProject(titlee, bodyy, dataSnapshot.getValue(String.class));


                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


    }

    private static void sendNotificationToCompanyProject(final String titlee, final String bodyy, final String adminKey) {

        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Users").child("Admins").child(adminKey).child("deviceTokenId").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull final DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Log.d("Adminnotificatoin", dataSnapshot.getValue(String.class) + " :::::::::::::::admin devicekey");

                    //create notifcation node of subadmin then send notification
                    DatabaseReference companyRef = FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Notifications").child("Company").child(companyKey).child("projectsNotifications").child(projectKey);
                    String notificationPushId = companyRef.push().getKey();

                    Model_Notifications model_notifications = new Model_Notifications();
                    model_notifications.setTitle(titlee);
                    model_notifications.setBody(bodyy);
                    model_notifications.setNotificationKey(notificationPushId);
                    model_notifications.setFlag("default");

                    companyRef.child(notificationPushId).setValue(model_notifications).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {

                                PushNotification.sendPushNotificationByandTo(titlee, bodyy, dataSnapshot.getValue(String.class));
                                Log.d("Adminnotificatoin", "sending noti success");

                            } else {
                                Log.d("Adminnotificatoin", "sending noti to sub admin failed");
                            }
                        }
                    });


                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


    }


    //////////////////////////////////////////////////////////////////////
    public static void InitSendNotificationsToSubAdmins(final String activeSprintHeading, final boolean isSprintStarted) {


        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Company").child(currentCompanyKey).child("SubAdmins").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (dataSnapshot.exists()) {

                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        if (Objects.equals(snapshot.getValue(String.class), "Added")) {

                            String titlee;
                            String bodyy;

                            if (isSprintStarted) {
                                titlee = "SPRINT STARTED";
                                bodyy = "sprint " + activeSprintHeading + " has started of project " + projectName + " in company " + companyName;
                            } else {
                                titlee = "SPRINT COMPLETED";
                                bodyy = "sprint " + activeSprintHeading + " has completed of project " + projectName + " in company " + companyName;
                            }

                            sendNotificationToSubAdmins(titlee, bodyy, snapshot.getKey());
                        }


                    }

                }


            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

    }

    private static void sendNotificationToSubAdmins(final String titlee, final String bodyy, final String subAdminKey) {

        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Users").child("SubAdmins").child(subAdminKey).child("deviceTokenId").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull final DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Log.d("subadminnotification", dataSnapshot.getValue(String.class) + " :::::::::::::::subadmin devicekey");

                    //create notifcation node of subadmin then send notification
                    DatabaseReference subAdminNotiRef = FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Notifications").child("Users").child("SubAdmins").child(subAdminKey);
                    String notificationPushId = subAdminNotiRef.push().getKey();

                    Model_Notifications model_notifications = new Model_Notifications();
                    model_notifications.setTitle(titlee);
                    model_notifications.setBody(bodyy);
                    model_notifications.setNotificationKey(notificationPushId);

                    subAdminNotiRef.child(notificationPushId).setValue(model_notifications).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {

                                PushNotification.sendPushNotificationByandTo(titlee, bodyy, dataSnapshot.getValue(String.class));
                                Log.d("subadminnotification", "sending noti success");

                            } else {
                                Log.d("subadminnotification", "sending noti to sub admin failed");
                            }
                        }
                    });


                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////sprint notifications///////////////////////////
    //sending notifications to developers for sprint
    public static void InitSendNotificationsToDevelopers(final String sprintHeading, final boolean isSprintStarted) {

        ///send notifications to all developers involved in the project
//get deviceTokenId
        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Projects").child(MainActivity.currentCompanyKey).child(MainActivity.projectKey).child("Developers").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                Log.d("kkkklllll", dataSnapshot + "   ::datasnapshot in init notitifacttions");
                String title;
                String body;

                if (dataSnapshot.hasChildren()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        String developerKey = snapshot.getKey();
                        Log.d("kkkklllll", developerKey + "   ::developer key");

                        if (isSprintStarted) {
                            title = "SPRINT STARTED";
                            body = "sprint " + sprintHeading + "has started of project " + projectName + " in company " + companyName;
                        } else {
                            title = "SPRINT COMPLETED";
                            body = "sprint " + sprintHeading + "has completed of project " + projectName + " in company " + companyName;
                        }
                        sendNotificationToDeveloper(title, body, developerKey);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

    }


    /////backlog assign notifications////////////
    public static void sendNotificationToDeveloper(final String titlee, final String bodyy, final String assignee_id) {

        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Users").child("Developers").child(assignee_id).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                String assigneName;
                final String assgineToken;

                if (dataSnapshot.hasChildren()) {
                    Log.d("sendnotiToAssigne", dataSnapshot + "");
                    assigneName = dataSnapshot.child("name").getValue(String.class);
                    assgineToken = dataSnapshot.child("deviceTokenId").getValue(String.class);

                    if (!assgineToken.isEmpty()) {

                        final String title = titlee;
                        final String body = " hi " + assigneName + ", " + bodyy;

                        //create notifications in notification nodes
                        DatabaseReference developerNotificationRef = FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Notifications").child("Users").child("Developers").child(assignee_id);
                        String notificationId = developerNotificationRef.push().getKey();

                        Model_Notifications model_notifications = new Model_Notifications();
                        model_notifications.setTitle(title);
                        model_notifications.setBody(body);
                        model_notifications.setNotificationKey(notificationId);
//                      Map<String, Object> map = new HashMap<String, Object>();
//                        map.put("title", title);
//                        map.put("body", body);
//                        map.put("flag", false);
//                        map.put("NotificationKey", notificationId);

                        assert notificationId != null;
                        developerNotificationRef.child(notificationId).setValue(model_notifications).addOnCompleteListener(new OnCompleteListener() {
                            @Override
                            public void onComplete(@NonNull Task task) {
                                if (task.isSuccessful()) {

                                    PushNotification.sendPushNotificationByandTo(title, body, assgineToken);


                                } else {

                                    Log.d("mytag", "failed to send notification in updating node of notifications");
                                }
                            }
                        });

                    }

                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

    }


}


