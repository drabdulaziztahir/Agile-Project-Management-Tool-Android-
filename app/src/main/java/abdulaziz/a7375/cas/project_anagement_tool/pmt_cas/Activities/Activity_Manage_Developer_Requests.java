package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Manage_Developer_Requests;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Manage_Developer_Requests extends AppCompatActivity {
    List<String> developerKeys = new ArrayList<>();
    List<Model_Developer> developerList = new ArrayList<>();
    List<Model_Developer> adapterList = new ArrayList<>();
    RecyclerView rvManageDeveloper;
    Adapter_Manage_Developer_Requests adapter;
    Button btnDone;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__manage__developer__requests);

        Intent intent = getIntent();
        String companyKey = intent.getStringExtra("CompanyKey");

        rvManageDeveloper = findViewById(R.id.rv_manage_developers);
        btnDone = findViewById(R.id.btn_done);
        progressBar = findViewById(R.id.progress_bar);

        rvManageDeveloper.setHasFixedSize(true);
        rvManageDeveloper.setLayoutManager(new LinearLayoutManager(this));
        adapter = new Adapter_Manage_Developer_Requests(adapterList, companyKey);
        rvManageDeveloper.setAdapter(adapter);

        btnDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        MyFireBase.COMPANY_REFERENCE.child(companyKey).child("Developers").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                progressBar.setVisibility(View.GONE);
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {

                    if (snapshot.getKey() != null) {
                        Log.d("ffffffffff", snapshot.toString());
                        if (snapshot.getValue().equals("Request_Is_Pending")) {
                            developerKeys.add(snapshot.getKey());
                        }
                    }
                }
                MyFireBase.DEVELOPERS_REFERENCE.addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            Model_Developer developer = snapshot.getValue(Model_Developer.class);
                            developerList.add(developer);
                            Log.d("ffffffffff", "Gettitng developer" + developer.getName());
                        }
                        for (Model_Developer developer : developerList) {
                            Log.d("fffffffffffff", "Loop is running" + developerList.size() + "Developer keys " + developerKeys.size());
                            if (developerKeys.contains(developer.getUid())) {
                                Log.d("fffffffffffff", "Developer contains developer id..." + developer.getUid());
                                if (!adapterList.contains(developer)) {
                                    adapterList.add(developer);
                                    Log.d("fffffffffffff", "Developer" + developer.getUid());
                                }
                            }
                        }
                        if (adapterList.isEmpty()) {
                            //Show something...

                        } else {
                            rvManageDeveloper.setVisibility(View.VISIBLE);
                            adapter.notifyDataSetChanged();
                        }

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {

                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
            }
        });
    }
}