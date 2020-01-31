package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Fragment;

import android.app.ActionBar;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Fragment_Developer_Profile extends Fragment {
    private String name, id;
    private TextView tvName, tvDoneTasks, tvAllTasks, tvRemainingTasks, tvEmail, tvPhoneNo;
    private Model_Developer developer;


    public Fragment_Developer_Profile(String id) {
        //this.name = name;
        this.id = id;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_profile, null);
        PieChart pieChart = (PieChart) v.findViewById(R.id.pieChart);



        tvName = v.findViewById(R.id.tv_profile_dev_name);
        tvAllTasks = v.findViewById(R.id.tv_all_tasks);
        tvDoneTasks = v.findViewById(R.id.tv_done_tasts);
        tvRemainingTasks = v.findViewById(R.id.tv_remaining_tasks);
        tvEmail = v.findViewById(R.id.tv_developer_email);
        tvPhoneNo = v.findViewById(R.id.tv_developer_phoneNo);


        MyFireBase.DEVELOPERS_REFERENCE.child(id).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                Log.d("zxzxzxzxzx","Datasnapshot"+dataSnapshot.toString());
                developer = dataSnapshot.getValue(Model_Developer.class);
                Log.d("zxzxzxzxzx","Developer...."+developer.getUid());
                tvName.setText(developer.getName());
                //tvAllTasks.setText();
                if (developer.getEmail() !=null) {
                    tvEmail.setText(developer.getEmail());
                } else {
                    tvEmail.setText("No email added.");
                }
                if (developer.getPhoneNumber()!= null) {
                    tvPhoneNo.setText(developer.getPhoneNumber());
                } else {
                    tvPhoneNo.setText("No Phone Number added.");
                }
                int doneTasks = (developer.getDoneTasks());
                int allTasks = developer.getAssignedTasks();
                int remainingTasks = allTasks-doneTasks;
                tvDoneTasks.setText(String.valueOf(doneTasks));
                tvAllTasks.setText(String.valueOf(allTasks));
                tvRemainingTasks.setText(String.valueOf(remainingTasks));

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        ArrayList<PieEntry> NoOfEmp = new ArrayList();
        NoOfEmp.add(new PieEntry(945f, 0));
        NoOfEmp.add(new PieEntry(1040f, 1));
        NoOfEmp.add(new PieEntry(1133f, 2));
        NoOfEmp.add(new PieEntry(1240f, 3));
        NoOfEmp.add(new PieEntry(1369f, 4));
        NoOfEmp.add(new PieEntry(1487f, 5));
        NoOfEmp.add(new PieEntry(1501f, 6));
        NoOfEmp.add(new PieEntry(1645f, 7));
        NoOfEmp.add(new PieEntry(1578f, 8));
        NoOfEmp.add(new PieEntry(1695f, 9));

        ArrayList year = new ArrayList();
        year.add("2008");
        year.add("2009");
        year.add("2010");
        year.add("2011");
        year.add("2012");
        year.add("2013");
        year.add("2014");
        year.add("2015");
        year.add("2016");
        year.add("2017");

        PieDataSet dataSet = new PieDataSet(NoOfEmp, "Number Of Employees");
        PieData data = new PieData();
        data.addDataSet(dataSet);
        pieChart.setData(data);
        dataSet.setColors(ColorTemplate.COLORFUL_COLORS);
        pieChart.animateXY(1000, 1000);

        return v;
    }
}
