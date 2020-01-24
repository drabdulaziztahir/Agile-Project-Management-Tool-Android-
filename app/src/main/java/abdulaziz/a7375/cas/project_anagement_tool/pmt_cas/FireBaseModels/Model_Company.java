package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;

public class Model_Company {
    private String name, domainUnique, description, adminId,imageThumb;


    public Model_Company() {
    }

    public Model_Company(String name, String domainUnique, String description, String adminId, String imageThumb) {
        this.name = name;
        this.domainUnique = domainUnique;
        this.description = description;
        this.adminId = adminId;
        this.imageThumb = imageThumb;
    }

    public String getImageThumb() {
        return imageThumb;
    }

    public void setImageThumb(String imageThumb) {
        this.imageThumb = imageThumb;
    }

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDomainUnique() {
        return domainUnique;
    }

    public void setDomainUnique(String domainUnique) {
        this.domainUnique = domainUnique;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
