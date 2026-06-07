package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.login.LoginManager;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Show_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_All_Companies extends AppCompatActivity {
    RecyclerView rvShowCompanies;
    Adapter_Show_Companies adapterRvCompanies;
    List<Model_Company> companyList;
    public static String currentUserKey;
    public static Boolean isCurrentUserAdmin, isCurrentUserSubAdmin;
    FloatingActionButton fabCreateNewCompany;
    public static final int CREATE_COMPANY_REQUEST = 1;
    public static final int ID_LOGOUT = 99;
    FirebaseAuth mAuth;
    ProgressDialog progressDialog;
    ProgressBar pgbShowAllCompany;
    DatabaseReference mRef;
    ValueEventListener valueEventListener;
    ImageView imageViewBackGround;
    TextView tv_no_company_to_show;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__show__companies);

        mRef = FirebaseDatabase.getInstance().getReference("PMT_CAS");

        getSupportActionBar().setTitle("Companies");
        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("please wait");
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.setCancelable(false);
        progressDialog.create();

        //Initializing...

        imageViewBackGround = findViewById(R.id.imageView6);
        imageViewBackGround.setVisibility(View.GONE);
        tv_no_company_to_show = findViewById(R.id.tv_no_company_to_show);
        rvShowCompanies = findViewById(R.id.rv_show_companies);
        fabCreateNewCompany = findViewById(R.id.fabCreateNewCompnay);
        pgbShowAllCompany = findViewById(R.id.pgbShowAllCompany);
        companyList = new ArrayList<>();
        mAuth = FirebaseAuth.getInstance();
        rvShowCompanies.setHasFixedSize(true);
        rvShowCompanies.setLayoutManager(new LinearLayoutManager(this));

        SharedPreferences preferences = this.getSharedPreferences(getString(R.string.Shared_Preferences), Activity_All_Companies.MODE_PRIVATE);
        isCurrentUserAdmin = preferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), false);
        isCurrentUserSubAdmin = preferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Sub_Admin), false);
        currentUserKey = preferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_User), null);

        if (currentUserKey == null) {
            Intent intent = getIntent();
            currentUserKey = intent.getStringExtra("CurrentUserKey");
            isCurrentUserSubAdmin = intent.getBooleanExtra("IsCurrentUserSubAdmin", false);
        }


        Log.d("mytaggg", currentUserKey + " ::::from shared ref");
        Log.d("mytaggg", FirebaseAuth.getInstance().getUid() + ":::::by auth");
        //currentUserKey = FirebaseAuth.getInstance().getUid();


        Log.d("ggggggggggggg", "Getting Current user..if it is admin" + isCurrentUserAdmin + "Is current user SubAdmin.." + isCurrentUserSubAdmin);
        if (isCurrentUserAdmin) {
            fabCreateNewCompany.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivityForResult(new Intent(Activity_All_Companies.this, Activity_Create_Company.class), CREATE_COMPANY_REQUEST);
                }
            });
        } else if (isCurrentUserSubAdmin) {
            fabCreateNewCompany.hide();
        } else {
            fabCreateNewCompany.hide();
        }
        //Setting adapter


        getFilteredCompanies();
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {

        switch (item.getItemId()) {

            case 0:
                //Delete.. its projects and images too
                deleteCompany(item.getGroupId());

                break;

            case 1:
                //update its projects and images too

                break;
            case 3:
                //cancel

                break;
            default:

                break;

        }
        return super.onContextItemSelected(item);
    }


    private void deleteCompany(final int adapterPositionItem) {

        final String companyKey = companyList.get(adapterPositionItem).getDomainUnique();
        AlertDialog.Builder builder = new AlertDialog.Builder(this, 0);
        builder.setMessage(R.string.AlertDialog_Detete_Company_Title)
                .setPositiveButton(R.string.Delete, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        //check if company has projects ,, if yes first show dialoge that delete projects first
                        //delete company
                        mRef.child("Projects").addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull final DataSnapshot dataSnapshot) {
                                if (dataSnapshot.hasChild(companyKey)) {
                                    Toast.makeText(Activity_All_Companies.this, "To delete company delete its Projects first", Toast.LENGTH_LONG).show();
                                } else {
                                    //no projects related delete company
                                    if (!companyKey.equals("")) {
                                        progressDialog.show();
                                        //delete its projects then company then its images...while deleting projects projects images and projects will be deleted along
                                        //deleting projects
                                        MyFireBase.COMPANY_REFERENCE.child(companyKey).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> task) {
                                                if (task.isSuccessful()) {
//
//                                                    FirebaseStorage.getInstance().getReference("PMT_CAS").child("CompanyLogos").child(companyKey).delete().addOnCompleteListener(new OnCompleteListener<Void>() {
//                                                        @Override
//                                                        public void onComplete(@NonNull Task<Void> task) {
//                                                            if (task.isSuccessful()) {
//                                                                progressDialog.dismiss();
//                                                                companyList.remove(adapterPositionItem);
//                                                                adapterRvCompanies.notifyDataSetChanged();
//                                                            } else {
//
//                                                                progressDialog.dismiss();
//                                                                Toast.makeText(Activity_All_Companies.this, "Company Logo " + task.getException().getLocalizedMessage(), Toast.LENGTH_LONG).show();
//                                                            }
//                                                        }
//                                                    });

                                                    FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Notifications").child("Company").child(companyKey).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                                                        @Override
                                                        public void onComplete(@NonNull Task<Void> task) {
                                                            progressDialog.dismiss();
                                                            Toast.makeText(Activity_All_Companies.this, "Notifications of company deleted too", Toast.LENGTH_SHORT).show();
                                                        }
                                                    });


                                                } else {
                                                    progressDialog.dismiss();
                                                    Toast.makeText(Activity_All_Companies.this, "Deletion of Company Failed", Toast.LENGTH_SHORT).show();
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
                })
                .setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {

                    }
                });
        builder.show();

    }

    public List<Model_Company> getFilteredCompanies() {

        valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                companyList.clear();
                pgbShowAllCompany.setVisibility(View.GONE);
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Model_Company company = snapshot.child("CompanyDetails").getValue(Model_Company.class);

                    //isCurrentUserAdmin
                    if (isCurrentUserAdmin) {
                        //Matching Admins....
                        Log.d("aaaaaaaaaaaaaaaShoW", "isCurrentUserAdmin " + isCurrentUserAdmin);
                        String adminId = company.getAdminId();
                        if (!currentUserKey.isEmpty()) {

                            //Log.d("aaaaaaaaaaaaaaShoW", "isCurrentUserKey not null....yes");
                            Log.d("aaaaaaaaaaaaaaShoW", "isCurrentUserKey not null....CurrentUserKEy" + currentUserKey + "adminId" + adminId);
                            if (currentUserKey.equals(adminId)) {
                                Log.d("aaaaaaaaaaaaaShoW", "Company added" + company.getName());
                                if (!companyList.contains(company)) {
                                    companyList.add(company);

                                }
                            }
                        } else {
                            Toast.makeText(Activity_All_Companies.this, "Current User Key not found", Toast.LENGTH_SHORT).show();
                        }
                    } else if (isCurrentUserSubAdmin) {
                        //Checking for sub admins..
                        for (DataSnapshot snapshot1 : snapshot.child("SubAdmins").getChildren()) {
                            if (snapshot.hasChildren()) {
                                String str = snapshot1.getKey();
                                if (currentUserKey.equals(str)) {
                                    if (snapshot1.getValue().equals("Added")) {

                                        companyList.add(company);
                                        if (adapterRvCompanies != null) {
                                            adapterRvCompanies.notifyDataSetChanged();
                                        }
                                    }
                                }
                            }

                        }
                    } else {
                        //Check developers....
                        Log.d("pppppppppp", "I'm a developer");
                        if (snapshot.hasChild("Developers")) {//  solution for the error of null object ref

                            for (DataSnapshot snapshot1 : snapshot.child("Developers").getChildren()) {
                                if (snapshot.hasChildren()) {
                                    Log.d("pppppp", "snapsht children " + snapshot1);
                                    Log.d("pppppppppp", "Snapshot:::" + snapshot1.toString());
                                    String str = snapshot1.getKey();
                                    if (currentUserKey.equals(str)) {    //error here
                                        Log.d("pppppppppp", "Snapshot maching with devName" + snapshot1.toString());
                                        if (snapshot1.getValue().equals("Added")) {

                                            companyList.add(company);
                                            if (adapterRvCompanies != null) {
                                                adapterRvCompanies.notifyDataSetChanged();
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (companyList.size() == 0) {

                    if (isCurrentUserAdmin) {
                        rvShowCompanies.setVisibility(View.GONE);
                        imageViewBackGround.setVisibility(View.VISIBLE);
                        tv_no_company_to_show.setVisibility(View.VISIBLE);
                        tv_no_company_to_show.setText("No company Found.\n Create a new One.");

                    } else {

                        //Toast.makeText(Activity_All_Companies.this, "You are not selected for any Company.", Toast.LENGTH_SHORT).show();
                        tv_no_company_to_show.setVisibility(View.VISIBLE);
                        rvShowCompanies.setVisibility(View.GONE);
                        imageViewBackGround.setVisibility(View.VISIBLE);
                    }
                } else {

                    rvShowCompanies.setVisibility(View.VISIBLE);
                    imageViewBackGround.setVisibility(View.GONE);
                }

                adapterRvCompanies = new Adapter_Show_Companies(companyList);
                rvShowCompanies.setAdapter(adapterRvCompanies);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        };

        MyFireBase.COMPANY_REFERENCE.addValueEventListener(valueEventListener);

        return companyList;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CREATE_COMPANY_REQUEST && resultCode == RESULT_OK) {
            //data.getStringExtra("")
            Toast.makeText(this, "Company Created", Toast.LENGTH_SHORT).show();
            //rvShowCompanies.notifyAll();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, ID_LOGOUT, 0, "Log Out");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        if (item.getItemId() == ID_LOGOUT) {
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
                isCurrentUserSubAdmin = false;
                isCurrentUserAdmin = false;
                currentUserKey = null;

                startActivity(new Intent(Activity_All_Companies.this, Activity_SignIn.class));
                finish();
            }
        }
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        MyFireBase.COMPANY_REFERENCE.removeEventListener(valueEventListener);
    }

    public void goTOTestNotificatoin(View view) {
        Intent intent = new Intent(Activity_All_Companies.this, TestToSendPushNotificaton.class);
        startActivity(intent);


    }
}