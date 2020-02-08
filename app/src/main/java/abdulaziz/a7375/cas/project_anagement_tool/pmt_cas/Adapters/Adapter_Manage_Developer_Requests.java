package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.app.ProgressDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnSuccessListener;

import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_Manage_Developer_Requests extends RecyclerView.Adapter<Adapter_Manage_Developer_Requests.ViewHolder_Manage_Develoeprs> {
    List<Model_Developer> list;

    public Adapter_Manage_Developer_Requests(List<Model_Developer> list, String companyKey) {
        this.list = list;
        this.companyKey = companyKey;
    }

    String companyKey;
    Context context;


    @NonNull
    @Override
    public ViewHolder_Manage_Develoeprs onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.rv_row_manage_developer_request, parent, false);
        context = parent.getContext();
        return new ViewHolder_Manage_Develoeprs(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder_Manage_Develoeprs holder, int position) {
        Model_Developer developer = list.get(position);
        holder.tvName.setText(developer.getName());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder_Manage_Develoeprs extends RecyclerView.ViewHolder {
        Button btnAccept, btnDecline;
        TextView tvName, tvStatus;

        public ViewHolder_Manage_Develoeprs(@NonNull View itemView) {
            super(itemView);
            btnAccept = itemView.findViewById(R.id.btn_accept_developer_request);
            btnDecline = itemView.findViewById(R.id.btn_decline_developer_request);
            tvName = itemView.findViewById(R.id.rv_row_manage_developer_tvname);
            tvStatus = itemView.findViewById(R.id.rv_row_manage_developer_tvstatus);

            btnAccept.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final ProgressDialog dialog = new ProgressDialog(context);
                    dialog.show();
                    MyFireBase.COMPANY_REFERENCE.child(companyKey).child("Developers").child(list.get(getAdapterPosition()).getUid()).setValue("Added").addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void aVoid) {
                            Toast.makeText(context, "Added to your Company", Toast.LENGTH_SHORT).show();
                            list.remove(getAdapterPosition());
                            notifyItemRemoved(getAdapterPosition());
                            dialog.dismiss();
                        }
                    });
                }
            });

            btnDecline.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final ProgressDialog dialog = new ProgressDialog(context);
                    dialog.show();
                    MyFireBase.COMPANY_REFERENCE.child(companyKey).child("Developers").child(list.get(getAdapterPosition()).getUid()).setValue("Rejected").addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void aVoid) {
                            Toast.makeText(context, "Rejected", Toast.LENGTH_SHORT).show();
                            list.remove(getAdapterPosition());
                            notifyItemRemoved(getAdapterPosition());
                            dialog.dismiss();
                        }
                    });
                }
            });
        }
    }
}
