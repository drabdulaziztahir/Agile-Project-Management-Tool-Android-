package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Show_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Show_Companies extends AppCompatActivity {
    RecyclerView rvShowCompanies;
    Adapter_Show_Companies adapterRvCompanies;
    List<Model_Company> companyList, filteredList;
    String currentUserKey;
    Boolean isCurrentUserAdmin;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__show__companies);

        companyList = new ArrayList<>();
        rvShowCompanies = findViewById(R.id.rv_show_companies);
        rvShowCompanies.setHasFixedSize(true);
        rvShowCompanies.setLayoutManager(new LinearLayoutManager(this));

        SharedPreferences preferences = this.getPreferences(Activity_Show_Companies.MODE_PRIVATE);
        isCurrentUserAdmin = preferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin),false);
        currentUserKey = preferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_User),null);

        //companyList = getAllCompanies();

        getFilteredCompanies();

        //Setting adapter




    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {


        switch (item.getItemId()) {

            case 0:
                //Delete..
                break;

            case 1:
                //update

                break;
            case 2:
                //cancel

                break;
            default:

                break;

        }
        return super.onContextItemSelected(item);
    }

    public List<Model_Company> getFilteredCompanies(){
        MyFireBase.COMPANY_REFERENCE.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                for (DataSnapshot snapshot : dataSnapshot.getChildren()){
                    Model_Company company = snapshot.getValue(Model_Company.class);
                    //isCurrentUserAdmin
                    if (isCurrentUserAdmin){
                        //Matching Admins....
                        String adminId = company.getAdminId();
                        if (currentUserKey!=null){

                            if (currentUserKey.equals(adminId)){
                                companyList.add(company);
                                Toast.makeText(Activity_Show_Companies.this, "Company Added", Toast.LENGTH_SHORT).show();
                            }
                        }else{
                            Toast.makeText(Activity_Show_Companies.this, "Current User Key not found", Toast.LENGTH_SHORT).show();
                        }
                    }else{
                        //Check developers....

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
}
