package app.response;

public class QueryResponse {
    private int id;
    private String email;
    private String name;

    public QueryResponse() {
    }

    public QueryResponse(int id, String email, String name) {
        this.id = id;
        this.email = email;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }
}
