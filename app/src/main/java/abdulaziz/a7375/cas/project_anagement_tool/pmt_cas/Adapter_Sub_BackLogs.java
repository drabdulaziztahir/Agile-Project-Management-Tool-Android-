package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class Adapter_Sub_BackLogs extends RecyclerView.Adapter<Adapter_Sub_BackLogs.MyViewHolder> {

 Context context;
 List<Model_sub_back_logs> model_sub_back_logsList;

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

    }

    @Override
    public int getItemCount() {
        return 0;
    }


    class MyViewHolder extends RecyclerView.ViewHolder{


    public MyViewHolder(@NonNull View itemView) {
        super(itemView);
    }
}

}
