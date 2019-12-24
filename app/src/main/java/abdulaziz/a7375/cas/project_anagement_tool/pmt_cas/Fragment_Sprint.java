package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class Fragment_Sprint extends Fragment {
    RecyclerView rvTodo, rvInProgress, rvDone;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sprint, container, false);
        RecyclerView recyclerView;
//
//        recyclerView.setHasFixedSize(true);
//        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext(), LinearLayoutManager.VERTICAL, false));
//        recyclerView.setAdapter(new Adapter_All_BackLogs(generateBackLogs()));

        rvTodo = view.findViewById(R.id.rc_todo_tasks);
        rvInProgress = view.findViewById(R.id.rc_In_Progress_tasks);
        rvDone = view.findViewById(R.id.rc_done_tasks);

        rvTodo.setHasFixedSize(true);
        rvInProgress.setHasFixedSize(true);
        rvDone.setHasFixedSize(true);
        //Setting layoutmanager
        rvTodo.setLayoutManager(new LinearLayoutManager(view.getContext(), LinearLayoutManager.VERTICAL, false));
        rvInProgress.setLayoutManager(new LinearLayoutManager(view.getContext(), LinearLayoutManager.VERTICAL, false));
        rvDone.setLayoutManager(new LinearLayoutManager(view.getContext(), LinearLayoutManager.VERTICAL, false));

        //Setting adapter
        rvTodo.setAdapter(new Adapter_All_BackLogs(generateBackLogs()));
        rvInProgress.setAdapter(new Adapter_All_BackLogs(generateBackLogs()));
        rvDone.setAdapter(new Adapter_All_BackLogs(generateBackLogs()));

        return view;
    }
    private List<Model_BackLog> generateBackLogs() {
        List<Model_BackLog> list = new ArrayList<>();
        list.add(new Model_BackLog(1, "Task 1", "Task 1 description", false));
        list.add(new Model_BackLog(2, "Task 2", "Task 2 description", false));
        list.add(new Model_BackLog(3, "Task 3", "Task 3 description", false));
        list.add(new Model_BackLog(4, "Task 4", "Task 4 description", false));
        list.add(new Model_BackLog(5, "Task 5", "Task 5 description", false));
        list.add(new Model_BackLog(6, "Task 6", "Task 6 description", false));
        list.add(new Model_BackLog(7, "Task 7", "Task 7 description", false));
        return list;
    }
}
