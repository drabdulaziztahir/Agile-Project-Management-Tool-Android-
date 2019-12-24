package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class Adapter_All_BackLogs extends RecyclerView.Adapter<Adapter_All_BackLogs.All_BackLogs_ViewHolder> {
    private List<Model_BackLog> list_backlogs;
    private Context context;
    public Adapter_All_BackLogs(List<Model_BackLog> list_backlogs) {
        this.list_backlogs = list_backlogs;
    }

    @NonNull
    @Override
    public All_BackLogs_ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new All_BackLogs_ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.rc_show_all_backlogs, parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull final All_BackLogs_ViewHolder holder, final int position) {
        final Model_BackLog model__backLog = list_backlogs.get(position);
        holder.tvName.setText(model__backLog.getName());
        holder.tvDescription.setText(model__backLog.getDescription());
        holder.tvSerial.setText(String.valueOf(model__backLog.getSerialNo()));

        holder.ivExpand.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Log.d("aaaaaaaaaaaaa", "Is Selected" + model__backLog.isExpanded());
                model__backLog.setExpanded(!model__backLog.isExpanded());

                if (model__backLog.isExpanded())
                    holder.comments_container.setVisibility(View.VISIBLE);
                else
                    holder.comments_container.setVisibility(View.GONE);

                notifyItemChanged(position);

            }
        });
    }

    @Override
    public int getItemCount() {
        return list_backlogs.size();
    }

    public class All_BackLogs_ViewHolder extends RecyclerView.ViewHolder {

        TextView tvSerial, tvName, tvDescription;
        ImageView ivExpand;
        Button btnPost;
        View comments_container;

        public All_BackLogs_ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSerial = itemView.findViewById(R.id.tv_backlog_serial);
            tvName = itemView.findViewById(R.id.tv_backlog_name);
            tvDescription = itemView.findViewById(R.id.tv_backlog_description);
            ivExpand = itemView.findViewById(R.id.iv_toogle_expanded);
            btnPost = itemView.findViewById(R.id.btnPost);
            comments_container = itemView.findViewById(R.id.expanded_comment_container);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    context.startActivity(new Intent(context, Activity_Task.class));
                }
            });
        }
    }
}
