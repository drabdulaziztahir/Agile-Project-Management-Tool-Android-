package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;

public class Admin_Profile_View {

    int imageId;
    String name, backlog,comment, dateTime;

    public Admin_Profile_View(int imageId, String name, String backlog, String comment, String dateTime) {
        this.imageId = imageId;
        this.name = name;
        this.backlog = backlog;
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

    public String getBacklog() {
        return backlog;
    }

    public void setBacklog(String backlog) {
        this.backlog = backlog;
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
