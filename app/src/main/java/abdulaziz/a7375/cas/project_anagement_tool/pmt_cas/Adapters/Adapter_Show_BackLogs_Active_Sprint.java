package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_Show_BackLogs_Active_Sprint extends RecyclerView.Adapter<Adapter_Show_BackLogs_Active_Sprint.ViewHolder_Show_BackLog> {
    private List<Model_BackLog> backLogList;
    private Context context;
    public static Map<String, String> mapDeveloperImageUrl;

    public Adapter_Show_BackLogs_Active_Sprint(List<Model_BackLog> backLogList, Context context) {
        this.backLogList = backLogList;
        Log.d("xxxxxxxxxxxx","Adapter called"+backLogList.size());
        this.context = context;
    }

    public static void setDeveloperImages(HashMap<String,String> map){
        mapDeveloperImageUrl = map;
    }


    @NonNull
    @Override
    public ViewHolder_Show_BackLog onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_rv_show_backlogs_active_sprint, parent,false);
        return new ViewHolder_Show_BackLog(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder_Show_BackLog holder, int position) {
        Model_BackLog backLog = backLogList.get(position);
        holder.tvBackLogHeading.setText(backLog.getBackLogName());
        holder.tvBackLogDescription.setText(backLog.getDescription());
        holder.tvBackLogStatus.setText(backLog.getCurrentStatus());
        //holder.tvBackLogAssigneeName.setText(backLog.getass);
        Log.d("aaaaaaaaaaaaaaaaaaa",backLog.getBackLogName()+backLog.getCurrentStatus()+backLog.getAssignee_id()+backLog.getAssignee_thumbnail());
        if (!backLog.getAssignee_thumbnail().isEmpty()){
            Glide.with(context)
                    .load(getImage(backLog.getAssignee_id()))
                    .into(holder.ivAssignee);
        }else{
            holder.ivAssignee.setImageDrawable(context.getDrawable(R.drawable.ic_person));
        }
        if (backLog.getCurrentStatus().equalsIgnoreCase("ToDo")){
            holder.cardStatus.setCardBackgroundColor(context.getResources().getColor(R.color.todoTask));
        }else if (backLog.getCurrentStatus().equalsIgnoreCase("InProgress")){
            holder.cardStatus.setCardBackgroundColor(context.getResources().getColor(R.color.inProgressTask));
        }else {
            //Done Task
            holder.cardStatus.setCardBackgroundColor(context.getResources().getColor(R.color.doneTask));
        }

    }
    public String getImage(String developerKey){
        return mapDeveloperImageUrl.get(developerKey);
    }

    @Override
    public int getItemCount() {
        return backLogList.size();
    }

    public class ViewHolder_Show_BackLog extends RecyclerView.ViewHolder {
        TextView tvBackLogHeading, tvBackLogDescription, tvBackLogAssigneeName, tvBackLogStatus;
        ImageView ivAssignee;
        CardView cardStatus;

        public ViewHolder_Show_BackLog(@NonNull View itemView) {
            super(itemView);
            tvBackLogHeading = itemView.findViewById(R.id.tvBackLogHeading);
            tvBackLogDescription = itemView.findViewById(R.id.tvBackLogDescription);
            tvBackLogAssigneeName = itemView.findViewById(R.id.tvAssigneeName);
            tvBackLogStatus = itemView.findViewById(R.id.tvBackLogStatus);
            ivAssignee = itemView.findViewById(R.id.ivAssignee);
            cardStatus = itemView.findViewById(R.id.card_status);
        }
    }
}
