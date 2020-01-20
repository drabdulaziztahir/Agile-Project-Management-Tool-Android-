package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Model_BackLog {
    private String backLogId;
    private boolean isSelected;
    private boolean isExpanded;
    private String currentStatus,
            assignee_thumbnail,
            assignee_id;

    public Model_BackLog()  {

    }

    public Model_BackLog(String backLogId, String name, String description, String currentStatus, boolean isExpanded, boolean isSelected) {
        this.backLogId = backLogId;
        this.name = name;
        this.description = description;
        this.currentStatus = currentStatus;
        this.isExpanded = isExpanded;
        this.isSelected = isSelected;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public String getBackLogId() {
        return backLogId;
    }

    public void setBackLogId(String backLogId) {
        this.backLogId = backLogId;
    }

    private String name;
    private String description;

    public String getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(String currentStatus) {
        this.currentStatus = currentStatus;
    }

    public String getAssignee_thumbnail() {

        return assignee_thumbnail;
    }

    public void setAssignee_thumbnail(String assignee_thumbnail) {
        this.assignee_thumbnail = assignee_thumbnail;
    }

    public String getAssignee_id() {
        return assignee_id;
    }

    public void setAssignee_id(String assignee_id) {
        this.assignee_id = assignee_id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }
}
