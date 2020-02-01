package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_BackLogs;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_For_Admin;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Admin_Profile_View;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Fragment_Admin_Profile extends Fragment {

    private RecyclerView rv_Profile_View;
    private Adapter_For_Admin adapter_for_admin;
    private List<Admin_Profile_View> list = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v  = inflater.inflate(R.layout.activity_activaty__admin__profile, null);
        rv_Profile_View = v.findViewById(R.id.rv_Profile_View);

        list = generateData();
        rv_Profile_View.setHasFixedSize(true);
        adapter_for_admin = new Adapter_For_Admin(list,getContext());
        rv_Profile_View.setLayoutManager(new LinearLayoutManager(v.getContext(), LinearLayoutManager.VERTICAL, false));
        rv_Profile_View.setAdapter(adapter_for_admin);
        rv_Profile_View.addItemDecoration(new DividerItemDecoration(v.getContext(),DividerItemDecoration.VERTICAL));


        return v;
    }

    public List<Admin_Profile_View> generateData(){
        List<Admin_Profile_View> aList = new ArrayList<Admin_Profile_View>();
        aList.add(new Admin_Profile_View(R.drawable.person,"Rehman waris","Backlog of developer","Comment for developer","1/2/2020"));
        aList.add(new Admin_Profile_View(R.drawable.person,"Rehman waris","Backlog of developer","Comment for developer","1/2/2020"));
        aList.add(new Admin_Profile_View(R.drawable.person,"Rehman waris","Backlog of developer","Comment for developer","1/2/2020"));
        aList.add(new Admin_Profile_View(R.drawable.person,"Rehman waris","Backlog of developer","Comment for developer","1/2/2020"));
        aList.add(new Admin_Profile_View(R.drawable.person,"Rehman waris","Backlog of developer","Comment for developer","1/2/2020"));
        return aList;
    }

}