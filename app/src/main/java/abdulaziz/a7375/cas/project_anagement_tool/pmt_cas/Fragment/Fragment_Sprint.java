package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.content.Context;
import android.graphics.Canvas;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_BackLogs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets.Bottom_Sheet_MoveTo;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.UtilityClasses.BackLogItemTouchHelper;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.UtilityClasses.ItemTouchHelperAdapter;

public class Fragment_Sprint extends Fragment implements Bottom_Sheet_MoveTo.MoveToClickListener {
    RecyclerView rvTodo, rvInProgress, rvDone;
    Context context;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sprint, container, false);
        context = container.getContext();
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
        Adapter_All_BackLogs adapter_all_backLogs = new Adapter_All_BackLogs(generateBackLogs(), new Adapter_All_BackLogs.OnBackLogListener() {
            @Override
            public void onBackLogClick(int position) {

            }

            @Override
            public void onAssigneeClick(int position) {

            }
        });
        rvTodo.setAdapter(adapter_all_backLogs);
        rvInProgress.setAdapter(adapter_all_backLogs);
        rvDone.setAdapter(adapter_all_backLogs);
       // rvTodo.setOnTouchListener(simple_callback);

        ItemTouchHelper.SimpleCallback simple_callback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT| ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                Log.d("aaaaaaaaaaaa", "On move"+target.getAdapterPosition());
                return true;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                // Row is swiped from recycler view
                // remove it from adapter
                Bottom_Sheet_MoveTo moveTo = new Bottom_Sheet_MoveTo();
                moveTo.show(getFragmentManager(),"Bottom_Sheet_Move_To");

                Log.d("aaaaaaaa","Direction"+direction);
            }

            @Override
            public void onChildDraw(Canvas c, RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
                // view the background view
            }
        };
        //ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simple_callback);
        ItemTouchHelper.Callback custom_callback = new BackLogItemTouchHelper(new ItemTouchHelperAdapter() {
            @Override
            public void onItemMove(int fromPosition, int toPosition) {

            }

            @Override
            public void onItemSwiped(int position, int direciton) {
                Bottom_Sheet_MoveTo moveTo = new Bottom_Sheet_MoveTo();
                moveTo.show(getFragmentManager(),"Bottom_Sheet_Move_To");

            }
        },getContext());

        adapter_all_backLogs.setTouchHelper(new ItemTouchHelper(custom_callback));
        new ItemTouchHelper(custom_callback).attachToRecyclerView(rvTodo);


        return view;
    }
    public List<Model_BackLog> generateBackLogs() {
        List<Model_BackLog> list = new ArrayList<>();
        list.add(new Model_BackLog("as", "Task 1", "Task 1 description","ToDo", false,false));
        list.add(new Model_BackLog("sd", "Task 2", "Task 2 description","ToDo", false,false));
        list.add(new Model_BackLog("sd", "Task 3", "Task 3 description", "ToDo",false,false));
        list.add(new Model_BackLog("sd", "Task 4", "Task 4 description", "ToDo",false,false));
        list.add(new Model_BackLog("sd", "Task 5", "Task 5 description","ToDo", false,false));
        list.add(new Model_BackLog("ds", "Task 6", "Task 6 description", "ToDo",false,false));
        list.add(new Model_BackLog("s", "Task 7", "Task 7 description", "ToDo",false,false));
        return list;
    }

    @Override
    public void onAttachmentItemClick(String item) {

    }
}
