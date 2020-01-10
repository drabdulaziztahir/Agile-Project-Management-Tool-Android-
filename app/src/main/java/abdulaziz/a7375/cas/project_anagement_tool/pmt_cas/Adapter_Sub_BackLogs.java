package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class Adapter_Sub_BackLogs extends RecyclerView.Adapter<Adapter_Sub_BackLogs.MyViewHolder> {

    Context context;
    List<Model_sub_back_logs> model_sub_back_logsList;

    public Adapter_Sub_BackLogs(Context context, List<Model_sub_back_logs> model_sub_back_logsList) {
        this.context = context;
        this.model_sub_back_logsList = model_sub_back_logsList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_rv_sub_back_logs, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        Model_sub_back_logs model_sub_back_logs = model_sub_back_logsList.get(position);
        holder.tvTitle.append(model_sub_back_logs.getTitle());
        holder.tvDescrition.setText(model_sub_back_logs.getDescription());
        switch (model_sub_back_logs.getStatus()) {
            case "start":
                holder.tvStatus.setText("todo");
                holder.tvStatus.setBackgroundColor(Color.YELLOW);
                break;
            case "progress":

                holder.tvStatus.setText("in progress");
                holder.tvStatus.setBackgroundColor(Color.RED);
                break;
            case "done":
                holder.tvStatus.setText("done");
                holder.tvStatus.setBackgroundColor(Color.GREEN);

                break;

            default:
                break;
        }

    }

    @Override
    public int getItemCount() {
        return model_sub_back_logsList.size();
    }


    class MyViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle, tvDescrition, tvStatus;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle_Act_Sub_backLog);
            tvDescrition = itemView.findViewById(R.id.description_Act_Sub_backLog);
            tvStatus = itemView.findViewById(R.id.tvStatus_Act_Sub_backLog);

        }
    }

}
