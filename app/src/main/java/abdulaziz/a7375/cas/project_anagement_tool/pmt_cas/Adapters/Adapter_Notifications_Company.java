package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Collections;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Notifications;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_Notifications_Company extends RecyclerView.Adapter<Adapter_Notifications_Company.MyViewHolder> {

    Context context;
    List<Model_Notifications> model_notificationsList;
    onItemClick onITEMCLICK;

    public void setOnITEMCLICK(onItemClick onITEMCLICK) {
        this.onITEMCLICK = onITEMCLICK;
    }

    public interface onItemClick {
        void onAcceptClick(int position, View view);

        //  void onDeclineClick(int position, View view);
    }

    public Adapter_Notifications_Company(List<Model_Notifications> model_notificationsList) {
        this.model_notificationsList = model_notificationsList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.rv_row_notifications, parent, false);
        context = parent.getContext();
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, final int position) {

        Model_Notifications model_notifications = model_notificationsList.get(position);

        Log.d("tagggggg", model_notifications.getTitle() + "  " + model_notifications.getBody());
        holder.title.setText(model_notifications.getTitle());
        holder.body.setText(model_notifications.getBody());

        switch (model_notifications.isFlag()) {

            case "added":
                holder.btnManageRequests.setText("Accepted");
                holder.btnManageRequests.setOnClickListener(null);
                break;
            case "requested":

                holder.btnManageRequests.setText("Manage Requests");
                holder.btnManageRequests.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        onITEMCLICK.onAcceptClick(position, v);
                    }
                });
                break;
            case "denied":
                holder.btnManageRequests.setText("Denied");
                holder.btnManageRequests.setOnClickListener(null);
                break;
            default:
                holder.btnManageRequests.setVisibility(View.GONE);
                break;
        }
    }

    @Override
    public int getItemCount() {
        return model_notificationsList.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {
        TextView title, body;
        TextView btnManageRequests;
        CardView crdViewLayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvRowNotificationTitle);
            body = itemView.findViewById(R.id.tvRowNotificationBody);
            btnManageRequests = itemView.findViewById(R.id.btn_manage_requests);
            crdViewLayout = itemView.findViewById(R.id.cardViewNotifications);

        }


    }
}
