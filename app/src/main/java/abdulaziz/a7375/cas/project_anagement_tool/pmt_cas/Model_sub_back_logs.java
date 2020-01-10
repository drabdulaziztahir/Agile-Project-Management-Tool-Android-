package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

public class Model_sub_back_logs {

    private  int id;
    private String title;
    private  String description;
    private  boolean status;

    public Model_sub_back_logs() {
    }

    public Model_sub_back_logs(int id, String title, String description, boolean status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }
}
