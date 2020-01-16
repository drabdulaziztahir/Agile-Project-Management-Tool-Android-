package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.graphics.Bitmap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Adapter_Add_Attachments extends RecyclerView.Adapter<Adapter_Add_Attachments.Attachment_ViewHolder>{
   List<Bitmap> list ;
    public Adapter_Add_Attachments(List<Bitmap> list) {
        this.list = list;
        Log.d("aaaaaaaa",list.size()+"");
    }

    @NonNull
    @Override
    public Attachment_ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
         View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.rc_attachments, null, false);
         return new Attachment_ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Attachment_ViewHolder holder, int position) {
        holder.imageView.setImageBitmap(list.get(position));
        Log.d("aaaaaaaaaaa", "Image Setting");
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class Attachment_ViewHolder extends RecyclerView.ViewHolder{
        ImageView imageView;
        public Attachment_ViewHolder(@NonNull View itemView) {
            super(itemView);

            imageView =  itemView.findViewById(R.id.iv_attachment);

        }
    }
}
