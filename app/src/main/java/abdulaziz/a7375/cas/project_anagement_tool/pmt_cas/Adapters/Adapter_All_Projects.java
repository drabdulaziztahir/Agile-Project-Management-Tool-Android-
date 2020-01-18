package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.ContextMenu;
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
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.All_Projects_Model;

public class Adapter_All_Projects extends RecyclerView.Adapter<Adapter_All_Projects.ProjectViewHolder> {
    //    List<Model_Project> list ;
    List<All_Projects_Model> list;

    Context context;

    public Adapter_All_Projects(List<All_Projects_Model> list) {
        this.list = list;
    }

    //    public Adapter_All_Projects(List<Model_Project> list) {
//        this.list = list;
//    }

//    public Adapter_All_Projects(List<All_Projects_Model> model_projectsList) {
//        this.list = model_projectsList;
//    }


    @NonNull
    @Override
    public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.rc_show_all_projects, parent, false);
        context = parent.getContext();
        return new ProjectViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {
        All_Projects_Model project = list.get(position);
        //holder.imageView.setImageDrawable(project.getProjectImages());
        Log.d("bindviewholder", project.getProjectName() + " listsize" + list.size());
        holder.tvProjectName.setText(project.getProjectName());
        holder.tvProjectDescription.setText(project.getProjectDescription());
        holder.tvProjectEstimatedTime.setText(project.getProjectEstimatedTime());

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ProjectViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        ImageView imageView;
        TextView tvProjectName, tvProjectDescription, tvProjectEstimatedTime;

        public ProjectViewHolder(@NonNull final View itemView) {
            super(itemView);

            imageView = itemView.findViewById(R.id.ivProjectImage);
            tvProjectName = itemView.findViewById(R.id.tvProjectName);
            tvProjectDescription = itemView.findViewById(R.id.tv_project_description);
            tvProjectEstimatedTime = itemView.findViewById(R.id.tv_project_estimated_time);

            itemView.setOnCreateContextMenuListener(this);

//            itemView.setOnLongClickListener(new View.OnLongClickListener() {
//                @Override
//                public boolean onLongClick(View v) {
//                    context.startActivity(new Intent(context, Activity_ProjectSetting.class));
//                    return false;
//                }
//            });
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    //pass project id along
                    Intent intent = new Intent(context, MainActivity.class);

                    intent.putExtra("projectId", list.get(getAdapterPosition()).getProjectId());
                    context.startActivity(intent);


                }
            });


        }

        @Override
        public void onCreateContextMenu(ContextMenu contextMenu, View view, ContextMenu.ContextMenuInfo contextMenuInfo) {
            contextMenu.setHeaderTitle("chose action");
            contextMenu.add(getAdapterPosition(), 0, getAdapterPosition(), "Delete");
            contextMenu.add(getAdapterPosition(), 1, getAdapterPosition(), "Update");
            contextMenu.add(getAdapterPosition(), 2, getAdapterPosition(), "Cancel");

        }
    }
}
