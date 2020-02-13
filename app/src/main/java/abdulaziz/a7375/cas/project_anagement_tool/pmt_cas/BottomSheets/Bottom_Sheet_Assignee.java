package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Add_New_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_AllProjects;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_Developers;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Bottom_Sheet_Assignee extends BottomSheetDialogFragment implements View.OnClickListener {

    private ItemClickListener mListener;
    private List<Model_Developer> developerList;
    private RecyclerView rv_assign_developers;
    private Adapter_All_Developers adapter_all_developers;
    public static String TAG = "assigneTag";
    private String backLogId;
    ProgressBar pgbAssignee;
    private TaskAssignedListener mTaskListener;
    private boolean isBackLogAlreadyCreated;

    public interface TaskAssignedListener {
        void onTaskAssigned(String backLogId, String assigneeId, String developerThumbnail);
    }

    public Bottom_Sheet_Assignee(String backLogId, TaskAssignedListener listener, boolean isBackLogAlreadyCreated) {
        this.backLogId = backLogId;
        this.mTaskListener = listener;
        this.isBackLogAlreadyCreated = isBackLogAlreadyCreated;
    }

    @Override
    public void onClick(View v) {
        TextView tvSelectedItem = (TextView) v;
        mListener.onItemClick(tvSelectedItem.getText().toString());
        this.dismiss();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_dialog_assignee, container, false);

        //View childView = getLayoutInflater().inflate(R.layout.bottom_sheet_dialog_assignee_row, null);
        rv_assign_developers = view.findViewById(R.id.rv_assign_developers);
        rv_assign_developers.setHasFixedSize(true);
        rv_assign_developers.setLayoutManager(new LinearLayoutManager(getContext()));
        pgbAssignee = view.findViewById(R.id.pgbAssignee);
        developerList = new ArrayList<>();
        generateDevelopers();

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
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof ItemClickListener) {
            mListener = (ItemClickListener) context;
        } else {
            // throw new RuntimeException(context.toString()+"Must implement ItemClickListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    public interface ItemClickListener {
        void onItemClick(String itemId);
    }


    private List<Model_Developer> generateDevelopers() {
        if (MainActivity.projectKey != null) {
            MyFireBase.PROJECTS_REFERENCE.child(Activity_AllProjects.companyKey).child(MainActivity.projectKey).child("Developers").addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    pgbAssignee.setVisibility(View.GONE);
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Log.d("zzzzzzzzzzzzzz", "Getting project developers....snapshot key" + snapshot.getKey());
                        MyFireBase.DEVELOPERS_REFERENCE.child(snapshot.getKey()).addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                Model_Developer developer = dataSnapshot.getValue(Model_Developer.class);
                                Log.d("xxxxxxxxx", "Developer details" + developer.getName() + developer.getDescription() + developer.getPhoneNumber() + developer.getUid());
                                developerList.add(developer);
                                adapter_all_developers.notifyDataSetChanged();
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError databaseError) {

                            }
                        });
                    }
                    Toast.makeText(getContext(), "" + dataSnapshot.getKey(), Toast.LENGTH_SHORT).show();

                    Log.d("zzzzzzzzzzzzzz", "Getting project developers" + dataSnapshot.getKey());
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            });
            adapter_all_developers = new Adapter_All_Developers(developerList, new Adapter_All_Developers.DeveloperOnClick() {
                @Override
                public void developerOnClick(int position, final String id, final String developerThumbnail) {

                    if (isBackLogAlreadyCreated){
                        final Model_Developer developer = developerList.get(position);
                        HashMap<String, Object> hashMap = new HashMap<>();
                        hashMap.put("assignee_id", id);
                        //  hashMap.put("assignee_thumbnail", developerThumbnail);
                        MyFireBase.BACKLOGS_REFERENCE.child(MainActivity.projectKey).child(backLogId).child("BackLogProfile").updateChildren(hashMap).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void aVoid) {
                                Toast.makeText(getContext(), "Task assigned to " + developer.getName(), Toast.LENGTH_SHORT).show();
                                mTaskListener.onTaskAssigned(backLogId, id, developerThumbnail);
                                getDialog().dismiss();
                            }
                        });
                        Toast.makeText(getContext(), "" + developer.getName(), Toast.LENGTH_SHORT).show();

                    }else{
                        Toast.makeText(getContext(), "Id selected"+id, Toast.LENGTH_SHORT).show();
                        Activity_Add_New_BackLog.assignee_id = id;
                    }
                }
            });
            rv_assign_developers.setAdapter(adapter_all_developers);

        } else {
            Toast.makeText(getContext(), "Project Key null", Toast.LENGTH_SHORT).show();
        }

        return developerList;
    }
}