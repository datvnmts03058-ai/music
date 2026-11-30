package utils;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;

class TokenUtilTest {

    @Test @Tag("smoke") @DisplayName("[UT-TOKEN-01] Token đúng độ dài và chỉ gồm chữ/số")
    void tokenFormat() {
        String t = TokenUtil.generateToken(25);
        assertEquals(25, t.length());
        assertTrue(t.matches("[A-Za-z0-9]{25}"));
    }

}
