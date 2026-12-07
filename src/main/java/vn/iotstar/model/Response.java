package vn.iotstar.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Response {
    private Boolean status;
    private String message;
    private Object body;

    public static Response ok(String message, Object body) {
        return new Response(true, message, body);
    }

    public static Response fail(String message) {
        return new Response(false, message, null);
    }
}
