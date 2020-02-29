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
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_User_Request;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_Manage_Developer_Requests extends RecyclerView.Adapter<Adapter_Manage_Developer_Requests.ViewHolder_Manage_Develoeprs> {
    List<Model_User_Request> list;
    String companyKey;
    Context context;
    IUserRequestHandler iUserRequestHandler;

    public Adapter_Manage_Developer_Requests(List<Model_User_Request> list, String companyKey, IUserRequestHandler iUserRequestHandler) {
        this.list = list;
        this.companyKey = companyKey;
        this.iUserRequestHandler = iUserRequestHandler;
    }

    @NonNull
    @Override
    public ViewHolder_Manage_Develoeprs onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.rv_row_manage_developer_request, parent, false);
        context = parent.getContext();
        return new ViewHolder_Manage_Develoeprs(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder_Manage_Develoeprs holder, int position) {
        Model_User_Request request = list.get(position);
        holder.tvName.setText(request.getName());
        if (request.isRequestedForSubAdmin()){
            holder.tvIsScrumRequest.setText("SCRUM MASTER REQUEST");
        }
        else {

            holder.tvIsScrumRequest.setText("DEVELOPER REQUEST");

        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder_Manage_Develoeprs extends RecyclerView.ViewHolder {
        Button btnAccept, btnDecline;
        TextView tvName, tvStatus, tvIsScrumRequest;

        public ViewHolder_Manage_Develoeprs(@NonNull View itemView) {
            super(itemView);
            btnAccept = itemView.findViewById(R.id.btn_accept_developer_request);
            btnDecline = itemView.findViewById(R.id.btn_decline_developer_request);
            tvName = itemView.findViewById(R.id.rv_row_manage_developer_tvname);
            tvStatus = itemView.findViewById(R.id.rv_row_manage_developer_tvstatus);
            tvIsScrumRequest = itemView.findViewById(R.id.tv_request_scrum_master);

            btnAccept.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    iUserRequestHandler.onAccept(list.get(getAdapterPosition()));
                }
            });

            btnDecline.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    iUserRequestHandler.onReject(list.get(getAdapterPosition()));
                }
            });
        }
    }
    public interface IUserRequestHandler{
        public void onAccept(Model_User_Request modelUserRequest);
        public void onReject(Model_User_Request modelUserRequest);
    }
}
