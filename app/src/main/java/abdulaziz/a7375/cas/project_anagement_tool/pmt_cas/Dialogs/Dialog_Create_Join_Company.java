package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Dialogs;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.gms.auth.api.Auth;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_SignUp_Step2;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Dialog_Create_Join_Company extends DialogFragment {

    private String userPrimaryKey;


    public Dialog_Create_Join_Company(String userPrimaryKey){
        this.userPrimaryKey = userPrimaryKey;
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull final LayoutInflater inflater, @Nullable final ViewGroup container, @Nullable Bundle savedInstanceState) {
        setStyle(DialogFragment.STYLE_NO_TITLE, R.style.FullScreenDialogStyle);
        View v = inflater.inflate(R.layout.dialog_create_join_company, container);


        Button continue_as_admin, continue_as_developer;
        continue_as_admin = v.findViewById(R.id.btn_continue_as_admin);
        continue_as_developer = v.findViewById(R.id.btn_continue_as_developer);

        continue_as_admin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), Activity_SignUp_Step2.class);
                intent.putExtra("UserPrimaryKey", userPrimaryKey);
                intent.putExtra("IsAdmin",true);
                startActivity(intent);
                getActivity().finish();
            }
        });

        continue_as_developer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), Activity_SignUp_Step2.class);
                intent.putExtra("UserPrimaryKey", userPrimaryKey);
                intent.putExtra("IsAdmin",false);
                startActivity(intent);
                getActivity().finish();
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
}
