package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Objects;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_SignIn extends AppCompatActivity {


    TextInputEditText etLogInEmail, etLoginPassword;
    Button btnLogin;
    TextView tv_goto_signup;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        mAuth = FirebaseAuth.getInstance();

        initViews();
        getSupportActionBar().hide();


        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //login in with firebase

                final String email = etLogInEmail.getText().toString().trim();
                final String password = etLoginPassword.getText().toString().trim();

                if (email.equals("") | password.equals("")) {
                    Toast.makeText(Activity_SignIn.this, "enter in all fields", Toast.LENGTH_SHORT).show();

                } else {
                    //logIN with fireBase
                    final ProgressDialog progressDialog = new ProgressDialog(Activity_SignIn.this);
                    progressDialog.setTitle("Logging in");
                    progressDialog.show();
                    mAuth.signInWithEmailAndPassword(email ,password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {

                            if (task.isSuccessful()) {
                                //login success
                                progressDialog.dismiss();
                                startActivity(new Intent(Activity_SignIn.this, MainActivity.class));
                                finish();
Log.d("loginException",email+" \n  "+password);
                            } else {
                                //login failed
                            progressDialog.dismiss();
                                Log.d("loginException",email+" \n  "+password);
                                Toast.makeText(Activity_SignIn.this, "login failed", Toast.LENGTH_SHORT).show();

                                AlertDialog alertDialog = new AlertDialog.Builder(Activity_SignIn.this)
                                        .setTitle("error cause")
                                        .setMessage(Objects.requireNonNull(task.getException()).getLocalizedMessage())
                                        .setPositiveButton("cancel", new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface dialogInterface, int i) {
                                                dialogInterface.dismiss();
                                            }
                                        })
                                        .create();
                                alertDialog.show();


                            }


                        }
                    });


                }


            }
        });


        //no account yet create One listener
        tv_goto_signup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Activity_SignIn.this, Activity_SignUp.class));
            }
        });

    }

    private void initViews() {
        btnLogin = findViewById(R.id.btn_login);
        tv_goto_signup = findViewById(R.id.tv_goto_sign_up);

        etLogInEmail=findViewById(R.id.et_Login_email);
        etLoginPassword=findViewById(R.id.et_login_password);

    }
}
