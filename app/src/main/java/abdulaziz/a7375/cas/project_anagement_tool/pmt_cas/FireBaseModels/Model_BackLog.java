package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Model_BackLog {

    private String backLogId;
    private boolean isSelected;
    private boolean isExpanded;
    private String currentStatus,
            assignee_thumbnail,
            assignee_id, backLogName;
    private String commentId;
    private String description;

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }


    public Model_BackLog() {
    }

    public Model_BackLog(String backLogId, boolean isSelected, String currentStatus, String assignee_thumbnail, String assignee_id, String backLogName, String commentId, String description) {
        this.backLogId = backLogId;
        this.isSelected = isSelected;
        this.currentStatus = currentStatus;
        this.assignee_thumbnail = assignee_thumbnail;
        this.assignee_id = assignee_id;
        this.backLogName = backLogName;
        this.commentId = commentId;
        this.description = description;
    }

    public String getBackLogId() {
        return backLogId;
    }

    public void setBackLogId(String backLogId) {
        this.backLogId = backLogId;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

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

    public String getBackLogName() {
        return backLogName;
    }

    public void setBackLogName(String backLogName) {
        this.backLogName = backLogName;
    }

    public String getCommentId() {
        return commentId;
    }

    public void setCommentId(String commentId) {
        this.commentId = commentId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
