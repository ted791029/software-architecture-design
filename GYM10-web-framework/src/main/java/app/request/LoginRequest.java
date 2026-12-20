package app.request;

import app.exception.LoginFormatException;
import app.util.Validation;

public class LoginRequest {
    private String email;
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
        validate();
    }

    public void validate() {
        if (!Validation.isValidEmail(email) || !Validation.isLengthInRange(password, 5, 32)) {
            throw new LoginFormatException();
        }
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
