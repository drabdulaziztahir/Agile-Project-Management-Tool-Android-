package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class MyFireBase {

    public static FirebaseDatabase databaseInstance = FirebaseDatabase.getInstance();
    public static DatabaseReference rootReference =  databaseInstance.getReference("PMT_CAS");
    

}
