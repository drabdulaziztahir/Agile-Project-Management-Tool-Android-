package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.airbnb.lottie.LottieAnimationView;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import de.hdodenhof.circleimageview.CircleImageView;

public class Adapter_All_Developers extends RecyclerView.Adapter<Adapter_All_Developers.All_Developers_ViewHolder> {
    List<Model_Developer> list;
    private Context context;
    private DeveloperOnClick mDeveloperOnClick;

    public Adapter_All_Developers(List<Model_Developer> list, DeveloperOnClick mDeveloperOnClick) {
        this.list = list;
        this.mDeveloperOnClick = mDeveloperOnClick;
    }

    public interface DeveloperOnClick{
        void developerOnClick(int position,String id);
    }

    @NonNull
    @Override
    public All_Developers_ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new All_Developers_ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.rc_select_developers, parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull final All_Developers_ViewHolder holder, final int position) {
        final Model_Developer developer = list.get(position);
        holder.tvName.setText(developer.getName());
        holder.tvDescription.setText(developer.getName());
        //holder.iv_developer_picture.setImageDrawable(Drawable.createFromPath(context.getResources().getResourceName(R.drawable.ic_android_black_24dp)));
//        holder.lottieDone.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                developer.setSelected(!developer.isSelected());
//                if (developer.isSelected()) {
//                    Toast.makeText(context, "Added to Project", Toast.LENGTH_SHORT).show();
//                    holder.lottieDone.setVisibility(View.VISIBLE);
//                    holder.lottieDone.setAnimation(R.raw.done_button_lottie);
//                    holder.lottieDone.setBackgroundColor(context.getResources().getColor(R.color.color_light));
//                    holder.itemView.setBackgroundColor(context.getResources().getColor(R.color.color_light));
//                    holder.lottieDone.playAnimation();
//                } else {
//                    Toast.makeText(context, "Removed from Project", Toast.LENGTH_SHORT).show();
//                    //holder.lottieDone.clearAnimation();
//
//                   //holder.lottieDone.setAnimation(R.raw.done_button_lottie);
//                    holder.lottieDone.setVisibility(View.GONE);
//                    holder.itemView.setBackgroundColor(context.getResources().getColor(R.color.white));
//                    //holder.lottieDone.playAnimation();
//
//                }
//                list.set(position,developer);


//            }
//        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class All_Developers_ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDescription;
        CircleImageView iv_developer_picture;
        //LottieAnimationView lottieDone;

        public All_Developers_ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_developer_name);
            tvDescription = itemView.findViewById(R.id.tv_developer_description);
            iv_developer_picture = itemView.findViewById(R.id.iv_developer_picture);
           //lottie findviewbyid

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(context, "Developer.....", Toast.LENGTH_SHORT).show();
                    mDeveloperOnClick.developerOnClick(getAdapterPosition(),list.get(getAdapterPosition()).getUid());
                }
            });
        }
    }
}