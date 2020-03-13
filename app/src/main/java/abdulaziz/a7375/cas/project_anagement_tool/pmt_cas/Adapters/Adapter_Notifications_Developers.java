package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Collections;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Notifications;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_Notifications_Developers extends RecyclerView.Adapter<Adapter_Notifications_Developers.MyViewHolder> {

    List<Model_Notifications> model_notificationsList;
    Context ctx;

    public Adapter_Notifications_Developers(List<Model_Notifications> model_notificationsList) {

        Collections.reverse(model_notificationsList);

        for(Model_Notifications str:model_notificationsList){

            Log.d("lklklk",str.getTitle());
        }

        this.model_notificationsList = model_notificationsList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.rv_notifications_developers, parent, false);

        ctx = parent.getContext();
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Model_Notifications model_notifications = model_notificationsList.get(position);
        holder.tvTitle.setText(model_notifications.getTitle());
        holder.tvBody.setText(model_notifications.getBody());

    }

    @Override
    public int getItemCount() {
        return model_notificationsList.size();
    }


    class MyViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle, tvBody;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.rv_tv_title_notification_developers);
            tvBody = itemView.findViewById(R.id.rv_tv_body_notification_developers);
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    AlertDialog alertDialog = new AlertDialog.Builder(ctx)
                            .setTitle(model_notificationsList.get(getAdapterPosition()).getTitle())
                            .setMessage(model_notificationsList.get(getAdapterPosition()).getBody())
                            .setCancelable(false)
                            .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    dialog.dismiss();
                                }
                            }).create();
                    alertDialog.show();

                }
            });

        }


    }


}
