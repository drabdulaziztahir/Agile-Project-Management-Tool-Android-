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
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Create_Company extends AppCompatActivity {
    Button btnCreateCompany;
    EditText etCompanyName;
    EditText etCompanyDescrip, etCompanyDomain;
    DatabaseReference companyRef;
    String userPrimaryKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__create__company);
        final String name, description, domain;
        //Firebase Instane
        companyRef = FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Company");

        Intent intent = getIntent();
        userPrimaryKey = intent.getStringExtra("UserPrimaryKey");

        final List<String> reservedDomains = new ArrayList<>();

        companyRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                try {
                    Log.d("aaaaaaaaaaaaaa", dataSnapshot.getValue().toString());
                    Model_Company company = dataSnapshot.getValue(Model_Company.class);
                    reservedDomains.add(company.getDescription());

                } catch (Exception e) {
                    Log.d("aaaaaaaaaaaaaa", "Exception" + e.getMessage());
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
                if (reservedDomains.contains(s.toString())) {
                    etCompanyDomain.setError("Domain Already Exists");
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        name = etCompanyName.getText().toString();
        description = etCompanyDescrip.getText().toString();
        domain = etCompanyDomain.getText().toString();
        final Model_Company company = new Model_Company(name, description, domain);

        btnCreateCompany = findViewById(R.id.btnCreateComp);
        btnCreateCompany.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!name.isEmpty()) {

                    if (!description.isEmpty()) {

                        if (reservedDomains.contains(domain)) {
                            //create company with DOMAIN as primary key
                            companyRef.child(domain).setValue(company).addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {
                                    if (task.isSuccessful()) {
                                        Toast.makeText(Activity_Create_Company.this, "Company Created Successfully", Toast.LENGTH_SHORT).show();
                                        Intent intent = new Intent(Activity_Create_Company.this, Activity_AllProjects.class);
                                        startActivity(intent);
                                    } else {
                                        Toast.makeText(Activity_Create_Company.this, "Some Error Occured", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });

                        }
                    }
                }

            }
        });//Create Company Click Listener..

    }//On Create

}