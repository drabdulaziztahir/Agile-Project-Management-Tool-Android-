package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_AllProjects;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_All_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Show_Developer_Detail;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_Developers;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Dialogs.Dialog_Select_Developers;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Fragment_Developers extends Fragment {
    FloatingActionButton fabAddDevelopers;
    Adapter_All_Developers adapterAllDevelopers;
    List<Model_Developer> list;
    ProgressBar pgb;
    ImageView ivBackGround;
    RecyclerView recyclerView;

    @Nullable
    @Override
    public View onCreateView(@NonNull final LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_developers, container, false);
        recyclerView = view.findViewById(R.id.rc_developers_container);
        fabAddDevelopers = view.findViewById(R.id.fabAddDevelopers);

        ivBackGround = view.findViewById(R.id.imageView9);
        // ivBackGround.setVisibility(View.VISIBLE);

        pgb = view.findViewById(R.id.progress_bar);
        list = new ArrayList<>();

        if (!Activity_All_Companies.isCurrentUserAdmin) {
            fabAddDevelopers.hide();
        }


        fabAddDevelopers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialog_Select_Developers dialog_select_developers = new Dialog_Select_Developers(new Dialog_Select_Developers.IOnDialogDismissListener() {
                    @Override
                    public void onDismiss() {
                        generateDevelopers();
                    }
                });
                dialog_select_developers.show(getFragmentManager(), "Getting_Company_Developers");

            }
        });

        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext(), LinearLayoutManager.VERTICAL, false));
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener(){
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy){
                Log.d("scrolling_state","DX...."+dx +"DY...."+dy);
                if (dy<0 && !fabAddDevelopers.isShown())
                    fabAddDevelopers.show();
                else if(dy>0 && fabAddDevelopers.isShown())
                    fabAddDevelopers.hide();
            }

            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }
        });
        adapterAllDevelopers = new Adapter_All_Developers(list, new Adapter_All_Developers.DeveloperOnClick() {
            @Override
            public void developerOnClick(int position, String id, String developerThumbnail, String name) {
                //Model_Developer developer= list.get
                Intent intent = new Intent(getContext(), Activity_Show_Developer_Detail.class);
                intent.putExtra("Uid", id);
                startActivity(intent);
            }
        });
        recyclerView.setAdapter(adapterAllDevelopers);

        //recyclerView.addItemDecoration(new DividerItemDecoration(view.getContext(),DividerItemDecoration.VERTICAL));
        return view;
    }

    private void generateDevelopers() {
        list.clear();
        if (MainActivity.projectKey != null) {
            MyFireBase.PROJECTS_REFERENCE.child(Activity_AllProjects.companyKey).child(MainActivity.projectKey).child("Developers").addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    list.clear();
                    pgb.setVisibility(View.GONE);
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Log.d("zzzzzzzzzzzzzz", "Getting project developers....snapshot key" + snapshot.getKey());
                        MyFireBase.DEVELOPERS_REFERENCE.child(snapshot.getKey()).addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                                Model_Developer developer = dataSnapshot.getValue(Model_Developer.class);
                                Log.d("xxxxxxxxx", "Developer details" + developer.getName() + developer.getDescription() + developer.getPhoneNumber() + developer.getUid());
                                list.add(developer);

                                if (list.isEmpty()) {
                                    ivBackGround.setVisibility(View.VISIBLE);
                                    recyclerView.setVisibility(View.GONE);
                                } else {
                                    recyclerView.setVisibility(View.VISIBLE);
                                    ivBackGround.setVisibility(View.GONE);
                                }
                                adapterAllDevelopers.notifyDataSetChanged();
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError databaseError) {

                            }
                        });
                    }
                    
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                }
            });
        } else
            Toast.makeText(getContext(), "Project Key null", Toast.LENGTH_SHORT).show();


        if (list.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            ivBackGround.setVisibility(View.VISIBLE);
        }

    }

    @Override
    public void onResume() {
        generateDevelopers();
        super.onResume();
    }

    @Override
    public boolean onContextItemSelected(@NonNull final MenuItem item) {
        super.onContextItemSelected(item);
        if (item.getItemId() == 0) {
            MyFireBase.PROJECTS_REFERENCE.child(Activity_AllProjects.companyKey).child(MainActivity.projectKey).child("Developers").child(list.get(item.getOrder()).getUid()).removeValue().addOnSuccessListener(new OnSuccessListener<Void>() {
                @Override
                public void onSuccess(Void aVoid) {
                    Toast.makeText(getContext(), "Removed from project.", Toast.LENGTH_SHORT).show();

                    list.remove(item.getOrder());
                    adapterAllDevelopers.notifyDataSetChanged();

                    if (list.isEmpty()) {
                        Log.d("kkkkkkllll", "emptylist");
                        ivBackGround.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        Log.d("kkkkkkllll", "not emptylist");

                        recyclerView.setVisibility(View.VISIBLE);
                        ivBackGround.setVisibility(View.GONE);
                    }
                }
            });
            return true;
        } else {
            return false;
        }
    }
}
