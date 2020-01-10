package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

public class Model_BackLog {
    private int serialNo;
    private boolean isSelected;
    private String currentStatus;
    private boolean isExpanded;
    public Model_BackLog(int serialNo, String name, String description, String currentStatus, boolean isExpanded,boolean isSelected) {
        this.serialNo = serialNo;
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

    public int getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(int serialNo) {
        this.serialNo = serialNo;
    }

    private String name;
    private String description;

    public String getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(String currentStatus) {
        this.currentStatus = currentStatus;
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
