package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;

import android.graphics.drawable.Drawable;

public class Model_Project {

    public Drawable project_image;
    public String project_name;
    public String project_description;
    public String project_estimated_time;


    public String getProject_description() {
        return project_description;
    }

    public void setProject_description(String project_description) {
        this.project_description = project_description;
    }

    public String getProject_estimated_time() {
        return project_estimated_time;
    }

    public void setProject_estimated_time(String project_estimated_time) {
        this.project_estimated_time = project_estimated_time;
    }


    public Model_Project() {
    }

    public Model_Project(Drawable project_image, String project_name, String project_description, String project_estimated_time) {
        this.project_image = project_image;
        this.project_name = project_name;
        this.project_description = project_description;
        this.project_estimated_time = project_estimated_time;
    }

    public Drawable getProject_image() {
        return project_image;
    }

    public void setProject_image(Drawable project_image) {
        this.project_image = project_image;
    }

    public String getProject_name() {
        return project_name;
    }

    public void setProject_name(String project_name) {
        this.project_name = project_name;
    }
}
