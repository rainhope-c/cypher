public class SpiderNews {
    private String title;
    private String source;
    private String date;
    private String content;
    private String url;
    public SpiderNews(String title, String source, String time, String content, String url) {
        this.title = title;
        this.source = source;
        this.date = time;
        this.content = content;
        this.url = url;
    }
    // 无参构造函数
    public SpiderNews() {
    }
    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
    public String getUrl() {
        return url;
    }
    public void setUrl(String url) {
        this.url = url;
    }
}

