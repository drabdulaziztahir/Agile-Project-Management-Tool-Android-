package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import com.facebook.login.LoginManager;
import com.google.android.gms.auth.api.Auth;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Show_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Show_Companies extends AppCompatActivity {
    RecyclerView rvShowCompanies;
    Adapter_Show_Companies adapterRvCompanies;
    List<Model_Company> companyList;
    static String currentUserKey;
    static Boolean isCurrentUserAdmin;
    FloatingActionButton fabCreateNewCompany;
    public static final int CREATE_COMPANY_REQUEST = 1;
    public static final int ID_LOGOUT = 99;
    FirebaseAuth mAuth;

    ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__show__companies);

        getSupportActionBar().setTitle("All companies");

        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("please wait");
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.setCancelable(false);
        progressDialog.create();

        //Initializing...
        rvShowCompanies = findViewById(R.id.rv_show_companies);
        fabCreateNewCompany = findViewById(R.id.fabCreateNewCompnay);
        companyList = new ArrayList<>();
        mAuth = FirebaseAuth.getInstance();

        rvShowCompanies.setHasFixedSize(true);
        rvShowCompanies.setLayoutManager(new LinearLayoutManager(this));

        SharedPreferences preferences = Activity_Show_Companies.this.getSharedPreferences(getString(R.string.Shared_Preferences), Activity_Show_Companies.MODE_PRIVATE);
        isCurrentUserAdmin = preferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), false);
        currentUserKey = mAuth.getUid();


        if (!isCurrentUserAdmin) {
            fabCreateNewCompany.setEnabled(false);
        }
        //Setting adapter

        fabCreateNewCompany.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivityForResult(new Intent(Activity_Show_Companies.this, Activity_Create_Company.class), CREATE_COMPANY_REQUEST);
            }
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        //companyList = getAllCompanies();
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
            case 2:
                //cancel

                break;
            default:

                break;

        }
        return super.onContextItemSelected(item);
    }


    private void deleteCompany(final int adapterPositionItem) {

        final String companyKey = companyList.get(adapterPositionItem).getDomainUnique();
        if (!companyKey.equals("")) {
            progressDialog.show();
            //delete its projects then company then its images...while deleting projects projects images and projects will be deleted along
            //deleting projects


            MyFireBase.COMPANY_REFERENCE.child(companyKey).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                @Override
                public void onComplete(@NonNull Task<Void> task) {
                    if (task.isSuccessful()) {
                        progressDialog.dismiss();
                        companyList.remove(adapterPositionItem);
                        adapterRvCompanies.notifyDataSetChanged();
                        //
                        FirebaseStorage.getInstance().getReference("PMT_CAS").child("CompanyLogos").child(companyKey).delete();
                        MyFireBase.PROJECTS_REFERENCE.child(companyKey).removeValue();
                       FirebaseStorage.getInstance().getReference("PMT_CAS").child("ProjectImages").child(companyKey).child("/*").delete();

                    } else {
                        progressDialog.dismiss();
                        Toast.makeText(Activity_Show_Companies.this, "Deletion Failed", Toast.LENGTH_SHORT).show();
                    }
                }
            });


        }

    }


    public List<Model_Company> getFilteredCompanies() {
        companyList.clear();

        MyFireBase.COMPANY_REFERENCE.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Model_Company company = snapshot.child("CompanyDetails").getValue(Model_Company.class);

                    //isCurrentUserAdmin
                    if (isCurrentUserAdmin) {
                        //Matching Admins....
                        Log.d("aaaaaaaaaaaaaaaShoW", "isCurrentUserAdmin" + isCurrentUserAdmin);
                        String adminId = company.getAdminId();
                        if (!currentUserKey.isEmpty()) {

                            //Log.d("aaaaaaaaaaaaaaShoW", "isCurrentUserKey not null....yes");
                            Log.d("aaaaaaaaaaaaaaShoW", "isCurrentUserKey not null....CurrentUserKEy" + currentUserKey + "adminId" + adminId);
                            if (currentUserKey.equals(adminId)) {
                                Log.d("aaaaaaaaaaaaaShoW", "Company added" + company.getName());
                                companyList.add(company);
                            }
                        } else {
                            Toast.makeText(Activity_Show_Companies.this, "Current User Key not found", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        //Check developers....
                        Log.d("pppppppppp", "I'm a developer");
                        for (DataSnapshot snapshot1 : snapshot.child("Developers").getChildren()) {
                            Log.d("pppppppppp", "Snapshot" + snapshot1.toString());
                            String str = snapshot1.getKey();
                            if (currentUserKey.equals(str)) {
                                Log.d("pppppppppp", "Snapshot maching with devName" + snapshot1.toString());
                                if (snapshot1.child("Status").getValue().equals("Ok")) {

                                    companyList.add(company);
                                    if (adapterRvCompanies != null) {
                                        adapterRvCompanies.notifyDataSetChanged();
                                    }
                                }
                            }
                        }
                    }
                }
                adapterRvCompanies = new Adapter_Show_Companies(companyList);
                rvShowCompanies.setAdapter(adapterRvCompanies);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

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
                editor.apply();
                startActivity(new Intent(Activity_Show_Companies.this, Activity_SignIn.class));
                finish();
            }
        }
        return true;
    }
}