package dz.appdist.coachhub.model;

public class RecentActivity {
    private String type;
    private String title;
    private String detail;
    private String occurredAt;

    public RecentActivity() {
    }

    public RecentActivity(String type, String title, String detail, String occurredAt) {
        this.type = type;
        this.title = title;
        this.detail = detail;
        this.occurredAt = occurredAt;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public String getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(String occurredAt) {
        this.occurredAt = occurredAt;
    }
}
