package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Dialogs;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.daimajia.androidanimations.library.Techniques;
import com.daimajia.androidanimations.library.YoYo;

import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_All_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_SignUp_Step2;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets.Bottom_Sheet_Select_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Dialog_Create_Join_Company extends DialogFragment {

    private String userPrimaryKey;
    private List<Model_Company> companies;
    private Spinner spinner_companies;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    TextView tvSelectCompanyDeveloper,tvSignUpSelectionHeading,tvSignUpSelectionText;
    String selectedCompanyName, selectedCompanyId;
    boolean isSignUp;
    Bottom_Sheet_Select_Company selectCompany ;

    public Dialog_Create_Join_Company(String userPrimaryKey, boolean isSignUp) {
        this.userPrimaryKey = userPrimaryKey;
        this.isSignUp = isSignUp;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull final LayoutInflater inflater, @Nullable final ViewGroup container, @Nullable Bundle savedInstanceState) {
        setStyle(DialogFragment.STYLE_NO_TITLE, R.style.FullScreenDialogStyle);
        View v = inflater.inflate(R.layout.dialog_create_join_company, container);

        Button continue_as_admin, continue_as_developer, continue_as_sub_admin;
        continue_as_admin = v.findViewById(R.id.btn_continue_as_admin);
        continue_as_developer = v.findViewById(R.id.btn_continue_as_developer);
        continue_as_sub_admin = v.findViewById(R.id.btn_continue_as_sub_admin);
        tvSignUpSelectionHeading = v.findViewById(R.id.tvSignUpSelection);
        tvSignUpSelectionText = v.findViewById(R.id.tvSignUpSelectionText);

        getDialog().setCancelable(false);
        tvSelectCompanyDeveloper = v.findViewById(R.id.textView40);
        if (isSignUp){
            tvSignUpSelectionHeading.setText("SigningUp Selection");
            tvSignUpSelectionText.setText("The way you want to SignUp.");
        }
        sharedPreferences = v.getContext().getSharedPreferences(getString(R.string.Shared_Preferences), Context.MODE_PRIVATE);

        if (isSignUp) {
            selectCompany = new Bottom_Sheet_Select_Company(new Bottom_Sheet_Select_Company.ItemClickListener() {
                @Override
                public void onItemClick(String itemId, String itemName) {
                    Toast.makeText(getContext(), itemName + " Selected.", Toast.LENGTH_SHORT).show();
                    tvSelectCompanyDeveloper.setText(itemName);
                    Log.d("bbbbbb", "Selected company name" + itemName);
                    selectedCompanyId = itemId;
                    selectedCompanyName = itemName;
                    selectCompany.dismiss();
                }
            });

            tvSelectCompanyDeveloper.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectCompany.show(getFragmentManager(), "Bottom_Sheet_Select_Company");
                }
            });
        } else {
            tvSelectCompanyDeveloper.setVisibility(View.GONE);
        }


        continue_as_admin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isSignUp) {
                    Intent intent = new Intent(getContext(), Activity_SignUp_Step2.class);
                    editor = sharedPreferences.edit();
                    editor.putBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), true);
                    editor.putString(getString(R.string.Shared_Preferences_Key_Get_Current_User), userPrimaryKey);
                    editor.apply();
                    intent.putExtra("UserPrimaryKey", userPrimaryKey);
                    intent.putExtra("IsAdmin", true);
                    startActivity(intent);
                    getActivity().finish();
                } else {
                    // IF USER IS SIGNING IN..
                    editor = sharedPreferences.edit();
                    Log.d("ggggggggggg","Admin Id putting in shared preference at signin.."+userPrimaryKey);
                    editor.putString(getString(R.string.Shared_Preferences_Key_Get_Current_User), userPrimaryKey);
                    editor.putBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), true);
                    editor.putBoolean(getString(R.string.Shared_Preferences_Key_Initial_Setup_Complete), true);
                    editor.commit();
                    Log.d("ggggggggggg","Getting developer id from shared preferences"+sharedPreferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_User),null),null);
                    gotoNextActivity();
                }
            }
        });

        continue_as_developer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isSignUp) {
                    if (selectedCompanyId != null) {
                        Intent intent = new Intent(getContext(), Activity_SignUp_Step2.class);
                        intent.putExtra("UserPrimaryKey", userPrimaryKey);
                        intent.putExtra("IsAdmin", false);
                        intent.putExtra("SelectedCompanyName", selectedCompanyName);
                        intent.putExtra("SelectedCompanyId", selectedCompanyId);
                        startActivity(intent);
                        getActivity().finish();
                    } else {
                        YoYo.with(Techniques.Flash).delay(500).playOn(tvSelectCompanyDeveloper);
                    }
                } else {
                    // IF USER IS SIGNING IN..
                    editor = sharedPreferences.edit();
                    Log.d("ggggggggggg","developer Id putting in shared preference at signin.."+userPrimaryKey);
                    editor.putString(getString(R.string.Shared_Preferences_Key_Get_Current_User), userPrimaryKey);
                    editor.putBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), false);
                    editor.putBoolean(getString(R.string.Shared_Preferences_Key_Initial_Setup_Complete), true);
                    editor.commit();
                    Log.d("ggggggggggg","Getting developer id from shared preferences"+sharedPreferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_User),null),null);
                    gotoNextActivity();
                }
            }
        });

        continue_as_sub_admin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isSignUp) {
                    if (selectedCompanyId != null) {
                        Intent intent = new Intent(getContext(), Activity_SignUp_Step2.class);
                        intent.putExtra("UserPrimaryKey", userPrimaryKey);
                        intent.putExtra("IsAdmin", false);
                        intent.putExtra("IsSubAdmin", true);
                        intent.putExtra("SelectedCompanyName", selectedCompanyName);
                        intent.putExtra("SelectedCompanyId", selectedCompanyId);
                        startActivity(intent);
                        getActivity().finish();
                    } else {
                        YoYo.with(Techniques.Flash).delay(500).playOn(tvSelectCompanyDeveloper);
                    }
                } else {
                    // IF USER IS SIGNING IN..
                    editor = sharedPreferences.edit();
                    Log.d("ggggggggggg","developer Id putting in shared preference at signin.."+userPrimaryKey);
                    editor.putString(getString(R.string.Shared_Preferences_Key_Get_Current_User), userPrimaryKey);
                    editor.putBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), false);
                    editor.putBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Sub_Admin), true);
                    editor.putBoolean(getString(R.string.Shared_Preferences_Key_Initial_Setup_Complete), true);
                    editor.commit();
                    Log.d("ggggggggggg","Getting developer id from shared preferences"+sharedPreferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_User),null),null);
                    gotoNextActivity();
                }
            }
        });
        return v;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setLayout(width, height);
        }
    }

    public void gotoNextActivity() {
        Intent intent = new Intent(getContext(), Activity_All_Companies.class);
        intent.putExtra("UserPrimaryKey", userPrimaryKey);
        startActivity(intent);
        getActivity().finish();

    }
}
