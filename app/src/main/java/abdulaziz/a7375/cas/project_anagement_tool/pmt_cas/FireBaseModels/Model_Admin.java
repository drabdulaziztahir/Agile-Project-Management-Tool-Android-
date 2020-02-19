package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;

public class Model_Admin {
    String deviceTokenId, uid, name, companyid, pictureId, thumbPictureId, address, contactNo, email, experience, qualification, allCompaniesIds;

    public Model_Admin() {
    }

    public Model_Admin(String deviceTokenId, String uid, String name, String companyid, String pictureId, String thumbPictureId, String address, String contactNo, String email, String experience, String qualification, String allCompaniesIds) {
        this.deviceTokenId = deviceTokenId;
        this.uid = uid;
        this.name = name;
        this.companyid = companyid;
        this.pictureId = pictureId;
        this.thumbPictureId = thumbPictureId;
        this.address = address;
        this.contactNo = contactNo;
        this.email = email;
        this.experience = experience;
        this.qualification = qualification;
        this.allCompaniesIds = allCompaniesIds;
    }

    public String getDeviceTokenId() {
        return deviceTokenId;
    }

    public void setDeviceTokenId(String deviceTokenId) {
        this.deviceTokenId = deviceTokenId;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCompanyid() {
        return companyid;
    }

    public void setCompanyid(String companyid) {
        this.companyid = companyid;
    }

    public String getPictureId() {
        return pictureId;
    }

    public void setPictureId(String pictureId) {
        this.pictureId = pictureId;
    }

    public String getThumbPictureId() {
        return thumbPictureId;
    }

    public void setThumbPictureId(String thumbPictureId) {
        this.thumbPictureId = thumbPictureId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContactNo() {
        return contactNo;
    }

    public void setContactNo(String contactNo) {
        this.contactNo = contactNo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    public String getAllCompaniesIds() {
        return allCompaniesIds;
    }

    public void setAllCompaniesIds(String allCompaniesIds) {
        this.allCompaniesIds = allCompaniesIds;
    }
}
