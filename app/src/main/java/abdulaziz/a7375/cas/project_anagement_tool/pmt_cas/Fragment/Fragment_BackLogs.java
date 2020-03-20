package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.animation.Animator;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Canvas;
import android.os.Bundle;
import android.util.Log;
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
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Add_New_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_All_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Show_BackLog_detail;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_BackLogs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets.Bottom_Sheet_Assignee;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Dialogs.Common_Alerts;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator;

import static androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_DRAGGING;
import static androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_IDLE;
import static androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_SETTLING;

public class Fragment_BackLogs extends Fragment {
    private RecyclerView rv_all_backLogs;
    private Adapter_All_BackLogs mBackLogAdapter;
    private List<Model_BackLog> backLogsList = new ArrayList<>();
    private DatabaseReference mRef;
    private String projectKey;
    private ItemTouchHelper itemTouchHelper;
    private Dialog alertDialog;
    private LottieAnimationView lottieAnimationView;
    private HashMap<String, String> mapDevelopersImageUrl;
    ProgressBar pgb;
    ValueEventListener valueEventListener;
    ImageView backGroundImg;
    FloatingActionButton fabAddBackLog;

    @Nullable
    @Override
    public View onCreateView(@NonNull final LayoutInflater inflater, @Nullable final ViewGroup container, @Nullable Bundle savedInstanceState) {
        mRef = FirebaseDatabase.getInstance().getReference("PMT_CAS");
        mapDevelopersImageUrl = new HashMap<>();
        //downloads and saves its data upto 10mb
        mRef.keepSynced(true);
        projectKey = MainActivity.projectKey;
        Log.d("mytag", "inblf projectKey= " + MainActivity.projectKey);


        final View view = inflater.inflate(R.layout.fragment_backlogs, container, false);
        rv_all_backLogs = view.findViewById(R.id.rc_all_backlogs_container);
        rv_all_backLogs.setHasFixedSize(true);
        rv_all_backLogs.setLayoutManager(new LinearLayoutManager(view.getContext(), LinearLayoutManager.VERTICAL, false));
        rv_all_backLogs.addOnScrollListener(new RecyclerView.OnScrollListener(){
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy){
                Log.d("scrolling_state","DX...."+dx +"DY...."+dy);
                if (dy<0 && !fabAddBackLog.isShown())
                    fabAddBackLog.show();
                else if(dy>0 && fabAddBackLog.isShown())
                    fabAddBackLog.hide();
            }

            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }
        });

        pgb = view.findViewById(R.id.progress_bar);
        backGroundImg = view.findViewById(R.id.imageView8);
        backGroundImg.setVisibility(View.GONE);


        mBackLogAdapter = new Adapter_All_BackLogs(backLogsList, new Adapter_All_BackLogs.OnBackLogListener() {
            @Override
            public void onBackLogClick(int position) {
                Intent intent = new Intent(view.getContext(), Activity_Show_BackLog_detail.class);
                intent.putExtra("backLogKey", backLogsList.get(position).getBackLogId());
                intent.putExtra("projectKey", projectKey);
                intent.putExtra("assigneeId", backLogsList.get(position).getAssignee_id());
                startActivity(intent);
            }

            @Override
            public void onAssigneeClick(String backLogId, final int position) {
                Bottom_Sheet_Assignee assignee = new Bottom_Sheet_Assignee(backLogId, new Bottom_Sheet_Assignee.TaskAssignedListener() {
                    @Override
                    public void onTaskAssigned(String backLogId, String assigneeId, String developerThumbnail, String name) {

                        Log.d("mytagggggkkkk", backLogId + " :::::::::blid");
                        Log.d("mytagggggkkkk", backLogsList.get(position).getBackLogId() + " :::from list");
                        String title = "BACKLOG ASSIGNED";
                        String body = "hi, " + "you were assigned backlog " + backLogsList.get(position).getBackLogName() + "of project " + MainActivity.projectName + " in company " + MainActivity.companyName;
                        MainActivity.sendNotificationToDeveloper(title, body, assigneeId);

                    }
                }, true);
                assignee.show(Objects.requireNonNull(getActivity()).getSupportFragmentManager(), "Attachment_Bottom_Sheet");
            }
        });
        rv_all_backLogs.setAdapter(mBackLogAdapter);
        mBackLogAdapter.notifyDataSetChanged();
        fabAddBackLog = view.findViewById(R.id.fab_add_new_backlog);
        fabAddBackLog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), Activity_Add_New_BackLog.class);
                intent.putExtra("projectKey", projectKey);
                getContext().startActivity(intent);
            }
        });

        if (Activity_All_Companies.isCurrentUserAdmin) {
            createSwipeToDelete();
        } else {
            fabAddBackLog.hide();
        }


        attachListerner();

        return view;

    }

    private void createSwipeToDelete() {

        itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
                new RecyclerViewSwipeDecorator.Builder(getActivity(), c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                        //.addBackgroundColor(ContextCompat.getColor(MainActivity.this, R.color.colorPrimary))
                        .addSwipeLeftLabel("Details")
                        .addSwipeRightLabel("Delete")
                        .addSwipeLeftActionIcon(R.drawable.ic_info_black_24dp)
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

                    case ItemTouchHelper.LEFT:
                        //info
                        Toast.makeText(getActivity(), "left", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(getActivity(), Activity_Show_BackLog_detail.class);
                        intent.putExtra("backLogKey", backLogsList.get(viewHolder.getAdapterPosition()).getBackLogId());
                        intent.putExtra("projectKey", projectKey);
                        startActivity(intent);
                        mBackLogAdapter.notifyDataSetChanged();
                        break;
                    case ItemTouchHelper.RIGHT:
                        //show alert dialog to confirm delete

                        alertDialog = new Dialog(getActivity());
                        alertDialog.setContentView(R.layout.confirm_delete_alertdlg);
                        alertDialog.setCanceledOnTouchOutside(false);
                        lottieAnimationView = alertDialog.findViewById(R.id.lottieAnimation);
                        lottieAnimationView.setAnimation(R.raw.confirmdelete);
                        lottieAnimationView.loop(true);
                        Button btnConfirmDelete = alertDialog.findViewById(R.id.btnConfirm);
                        btnConfirmDelete.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                lottieAnimationView.setAnimation(R.raw.delete);
                                lottieAnimationView.playAnimation();

                                lottieAnimationView.addAnimatorListener(new Animator.AnimatorListener() {
                                    @Override
                                    public void onAnimationStart(Animator animator) {
                                        on_Confirm_delete(projectKey, viewHolder.getAdapterPosition());

                                    }

                                    @Override
                                    public void onAnimationEnd(Animator animator) {
                                    }

                                    @Override
                                    public void onAnimationCancel(Animator animator) {

                                    }

                                    @Override
                                    public void onAnimationRepeat(Animator animator) {

                                    }
                                });
                            }
                        });
                        Button btnCancel = alertDialog.findViewById(R.id.btnCancel);
                        btnCancel.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                mBackLogAdapter.notifyDataSetChanged();
                                alertDialog.dismiss();
                            }
                        });
                        alertDialog.create();
                        alertDialog.show();
                        break;
                }
            }
        });
        itemTouchHelper.attachToRecyclerView(rv_all_backLogs);

    }

    //
    private void on_Confirm_delete(String projectKey, final int adapterPos) {
        final String backLogId = backLogsList.get(adapterPos).getBackLogId();
        if (alertDialog != null) {
            TextView textView = alertDialog.findViewById(R.id.deleteAlertDlgBl);
            textView.setText("Please Wait..");
        }


        //listen to all attachments and delete one by one then delete this node of backLogs
        mRef.child("BackLogs").child(projectKey).child(backLogId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.hasChild("Attachments")) {
                    Log.d("attachmentsInBackLog", dataSnapshot + " ok? ");
                    for (DataSnapshot snapshot : dataSnapshot.child("Attachments").getChildren()) {
                        Log.d("attachmentUrlsss", snapshot.child("url").getValue() + " ");
                        //Delete all attachments one by one
                        StorageReference deleteImageRef = FirebaseStorage.getInstance().getReferenceFromUrl(snapshot.child("url").getValue().toString());
                        deleteImageRef.delete();
                    }
                    alertDialog.setTitle("All Attachments Deleted");
                    deleteInDataBase(backLogId);
                } else {

                    alertDialog.setTitle("No Attachment To Delete");
                    deleteInDataBase(backLogId);

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


    }

    public void deleteInDataBase(String backLogId) {

        mRef.child("BackLogs").child(projectKey).child(backLogId).removeValue().addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
                ///remove its attachments too

                alertDialog.dismiss();
                Toast.makeText(getActivity(), "Deleted", Toast.LENGTH_SHORT).show();
            }


        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                alertDialog.dismiss();
                Common_Alerts.ShowAlertDialog(getActivity(), "Error Cause ", e.getLocalizedMessage());
            }
        });
    }

    private void attachListerner() {
        backLogsList.clear();

        valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                backLogsList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Model_BackLog backLog = snapshot.child("BackLogProfile").getValue(Model_BackLog.class);
                    Log.d("backlogsnapp", snapshot + "=key  ");
                    Log.d("backlogsnapp", backLog + "=assigne id  ");

                    backLogsList.add(backLog);


                    //DataSnapshot snapshot1 = (DataSnapshot) snapshot.child("BackLogProfile").getValue();
                    assert backLog != null;
                    if (backLog.getAssignee_id() != null) {
                        mapDevelopersImageUrl.put(backLog.getAssignee_id(), "");
                    }
                }

                if (backLogsList.isEmpty()) {
                    rv_all_backLogs.setVisibility(View.GONE);
                    backGroundImg.setVisibility(View.VISIBLE);
                } else {

                    rv_all_backLogs.setVisibility(View.VISIBLE);
                    backGroundImg.setVisibility(View.GONE);
                }

                MyFireBase.DEVELOPERS_REFERENCE.addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            Model_Developer developer = snapshot.getValue(Model_Developer.class);
                            if (mapDevelopersImageUrl.containsKey(developer.getUid())) {
                                mapDevelopersImageUrl.put(developer.getUid(), developer.getDeveloperThumbnail());
                            }
                        }
                        pgb.setVisibility(View.GONE);
                        Adapter_All_BackLogs.setDeveloperImages(mapDevelopersImageUrl);
                        mBackLogAdapter.notifyDataSetChanged();

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {

                    }
                });
            }


            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        };

        mRef.child("BackLogs").child(projectKey).addValueEventListener(valueEventListener);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mRef.child("BackLogs").child(projectKey).removeEventListener(valueEventListener);
        Log.d("mytaggg", "on destroyview called");

    }

}