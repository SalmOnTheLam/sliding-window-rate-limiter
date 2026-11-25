package io.github.salmonthelam.ratelimiter;

import java.util.HashMap;
import java.util.Map;

public class QueryMapper {

    public Map<String, String> getFieldValue(String query) {
        var fieldValueMap = new HashMap<String, String>();
        if (query == null) {
            return fieldValueMap;
        }

        for (var parameters : query.split("&")) {
            var fieldValuePair = parameters.split("=", 2);
            if (fieldValuePair.length != 2 || fieldValuePair[0].isBlank() || fieldValuePair[1].isBlank()) {
                continue; //malformed field-value pair; ignored
            }
            fieldValueMap.putIfAbsent(fieldValuePair[0], fieldValuePair[1]);
        }

        return fieldValueMap;
    }
}
