package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;


//With this annotation we are going to hide compiler warnings
public class All_Projects_Model {           ///-----0
    //attributs
    private String projectId;
    private String projectName; //pKey
    private String projectDescription;
    private String projectImages;
    private String projectEstimatedTime;
    private String projectAdmin;


//constructor


    public All_Projects_Model(String projectId, String projectName, String projectDescription, String projectImages, String projectEstimatedTime, String projectAdmin) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.projectDescription = projectDescription;
        this.projectImages = projectImages;
        this.projectEstimatedTime = projectEstimatedTime;
        this.projectAdmin = projectAdmin;
    }

    public All_Projects_Model() {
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

    public String getProjectImages() {
        return projectImages;
    }

    public void setProjectImages(String projectImages) {
        this.projectImages = projectImages;
    }

    public String getProjectEstimatedTime() {
        return projectEstimatedTime;
    }

    public void setProjectEstimatedTime(String projectEstimatedTime) {
        this.projectEstimatedTime = projectEstimatedTime;
    }


    /////subClass BackLogs ----1
    public class All_Projects_BackLogs {

        private String backLogid;
        private String backLogName;
        private String backLogDescription;
        private String backLogStatus;     //toodo inprogress or done
        private String backLogImage;
        private String backLogAssignedTo;
        private String backLogAttachment;

        public class Sub_BackLogs {    //----2

            private String subBackLogId;
            private String subBackLogTitle;
            private String subBackLogDescriptoin;
            private String getSubBackLogStatus;

        }


    }


}
