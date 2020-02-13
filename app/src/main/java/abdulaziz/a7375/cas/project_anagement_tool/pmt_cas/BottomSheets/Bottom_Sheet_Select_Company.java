package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_All_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Developer;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Bottom_Sheet_Select_Company extends BottomSheetDialogFragment {
//implements View.OnClickListener
    private ItemClickListener mListener;
    private List<Model_Company> companyList;
    private RecyclerView rv_assign_company;
    private Adapter_All_Companies adapter_all_companies;
    private ProgressBar pgbSheetSelectCompany;

    public Bottom_Sheet_Select_Company(ItemClickListener mListener) {
        this.mListener = mListener;
    }

//    public Bottom_Sheet_Assignee(List<Model_Developer> developerList) {
//        this.developerList = developerList;
//    }

//
//    @Override
//    public void onClick(View v) {
//        TextView tvSelectedItem = (TextView) v;
//        mListener.onItemClick(tvSelectedItem.getText().toString(), "No Name");
//        dismiss();
//    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_dialog_show_all_companies, container, false);

        pgbSheetSelectCompany = view.findViewById(R.id.pgbSheetSelectCompany);

        //View childView = getLayoutInflater().inflate(R.layout.bottom_sheet_dialog_assignee_row, null);
        rv_assign_company = view.findViewById(R.id.rv_all_companies);
        rv_assign_company.setHasFixedSize(true);
        rv_assign_company.setLayoutManager(new LinearLayoutManager(getContext()));

        companyList = new ArrayList<>();
        generateData();

//        CircleImageView circleImageView = childView.findViewById(R.id.assignee_person);
//        TextView tvProjectName = childView.findViewById(R.id.tv_assignee_name);
//        Model_Developer developer = developerList.get(0);
//        tvProjectName.setText(developer.getName());
//        Uri uri = Uri.parse(Uri.decode(developer.getPicture()));
//        Bitmap bitmap = BitmapFactory.decodeFile(uri.toString());
//        parentLayout.addView(childView);

     return view;
    }


    public interface ItemClickListener {
        void onItemClick(String itemId, String itemName);
    }

    private List<Model_Company> generateData() {
        Log.d("aaaaaaaaaaaaaa", "Getting all Companies");
        MyFireBase.COMPANY_REFERENCE.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                pgbSheetSelectCompany.setVisibility(View.GONE);
                for (DataSnapshot dataSnapshot1 : dataSnapshot.getChildren()){
                    Log.d("aaaaaaaaaaaaaa", "Getting all Companies ...IN_METHOD");
                    Model_Company company = dataSnapshot1.child("CompanyDetails").getValue(Model_Company.class);
                    //Log.d("aaaaaaaaaaaaaaaaa", "Company adding"+ company.getName());
                    Log.d("aaaaaaaaaaaaaaaaaaa", dataSnapshot1.toString());
                    companyList.add(company);
                }
                adapter_all_companies = new Adapter_All_Companies(companyList,mListener);
                rv_assign_company.setAdapter(adapter_all_companies);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
    return companyList;
    }
}