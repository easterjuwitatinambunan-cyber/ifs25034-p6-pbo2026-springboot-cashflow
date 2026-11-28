package org.delcom.ifs25034springbootcashflow.adapter.ai;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MiniJsonTest {

    @Test
    @SuppressWarnings("unchecked")
    void parsesNestedStructures() {
        String json = " {\"a\": [1, -2, 3.5, 1e2, \"x\\n\\t\\r\\b\\f\\\"\\\\\\/\\u0041\", true, false, null], "
                + "\"b\": {}, \"c\": [] , \"d\": {\"k\": \"v\", \"n\": 7}} ";
        Map<String, Object> root = (Map<String, Object>) MiniJson.parse(json);
        List<Object> a = (List<Object>) root.get("a");
        assertEquals(1L, a.get(0));
        assertEquals(-2L, a.get(1));
        assertEquals(3.5, a.get(2));
        assertEquals(100.0, a.get(3));
        assertEquals("x\n\t\r\b\f\"\\/A", a.get(4));
        assertEquals(Boolean.TRUE, a.get(5));
        assertEquals(Boolean.FALSE, a.get(6));
        assertNull(a.get(7));
        assertEquals(Map.of(), root.get("b"));
        assertEquals(List.of(), root.get("c"));
        assertEquals("v", ((Map<String, Object>) root.get("d")).get("k"));
        assertEquals(7L, ((Map<String, Object>) root.get("d")).get("n"));
        assertEquals("hai", MiniJson.parse("\"hai\""));
    }

    @Test
    void rejectsInvalidJson() {
        String[] invalid = {null, "", "x", "tru", "{\"a\" 1}", "{a:1}", "[1 2]", "[1,", "\"abc", "1 x", "{\"a\":1"};
        for (String bad : invalid) {
            assertThrows(IllegalArgumentException.class, () -> MiniJson.parse(bad), String.valueOf(bad));
        }
        assertThrows(RuntimeException.class, () -> MiniJson.parse("\"\\u00\""));
    }

    @Test
    void quoteEscapesSpecialCharacters() {
        assertEquals("\"\"", MiniJson.quote(null));
        String input = "a\"b\\c\nd\re\tf" + (char) 1 + "g";
        assertEquals("\"a\\\"b\\\\c\\nd\\re\\tf\\u0001g\"", MiniJson.quote(input));
        assertEquals("\"biasa\"", MiniJson.quote("biasa"));
    }
}
