package app.request;

public class QueryRequest {
    private String keyword;

    public QueryRequest() {
    }

    public QueryRequest(String keyword) {
        this.keyword = keyword;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
}
