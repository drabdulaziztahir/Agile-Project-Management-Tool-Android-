package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;

public class Model_Sub_Admin {
    private String name, uid, email,deviceTokenId ;


    public Model_Sub_Admin() {
    }

    public Model_Sub_Admin(String name, String uid, String email, String deviceTokenId) {
        this.name = name;
        this.uid = uid;
        this.email = email;
        this.deviceTokenId = deviceTokenId;
    }

    public String getDeviceTokenId() {
        return deviceTokenId;
    }

    public void setDeviceTokenId(String deviceTokenId) {
        this.deviceTokenId = deviceTokenId;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
