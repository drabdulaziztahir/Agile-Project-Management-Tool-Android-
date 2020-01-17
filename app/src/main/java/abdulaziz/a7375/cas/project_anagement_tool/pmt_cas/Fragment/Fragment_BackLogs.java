package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Add_New_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Show_BackLog_detail;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_BackLogs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.UtilityClasses.BackLogItemTouchHelper;

public class Fragment_BackLogs extends Fragment {
    private RecyclerView rv_all_backLogs;
    private Adapter_All_BackLogs mBackLogAdapter;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable final ViewGroup container, @Nullable Bundle savedInstanceState) {
        final View view = inflater.inflate(R.layout.fragment_backlogs, container, false);

        rv_all_backLogs = view.findViewById(R.id.rc_all_backlogs_container);
        rv_all_backLogs.setHasFixedSize(true);
        rv_all_backLogs.setLayoutManager(new LinearLayoutManager(view.getContext(), LinearLayoutManager.VERTICAL, false));
        mBackLogAdapter = new Adapter_All_BackLogs(generateBackLogs(), new Adapter_All_BackLogs.OnBackLogListener() {
            @Override
            public void onBackLogClick(int position) {
                startActivity(new Intent(view.getContext(), Activity_Show_BackLog_detail.class));
            }

            @Override
            public void onAssigneeClick(int position) {

            }
        });
        rv_all_backLogs.setAdapter(mBackLogAdapter);

        //rv_all_backLogs.setAdapter(mBackLogAdapter);
        ItemTouchHelper.Callback callback = new BackLogItemTouchHelper(mBackLogAdapter,getContext());
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(callback);
        mBackLogAdapter.setTouchHelper(itemTouchHelper);
        itemTouchHelper.attachToRecyclerView(rv_all_backLogs);
        //rv_all_backLogs.setAdapter(mBackLogAdapter);


        FloatingActionButton add_new_backLog =view.findViewById(R.id.fab_add_new_backlog);
        add_new_backLog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                container.getContext().startActivity(new Intent(container.getContext(), Activity_Add_New_BackLog.class));
            }
        });

        return view;
    }
    public List<Model_BackLog> generateBackLogs() {
        List<Model_BackLog> list = new ArrayList<>();
        list.add(new Model_BackLog(1, "Task 1", "Task 1 description","ToDo", false,false));
        list.add(new Model_BackLog(2, "Task 2", "Task 2 description","ToDo", false,false));
        list.add(new Model_BackLog(3, "Task 3", "Task 3 description", "ToDo",false,false));
        list.add(new Model_BackLog(4, "Task 4", "Task 4 description", "ToDo",false,false));
        list.add(new Model_BackLog(5, "Task 5", "Task 5 description","ToDo", false,false));
        list.add(new Model_BackLog(6, "Task 6", "Task 6 description", "ToDo",false,false));
        list.add(new Model_BackLog(7, "Task 7", "Task 7 description", "ToDo",false,false));
        return list;
    }
}