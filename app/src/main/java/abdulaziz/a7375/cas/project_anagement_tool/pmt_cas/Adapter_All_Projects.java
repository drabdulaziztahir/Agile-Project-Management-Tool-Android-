package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class Adapter_All_Projects extends  RecyclerView.Adapter<Adapter_All_Projects.ProjectViewHolder>{
    List<ModelClass> list = new ArrayList<>();
    Context context;

    public Adapter_All_Projects(List<ModelClass> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v  = LayoutInflater.from(parent.getContext()).inflate(R.layout.rc_show_all_projects,null);
        context = parent.getContext();
        return new ProjectViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {

        holder.imageView.setImageDrawable(list.get(position).image);
        holder.textView.setText(list.get(position).project);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ProjectViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView textView;
        public ProjectViewHolder(@NonNull final View itemView) {
            super(itemView);

            imageView = itemView.findViewById(R.id.ivProjectImage);
            textView = itemView.findViewById(R.id.tvProjectName);

            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    context.startActivity(new Intent(context, Activity_ProjectSetting.class));
                    return false;
                }
            });

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    context.startActivity(new Intent(context, MainActivity.class));
                }
            });
        }
    }
}
