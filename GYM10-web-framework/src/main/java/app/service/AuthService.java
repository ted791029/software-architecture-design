package app.service;

import app.exception.AuthenticationException;
import app.model.User;
import app.repository.UserRepository;
import framework.core.annotation.compose.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.util.Date;

@Service
public class AuthService {
    private static final String SECRET = "dojo10-secret-key";
    private static final long EXPIRATION_MS = 24 * 60 * 60 * 1000L;

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public String generateToken(User user) {
        Algorithm algorithm = Algorithm.HMAC256(SECRET);
        String token = JWT.create()
                .withClaim("userId", user.getId())
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .sign(algorithm);
        user.setToken(token);
        return token;
    }

    public User authenticate(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new AuthenticationException();
        }
        String token = authorizationHeader.substring("Bearer ".length()).trim();
        if (token.isEmpty()) {
            throw new AuthenticationException();
        }
        try {
            Algorithm algorithm = Algorithm.HMAC256(SECRET);
            DecodedJWT decoded = JWT.require(algorithm).build().verify(token);
            int userId = decoded.getClaim("userId").asInt();
            User user = userRepository.findById(userId);
            if (user == null) {
                throw new AuthenticationException();
            }
            return user;
        } catch (JWTVerificationException e) {
            throw new AuthenticationException();
        }
    }
}
