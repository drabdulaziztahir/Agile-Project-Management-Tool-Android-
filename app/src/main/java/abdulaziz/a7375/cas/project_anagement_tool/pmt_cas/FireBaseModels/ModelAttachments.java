package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels;

public class ModelAttachments {

    String url;
    String attachmentId;

    public ModelAttachments() {
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getAttachmentid() {
        return attachmentId;
    }

    public void setAttachmentid(String attachmentid) {
        this.attachmentId = attachmentid;
    }

    public ModelAttachments(String url, String attachmentid) {
        this.url = url;
        this.attachmentId = attachmentid;
    }
}
