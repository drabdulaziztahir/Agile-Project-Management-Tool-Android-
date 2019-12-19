package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import android.graphics.drawable.Drawable;

public class ModelClass {

    Drawable image;
    String project;

    public ModelClass() {
    }

    public ModelClass(Drawable image, String project) {
        this.image = image;
        this.project = project;
    }

    public Drawable getImage() {
        return image;
    }

    public void setImage(Drawable image) {
        this.image = image;
    }

    public String getProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }
}
