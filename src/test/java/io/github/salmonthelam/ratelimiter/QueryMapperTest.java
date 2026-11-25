package io.github.salmonthelam.ratelimiter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class QueryMapperTest {
    
    private static QueryMapper queryMapper;

    @BeforeAll
    public static void setUp() {
        queryMapper = new QueryMapper();
    }

    @Test
    public void getFieldValue_queryIsNull_emptyMapIsReturned() {
        //arrange + act
        var map = queryMapper.getFieldValue(null);

        //assert
        assertEquals(0, map.size());
    }

    @Test
    public void getFieldValue_queryIsEmpty_emptyMapIsReturned() {
        //arrange
        var query = "";

        //act
        var map = queryMapper.getFieldValue(query);

        //assert
        assertEquals(0, map.size());
    }

    @Test
    public void getFieldValue_queryIsNotEmpty_validEntriesAreReturned() {
        //arrange
        var validKey = "validKey";
        var validValue = "validValue";
        var anotherValidKey = "anotherValidKey";
        var anotherValidValue = "anotherValidValue";
        var yetAnotherValidKey = "yetAnotherValidKey";
        var yetAnotherValidValue = "2+2=5";
        var query = "=&" //missing key and value
            .concat(validKey).concat("=").concat(validValue) //valid
            .concat("&keyWithNoValue=&") // missing key 
            .concat(anotherValidKey).concat("=").concat(anotherValidValue) //valid
            .concat("&=ValueWithNoKey&") // missing value
            .concat(yetAnotherValidKey).concat("=").concat(yetAnotherValidValue) //valid
            .concat("&"); //missing key and value

        //act
        var map = queryMapper.getFieldValue(query);

        //assert
        assertEquals(3, map.size());
        assertEquals(validValue, map.get(validKey));
        assertEquals(anotherValidValue, map.get(anotherValidKey));
        assertEquals(yetAnotherValidValue, map.get(yetAnotherValidKey));
    }
}
