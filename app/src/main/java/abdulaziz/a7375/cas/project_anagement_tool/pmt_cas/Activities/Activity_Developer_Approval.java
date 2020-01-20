package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import com.airbnb.lottie.LottieAnimationView;
import com.facebook.login.LoginManager;
import com.google.firebase.auth.FirebaseAuth;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Developer_Approval extends AppCompatActivity {
    String userPrimaryKey;
    LottieAnimationView lottieWaiting;
    FirebaseAuth mAuth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__developer__approval);
        Intent intent = getIntent();

        mAuth = FirebaseAuth.getInstance();
        userPrimaryKey = intent.getStringExtra("UserPrimaryKey");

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
