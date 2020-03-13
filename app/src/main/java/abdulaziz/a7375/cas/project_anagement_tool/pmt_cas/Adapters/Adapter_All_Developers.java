package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.bumptech.glide.Glide;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_All_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import de.hdodenhof.circleimageview.CircleImageView;

public class Adapter_All_Developers extends RecyclerView.Adapter<Adapter_All_Developers.All_Developers_ViewHolder> {
    List<Model_Developer> list;
    private Context context;
    private DeveloperOnClick mDeveloperOnClick;

    public Adapter_All_Developers(List<Model_Developer> list, DeveloperOnClick mDeveloperOnClick) {
    ////sorting list in reverse order
      //  Collections.sort(list, Collections.<Model_Developer>reverseOrder());
        //Collections.reverseOrder();
        this.list = list;
        this.mDeveloperOnClick = mDeveloperOnClick;
    }

    public interface DeveloperOnClick {
        void developerOnClick(int position, String id, String developerThumbnail, String name);
    }

    @NonNull
    @Override
    public All_Developers_ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new All_Developers_ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.rc_select_developers, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull final All_Developers_ViewHolder holder, final int position) {
        final Model_Developer developer = list.get(position);
        holder.tvName.setText(developer.getName());
        holder.tvDescription.setText(developer.getDescription());
        //holder.iv_developer_picture.setImageDrawable(Drawable.createFromPath(context.getResources().getResourceName(R.drawable.ic_android_black_24dp)));
        //holder.iv_developer_picture;

        if (!developer.getDeveloperThumbnail().isEmpty()) {
            Glide.with(context)
                    .load(developer.getDeveloperThumbnail())
                    .into(holder.iv_developer_picture);
        } else {
            holder.iv_developer_picture.setImageResource(R.drawable.ic_person);
        }

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class All_Developers_ViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        TextView tvName, tvDescription;
        CircleImageView iv_developer_picture;
        //LottieAnimationView lottieDone;

        All_Developers_ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_developer_name);
            tvDescription = itemView.findViewById(R.id.tv_developer_description);
            iv_developer_picture = itemView.findViewById(R.id.iv_developer_picture);

            if (Activity_All_Companies.isCurrentUserAdmin) {
                itemView.setOnCreateContextMenuListener(this);

                itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        //  Toast.makeText(context, "Developer.....", Toast.LENGTH_SHORT).show();
                        mDeveloperOnClick.developerOnClick(getAdapterPosition(), list.get(getAdapterPosition()).getUid(), list.get(getAdapterPosition()).getDeveloperThumbnail(), list.get(getAdapterPosition()).getName());
                    }
                });
            }
        }

        @Override
        public void onCreateContextMenu(ContextMenu contextMenu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            contextMenu.setHeaderTitle("chose action");
            contextMenu.add(getAdapterPosition(), 0, getAdapterPosition(), "Delete");


        }
    }
}