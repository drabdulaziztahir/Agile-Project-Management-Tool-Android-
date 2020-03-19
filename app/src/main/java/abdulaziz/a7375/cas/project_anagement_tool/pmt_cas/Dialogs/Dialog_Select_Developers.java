package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Dialogs;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_AllProjects;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Select_Developers;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Dialog_Select_Developers extends DialogFragment {

    private RecyclerView rvSelectDevelopers;
    private Adapter_Select_Developers adapterDevelopers;
    public static String TAG = "FullScreenDialog";

    List<String> selectedDevelopersKeys;
    List<Model_Developer> developersList;
    private String currentCompanyKey;
    private String developers_from_where;
    private MaterialButton btnSelectDevelopers;
    ProgressBar pgbSelectDevelopers;
    IOnDialogDismissListener mDialogDismissListener;

    //constructor
    public Dialog_Select_Developers(IOnDialogDismissListener mDialogDismissListener) {
        this.mDialogDismissListener = mDialogDismissListener;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.FullScreenDialogStyle);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        View view = inflater.inflate(R.layout.dialog_select_developers, container, false);

        pgbSelectDevelopers = view.findViewById(R.id.pgbSelectDevelopers);

        selectedDevelopersKeys = new ArrayList<>();
        developersList = new ArrayList<>();
        currentCompanyKey = getContext().getSharedPreferences(getString(R.string.Shared_Preferences), Context.MODE_PRIVATE).getString(getString(R.string.Shared_Preferences_Key_Get_Current_Company_ID), null);
        rvSelectDevelopers = view.findViewById(R.id.rv_select_developer);
        rvSelectDevelopers.setHasFixedSize(true);
        rvSelectDevelopers.setLayoutManager(new LinearLayoutManager(getContext()));

        //adapterDevelopers = new Adapter_Select_Developers();
        getDevelopers("abc");

        btnSelectDevelopers = view.findViewById(R.id.btn_select_these_devs);
        btnSelectDevelopers.setBackgroundColor(getResources().getColor(R.color.colorPrimary));
        btnSelectDevelopers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (adapterDevelopers != null) {
                    btnSelectDevelopers.setEnabled(false);
                    DatabaseReference dbref = MyFireBase.PROJECTS_REFERENCE.child(Activity_AllProjects.companyKey).child(MainActivity.projectKey).child("Developers");
                    Toast.makeText(getContext(), "Selecting Developers for project.", Toast.LENGTH_SHORT).show();
                    for (final String str : adapterDevelopers.getCurrentList()) {

                        dbref.child(str).child("DeveloperId").setValue(str).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void aVoid) {
                                //Toast.makeText(, str+"Added ", Toast.LENGTH_SHORT).show();
                                Log.d("aaaaaaaaaaaaaaaa", "Value Is Set" + str);


                                String title = "ENROLLED IN PROJECT";
                                String body = "you were enrolled in project " + MainActivity.projectName;
                                MainActivity.sendNotificationToDeveloper(title, body, str);


                            }
                        });
                        Log.d("aaaaaaaaaa", "Setting dev id" + str);

                    }

                    mDialogDismissListener.onDismiss();
                    dismiss();

                }
            }
        });

        return view;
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

    private void getDevelopers(String reference) {

        MyFireBase.COMPANY_REFERENCE.child(currentCompanyKey).child("Developers").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                pgbSelectDevelopers.setVisibility(View.GONE);
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    //String approval = snapshot.child("Status").getValue(String.class);
                    if (snapshot.getValue().equals("Added")) {
                        selectedDevelopersKeys.add(snapshot.getKey());
                    }
                }
                if (selectedDevelopersKeys.size() >= 1) {
                    MyFireBase.DEVELOPERS_REFERENCE.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                                if (selectedDevelopersKeys.contains(snapshot.getKey())) {
                                    developersList.add(snapshot.getValue(Model_Developer.class));
                                    Model_Developer developer = snapshot.getValue(Model_Developer.class);
                                    Log.d("ppppppppppp", snapshot.toString());
                                }

                            }
                            adapterDevelopers = new Adapter_Select_Developers(developersList, new Adapter_Select_Developers.DeveloperOnClick() {
                                @Override
                                public void developerOnClick(int position, String id) {
                                    Toast.makeText(getContext(), "Postion" + position + "String ID..." + id, Toast.LENGTH_SHORT).show();
                                }
                            });
                            rvSelectDevelopers.setAdapter(adapterDevelopers);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {

                        }
                    });
                } else {
                    Toast.makeText(getContext(), "No developers are Registered for your Company", Toast.LENGTH_LONG).show();
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

    }

    public interface IOnDialogDismissListener {
        public void onDismiss();
    }
}

