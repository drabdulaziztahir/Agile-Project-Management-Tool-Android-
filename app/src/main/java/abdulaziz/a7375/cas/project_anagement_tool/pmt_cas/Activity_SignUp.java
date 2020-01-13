package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;


import com.facebook.AccessToken;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.FacebookSdk;
import com.facebook.appevents.AppEventsLogger;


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

import com.facebook.login.LoginResult;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FacebookAuthProvider;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Arrays;
import java.util.Objects;

public class Activity_SignUp extends AppCompatActivity {
    TextInputEditText et_signup_email;
    TextInputEditText et_signup_password;
    Button btn_signup;

    TextView tv_goto_signin;

    //firebase auth
    FirebaseAuth mAuth;

    //fbLogin
    private CallbackManager callbackManager;
    com.facebook.login.widget.LoginButton fbLogInButton;


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        callbackManager.onActivityResult(requestCode, resultCode, data);
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        getSupportActionBar().hide();
        initViews();
        mAuth = FirebaseAuth.getInstance();
        FacebookSdk.sdkInitialize(this.getBaseContext());
//        AppEventsLogger.activateApp(this.getBaseContext());

        fbLogInButton.setReadPermissions("email", "public_profile", "user_friends");
        callbackManager = CallbackManager.Factory.create();
        fbLogInButton.registerCallback(callbackManager, new FacebookCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult loginResult) {
                ///


                Log.d("myfbtag", "facebook:onSuccess:" + loginResult);
                handleFacebookAccessToken(loginResult.getAccessToken());

            }

            @Override
            public void onCancel() {
               Log.d("myfbtag","cancel");
            }

            @Override
            public void onError(FacebookException error) {
                Log.d("myfbtag", "error:::: " + error.toString());
                AlertDialog alertDialog = new AlertDialog.Builder(Activity_SignUp.this)
                        .setTitle("error cause")
                        .setMessage(Objects.requireNonNull(error.getLocalizedMessage()))
                        .setPositiveButton("cancel", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                dialogInterface.dismiss();
                            }
                        })
                        .create();
                alertDialog.show();


            }
        });


        btn_signup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //if signup is sucessfull go to second signUp2 step
//                startActivity(new Intent(Activity_SignUp.this, Activity_SignUp_Step2.class));
                final String email, password;

                email = et_signup_email.getText().toString().trim();
                password = et_signup_password.getText().toString().trim();

                if (email.equals("") || password.equals("")) {
                    Toast.makeText(Activity_SignUp.this, "enter in all fields", Toast.LENGTH_SHORT).show();
                } else {

                    final ProgressDialog progressDialog = new ProgressDialog(Activity_SignUp.this);
                    progressDialog.setTitle("signing up");
                    progressDialog.show();

//create authentication user
                    mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {

                            if (task.isSuccessful()) {
                                //user created
                                Toast.makeText(Activity_SignUp.this, "user added successfully", Toast.LENGTH_LONG).show();
                                progressDialog.dismiss();
                                //goTO next Process of signUp
                                Log.d("loginException", email + " \n  " + password);


                            }
                            //user creation failed
                            else {
                                Log.d("loginException", email + " \n  " + password);

                                Toast.makeText(Activity_SignUp.this, "user Creation Failed", Toast.LENGTH_LONG).show();
                                progressDialog.dismiss();

                                AlertDialog alertDialog = new AlertDialog.Builder(Activity_SignUp.this)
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


                                //goto second process


                            }

                        }
                    });

                }


            }
        });

        tv_goto_signin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Activity_SignUp.this, Activity_SignIn.class));
            }
        });
    }


    //gotTokkenLoginWithIt

    private void handleFacebookAccessToken(AccessToken accessToken) {

        final ProgressDialog progressDialog = new ProgressDialog(Activity_SignUp.this);
        progressDialog.setTitle("Logging in");
        progressDialog.show();
        AuthCredential credential = FacebookAuthProvider.getCredential(accessToken.getToken());
        Log.d("accesstokenn", accessToken.getToken().toString());
        mAuth.signInWithCredential(credential).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    progressDialog.dismiss();
                    Log.d("mytag", "fbUser= " + mAuth.getCurrentUser().getEmail());
                    Toast.makeText(Activity_SignUp.this, "logged in", Toast.LENGTH_SHORT).show();
                    Intent intentToMainActivity = new Intent(Activity_SignUp.this, MainActivity.class);
                    startActivity(intentToMainActivity);
                    finish();
                } else {
                    Log.d("myfbtag", "error:::: in else login");
                    progressDialog.dismiss();
                    AlertDialog alertDialog = new AlertDialog.Builder(Activity_SignUp.this)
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
                    Toast.makeText(Activity_SignUp.this, "login failed", Toast.LENGTH_SHORT).show();

                }
            }
        });


    }

    private void initViews() {
        fbLogInButton = findViewById(R.id.btn_continue_with_facebook);
        tv_goto_signin = findViewById(R.id.tv_goto_sign_in);
        btn_signup = findViewById(R.id.btn_signup);
        et_signup_email = findViewById(R.id.et_signup_email);
        et_signup_password = findViewById(R.id.et_signup_password);
    }
}
