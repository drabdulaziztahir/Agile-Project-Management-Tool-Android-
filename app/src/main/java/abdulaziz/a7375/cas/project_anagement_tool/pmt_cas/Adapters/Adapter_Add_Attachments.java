package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.github.chrisbanes.photoview.PhotoView;

import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Show_Image_Full_Screen;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.ModelAttachments;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_Add_Attachments extends RecyclerView.Adapter<Adapter_Add_Attachments.Attachment_ViewHolder> {
    List<Bitmap> list;
    Context context;
    boolean isFromDetails;

    List<ModelAttachments> attachmentsList;

    public Adapter_Add_Attachments(boolean isFromDetails, List<ModelAttachments> attachmentsList) {
        this.isFromDetails = isFromDetails;
        this.attachmentsList = attachmentsList;
    }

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
    public void onBindViewHolder(@NonNull final Attachment_ViewHolder holder, int position) {

        ///set with glide
        Log.d("aaaaaaaaaaa", "Image Setting");

        if (isFromDetails) {

            Glide.with(context)
                    .asBitmap()
                    .load(attachmentsList.get(position).getUrl())
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@Nullable Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            holder.imageView.setImageBitmap(resource);
                            Log.d("mytaggg", "thread of glide ::" + Thread.currentThread().getName());
                            Log.d("mytaggg", resource.toString());
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                        }
                    });
        } else {
            holder.imageView.setImageBitmap(list.get(position));
        }
//        Glide.with(context)
//                .load(list.get(position))
//                .apply(RequestOptions.placeholderOf(R.drawable.ic_project).error(R.drawable.arrow))
//                .into(holder.imageView);

    }

    @Override
    public int getItemCount() {
        if (isFromDetails) {

            return attachmentsList.size();
        } else {
            return list.size();
        }
    }

    public class Attachment_ViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        PhotoView imageView;

        public Attachment_ViewHolder(@NonNull View itemView) {
            super(itemView);

            imageView = itemView.findViewById(R.id.iv_attachment);
            itemView.setOnCreateContextMenuListener(this);
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(context, Activity_Show_Image_Full_Screen.class);
                    intent.putExtra("imageUrl",attachmentsList.get(getAdapterPosition()).getUrl());
                    context.startActivity(intent);
                }
            });

        }

        @Override
        public void onCreateContextMenu(ContextMenu contextMenu, View view, ContextMenu.ContextMenuInfo contextMenuInfo) {
            contextMenu.setHeaderTitle("Chose Action");
            contextMenu.add(getAdapterPosition(), 0, getAdapterPosition(), "Delete");
            contextMenu.add(getAdapterPosition(), 1, getAdapterPosition(), "Cancel");

        }
    }
}
