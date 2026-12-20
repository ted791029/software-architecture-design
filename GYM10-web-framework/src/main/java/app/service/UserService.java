package app.service;

import app.exception.DuplicateEmailException;
import app.exception.ForbiddenException;
import app.exception.InvalidCredentialsException;
import app.model.User;
import app.repository.UserRepository;
import app.request.LoginRequest;
import app.request.QueryRequest;
import app.request.RegisterRequest;
import app.request.RenameRequest;
import app.response.LoginResponse;
import app.response.QueryResponse;
import app.response.RegisterResponse;
import framework.core.annotation.compose.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final AuthService authService;

    public UserService(UserRepository userRepository, AuthService authService) {
        this.userRepository = userRepository;
        this.authService = authService;
    }

    public RegisterResponse register(RegisterRequest registerRequest) {
        registerRequest.validate();
        if (userRepository.findByEmail(registerRequest.getEmail()) != null) {
            throw new DuplicateEmailException();
        }
        User user = userRepository.register(
                registerRequest.getEmail(),
                registerRequest.getName(),
                registerRequest.getPassword());
        String token = authService.generateToken(user);
        return new RegisterResponse(user.getId(), user.getEmail(), user.getName(), token);
    }

    public LoginResponse login(LoginRequest loginRequest) {
        loginRequest.validate();
        User user = userRepository.findByEmailAndPassword(
                loginRequest.getEmail(), loginRequest.getPassword());
        if (user == null) {
            throw new InvalidCredentialsException();
        }
        String token = authService.generateToken(user);
        return new LoginResponse(user.getId(), user.getEmail(), user.getName(), token);
    }

    public void rename(User currentUser, RenameRequest renameRequest) {
        if (currentUser.getId() != renameRequest.getUserId()) {
            throw new ForbiddenException();
        }
        renameRequest.validate();
        currentUser.setName(renameRequest.getNewName());
        userRepository.update(currentUser);
    }

    public List<QueryResponse> query(QueryRequest queryRequest) {
        List<User> users;
        if (queryRequest.getKeyword() == null) {
            users = userRepository.findAll();
        } else {
            users = userRepository.findByNameContaining(queryRequest.getKeyword());
        }
        List<QueryResponse> result = new ArrayList<>();
        for (User user : users) {
            result.add(new QueryResponse(user.getId(), user.getEmail(), user.getName()));
        }
        return result;
    }
}
