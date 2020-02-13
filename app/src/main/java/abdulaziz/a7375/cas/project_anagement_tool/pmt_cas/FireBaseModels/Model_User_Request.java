package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;

public class Model_User_Request {
    private String name, uid;
    private boolean isRequestedForSubAdmin;

    public Model_User_Request(String name, String uid, boolean isRequestedForSubAdmin) {
        this.name = name;
        this.uid = uid;
        this.isRequestedForSubAdmin = isRequestedForSubAdmin;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public boolean isRequestedForSubAdmin() {
        return isRequestedForSubAdmin;
    }

    public void setRequestedForSubAdmin(boolean requestedForSubAdmin) {
        isRequestedForSubAdmin = requestedForSubAdmin;
    }
}
