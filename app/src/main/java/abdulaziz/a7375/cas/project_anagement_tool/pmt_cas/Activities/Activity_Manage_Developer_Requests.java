package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__manage__developer__requests);


        Intent intent = getIntent();
        String companyKey = intent.getStringExtra("CompanyKey");

        rvManageDeveloper = findViewById(R.id.rv_manage_developers);
        rvManageDeveloper.setHasFixedSize(true);
        rvManageDeveloper.setLayoutManager(new LinearLayoutManager(this));
        adapter = new Adapter_Manage_Developer_Requests(adapterList, companyKey);
        rvManageDeveloper.setAdapter(adapter);

        MyFireBase.COMPANY_REFERENCE.child(companyKey).child("Developers").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {

                    if (snapshot.getKey()!=null) {
                        Log.d("ffffffffff", snapshot.toString());
                        if (snapshot.getValue().equals("Request_is_Pending")){
                            developerKeys.add(snapshot.getKey());
                        }

                    }
                }
                MyFireBase.DEVELOPERS_REFERENCE.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            Model_Developer developer = snapshot.getValue(Model_Developer.class);
                            developerList.add(developer);
                        }
                        for (Model_Developer developer : developerList) {
                            if (developerKeys.contains(developer.getUid())) {
                                if (!adapterList.contains(developer)) {
                                    adapterList.add(developer);
                                }
                            }
                        }
                        if (adapterList.isEmpty()){
                            //Show something...

                        }else{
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
