package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_Show_BackLogs_Active_Sprint extends RecyclerView.Adapter<Adapter_Show_BackLogs_Active_Sprint.ViewHolder_Show_BackLog> {

    @NonNull
    @Override
    public ViewHolder_Show_BackLog onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_rv_show_backlogs_active_sprint, null);
        return new ViewHolder_Show_BackLog(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder_Show_BackLog holder, int position) {

    }

    @Override
    public int getItemCount() {
        return 0;
    }

    public class ViewHolder_Show_BackLog extends RecyclerView.ViewHolder {
        TextView tvBackLogHeading, tvBackLogDescription, tvBackLogAssigneeName, tvBackLogStatus;
        ImageView ivAssignee;

        public ViewHolder_Show_BackLog(@NonNull View itemView) {
            super(itemView);
            tvBackLogHeading = itemView.findViewById(R.id.tvBackLogHeading);
            tvBackLogDescription = itemView.findViewById(R.id.tvBackLogDescription);
            tvBackLogAssigneeName = itemView.findViewById(R.id.tvAssigneeName);
            tvBackLogStatus = itemView.findViewById(R.id.tvBackLogStatus);
            ivAssignee = itemView.findViewById(R.id.iv_assignee);
            //itemView.findViewById(R.id.);


        }
    }
}
