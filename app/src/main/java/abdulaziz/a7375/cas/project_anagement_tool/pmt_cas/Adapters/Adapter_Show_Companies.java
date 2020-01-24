package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.content.Intent;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_AllProjects;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Show_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_Show_Companies extends RecyclerView.Adapter<Adapter_Show_Companies.ViewHolder_Show_Companies> {
    private Context context;
    private List<Model_Company> companyList;

    public Adapter_Show_Companies(List<Model_Company> companyList) {
        this.companyList = companyList;
    }

    @NonNull
    @Override
    public ViewHolder_Show_Companies onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_rv_show_company, parent, false);
        return new ViewHolder_Show_Companies(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder_Show_Companies holder, int position) {
        Model_Company company = companyList.get(position);
        holder.tvName.setText(company.getName());
        holder.tvDescription.setText(company.getDescription());

        if (!company.getImageThumb().equals("")) {

            Glide.with(context)
                    .load(company.getImageThumb())
                    .apply(RequestOptions.placeholderOf(R.drawable.ic_project).error(R.drawable.ic_error_outline_black_24dp))
                    .into(holder.ivCompanyLogo);

        }

    }

    @Override
    public int getItemCount() {
        return companyList.size();
    }

    public class ViewHolder_Show_Companies extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        TextView tvName, tvDescription;
        ImageView ivCompanyLogo;

        public ViewHolder_Show_Companies(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.row_company_name);
            tvDescription = itemView.findViewById(R.id.row_company_description);
            ivCompanyLogo = itemView.findViewById(R.id.imageView2);

            itemView.setOnCreateContextMenuListener(this);
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(context, Activity_AllProjects.class);
                    intent.putExtra("companyKey", companyList.get(getAdapterPosition()).getDomainUnique());
                    intent.putExtra("adminKey", companyList.get(getAdapterPosition()).getAdminId());
                    context.startActivity(intent);
                }
            });
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            menu.setHeaderTitle("chose action");
            menu.add(getAdapterPosition(), 0, getAdapterPosition(), "Delete");
            menu.add(getAdapterPosition(), 1, getAdapterPosition(), "Update");
            menu.add(getAdapterPosition(), 2, getAdapterPosition(), "Cancel");
        }
    }
}
