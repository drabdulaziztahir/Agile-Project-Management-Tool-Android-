package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Comments;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_All_Comments extends RecyclerView.Adapter<Adapter_All_Comments.ViewHolder_All_Comments> {
    List<Model_Comments> list;
    Context context;
    public final int ID_DELETE_COMMENT = 0;
    private boolean showDateTime = true;

    public Adapter_All_Comments(List<Model_Comments> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder_All_Comments onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_rv_comment, parent, false);
        return new ViewHolder_All_Comments(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder_All_Comments holder, int position) {
        Model_Comments comments = list.get(position);
        holder.tvTime.setText(comments.getPostedDate());
        holder.tvComment.setText(comments.getComment());
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (showDateTime) {
                    holder.tvTime.setVisibility(View.VISIBLE);
                    showDateTime = false;
                } else {
                    holder.tvTime.setVisibility(View.GONE);
                    showDateTime=true;
                }

            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder_All_Comments extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        TextView tvTime, tvComment;

        public ViewHolder_All_Comments(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.row_rv_comment_tv_time);
            tvComment = itemView.findViewById(R.id.row_rv_comment_tvcomment);
            tvTime.setVisibility(View.GONE);

            if (MainActivity.isCurrentUserAdmin || MainActivity.isCurrentUserSubAdmin){
                itemView.setOnCreateContextMenuListener(this);
            }

        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            menu.add(0, ID_DELETE_COMMENT, getAdapterPosition(), "Delete");
        }
    }
}
