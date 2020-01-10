package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class Bottom_Sheet_Assignee extends BottomSheetDialogFragment implements View.OnClickListener {

    private ItemClickListener mListener;
    private List<Model_Developer> developerList;
//
//    public Bottom_Sheet_Assignee(List<Model_Developer> developerList) {
//        this.developerList = developerList;
//    }

    public static Bottom_Sheet_Assignee newInstance(){
        return new Bottom_Sheet_Assignee();
    }

    @Override
    public void onClick(View v) {
        TextView tvSelectedItem = (TextView) v;
        mListener.onItemClick(tvSelectedItem.getText().toString());
        dismiss();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_dialog_assignee, container, false);
        LinearLayout parentLayout = view.findViewById(R.id.parent_layout_assignee);
        View childView = getLayoutInflater().inflate(R.layout.bottom_sheet_dialog_assignee_row, null);
//        CircleImageView circleImageView = childView.findViewById(R.id.assignee_person);
//        TextView tvProjectName = childView.findViewById(R.id.tv_assignee_name);
//        Model_Developer developer = developerList.get(0);
//        tvProjectName.setText(developer.getName());
//        Uri uri = Uri.parse(Uri.decode(developer.getPicture()));
//        Bitmap bitmap = BitmapFactory.decodeFile(uri.toString());
//        parentLayout.addView(childView);

     return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof ItemClickListener){
            mListener = (ItemClickListener) context;
        }else{
            throw new RuntimeException(context.toString()+"Must implement ItemClickListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    public interface ItemClickListener {
        void onItemClick(String item);
    }
}