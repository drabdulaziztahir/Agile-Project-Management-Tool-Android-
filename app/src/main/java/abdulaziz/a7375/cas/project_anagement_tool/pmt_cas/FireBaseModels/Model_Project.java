package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;


//With this annotation we are going to hide compiler warnings
public class Model_Project {           ///-----0
    //attributs
    private String projectId;
    private String projectName;
    private String projectDescription;
    private int projectDrawableId;
    private String projectEstimatedTime;
    private String projectAdmin;
    private String projectCreationTime;
    private String projectStatus;

//constructor


    public Model_Project(String projectId, String projectName, String projectDescription, int projectDrawableId, String projectEstimatedTime, String projectAdmin, String projectCreationTime, String projectStatus) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.projectDescription = projectDescription;
        this.projectDrawableId = projectDrawableId;
        this.projectEstimatedTime = projectEstimatedTime;
        this.projectAdmin = projectAdmin;
        this.projectCreationTime = projectCreationTime;
        this.projectStatus = projectStatus;
    }

    public String getProjectStatus() {
        return projectStatus;
    }

    public void setProjectStatus(String projectStatus) {
        this.projectStatus = projectStatus;
    }

    public String getProjectCreationTime() {
        return projectCreationTime;
    }

    public void setProjectCreationTime(String projectCreationTime) {
        this.projectCreationTime = projectCreationTime;
    }

    public Model_Project() {
    }


    //getter and setters
    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getProjectAdmin() {
        return projectAdmin;
    }

    public void setProjectAdmin(String projectAdmin) {
        this.projectAdmin = projectAdmin;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public int getProjectDrawableId() {
        return projectDrawableId;
    }

    public void setProjectDrawableId(int projectDrawableId) {
        this.projectDrawableId = projectDrawableId;
    }

    public String getProjectEstimatedTime() {
        return projectEstimatedTime;
    }

    public void setProjectEstimatedTime(String projectEstimatedTime) {
        this.projectEstimatedTime = projectEstimatedTime;
    }


}
