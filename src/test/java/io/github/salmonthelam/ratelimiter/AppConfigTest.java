package io.github.salmonthelam.ratelimiter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class AppConfigTest {
    
    private static AppConfig appConfig;

    @BeforeAll
    public static void setUp() {
        appConfig = new AppConfig("application.properties");
    }

    @Test
    public void getString_worksAsExpected() {
        //arrange
        var defaultValue = "default";

        //act - see setUp()

        //assert
        assertEquals("/valid/url", appConfig.getString("string.valid", defaultValue)); //spaces were removed too
        assertEquals(defaultValue, appConfig.getString("string.empty", defaultValue));
        assertEquals(defaultValue, appConfig.getString("string.whiteSpacesOnly", defaultValue));
        assertEquals(defaultValue, appConfig.getString("string.missing", defaultValue));
    }

    @Test
    public void getInt_worksAsExpected() {
        //arrange
        var defaultValue = 0;

        //act - see setUp()

        //assert
        assertEquals(123, appConfig.getInt("int.valid", defaultValue)); //spaces were removed too
        assertEquals(defaultValue, appConfig.getInt("int.empty", defaultValue));
        assertEquals(defaultValue, appConfig.getInt("int.whiteSpacesOnly", defaultValue));
        assertEquals(defaultValue, appConfig.getInt("int.missing", defaultValue));
    }

    @Test
    public void getLong_worksAsExpected() {
        //arrange
        var defaultValue = 0L;

        //act - see setUp()

        //assert
        assertEquals(9876543210L, appConfig.getLong("long.valid", defaultValue)); //spaces were removed too
        assertEquals(defaultValue, appConfig.getLong("long.empty", defaultValue));
        assertEquals(defaultValue, appConfig.getLong("long.whiteSpacesOnly", defaultValue));
        assertEquals(defaultValue, appConfig.getLong("long.missing", defaultValue));
    }
}
