package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.UtilityClasses.ItemTouchHelperAdapter;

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
        return new All_BackLogs_ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.rc_select_backlog_for_sprint, parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull final All_BackLogs_ViewHolder holder, final int position) {
        final Model_BackLog model__backLog = list_backlogs.get(position);
        holder.tvName.setText(model__backLog.getName());
        holder.tvDescription.setText(model__backLog.getDescription());
        holder.tvSerial.setText(String.valueOf(model__backLog.getSerialNo()));

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                model__backLog.setSelected(!model__backLog.isSelected());
                if (model__backLog.isSelected()){
                    holder.itemView.setBackgroundColor(context.getResources().getColor(R.color.color_light));
                }else{
                    holder.itemView.setBackgroundColor(context.getResources().getColor(R.color.white));
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return list_backlogs.size();
    }

    public class All_BackLogs_ViewHolder extends RecyclerView.ViewHolder {

        TextView tvSerial, tvName, tvDescription;

        public All_BackLogs_ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSerial = itemView.findViewById(R.id.tv_backlog_serial);
            tvName = itemView.findViewById(R.id.tv_backlog_name);
            tvDescription = itemView.findViewById(R.id.tv_backlog_description);

            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    context.startActivity(new Intent(context, Activity_Show_BackLog_detail.class));
                    return true;
                }
            });
        }
    }

}

