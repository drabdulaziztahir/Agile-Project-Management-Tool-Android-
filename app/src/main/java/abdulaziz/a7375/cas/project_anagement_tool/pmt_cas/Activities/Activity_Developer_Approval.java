package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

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
    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;
    TextView tvShowInfo;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__developer__approval);
        Intent intent = getIntent();

        mAuth = FirebaseAuth.getInstance();
        sharedPreferences = this.getSharedPreferences(getString(R.string.Shared_Preferences), Context.MODE_PRIVATE);

        //First try to get data from intent..
        if (intent.getStringExtra("CompanyId") !=null){
            userPrimaryKey = intent.getStringExtra("RequestedDeveloperId");
            companyId = intent.getStringExtra("CompanyId");
            companyName = intent.getStringExtra("CompnayName");
        }else{
            //Else from Shared Preferences..
            userPrimaryKey = mAuth.getUid();
            companyId = sharedPreferences.getString(getString(R.string.Shared_Preferences_Key_Developer_Waiting_CompanyId),null);
        }
        tvShowInfo = findViewById(R.id.textView39);
        tvShowInfo.setText("We have sent your request to Administrator of \""+companyName+"\" \n As soon as they Accept your request we'll redirect you to Select Project.");

        Log.d("zzzzzzzzzzzzz","COMPANY_REFERENCE...."+MyFireBase.COMPANY_REFERENCE.getKey()+  companyId+"+companyId+"+   userPrimaryKey+"userPrimaryKey");
        MyFireBase.COMPANY_REFERENCE.child(companyId)
                .child("Developers")
                .child(userPrimaryKey)
                .addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                Log.d("zzzzz", "Key"+dataSnapshot.getKey());
                Log.d("zzzzz", "Snapshot"+dataSnapshot.toString());
                Log.d("zzzzz", "GET String"+dataSnapshot.getValue());

                if (dataSnapshot.getValue()!=null){
                    Log.d("bbbbbbbbbb","Data snapshot .getvalue"+dataSnapshot.child("Status").getValue());
                    Log.d("bbbbbbbbbb","Data snapshot"+dataSnapshot.toString());
                    //status.equals("Added");
                    if (dataSnapshot.getValue().equals("Added")){
                        editor = sharedPreferences.edit();
                        editor.putString(getString(R.string.Shared_Preferences_Key_Developer_Waiting_CompanyId),null);
                        editor.putBoolean(getString(R.string.Shared_Preferences_Key_Is_Developer_Waiting),false);
                        editor.putString(getString(R.string.Shared_Preferences_Key_Developer_Waiting_CompanyId),null);
                        editor.commit();
                        Log.d("bbbbbbbbbbbbbb","Saved value . . . . ."+sharedPreferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Developer_Waiting),false));
                        Intent intent1 = new Intent(Activity_Developer_Approval.this, Activity_All_Companies.class);
                        intent1.putExtra("CurrentUserKey",userPrimaryKey);
                        startActivity(intent1);
                        finish();
                    }
                }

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
