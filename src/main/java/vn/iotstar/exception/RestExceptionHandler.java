package vn.iotstar.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import vn.iotstar.model.Response;

@RestControllerAdvice(basePackages = "vn.iotstar.controller.api")
public class RestExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Response> handleApi(ApiException ex) {
        return ResponseEntity.status(ex.getStatus()).body(Response.fail(ex.getMessage()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Response> handleSize(MaxUploadSizeExceededException ex) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(Response.fail("Tệp vượt quá dung lượng cho phép (10MB)"));
    }

    @ExceptionHandler({ MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class })
    public ResponseEntity<Response> handleBadParam(Exception ex) {
        return ResponseEntity.badRequest().body(Response.fail("Tham số không hợp lệ hoặc bị thiếu"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Response> handleData(DataIntegrityViolationException ex) {
        return ResponseEntity.badRequest().body(Response.fail("Dữ liệu không hợp lệ hoặc vi phạm ràng buộc"));
    }
}
