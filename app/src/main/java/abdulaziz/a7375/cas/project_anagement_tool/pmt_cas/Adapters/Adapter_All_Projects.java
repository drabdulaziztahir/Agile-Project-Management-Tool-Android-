package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_AllProjects;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_All_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Project;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import de.hdodenhof.circleimageview.CircleImageView;

public class Adapter_All_Projects extends RecyclerView.Adapter<Adapter_All_Projects.ProjectViewHolder> {
    //    List<Model_Project> list ;
    List<Model_Project> list;

    Context context;

    public Adapter_All_Projects(List<Model_Project> list) {
        this.list = list;
    }


    @NonNull
    @Override
    public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.rc_show_all_projects, parent, false);
        context = parent.getContext();
        return new ProjectViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {
        Model_Project project = list.get(position);
        holder.tvProjectName.setText(project.getProjectName());
        holder.tvProjectDescription.setText(project.getProjectDescription());
        holder.tvProjectEstimatedTime.setText(project.getProjectEstimatedTime());
        holder.tvProjectCreationDate.setText(project.getProjectCreationTime());

        //Setting project drawable.
        switch (project.getProjectDrawableId()) {
            case 0:  //if no new icon was selected in case no icon was uploaded
                holder.imageView.setImageResource(R.drawable.projects);
                break;
            case 1:
                holder.imageView.setImageResource(R.drawable.project_icon_1);

                break;

            case 2:
                holder.imageView.setImageResource(R.drawable.project_icon_2);

                break;
            case 3:
                holder.imageView.setImageResource(R.drawable.project_icon_3);

                break;
            case 4:
                holder.imageView.setImageResource(R.drawable.project_icon_4);

                break;
            case 5:
                holder.imageView.setImageResource(R.drawable.project_icon_5);

                break;
            case 6:
                holder.imageView.setImageResource(R.drawable.project_icon_6);

                break;
            case 7:
                holder.imageView.setImageResource(R.drawable.project_icon_7);

                break;
            case 8:
                holder.imageView.setImageResource(R.drawable.project_icon_8);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ProjectViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        CircleImageView imageView;
        TextView tvProjectName, tvProjectDescription, tvProjectEstimatedTime, tvProjectCreationDate;

        private ProjectViewHolder(@NonNull final View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.ivProjectImageAllProject);
            tvProjectName = itemView.findViewById(R.id.tvProjectNameAllProject);
            tvProjectDescription = itemView.findViewById(R.id.tv_project_descriptionAllProject);
            tvProjectEstimatedTime = itemView.findViewById(R.id.tv_project_estimated_timeAllProject);
            tvProjectCreationDate = itemView.findViewById(R.id.tvProjectCreatedOn);

            if (context.getSharedPreferences(context.getString(R.string.Shared_Preferences), Context.MODE_PRIVATE).getBoolean(context.getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), false) || context.getSharedPreferences(context.getString(R.string.Shared_Preferences), Context.MODE_PRIVATE).getBoolean(context.getString(R.string.Shared_Preferences_Key_Is_Current_User_Sub_Admin), false)) {
                itemView.setOnCreateContextMenuListener(this);
            }

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    //pass project id along
                    Intent intent = new Intent(context, MainActivity.class);
                    //projectKey getting from list
                    intent.putExtra("projectKey", list.get(getAdapterPosition()).getProjectId());
                    intent.putExtra("CompanyName", Activity_AllProjects.companyName);
                    intent.putExtra("CompanyKey", Activity_AllProjects.companyKey);
                    intent.putExtra("projectName", list.get(getAdapterPosition()).getProjectName());
                    context.startActivity(intent);
                }
            });

        }

        @Override
        public void onCreateContextMenu(ContextMenu contextMenu, View view, ContextMenu.ContextMenuInfo contextMenuInfo) {

            contextMenu.setHeaderTitle("Chose Action");
            contextMenu.add(getAdapterPosition(), 0, getAdapterPosition(), "Delete");
            contextMenu.add(getAdapterPosition(), 1, getAdapterPosition(), "Update");
            contextMenu.add(getAdapterPosition(), 2, getAdapterPosition(), "Cancel");

        }
    }
}
