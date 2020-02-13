package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;

public class MyFireBase {

    public static FirebaseDatabase DATABASE_INSTANCE = FirebaseDatabase.getInstance();
    public static DatabaseReference ROOT_REFERENCE =  DATABASE_INSTANCE.getReference("PMT_CAS");

    //COMPANY REFERENCES..
    public static DatabaseReference COMPANY_REFERENCE = MyFireBase.DATABASE_INSTANCE.getReference("PMT_CAS").child("Company");
    //public static DatabaseReference COMPANY_DETAILS = MyFireBase.DATABASE_INSTANCE.getReference("PMT_CAS").child("Company").child("CompanyDetails");
    //public static DatabaseReference COMPANY_REQUESTS = MyFireBase.DATABASE_INSTANCE.getReference("PMT_CAS").child("Company").child("CompanyRequests");

    //PROJECTS REFERENCES..
    public static DatabaseReference PROJECTS_REFERENCE = MyFireBase.DATABASE_INSTANCE.getReference("PMT_CAS").child("Projects");


    //SPRINTS REFERENCES..
    public static DatabaseReference SPRINTS_REFERENCE = MyFireBase.DATABASE_INSTANCE.getReference("PMT_CAS").child("Sprints");


    //BackLogs REFERENCE
    public static DatabaseReference BACKLOGS_REFERENCE = MyFireBase.DATABASE_INSTANCE.getReference("PMT_CAS").child("BackLogs");

    //COMMENTS REFERENCE
    public static DatabaseReference getCommentRefOnBackLog(String backLogId){
        return DATABASE_INSTANCE.getReference("PMT_CAS").child("BackLogs").child(MainActivity.projectKey).child(backLogId).child("Comments");
    }

    //USERS REFERENCES..
    public static DatabaseReference USERS_REFERENCE = MyFireBase.DATABASE_INSTANCE.getReference("PMT_CAS").child("Users");
    public static DatabaseReference ADMINS_REFERENCE = MyFireBase.DATABASE_INSTANCE.getReference("PMT_CAS").child("Users").child("Admins");
    public static DatabaseReference DEVELOPERS_REFERENCE = MyFireBase.DATABASE_INSTANCE.getReference("PMT_CAS").child("Users").child("Developers");
    public static DatabaseReference SUB_ADMINS_REFERENCE = MyFireBase.DATABASE_INSTANCE.getReference("PMT_CAS").child("Users").child("SubAdmins");
    //public static DatabaseReference COMPANY_REFERENCE = MyFireBase.DATABASE_INSTANCE.getReference("PMT_CAS").child("Company");
}
