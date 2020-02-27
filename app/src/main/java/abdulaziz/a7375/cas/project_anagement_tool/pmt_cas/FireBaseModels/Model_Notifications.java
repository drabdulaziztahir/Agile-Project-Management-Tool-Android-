package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;

public class Model_Notifications {
    String NotificationKey;
    String title;
    String body;
    String flag;
    String fromKey;

    public Model_Notifications(String notificationKey, String title, String body, String flag, String fromKey) {
        NotificationKey = notificationKey;
        this.title = title;
        this.body = body;
        this.flag = flag;
        this.fromKey = fromKey;
    }

    public String getFromKey() {
        return fromKey;
    }

    public void setFromKey(String fromKey) {
        this.fromKey = fromKey;
    }

    public String getNotificationKey() {
        return NotificationKey;
    }

    public void setNotificationKey(String notificationKey) {
        this.NotificationKey = notificationKey;
    }

    public String isFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public Model_Notifications() {
    }

    public Model_Notifications(String title, String body) {
        this.title = title;
        this.body = body;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }
}
