package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Create_Company extends AppCompatActivity {
    Button btnCreateCompany;
    EditText etCompanyName;
    EditText etCompanyDescrip, etCompanyDomain;
    DatabaseReference companyReference;
    String userPrimaryKey, name, description, domain;
    List<String> reservedDomains;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__create__company);

        getSupportActionBar().setTitle("Create company");
        //Firebase Instane
        companyReference = MyFireBase.COMPANY_REFERENCE;

        userPrimaryKey = Activity_Show_Companies.currentUserKey;

        reservedDomains = new ArrayList<>();

        companyReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot iterator : dataSnapshot.getChildren()) {

                    String str = iterator.child("CompanyDetails").child("domainUnique").getValue(String.class);
                    reservedDomains.add(str);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        //Create company here...
        //And this USER is the admin of this company by default.
        etCompanyName = findViewById(R.id.etCompanyNameCreateComp);
        etCompanyDescrip = findViewById(R.id.etCompanyDescription);
        etCompanyDomain = findViewById(R.id.etUniqueDomain);

        etCompanyDomain.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!reservedDomains.isEmpty()) {
                    Log.d("aaaaaaaaaaaaaaaaaaa","Reserved domains"+reservedDomains.toString());
                    for (String str : reservedDomains) {
                        //if (str.equals(s.toString())) {
                          //  etCompanyDomain.setError("Domain Already Exists");
                        //}
                    }

                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        btnCreateCompany = findViewById(R.id.btnCreateCompany);
        btnCreateCompany.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                name = etCompanyName.getText().toString();
                description = etCompanyDescrip.getText().toString();
                domain = etCompanyDomain.getText().toString();

                final Model_Company company = new Model_Company(name, domain, description, userPrimaryKey);

                if (!name.isEmpty()) {

                    if (!description.isEmpty()) {

                        if (!reservedDomains.contains(domain)) {

                            Log.d("vvvvvvvvvvv", company.getAdminId());
                            companyReference.child(domain).child("CompanyDetails").setValue(company).addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {
                                    if (task.isSuccessful()) {
                                        Toast.makeText(Activity_Create_Company.this, "Company Created Successfully", Toast.LENGTH_SHORT).show();
//                                        Intent intent = new Intent(Activity_Create_Company.this, Activity_Show_Companies.class);
//                                        intent.putExtra("isUserNameInserted", true);
//                                        intent.putExtra("companyKey",domain);
//                                        intent.putExtra("isUserNameInserted",true);
//                                        startActivity(intent);
                                        Intent intent = new Intent();
                                        intent.putExtra("IS_COMPANY_CREATED",true);
                                        setResult(RESULT_OK,intent);
                                        //close this Activity...
                                        finish();

                                    } else {
                                        Toast.makeText(Activity_Create_Company.this, "Some Error Occured", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });

                        } else {//Domain Already Exists..
                            etCompanyDomain.setError("Domain Already Exists");
                            Toast.makeText(Activity_Create_Company.this, "Domain Must be Unique", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        //Description Empty..
                        etCompanyDescrip.setError("Empty Description");
                        Toast.makeText(Activity_Create_Company.this, "Empty Description", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    //Name Empty..
                    etCompanyName.setError("Empty Name");
                    Toast.makeText(Activity_Create_Company.this, "Empty Name", Toast.LENGTH_SHORT).show();

                }
            }//On CLick

        });//Create Company Click Listener..

    }//On Create

}