package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Bottom_Sheet_Attachment extends BottomSheetDialogFragment implements View.OnClickListener {

    private ItemAttachmentClickListener mListener;
    private List<Model_Developer> developerList;
    public static final int REQUEST_CODE_GALLERY = 50;
    public static final int REQUEST_CODE_CAMERA = 51;
    public static final int REQUEST_CODE_PICK_FILE = 52;
    public static final String TAG = "attachmentTag";
//
//    public Bottom_Sheet_Assignee(List<Model_Developer> developerList) {
//        this.developerList = developerList;
//    }

    @Override
    public void onClick(View v) {
        TextView tvSelectedItem = (TextView) v;
        mListener.onAttachmentItemClick(tvSelectedItem.getText().toString());
        dismiss();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull final LayoutInflater inflater, @Nullable final ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_dialog_attachment, container, false);
        LinearLayout pick_from_gallery = view.findViewById(R.id.pick_from_gallery);
        LinearLayout capture_image = view.findViewById(R.id.capture_image);
        LinearLayout pick_file = view.findViewById(R.id.pick_file);

        pick_from_gallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK);
                intent.setType("image/*");
                //intent.setAction(Intent.ACTION_GET_CONTENT);
                getActivity().startActivityForResult(Intent.createChooser(intent, "Select Picture"), REQUEST_CODE_GALLERY);
                getDialog().dismiss();
            }
        });

        capture_image.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                //if (cameraIntent.resolveActivity(container.getContext().getPackageManager()) != null)
                getActivity().startActivityForResult(cameraIntent, REQUEST_CODE_CAMERA);
                getDialog().dismiss();
            }
        });

        pick_file.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
//                intent.setType("*/*");
//                intent.setAction(Intent.ACTION_GET_CONTENT);
//
//                startActivityForResult(intent, REQUEST_CODE_PICK_FILE);
                Toast.makeText(getContext(), "Comming Soon.", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof ItemAttachmentClickListener) {
            mListener = (ItemAttachmentClickListener) context;
        } else {
            throw new RuntimeException(context.toString() + "Must implement ItemClickListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    public interface ItemAttachmentClickListener {
        void onAttachmentItemClick(String item);
    }
}