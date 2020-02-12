package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.request.RequestOptions;

import java.util.HashMap;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_All_Comments;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Admin_Profile_View;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_For_Admin extends RecyclerView.Adapter<Adapter_For_Admin.Admin_ViewHolder> {

    List<Admin_Profile_View> admin_profile_viewList;
    Context context;
    public static HashMap<String, Model_Developer> mapDeveloper;
    public Adapter_For_Admin(List<Admin_Profile_View> admin_profile_viewList, Context context) {
        this.admin_profile_viewList = admin_profile_viewList;
        this.context = context;
    }

    @NonNull
    @Override
    public Admin_ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.rc_comment_admin_profile,parent , false);
        return new Admin_ViewHolder(view);
    }
    public static void setMapDeveloper(HashMap<String,Model_Developer> map){
        mapDeveloper = map;
    }
    private String getImage(String developerKey){
        return mapDeveloper.get(developerKey).getDeveloperThumbnail();
    }
    @Override
    public void onBindViewHolder(@NonNull Admin_ViewHolder holder, int position) {
        Admin_Profile_View admin_profile_view = admin_profile_viewList.get(position);

        holder.developer_Profile_name.setText(admin_profile_view.getName());
        holder.admin_Profile_Backlog.setText(admin_profile_view.getBacklogName());
        holder.txtDateTime.setText(admin_profile_view.getDateTime());
        holder.txtComment.setText(admin_profile_view.getComment());

        holder.developer_Profile_name.setText(mapDeveloper.get(admin_profile_view.getBackLogAssignedToId()).getName());
        if (!getImage(admin_profile_view.getBackLogAssignedToId()).isEmpty()){
            Glide.with(context).load(getImage(admin_profile_view.getBackLogAssignedToId())) .apply(RequestOptions.placeholderOf(R.drawable.ic_project).error(R.drawable.ic_error_outline_black_24dp)).into(holder.admin_Profile_Developer_Image);
        }else{
            holder.admin_Profile_Developer_Image.setImageDrawable(context.getDrawable(R.drawable.ic_person));
        }


    }

    @Override
    public int getItemCount() {
        return admin_profile_viewList.size();
    }

    public class Admin_ViewHolder extends RecyclerView.ViewHolder{

        ImageView admin_Profile_Developer_Image;
        TextView developer_Profile_name,txtDateTime,
                admin_Profile_Backlog,txtComment;

        public Admin_ViewHolder(@NonNull View itemView) {
            super(itemView);

            admin_Profile_Developer_Image = itemView.findViewById(R.id.admin_Profile_Developer_Image);
            developer_Profile_name = itemView.findViewById(R.id.developer_name_adminView);
            txtDateTime = itemView.findViewById(R.id.txtDateTime);
            txtComment = itemView.findViewById(R.id.txtComment);
            admin_Profile_Backlog = itemView.findViewById(R.id.admin_Profile_Backlog);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(context, Activity_All_Comments.class);
                    intent.putExtra("BackLogId",admin_profile_viewList.get(getAdapterPosition()).getBackLogId());
                    intent.putExtra("BackLogName",admin_profile_viewList.get(getAdapterPosition()).getBacklogName());
                    context.startActivity(intent);
                }
            });
        }
    }
}
