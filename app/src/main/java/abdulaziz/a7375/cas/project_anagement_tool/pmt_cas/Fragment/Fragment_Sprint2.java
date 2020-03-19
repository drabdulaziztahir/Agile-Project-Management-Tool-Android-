package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.animation.Animator;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Show_BackLog_detail;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_Sprints;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Sprint;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator;

public class Fragment_Sprint2 extends Fragment {
    List<Model_Sprint> sprintList;
    RecyclerView rvSprints;
    ProgressBar progressBar;
    ImageView ivBackGround;
    Adapter_All_Sprints adapter;
    ItemTouchHelper itemTouchHelper;
    Dialog alertDialog;
    private LottieAnimationView lottieAnimationView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sprint_2, null);
        rvSprints = view.findViewById(R.id.rv_all_sprints);
        progressBar = view.findViewById(R.id.progress_bar);
        ivBackGround = view.findViewById(R.id.imageView10);
        rvSprints.setHasFixedSize(true);
        rvSprints.setLayoutManager(new LinearLayoutManager(getContext()));
        sprintList = new ArrayList<>();
        adapter = new Adapter_All_Sprints(sprintList);
        rvSprints.setAdapter(adapter);
        return view;
    }


    @Override
    public void onResume() {
        super.onResume();
        attachListener();
    }


    private void createSwipeToDelete() {

        itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {
            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
                new RecyclerViewSwipeDecorator.Builder(getActivity(), c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                        //.addBackgroundColor(ContextCompat.getColor(MainActivity.this, R.color.colorPrimary))
//                        .addSwipeLeftLabel("Details")
//                        .addSwipeLeftActionIcon(R.drawable.ic_info_black_24dp)
                        .addSwipeRightLabel("Delete")
                        .addSwipeRightActionIcon(R.drawable.ic_delete_sweep_black_24dp)
                        .setIconHorizontalMargin(20)
                        .create()
                        .decorate();

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull final RecyclerView.ViewHolder viewHolder, int direction) {
                switch (direction) {

                    case ItemTouchHelper.RIGHT:
                        //show alert dialog to confirm delete

                        alertDialog = new Dialog(getActivity());
                        alertDialog.setContentView(R.layout.confirm_delete_alertdlg);
                        alertDialog.setCanceledOnTouchOutside(false);
                        lottieAnimationView = alertDialog.findViewById(R.id.lottieAnimation);
                        lottieAnimationView.setAnimation(R.raw.confirmdelete);
                        lottieAnimationView.loop(true);
                        final Button btnCancel = alertDialog.findViewById(R.id.btnCancel);
                        btnCancel.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                adapter.notifyDataSetChanged();
                                alertDialog.dismiss();
                            }
                        });
                        final Button btnConfirmDelete = alertDialog.findViewById(R.id.btnConfirm);
                        btnConfirmDelete.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                TextView textView = alertDialog.findViewById(R.id.deleteAlertDlgBl);
                                textView.setText("Please Wait");
                                lottieAnimationView.setAnimation(R.raw.delete);
                                lottieAnimationView.playAnimation();
                                btnConfirmDelete.setVisibility(View.GONE);
                                btnCancel.setVisibility(View.GONE);

                                lottieAnimationView.addAnimatorListener(new Animator.AnimatorListener() {
                                    @Override
                                    public void onAnimationStart(Animator animator) {

                                    }

                                    @Override
                                    public void onAnimationEnd(Animator animator) {
                                    }

                                    @Override
                                    public void onAnimationCancel(Animator animator) {

                                    }

                                    @Override
                                    public void onAnimationRepeat(Animator animator) {
                                        confirmDelete(sprintList.get(viewHolder.getAdapterPosition()).getId(), viewHolder.getAdapterPosition());

                                    }
                                });
                            }
                        });

                        alertDialog.create();
                        alertDialog.show();
                        break;
                }
            }
        });
        itemTouchHelper.attachToRecyclerView(rvSprints);

    }

    private void confirmDelete(String sprintId, final int adapterPosition) {
        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Sprints").child(MainActivity.projectKey).child(sprintId).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {

                if (task.isSuccessful()) {


                    sprintList.remove(adapterPosition);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(getActivity(), "Sprint Deleted", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getActivity(), "Deletion Failed " + task.getException(), Toast.LENGTH_SHORT).show();
                }


                alertDialog.dismiss();


            }
        });

    }


    private void attachListener() {


        MyFireBase.SPRINTS_REFERENCE.child(MainActivity.projectKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                sprintList.clear();
                progressBar.setVisibility(View.GONE);
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Model_Sprint sprint = snapshot.child("SprintInfo").getValue(Model_Sprint.class);

                    sprint.getId();
                    sprint.getHeading();
                    sprintList.add(sprint);
                }

                if (sprintList.isEmpty()) {
                    rvSprints.setVisibility(View.GONE);
                    ivBackGround.setVisibility(View.VISIBLE);
                } else {

                    rvSprints.setVisibility(View.VISIBLE);
                    ivBackGround.setVisibility(View.GONE);
                    if (MainActivity.isCurrentUserSubAdmin || MainActivity.isCurrentUserAdmin) {
                        createSwipeToDelete();
                    }

                }
                adapter.notifyDataSetChanged();

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


    }

}
