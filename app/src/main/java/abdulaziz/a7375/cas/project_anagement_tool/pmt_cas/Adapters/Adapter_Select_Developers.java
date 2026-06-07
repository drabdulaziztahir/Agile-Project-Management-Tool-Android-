package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;


import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import de.hdodenhof.circleimageview.CircleImageView;

public class Adapter_Select_Developers extends RecyclerView.Adapter<Adapter_Select_Developers.Select_Developers_ViewHolder> {
    List<Model_Developer> list;
    private Context context;
    private DeveloperOnClick mDeveloperOnClick;

    public Adapter_Select_Developers(List<Model_Developer> list, DeveloperOnClick mDeveloperOnClick) {
        this.list = list;
        this.mDeveloperOnClick = mDeveloperOnClick;
    }

    public interface DeveloperOnClick {
        void developerOnClick(int position, String id);
    }

    @NonNull
    @Override
    public Select_Developers_ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new Select_Developers_ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.row_rv_select_developers, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull final Select_Developers_ViewHolder holder, final int position) {
        final Model_Developer developer = list.get(position);
        holder.tvName.setText(developer.getName());
        holder.tvDescription.setText(developer.getName());

        if (!developer.getDeveloperThumbnail().isEmpty()) {
            Glide.with(context).load(developer.getDeveloperThumbnail()).into(holder.iv_developer_picture);
        } else {
            holder.iv_developer_picture.setImageDrawable(context.getResources().getDrawable(R.drawable.person, null));
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                developer.setSelected(!developer.isSelected());
                if (developer.isSelected()) {
                    Toast.makeText(context, "Added to Project", Toast.LENGTH_SHORT).show();
                    holder.itemView.setBackgroundColor(context.getResources().getColor(R.color.grey));
                } else {
                    Toast.makeText(context, "Removed from Project", Toast.LENGTH_SHORT).show();
                    holder.itemView.setBackgroundColor(context.getResources().getColor(R.color.white));
                    //holder.lottieDone.playAnimation();
                }
                list.set(position, developer);

            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public List<String> getCurrentList() {
        List<String> returnList = new ArrayList<>();
        for (Model_Developer developer : list) {
            Log.d("zzzzzzzzz", "step1");
            if (developer.isSelected()) {
                Log.d("zzzzzzzzz", "step2" + developer.isSelected() + developer.getUid());
                returnList.add(developer.getUid());
            }
        }
        return returnList;
    }

    public class Select_Developers_ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDescription;
        CircleImageView iv_developer_picture;

        public Select_Developers_ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_developer_name);
            tvDescription = itemView.findViewById(R.id.tv_developer_description);
            iv_developer_picture = itemView.findViewById(R.id.iv_developer_picture);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(context, "Developer.....", Toast.LENGTH_SHORT).show();
                    mDeveloperOnClick.developerOnClick(getAdapterPosition(), list.get(getAdapterPosition()).getUid());
                }
            });
        }
    }
}