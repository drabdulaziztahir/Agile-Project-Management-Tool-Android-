package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets.Bottom_Sheet_Select_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_All_Companies extends RecyclerView.Adapter<Adapter_All_Companies.Companies_ViewHolder> {
    List<Model_Company> list;
    Context context;
    Bottom_Sheet_Select_Company.ItemClickListener listener;

    public Adapter_All_Companies(List<Model_Company> list, Bottom_Sheet_Select_Company.ItemClickListener mItemClickListener) {
        this.list = list;
        listener = mItemClickListener;

    }

    @NonNull
    @Override
    public Companies_ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.rc_row_select_company,parent , false);
        return new Companies_ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Companies_ViewHolder holder, int position) {
        Model_Company company = list.get(position);
        //Log.d("yyyyyyy","POsition adapter"+position);
        //Log.d("yyyyyyy",company.getDomainUnique());
        holder.tvCompanyName.setText(company.getName());

        holder.tvCompanyDescription.setText(company.getDescription());

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class Companies_ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCompanyName, tvCompanyDescription;

        //ImageView ivCompanyLogo;
        public Companies_ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCompanyName = itemView.findViewById(R.id.textView43);
            tvCompanyDescription = itemView.findViewById(R.id.textView44);

            //ivCompanyLogo = itemView.findViewById(R.id.imageView3);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Model_Company company = list.get(getAdapterPosition());
                    listener.onItemClick(company.getDomainUnique(), company.getName());
                }
            });
        }
    }
}
