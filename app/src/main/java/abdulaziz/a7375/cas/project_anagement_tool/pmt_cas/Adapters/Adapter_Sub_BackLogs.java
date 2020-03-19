package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.os.Build;
import android.util.Log;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Sub_BackLogs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_sub_back_logs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_Sub_BackLogs extends RecyclerView.Adapter<Adapter_Sub_BackLogs.MyViewHolder> {

    Context context;
    List<Model_sub_back_logs> model_sub_back_logsList;
    boolean isForDetails;


    FirebaseDatabase database = FirebaseDatabase.getInstance();
    DatabaseReference mRef = database.getReference("PMT_CAS");

    public Adapter_Sub_BackLogs(Context context, List<Model_sub_back_logs> model_sub_back_logsList, boolean isForDetails) {
        this.context = context;
        this.model_sub_back_logsList = model_sub_back_logsList;
        this.isForDetails = isForDetails;
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_rv_sub_back_logs, parent, false);
        return new MyViewHolder(view);
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        Model_sub_back_logs model_sub_back_logs = model_sub_back_logsList.get(position);
        holder.tvTitle.setText(model_sub_back_logs.getTitle());
        holder.tvDescrition.setText(model_sub_back_logs.getDescription());
        switch (model_sub_back_logs.getStatus()) {
            case "todo":
                holder.spinnerStatus.setSelection(0);
                holder.cardView.setCardBackgroundColor(context.getResources().getColor(R.color.todoTask));
                break;
            case "inprogress":
                holder.cardView.setCardBackgroundColor(context.getResources().getColor(R.color.doneTask));
                holder.spinnerStatus.setSelection(1);
                break;
            case "done":
                holder.cardView.setCardBackgroundColor(context.getResources().getColor(R.color.inProgressTask));
                holder.spinnerStatus.setSelection(2);
                break;

            default:
                break;
        }

    }

    @Override
    public int getItemCount() {
        return model_sub_back_logsList.size();
    }


    @RequiresApi(api = Build.VERSION_CODES.M)
    class MyViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {

        TextView tvTitle, tvDescrition;
        AppCompatSpinner spinnerStatus;
        CardView cardView;
        LinearLayout linearLayout;

        public MyViewHolder(@NonNull final View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle_Act_Sub_backLog);
            tvDescrition = itemView.findViewById(R.id.description_Act_Sub_backLog);
            spinnerStatus = itemView.findViewById(R.id.spinnerStatus_Act_Sub_backLog);
            spinnerStatus.setEnabled(false);

            cardView = itemView.findViewById(R.id.card_View_Act_Sub_backLog);
            linearLayout = itemView.findViewById(R.id.linearParentViewRowSubBl);


            final List<String> statusList = new ArrayList<String>();
            statusList.add("ToDO");
            statusList.add("in Progress");
            statusList.add("Done");

            ArrayAdapter<String> stringArrayAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, statusList);

            spinnerStatus.setAdapter(stringArrayAdapter);
            if (isForDetails) {
                if (Activity_Sub_BackLogs.assigneeId.equals(FirebaseAuth.getInstance().getUid()) || MainActivity.isCurrentUserSubAdmin || MainActivity.isCurrentUserAdmin) {
                    itemView.setOnCreateContextMenuListener(this);
                    spinnerStatus.setEnabled(true);
                    spinnerStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                            switch (i) {
                                case 0:
                                    Activity_Sub_BackLogs.adapterPositionToChangeStatus = getAdapterPosition();
                                    //todoo  //update in firebase and in list
                                    Log.d("mytag", "bid in change status todo" + Activity_Sub_BackLogs.backLogKey);
                                    mRef.child("BackLogs").child(Activity_Sub_BackLogs.projectKey).child(Activity_Sub_BackLogs.backLogKey).child("SubBackLogs").child(model_sub_back_logsList.get(getAdapterPosition()).getId()).child("status").setValue("todo");
                                    cardView.setCardBackgroundColor(context.getResources().getColor(R.color.todoTask));
                                    linearLayout.setBackgroundColor(context.getResources().getColor(R.color.todoTask));
                                    break;
                                case 1://progesss
                                    Activity_Sub_BackLogs.adapterPositionToChangeStatus = getAdapterPosition();
                                    Log.d("mytag", "bid in change status inprogress" + Activity_Sub_BackLogs.backLogKey);
                                    mRef.child("BackLogs").child(Activity_Sub_BackLogs.projectKey).child(Activity_Sub_BackLogs.backLogKey).child("SubBackLogs").child(model_sub_back_logsList.get(getAdapterPosition()).getId()).child("status").setValue("inprogress");
                                    linearLayout.setBackgroundColor(context.getResources().getColor(R.color.doneTask));
                                    cardView.setCardBackgroundColor(context.getResources().getColor(R.color.doneTask));

                                    break;
                                case 2:///done
                                    Activity_Sub_BackLogs.adapterPositionToChangeStatus = getAdapterPosition();
                                    Log.d("mytag", "bid in change status done" + Activity_Sub_BackLogs.backLogKey);
                                    mRef.child("BackLogs").child(Activity_Sub_BackLogs.projectKey).child(Activity_Sub_BackLogs.backLogKey).child("SubBackLogs").child(model_sub_back_logsList.get(getAdapterPosition()).getId()).child("status").setValue("done");
                                    cardView.setCardBackgroundColor(context.getResources().getColor(R.color.inProgressTask));
                                    linearLayout.setBackgroundColor(context.getResources().getColor(R.color.inProgressTask));
                                    break;
                                default:
                                    break;

                            }
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> adapterView) {

                        }
                    });
                }
            }
        }


        @Override
        public void onCreateContextMenu(ContextMenu contextMenu, View view, ContextMenu.ContextMenuInfo contextMenuInfo) {

            contextMenu.setHeaderTitle("chose action");
            contextMenu.add(getAdapterPosition(), 0, getAdapterPosition(), "Delete");
            contextMenu.add(getAdapterPosition(), 1, getAdapterPosition(), "Update");
            contextMenu.add(getAdapterPosition(), 2, getAdapterPosition(), "Cancel");


        }
    }

}
