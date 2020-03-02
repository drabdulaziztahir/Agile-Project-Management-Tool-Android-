package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Objects;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Dialogs.Common_Alerts;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Bottom_Sheet_MoveTo extends BottomSheetDialogFragment implements View.OnClickListener {

    private MoveToClickListener mListener;
    String backLogId;
    Context ctx;

    public Bottom_Sheet_MoveTo(String backLogId, Context context) {
        this.backLogId = backLogId;
        this.ctx = context;
    }


    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.move_to_todo_tasks:
                Toast.makeText(getContext(), "Moved to Todo Tasks", Toast.LENGTH_SHORT).show();
                MyFireBase.BACKLOGS_REFERENCE.child(MainActivity.projectKey).child(backLogId).child("BackLogProfile").child("currentStatus").setValue("Todo").addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        dismiss();
                    }
                });
                break;
            case R.id.move_to_in_progress_tasks:
                Toast.makeText(getContext(), "Moved to In-Progress tasks", Toast.LENGTH_SHORT).show();
                MyFireBase.BACKLOGS_REFERENCE.child(MainActivity.projectKey).child(backLogId).child("BackLogProfile").child("currentStatus").setValue("InProgress").addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        dismiss();
                    }
                });
                break;
            case R.id.move_to_done_tasks:
                AlertDialog dialog = new AlertDialog.Builder(getContext())
                        .setTitle("Please Confirm")
                        .setMessage("If BackLog is moved to 'Done' then its all sub_backLogs will be moved to 'Done' automatically")
                        .setCancelable(false)
                        .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(final DialogInterface dialog, int which) {
                                MyFireBase.BACKLOGS_REFERENCE.child(MainActivity.projectKey).child(backLogId).child("BackLogProfile").child("currentStatus").setValue("Done").addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void aVoid) {
                                        Toast.makeText(ctx, "Moved to Done Tasks", Toast.LENGTH_SHORT).show();
                                        moveSubBackLogsToDoneToo(backLogId);
                                    }
                                });
                            }
                        }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(final DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        }).create();
                dialog.show();


                break;
            default:
                Toast.makeText(ctx, "UnExpected Id", Toast.LENGTH_SHORT).show();
        }
        dismiss();
    }

    //moving all sub backlogs to done when parent backlog is moved to done
    private void moveSubBackLogsToDoneToo(final String backLogId) {

        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("BackLogs").child(MainActivity.projectKey).child(backLogId).child("SubBackLogs").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    if (dataSnapshot.hasChildren()) {
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {

                            FirebaseDatabase.getInstance().getReference("PMT_CAS").child("BackLogs").child(MainActivity.projectKey).child(backLogId).child("SubBackLogs").child(Objects.requireNonNull(snapshot.getKey())).child("status").setValue("done").addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {
                                    if (task.isSuccessful()) {
                                        Toast.makeText(ctx, "All Sub SackLogs Moved To Done", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
                        }

                    }

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull final LayoutInflater inflater, @Nullable final ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_dialog_move_to, container, false);
        LinearLayout todo_task = view.findViewById(R.id.move_to_todo_tasks);
        LinearLayout in_progress_task = view.findViewById(R.id.move_to_in_progress_tasks);
        LinearLayout done_task = view.findViewById(R.id.move_to_done_tasks);
        todo_task.setOnClickListener(this);
        in_progress_task.setOnClickListener(this);
        done_task.setOnClickListener(this);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
//        if (context instanceof MoveToClickListener) {
//            mListener = (MoveToClickListener) context;
//        } else {
//            //throw new RuntimeException(context.toString() + "Must implement ItemClickListener");
//        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    public interface MoveToClickListener {
        void onAttachmentItemClick(String item);
    }
}