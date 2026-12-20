package app.request;

import app.exception.RegistrationFormatException;
import app.util.Validation;

public class RegisterRequest {
    private String email;
    private String name;
    private String password;

    public RegisterRequest() {
    }

    public RegisterRequest(String email, String name, String password) {
        this.email = email;
        this.name = name;
        this.password = password;
        validate();
    }

    public void validate() {
        if (!Validation.isValidEmail(email)
                || !Validation.isLengthInRange(name, 5, 32)
                || !Validation.isLengthInRange(password, 5, 32)) {
            throw new RegistrationFormatException();
        }
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
