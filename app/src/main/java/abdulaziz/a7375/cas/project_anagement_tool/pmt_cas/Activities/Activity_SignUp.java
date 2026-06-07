package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.facebook.AccessToken;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.FacebookSdk;
import com.facebook.login.LoginResult;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FacebookAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;
import java.util.Set;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Dialogs.Dialog_Create_Join_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FirebaseMessaging.MyFirebaseMessagingService;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.OnBoard.FragmentsActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_SignUp extends AppCompatActivity {

    TextInputEditText et_signup_email;
    TextInputEditText et_signup_password;
    Button btn_signup;
    TextView tv_goto_signin;
    //firebase auth
    FirebaseAuth mAuth;
    //fbLogin
    private CallbackManager callbackManager;
    private com.facebook.login.widget.LoginButton fbLogInButton;
    private com.google.android.gms.common.SignInButton googleLoginBtn;
    //google
    private static final int RC_SIGN_IN = 13;
    private GoogleSignInOptions gso;
    private GoogleSignInClient mGoogleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        getSupportActionBar().hide();

        initViews();

        //to signOut
        /////FireBaseAuth.getInstance().signOut();

        mAuth = FirebaseAuth.getInstance();
        FacebookSdk.sdkInitialize(this.getBaseContext());
//        AppEventsLogger.activateApp(this.getBaseContext());

        Log.d("KeyHashhhhh", "in sign up");
        //generating key hasesh
        try {
            PackageInfo info = getPackageManager().getPackageInfo(
                    "abdulaziz.a7375.cas.project_anagement_tool.pmt_cas",
                    PackageManager.GET_SIGNATURES);

            for (Signature signature : info.signatures) {
                MessageDigest md = MessageDigest.getInstance("SHA");
                md.update(signature.toByteArray());
                Log.d("KeyHashhhhh:", Base64.encodeToString(md.digest(), Base64.DEFAULT));
            }
        } catch (PackageManager.NameNotFoundException e) {
        } catch (NoSuchAlgorithmException e) {
            Log.d("KeyHashhhhh", "exeception " + e.getMessage());
        }


        //googleLogin
        gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
        googleLoginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                signInWithGoogle();
            }
        });


        //facebook authentication
        fbLogInButton.setReadPermissions("email");
        callbackManager = CallbackManager.Factory.create();
        fbLogInButton.registerCallback(callbackManager, new FacebookCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult loginResult) {
                //
                Log.d("myfbtag", "facebook:onSuccess:" + loginResult);
                handleFacebookAccessToken(loginResult.getAccessToken());
            }

            @Override
            public void onCancel() {
                Log.d("myfbtag", "cancel");
                Toast.makeText(Activity_SignUp.this, "Cancelled", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(FacebookException error) {
                Log.d("myfbtag", "error:::: " + error.toString());
                AlertDialog alertDialog = new AlertDialog.Builder(Activity_SignUp.this)
                        .setTitle("Error cause")
                        .setCancelable(false)
                        .setMessage(Objects.requireNonNull(error.getLocalizedMessage()))
                        .setPositiveButton("Cancel", new DialogInterface.OnClickListener() {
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

                if (!email.isEmpty()) {

                    if (!password.isEmpty()) {

                        final ProgressDialog progressDialog = new ProgressDialog(Activity_SignUp.this);
                        progressDialog.setTitle("Signing up");
                        progressDialog.show();
                        //create authentication user
                        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {

                                if (task.isSuccessful()) {
                                    //user created
                                    Toast.makeText(Activity_SignUp.this, "User added successfully", Toast.LENGTH_LONG).show();
                                    progressDialog.dismiss();

                                    et_signup_email.setText("");
                                    et_signup_password.setText("");
                                    //goTO next Process of signUp
                                    Log.d("loginException", email + " \n  " + password);
                                    Dialog_Create_Join_Company dialog_create_join_company = new Dialog_Create_Join_Company(mAuth.getUid(), true);
                                    dialog_create_join_company.show(getSupportFragmentManager(), "Dialog_Create_Join_Company");


                                }
                                //user creation failed
                                else {
                                    Log.d("loginException", email + " \n  " + password);
                                    Toast.makeText(Activity_SignUp.this, "user Creation Failed", Toast.LENGTH_LONG).show();
                                    progressDialog.dismiss();

                                    AlertDialog alertDialog = new AlertDialog.Builder(Activity_SignUp.this)
                                            .setTitle("Error cause")
                                            .setMessage(Objects.requireNonNull(task.getException()).getLocalizedMessage())
                                            .setPositiveButton("Cancel", new DialogInterface.OnClickListener() {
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
                    } else {
                        et_signup_password.setError("Empty Password");
                        Toast.makeText(Activity_SignUp.this, "Empty Password", Toast.LENGTH_SHORT).show();
                    }

                } else {
                    et_signup_email.setError("Empty Email");
                    Toast.makeText(Activity_SignUp.this, "Email Password", Toast.LENGTH_SHORT).show();
                }
            }
        });

        tv_goto_signin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Activity_SignUp.this, Activity_SignIn.class));
                finish();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        SharedPreferences sharedPreferences = getSharedPreferences(getString(R.string.Shared_Preferences), Context.MODE_PRIVATE);

        if (mAuth.getCurrentUser() != null) {

            if (sharedPreferences.getBoolean(getString(R.string.Shared_Preferences_Key_Initial_Setup_Complete), false)) {
                if (sharedPreferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), false) || sharedPreferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Sub_Admin), false)) {
                    //Means user is admin..So show companies..
                    startActivity(new Intent(Activity_SignUp.this, Activity_All_Companies.class));
                    finish();
                } else {
                    //User is developer..
                    Log.d("bbbbbbbbbbbbbb", "Getting value. . . ." + sharedPreferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Developer_Waiting), false));
                    if (sharedPreferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Developer_Waiting), false)) {
                        startActivity(new Intent(Activity_SignUp.this, Activity_Developer_Approval.class));
                        finish();
                    } else {
                        startActivity(new Intent(Activity_SignUp.this, Activity_All_Companies.class));
                        finish();
                    }
                }
            }//IF Dialog is not properly handelded by user.

        }//current user null..
        else {
            Log.d("GGGGGGGGGGGGGGGGG", "Getting statup complete" + sharedPreferences.getBoolean(getString(R.string.Shared_Preferences_Key_Initial_Setup_Complete), true));
            if (sharedPreferences.getBoolean(getString(R.string.Shared_Preferences_Key_Initial_Setup_Complete), false)) {
                //User is entering first time.
                startActivity(new Intent(Activity_SignUp.this, FragmentsActivity.class));
            }
        }
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        //for facebook
        callbackManager.onActivityResult(requestCode, resultCode, data);
        // for google login
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                // Google Sign In was successful, authenticate with Firebase
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account);

            } catch (ApiException e) {
                // Google Sign In failed, update UI appropriately
                Log.w("mytag", "Google Sign In Failed", e);
            }
        }
    }

    private void firebaseAuthWithGoogle(final GoogleSignInAccount account) {
        final ProgressDialog progressDialog = new ProgressDialog(Activity_SignUp.this);
        progressDialog.setTitle("Logging in");
        progressDialog.show();

        final AuthCredential credential = GoogleAuthProvider.getCredential(account.getIdToken(), null);
        mAuth.signInWithCredential(credential).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {

                if (task.isSuccessful()) {
                    progressDialog.dismiss();
                    Log.d("mytag", "fbUser= " + mAuth.getCurrentUser().getEmail());
                    Toast.makeText(Activity_SignUp.this, "logged in", Toast.LENGTH_SHORT).show();

                    /////////////////----------------------------Pass actual Email here--------------------------------
                    Dialog_Create_Join_Company dialog_create_join_company = new Dialog_Create_Join_Company(mAuth.getUid(), true);
                    dialog_create_join_company.show(getSupportFragmentManager(), "Dialog_Create_Join_Company");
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

    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    //gotTokkenLoginWithIt
    private void handleFacebookAccessToken(final AccessToken accessToken) {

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
                    //startActivity(new Intent(Activity_SignUp.this, MainActivity.class));
                    /////////////////----------------------------Pass actual Email here--------------------------------
                    Set<String> permissions = accessToken.getPermissions();

                    Dialog_Create_Join_Company dialog_create_join_company = new Dialog_Create_Join_Company(mAuth.getUid(), true);
                    dialog_create_join_company.show(getSupportFragmentManager(), "Dialog_Create_Join_Company");

                } else {
                    Log.d("myfbtag", "error:::: in else login");
                    progressDialog.dismiss();
                    AlertDialog alertDialog = new AlertDialog.Builder(Activity_SignUp.this)
                            .setTitle("Error cause")
                            .setMessage(Objects.requireNonNull(task.getException()).getLocalizedMessage())
                            .setPositiveButton("Cancel", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i) {
                                    dialogInterface.dismiss();
                                }
                            })
                            .create();
                    alertDialog.show();
                    Toast.makeText(Activity_SignUp.this, "Login failed", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void initViews() {

        googleLoginBtn = findViewById(R.id.continue_with_google);
        fbLogInButton = findViewById(R.id.btn_continue_with_facebook);
        tv_goto_signin = findViewById(R.id.tv_goto_sign_in);
        btn_signup = findViewById(R.id.btn_signup);
        et_signup_email = findViewById(R.id.et_signup_email);
        et_signup_password = findViewById(R.id.et_signup_password);
    }
}
