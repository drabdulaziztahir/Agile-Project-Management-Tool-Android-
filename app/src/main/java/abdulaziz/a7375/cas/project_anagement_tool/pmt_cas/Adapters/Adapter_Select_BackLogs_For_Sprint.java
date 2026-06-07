package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Show_BackLog_detail;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_Select_BackLogs_For_Sprint extends RecyclerView.Adapter<Adapter_Select_BackLogs_For_Sprint.All_BackLogs_ViewHolder> {
    private List<Model_BackLog> list_backlogs;
    private Context context;

    public Adapter_Select_BackLogs_For_Sprint(List<Model_BackLog> list_backlogs) {
        this.list_backlogs = list_backlogs;
    }

    @NonNull
    @Override
    public All_BackLogs_ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new All_BackLogs_ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.row_rv_select_backlog_for_sprint, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull final All_BackLogs_ViewHolder holder, final int position) {
        final Model_BackLog model__backLog = list_backlogs.get(position);
        holder.tvName.setText(model__backLog.getBackLogName());
        holder.tvDescription.setText(model__backLog.getDescription());
        holder.tvStatus.setText(model__backLog.getCurrentStatus());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                model__backLog.setSelected(!model__backLog.isSelected());
                if (model__backLog.isSelected()) {
                    holder.itemView.setBackgroundColor(context.getResources().getColor(R.color.color_light));
                } else {
                    holder.itemView.setBackgroundColor(context.getResources().getColor(R.color.white));

                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return list_backlogs.size();
    }

    public List<Model_BackLog> getSelectedBackLogs() {
        List<Model_BackLog> list = new ArrayList<>();
        for (Model_BackLog model : list_backlogs) {
            if (model.isSelected()) {
                list.add(model);
            }
        }
        return list;
    }

    public class All_BackLogs_ViewHolder extends RecyclerView.ViewHolder {

        TextView tvStatus, tvName, tvDescription;

        public All_BackLogs_ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_backlog_name);
            tvDescription = itemView.findViewById(R.id.tv_backlog_description);
            tvStatus = itemView.findViewById(R.id.tv_backlog_status);

            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    Model_BackLog model_backLog = list_backlogs.get(getAdapterPosition());

                    Intent intent = new Intent(context, Activity_Show_BackLog_detail.class);
                    intent.putExtra("name", model_backLog.getBackLogName());
                    intent.putExtra("description", model_backLog.getDescription());
                    //intent.putExtra("backlog_id", model_backLog.);
                    context.startActivity(intent);
                    return true;
                }
            });
        }
    }

}

