package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;

public class Model_Developer {
    private String deviceTokenId;
    private String name;
    private String description;
    private String picture;
    private String uid;
    private String phoneNumber;
    private String developerThumbnail, skills, experience;

    private String email;
    private boolean selected;
    private int assignedTasks, doneTasks;


    public Model_Developer(String deviceTokenId, String name, String description, String picture, String uid, String phoneNumber, String developerThumbnail, String skills, String experience, String email, boolean selected, int assignedTasks, int doneTasks) {
        this.deviceTokenId = deviceTokenId;
        this.name = name;
        this.description = description;
        this.picture = picture;
        this.uid = uid;
        this.phoneNumber = phoneNumber;
        this.developerThumbnail = developerThumbnail;
        this.skills = skills;
        this.experience = experience;
        this.email = email;
        this.selected = selected;
        this.assignedTasks = assignedTasks;
        this.doneTasks = doneTasks;
    }

    public String getDeveloperThumbnail() {
        return developerThumbnail;
    }

    public void setDeveloperThumbnail(String developerThumbnail) {
        this.developerThumbnail = developerThumbnail;
    }

    public Model_Developer() {
    }

    public String getDeviceTokenId() {
        return deviceTokenId;
    }

    public void setDeviceTokenId(String deviceTokenId) {
        this.deviceTokenId = deviceTokenId;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }



    public int getAssignedTasks() {
        return assignedTasks;
    }

    public void setAssignedTasks(int assignedTasks) {
        this.assignedTasks = assignedTasks;
    }

    public int getDoneTasks() {
        return doneTasks;
    }

    public void setDoneTasks(int doneTasks) {
        this.doneTasks = doneTasks;
    }

    public Model_Developer(String name, String description, boolean selected) {
        this.name = name;
        this.description = description;
        this.selected = selected;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPicture() {
        return picture;
    }

    public void setPicture(String picture) {
        this.picture = picture;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }
}
