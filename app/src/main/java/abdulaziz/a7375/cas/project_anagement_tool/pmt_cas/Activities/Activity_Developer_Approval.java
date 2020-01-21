package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import com.airbnb.lottie.LottieAnimationView;
import com.facebook.login.LoginManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Developer_Approval extends AppCompatActivity {
    String userPrimaryKey, companyId, companyName;
    LottieAnimationView lottieWaiting;
    FirebaseAuth mAuth;
    TextView tvShowInfo;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__developer__approval);
        Intent intent = getIntent();

        mAuth = FirebaseAuth.getInstance();
        userPrimaryKey = intent.getStringExtra("RequestedDeveloperId");
        companyId = intent.getStringExtra("CompanyId");
        companyName = intent.getStringExtra("CompnayName");
        tvShowInfo = findViewById(R.id.textView39);
        tvShowInfo.setText("We have sent your request to Administrator of \""+companyName+"\" \n As soon as they Accept your request we'll redirect you to Select Project.");

        MyFireBase.COMPANY_REFERENCE.child(companyId)
                .child("Developers")
                .child(userPrimaryKey)
                .addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.getValue().equals("Ok")){
                    Intent intent1 = new Intent(Activity_Developer_Approval.this, Activity_Show_Companies.class);

                    startActivity(intent1);
                }
                Log.d("zzzzz", "Key"+dataSnapshot.getKey());
                Log.d("zzzzz", "Snapshot"+dataSnapshot.toString());
                Log.d("zzzzz", "GET String"+dataSnapshot.getValue());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        lottieWaiting = findViewById(R.id.lottie_waiting);
        lottieWaiting.setAnimation(R.raw.waiting);
        lottieWaiting.loop(true);
        lottieWaiting.playAnimation();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0,1,0,"Log out");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        switch (item.getItemId()) {

            case 1:
                if (mAuth != null) {
                    mAuth.signOut();
                    LoginManager.getInstance().logOut();
                    startActivity(new Intent(Activity_Developer_Approval.this, Activity_SignIn.class));
                    finish();
                }
                break;
        }
        return true;
    }
}
