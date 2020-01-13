package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class Activity_SignIn extends AppCompatActivity {

    TextInputLayout textInputLayout;
    TextInputEditText editText;
    Button btnSignUp, btnLogin;
    TextView tv_goto_signin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_screen);

        btnLogin= findViewById(R.id.btn_login);
        tv_goto_signin = findViewById(R.id.btnGotoSignUp);
        getSupportActionBar().hide();
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Activity_SignIn.this, MainActivity.class));
            }
        });

        tv_goto_signin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Activity_SignIn.this, Activity_SignUp.class));
            }
        });
//
//        textInputLayout = findViewById(R.id.til_sprint_description);
//        editText = findViewById(R.id.tietEmail);
//        btnGotoMain = findViewById(R.id.btnGotoMain);
//
//        btnGotoMain.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                startActivity(new Intent(Activity_SignIn.this, Activity_AllProjects.class));
//                finish();
//            }
//        });
    }
}
