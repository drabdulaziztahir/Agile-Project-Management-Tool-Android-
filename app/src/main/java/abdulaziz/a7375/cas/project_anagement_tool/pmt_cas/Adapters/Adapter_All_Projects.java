package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_ProjectSetting;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Project;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_All_Projects extends  RecyclerView.Adapter<Adapter_All_Projects.ProjectViewHolder>{
    List<Model_Project> list ;
    Context context;

    public Adapter_All_Projects(List<Model_Project> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v  = LayoutInflater.from(parent.getContext()).inflate(R.layout.rc_show_all_projects,parent, false);
        context = parent.getContext();
        return new ProjectViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {
        Model_Project project = list.get(position);
        holder.imageView.setImageDrawable(project.project_image);
        holder.tvProjectName.setText(project.project_name);
        holder.tvProjectDescription.setText(project.project_description);
        holder.tvProjectEstimatedTime.setText(project.project_estimated_time);
        Log.d("aaaaaaaaa",position+"aaaaaaa");
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ProjectViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView tvProjectName, tvProjectDescription, tvProjectEstimatedTime;
        public ProjectViewHolder(@NonNull final View itemView) {
            super(itemView);

            imageView = itemView.findViewById(R.id.ivProjectImage);
            tvProjectName = itemView.findViewById(R.id.tvProjectName);
            tvProjectDescription = itemView.findViewById(R.id.tv_project_description);
            tvProjectEstimatedTime = itemView.findViewById(R.id.tv_project_estimated_time);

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
