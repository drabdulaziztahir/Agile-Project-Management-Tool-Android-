package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;

public class Model_Comments {
    private String comment;
    private String commentedById;
    private String id;
    private String postedDate;

    public String getTaskAssignedToId() {
        return taskAssignedToId;
    }

    public void setTaskAssignedToId(String taskAssignedToId) {
        this.taskAssignedToId = taskAssignedToId;
    }

    private String taskAssignedToId;

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getCommentedById() {
        return commentedById;
    }

    public void setCommentedById(String commentedById) {
        this.commentedById = commentedById;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPostedDate() {
        return postedDate;
    }

    public void setPostedDate(String postedDate) {
        this.postedDate = postedDate;
    }
}
