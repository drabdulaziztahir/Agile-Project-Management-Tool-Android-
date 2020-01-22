package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Show_Developer_Detail;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_Developers;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Dialogs.Dialog_Select_Developers;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Fragment_Developers extends Fragment {
    FloatingActionButton fabAddDevelopers;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_developers, container, false);
        RecyclerView recyclerView;
        recyclerView = view.findViewById(R.id.rc_developers_container);
        fabAddDevelopers = view.findViewById(R.id.fabAddDevelopers);

        fabAddDevelopers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialog_Select_Developers dialog_select_developers = new Dialog_Select_Developers(true);
                dialog_select_developers.show(getFragmentManager(), "Getting_Company_Developers");
            }
        });

        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext(), LinearLayoutManager.VERTICAL, false));
        recyclerView.setAdapter(new Adapter_All_Developers(generateDevelopers(), new Adapter_All_Developers.DeveloperOnClick() {
            @Override
            public void developerOnClick(int position,String id) {
                //Model_Developer developer= list.get
                Toast.makeText(getContext(), "Developer Name", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(getContext(), Activity_Show_Developer_Detail.class));
            }
        }));
        recyclerView.addItemDecoration(new DividerItemDecoration(view.getContext(),DividerItemDecoration.VERTICAL));
        return view;
    }


    private List<Model_Developer> generateDevelopers() {
        List<Model_Developer> list = new ArrayList<>();
        list.add(new Model_Developer("Ali", "HardWorking",  false));
        list.add(new Model_Developer("Raza", "HardWorking",  false));
        list.add(new Model_Developer("Noman", "HardWorking",  false));
        list.add(new Model_Developer("Salman", "HardWorking",  false));
        list.add(new Model_Developer("Masood",  "HardWorking",  false));
        list.add(new Model_Developer("Daniyal", "HardWorking",  false));
        list.add(new Model_Developer("Muddassir", "HardWorking",  false));
        return list;
    }

}
