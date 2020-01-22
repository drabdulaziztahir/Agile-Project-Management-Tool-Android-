package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_AllProjects;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_Add_Attachments extends RecyclerView.Adapter<Adapter_Add_Attachments.Attachment_ViewHolder> {
    List<Bitmap> list;
    Context context;

    public Adapter_Add_Attachments(List<Bitmap> list) {
        this.list = list;
        Log.d("aaaaaaaa", list.size() + "");
    }

    @NonNull
    @Override
    public Attachment_ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.rc_attachments, null, false);
        context = parent.getContext();
        return new Attachment_ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Attachment_ViewHolder holder, int position) {

        ///set with glide
        Log.d("aaaaaaaaaaa", "Image Setting");

        holder.imageView.setImageBitmap(list.get(position));
        //        Glide.with(context)
//                .load(list.get(position))
//                .apply(RequestOptions.placeholderOf(R.drawable.ic_project).error(R.drawable.arrow))
//                .into(holder.imageView);

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class Attachment_ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        public Attachment_ViewHolder(@NonNull View itemView) {
            super(itemView);

            imageView = itemView.findViewById(R.id.iv_attachment);

        }
    }
}
