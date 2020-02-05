package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;

public class Admin_Profile_View {

    int imageId;
    String name;
    String backlogName;
    String backLogId;

    public String getBackLogId() {
        return backLogId;
    }

    public void setBackLogId(String backLogId) {
        this.backLogId = backLogId;
    }

    String comment;
    String dateTime;

    public Admin_Profile_View(int imageId, String name, String backlogName,String backLogId,  String comment, String dateTime) {
        this.imageId = imageId;
        this.name = name;
        this.backlogName = backlogName;
        this.backLogId = backLogId;
        this.comment = comment;
        this.dateTime = dateTime;
    }

    public int getImageId() {
        return imageId;
    }

    public void setImageId(int imageId) {
        this.imageId = imageId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBacklogName() {
        return backlogName;
    }

    public void setBacklogName(String backlogName) {
        this.backlogName = backlogName;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }
}
