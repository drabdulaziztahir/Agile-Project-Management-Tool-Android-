package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.Objects;
import java.util.Set;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Dialogs.Dialog_Create_Join_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_SignIn extends AppCompatActivity {
    TextInputEditText etLogInEmail, etLoginPassword;
    Button btnLogin;
    TextView tv_goto_signup;
    FirebaseAuth mAuth;

    //from signup
    //fbLogin
    private CallbackManager callbackManager;
    private com.facebook.login.widget.LoginButton fbLogInButton;
    private com.google.android.gms.common.SignInButton googleLoginBtn;
    //google
    private static final int RC_SIGN_IN = 13;
    private GoogleSignInOptions gso;
    private GoogleSignInClient mGoogleSignInClient;
    boolean userAlreadyExists = false;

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

                if (!email.isEmpty()) {

                    if (!password.isEmpty()) {

                        final ProgressDialog progressDialog = new ProgressDialog(Activity_SignIn.this);
                        progressDialog.setTitle("Logging in");
                        progressDialog.show();
                        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {

                                if (task.isSuccessful()) {
                                    //login success
                                    progressDialog.dismiss();

                                    //Store User In Shared Preferences
                                    SharedPreferences sharedPreferences = Activity_SignIn.this.getSharedPreferences(getResources().getString(R.string.Shared_Preferences), Context.MODE_PRIVATE);
                                    SharedPreferences.Editor editor = sharedPreferences.edit();
                                    editor.putString(getString(R.string.Shared_Preferences_Key_Get_Current_User), mAuth.getUid());
                                    editor.putBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), true);
                                    //-------------------------------LOGICAL MISSTAKE-------------------------------//
                                    editor.apply();

                                    showDialog(mAuth.getUid());
                                    startActivity(new Intent(Activity_SignIn.this, Activity_All_Companies.class));
                                    finish();

                                } else {
                                    //login failed
                                    progressDialog.dismiss();
                                    Log.d("loginException", email + " \n  " + password);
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
                    } else {//Empty Password
                        etLoginPassword.setError("Empty Password");
                        Toast.makeText(Activity_SignIn.this, "Password Empty", Toast.LENGTH_SHORT).show();
                    }

                } else {
                    //Empty Email
                    etLogInEmail.setError("Empty Email");
                    Toast.makeText(Activity_SignIn.this, "Empty Email", Toast.LENGTH_SHORT).show();
                }
            }
        });

        //no account yet create One.
        tv_goto_signup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Activity_SignIn.this, Activity_SignUp.class));
            }
        });

        mAuth = FirebaseAuth.getInstance();
        FacebookSdk.sdkInitialize(this.getBaseContext());
//        AppEventsLogger.activateApp(this.getBaseContext());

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
                Toast.makeText(Activity_SignIn.this, "Cancelled", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(FacebookException error) {
                Log.d("myfbtag", "error:::: " + error.toString());
                AlertDialog alertDialog = new AlertDialog.Builder(Activity_SignIn.this)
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

    private void initViews() {
        btnLogin = findViewById(R.id.btn_login);
        tv_goto_signup = findViewById(R.id.tv_goto_sign_up);
        etLogInEmail = findViewById(R.id.et_Login_email);
        etLoginPassword = findViewById(R.id.et_login_password);
        googleLoginBtn = findViewById(R.id.signin_continue_with_google);
        fbLogInButton = findViewById(R.id.signin_continue_with_facebook);
    }

    private void handleFacebookAccessToken(final AccessToken accessToken) {

        final ProgressDialog progressDialog = new ProgressDialog(Activity_SignIn.this);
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
                    Toast.makeText(Activity_SignIn.this, "logged in", Toast.LENGTH_SHORT).show();
                    //startActivity(new Intent(Activity_SignUp.this, MainActivity.class));
                    /////////////////----------------------------Pass actual Email here--------------------------------
                    Set<String> permissions = accessToken.getPermissions();
                    showDialog(mAuth.getUid());

                } else {
                    Log.d("myfbtag", "error:::: in else login");
                    progressDialog.dismiss();
                    AlertDialog alertDialog = new AlertDialog.Builder(Activity_SignIn.this)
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
                    Toast.makeText(Activity_SignIn.this, "Login failed", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void firebaseAuthWithGoogle(final GoogleSignInAccount account) {
        final ProgressDialog progressDialog = new ProgressDialog(Activity_SignIn.this);
        progressDialog.setTitle("Logging in");
        progressDialog.show();

        final AuthCredential credential = GoogleAuthProvider.getCredential(account.getIdToken(), null);
        mAuth.signInWithCredential(credential).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {

                if (task.isSuccessful()) {
                    progressDialog.dismiss();
                    Log.d("mytag", "fbUser= " + mAuth.getCurrentUser().getEmail());
                    Toast.makeText(Activity_SignIn.this, "logged in", Toast.LENGTH_SHORT).show();
                    /////////////////----------------------------Pass actual Email here--------------------------------
                    showDialog(mAuth.getUid());

                } else {
                    Log.d("myfbtag", "error:::: in else login");
                    progressDialog.dismiss();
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
                    Toast.makeText(Activity_SignIn.this, "login failed", Toast.LENGTH_SHORT).show();
                }

            }
        });

    }

    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    private void showDialog(final String id) {

        Log.d("zzzzzzzzzz", "String ID" + id);
        MyFireBase.USERS_REFERENCE.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                if (dataSnapshot.child("Developers").hasChild(id) | dataSnapshot.child("Admins").hasChild(id)) {
                    Log.d("zzzzzzzzzz", "String ID" + id + "If statement true....");
                    Dialog_Create_Join_Company dialog_create_join_company = new Dialog_Create_Join_Company(id, false);
                    dialog_create_join_company.show(getSupportFragmentManager(), "Dialog_Create_Join_Company");

                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

    }

    public void gotoNextActivity() {
        SharedPreferences sharedPreferences = getSharedPreferences(getResources().getResourceName(R.string.Shared_Preferences), MODE_PRIVATE);
        SharedPreferences.Editor editor;
        editor = sharedPreferences.edit();
        editor.putBoolean(getString(R.string.Shared_Preferences_Key_Initial_Setup_Complete), true);
        editor.putString(getString(R.string.Shared_Preferences_Key_Get_Current_User), mAuth.getUid());
        editor.apply();
        //Goto Admin page
        Intent intent = new Intent(Activity_SignIn.this, Activity_All_Companies.class);
        intent.putExtra("UserPrimaryKey", mAuth.getUid());
        startActivity(intent);
        finish();

    }

}