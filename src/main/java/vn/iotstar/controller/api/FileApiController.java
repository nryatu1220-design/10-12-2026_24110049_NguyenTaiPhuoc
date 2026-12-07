package vn.iotstar.controller.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import vn.iotstar.exception.ApiException;
import vn.iotstar.model.Response;
import vn.iotstar.service.StorageService;

/** GraphQL không upload file trực tiếp -> upload qua endpoint này, nhận tên file rồi đưa vào mutation. */
@Tag(name = "File API")
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileApiController {
    private final StorageService storage;

    @PostMapping("/upload")
    public ResponseEntity<Response> upload(@RequestParam("file") MultipartFile file) {
        String name = storage.store(file);
        if (name == null) throw ApiException.badRequest("Chưa chọn tệp");
        return ResponseEntity.ok(Response.ok("Tải lên thành công", name));
    }
}
