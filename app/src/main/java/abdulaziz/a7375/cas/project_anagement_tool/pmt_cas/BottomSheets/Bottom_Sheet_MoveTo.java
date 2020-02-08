package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Bottom_Sheet_MoveTo extends BottomSheetDialogFragment implements View.OnClickListener {

    private MoveToClickListener mListener;
    String backLogId;

    public Bottom_Sheet_MoveTo(String backLogId) {
        this.backLogId = backLogId;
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
                Toast.makeText(getContext(), "Moved to Done tasks", Toast.LENGTH_SHORT).show();
                MyFireBase.BACKLOGS_REFERENCE.child(MainActivity.projectKey).child(backLogId).child("BackLogProfile").child("currentStatus").setValue("Done").addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        dismiss();
                    }
                });
                break;
            default:
                Toast.makeText(getContext(), "UnExpected Id", Toast.LENGTH_SHORT).show();
        }
        dismiss();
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