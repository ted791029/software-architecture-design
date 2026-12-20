package app.response;

public class RegisterResponse {
    private int id;
    private String email;
    private String name;
    private String token;

    public RegisterResponse() {
    }

    public RegisterResponse(int id, String email, String name, String token) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.token = token;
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

    public String getToken() {
        return token;
    }
}
