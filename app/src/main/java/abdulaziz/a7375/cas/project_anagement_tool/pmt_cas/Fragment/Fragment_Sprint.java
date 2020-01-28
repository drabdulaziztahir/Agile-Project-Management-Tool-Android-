package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.content.Context;
import android.graphics.Canvas;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_BackLogs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets.Bottom_Sheet_MoveTo;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.UtilityClasses.BackLogItemTouchHelper;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.UtilityClasses.ItemTouchHelperAdapter;

public class Fragment_Sprint extends Fragment implements Bottom_Sheet_MoveTo.MoveToClickListener {
    //RecyclerView rvTodo, rvInProgress, rvDone;
    Context context;
    ViewPager sprintViewPager;
    private PagerAdapter pagerAdapter;
    private int FRAGMENT_PAGES = 2;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sprint, container, false);
        context = container.getContext();
        RecyclerView recyclerView;

        sprintViewPager = view.findViewById(R.id.sprint_viewPager);
        TabLayout tabLayout = view.findViewById(R.id.sprint_tabLayout);
        tabLayout.setupWithViewPager(sprintViewPager);
        pagerAdapter = new SprintAdapter(getFragmentManager());
        sprintViewPager.setAdapter(pagerAdapter);

//
//        recyclerView.setHasFixedSize(true);
//        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext(), LinearLayoutManager.VERTICAL, false));
//        recyclerView.setAdapter(new Adapter_All_BackLogs(generateBackLogs()));

//        rvTodo = view.findViewById(R.id.rc_todo_tasks);
//        rvInProgress = view.findViewById(R.id.rc_In_Progress_tasks);
//        rvDone = view.findViewById(R.id.rc_done_tasks);

//        rvTodo.setHasFixedSize(true);
//        rvInProgress.setHasFixedSize(true);
//        rvDone.setHasFixedSize(true);
//        //Setting layoutmanager
//        rvTodo.setLayoutManager(new LinearLayoutManager(view.getContext(), LinearLayoutManager.VERTICAL, false));
//        rvInProgress.setLayoutManager(new LinearLayoutManager(view.getContext(), LinearLayoutManager.VERTICAL, false));
//        rvDone.setLayoutManager(new LinearLayoutManager(view.getContext(), LinearLayoutManager.VERTICAL, false));

        //Setting adapter
        Adapter_All_BackLogs adapter_all_backLogs = new Adapter_All_BackLogs(generateBackLogs(), new Adapter_All_BackLogs.OnBackLogListener() {
            @Override
            public void onBackLogClick(int position) {

            }

            @Override
            public void onAssigneeClick(int position) {

            }
        });
//        rvTodo.setAdapter(adapter_all_backLogs);
//        rvInProgress.setAdapter(adapter_all_backLogs);
//        rvDone.setAdapter(adapter_all_backLogs);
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

//        adapter_all_backLogs.setTouchHelper(new ItemTouchHelper(custom_callback));
//        new ItemTouchHelper(custom_callback).attachToRecyclerView(rvTodo);


        return view;
    }
    private class SprintAdapter extends FragmentStatePagerAdapter {

        public SprintAdapter(FragmentManager fm) {
            super(fm);
        }

        @Override
        public Fragment getItem(int i) {
            switch (i) {
                case 0:
                    return new Fragment_Sprint1();
                case 1:
                    return new Fragment_Sprint2();
                default:
                    return new Fragment_Sprint1();
                    //Toast.makeText(context, "Nothing selected", Toast.LENGTH_SHORT).show();;
            }

        }

        @Override
        public int getCount() {
            return FRAGMENT_PAGES;
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            if (position == 1){
                return "Active Sprint";
            }else{
                return "All Sprints";
            }
        }
    }


    public List<Model_BackLog> generateBackLogs() {
        List<Model_BackLog> list = new ArrayList<>();
        list.add(new Model_BackLog("id", false, "zoha", "asd", "sdf", "sd", "asd", "asdf"));
        list.add(new Model_BackLog("id", false, "zoha", "asd", "sdf", "sd", "asd", "asdf"));
        list.add(new Model_BackLog("id", false, "zoha", "asd", "sdf", "sd", "asd", "asdf"));
        list.add(new Model_BackLog("id", false, "zoha", "asd", "sdf", "sd", "asd", "asdf"));
        list.add(new Model_BackLog("id", false, "zoha", "asd", "sdf", "sd", "asd", "asdf"));
        list.add(new Model_BackLog("id", false, "zoha", "asd", "sdf", "sd", "asd", "asdf"));
        list.add(new Model_BackLog("id", false, "zoha", "asd", "sdf", "sd", "asd", "asdf"));

        return list;
    }

    @Override
    public void onAttachmentItemClick(String item) {

    }
}
