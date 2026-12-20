package app.request;

import app.exception.NameFormatException;
import app.util.Validation;

public class RenameRequest {
    private String newName;
    private int userId;

    public RenameRequest() {
    }

    public RenameRequest(String newName) {
        this.newName = newName;
    }

    public void validate() {
        if (!Validation.isLengthInRange(newName, 5, 32)) {
            throw new NameFormatException();
        }
    }

    public String getNewName() {
        return newName;
    }

    public void setNewName(String newName) {
        this.newName = newName;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}
