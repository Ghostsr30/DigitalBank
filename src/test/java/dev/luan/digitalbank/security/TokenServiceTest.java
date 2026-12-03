package dev.luan.digitalbank.security;


import dev.luan.digitalbank.domain.UserRole;
import dev.luan.digitalbank.entities.User;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

public class TokenServiceTest {

    private TokenService tokenService;

    @BeforeEach
    void setup() {
        tokenService = new TokenService();
        ReflectionTestUtils.setField(tokenService, "secret", "my-test-secret");
    }

    @Test
    void generateAndValidateToken(){
        User user = new User("luan@gmail.com", "1234", UserRole.USER);

        String token = tokenService.generateToken(user);
        String subject = tokenService.validateToken(token);

        Assertions.assertNotNull(token);
        Assertions.assertFalse(token.isEmpty());
        Assertions.assertEquals("luan@gmail.com", subject);
    }

    @Test
    void emptyTokenIsInvalid(){
        String subject = tokenService.validateToken("token-errado");
        Assertions.assertNotEquals("", subject);
    }
}
