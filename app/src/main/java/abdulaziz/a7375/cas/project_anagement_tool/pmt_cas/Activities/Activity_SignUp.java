package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.facebook.AccessToken;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.FacebookSdk;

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
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Dialogs.Dialog_Create_Join_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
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
    //Shared Preferences..
    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;
    public static final String SHARED_PREFERENCE_NAME = "cas.org.pk";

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

                if (email.isEmpty()) {

                    if (password.isEmpty()) {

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
                                    //goTO next Process of signUp
                                    gotoNext(mAuth.getUid());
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
                    }else{
                        et_signup_password.setError("Empty Password");
                        Toast.makeText(Activity_SignUp.this,"Empty Password" , Toast.LENGTH_SHORT).show();
                    }

                }else{
                    et_signup_email.setError("Empty Email");
                    Toast.makeText(Activity_SignUp.this,"Email Password" , Toast.LENGTH_SHORT).show();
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

    @Override
    protected void onStart() {
        super.onStart();
        if (mAuth.getCurrentUser() != null) {
            Intent intentToMainActivity = new Intent(Activity_SignUp.this, Activity_AllProjects.class);
            intentToMainActivity.putExtra("flag","fromSignUp");
            startActivity(intentToMainActivity);
            finish();
        }else{
            MyFireBase.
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
                Log.w("mytag", "Google sign in failed", e);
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
                    Toast.makeText(Activity_SignUp.this, "logged in", Toast.LENGTH_SHORT).show();
                    gotoNext(mAuth.getUid());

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
                    Toast.makeText(Activity_SignUp.this, "logged in", Toast.LENGTH_SHORT).show();
                    gotoNext(mAuth.getUid());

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

    private void gotoNext(final String userId){

        if(!userId.isEmpty()){
            sharedPreferences = Activity_SignUp.this.getSharedPreferences(getResources().getString(R.string.Shared_Preferences),Context.MODE_PRIVATE);

            MyFireBase.ADMINS_REFERENCE.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()){
                        if (userId.equals(snapshot.getKey())){
                            editor = sharedPreferences.edit();
                            editor.putString(getString(R.string.Shared_Preferences_Key_Get_Current_User),userId);
                            editor.putBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin),true);
                            editor.apply();
                            startActivity(new Intent(Activity_SignUp.this, Activity_Show_Companies.class));
                            finish();
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            });

            MyFireBase.DEVELOPERS_REFERENCE.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    for (DataSnapshot snapshot :dataSnapshot.getChildren()){
                        if (userId.equals(snapshot.getKey())){
                            editor = sharedPreferences.edit();
                            editor.putString(getString(R.string.Shared_Preferences_Key_Get_Current_User),userId);
                            editor.putBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin),true);
                            editor.apply();
                            startActivity(new Intent(Activity_SignUp.this, Activity_Show_Companies.class));
                            finish();
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            });

            Dialog_Create_Join_Company dialog_create_join_company = new Dialog_Create_Join_Company(userId);
            dialog_create_join_company.show(getSupportFragmentManager(), "Dialog_Create_Join_Company");

        }else{
            Toast.makeText(this, "Can't Go further UserId is Empty", Toast.LENGTH_LONG).show();
        }
    }
}