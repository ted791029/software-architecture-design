package app.controller;

import app.model.User;
import app.request.LoginRequest;
import app.request.QueryRequest;
import app.request.RegisterRequest;
import app.request.RenameRequest;
import app.response.LoginResponse;
import app.response.QueryResponse;
import app.response.RegisterResponse;
import app.service.AuthService;
import app.service.UserService;
import framework.core.annotation.compose.GetMapping;
import framework.core.annotation.compose.PatchMapping;
import framework.core.annotation.compose.PostMapping;
import framework.core.annotation.compose.RestController;
import framework.core.annotation.meta.PathVariable;
import framework.core.annotation.meta.RequestBody;
import framework.core.annotation.meta.RequestHeader;
import framework.core.annotation.meta.RequestMapping;
import framework.core.annotation.meta.RequestParam;
import framework.core.http.HTTPResponse;

import java.util.List;

@RestController
@RequestMapping(path = "/api/users")
public class UserController {
    private final UserService userService;
    private final AuthService authService;

    public UserController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping(produces = "application/json")
    public RegisterResponse register(@RequestBody RegisterRequest registerRequest) {
        return userService.register(registerRequest);
    }

    @PostMapping(path = "/login", produces = "application/json")
    public LoginResponse login(@RequestBody LoginRequest loginRequest) {
        return userService.login(loginRequest);
    }

    @PatchMapping(path = "/{userId}")
    public HTTPResponse rename(@RequestHeader("Authorization") String authorization,
                               @PathVariable("userId") int userId,
                               @RequestBody RenameRequest renameRequest) {
        User currentUser = authService.authenticate(authorization);
        renameRequest.setUserId(userId);
        userService.rename(currentUser, renameRequest);
        return HTTPResponse.noContent();
    }

    @GetMapping(produces = "application/json")
    public HTTPResponse query(@RequestHeader("Authorization") String authorization,
                              @RequestParam(value = "keyword", required = false) String keyword) {
        authService.authenticate(authorization);
        List<QueryResponse> users = userService.query(new QueryRequest(keyword));
        return HTTPResponse.ok(users);
    }
}
