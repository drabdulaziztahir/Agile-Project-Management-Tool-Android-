package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;

public class Model_Sprint {
    private String heading, description, startDate, endDate ;
    private boolean isActive, isCompleted ;
    private int noOfBacklogs;

    public int getNoOfBacklogs() {
        return noOfBacklogs;
    }

    public void setNoOfBacklogs(int noOfBacklogs) {
        this.noOfBacklogs = noOfBacklogs;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public String getHeading() {
        return heading;
    }

    public void setHeading(String heading) {
        this.heading = heading;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }
}
