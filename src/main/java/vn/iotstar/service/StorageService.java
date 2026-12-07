package vn.iotstar.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.exception.ApiException;

@Service
public class StorageService {
    private final Path root;

    public StorageService(@Value("${storage.location}") String location) {
        this.root = Paths.get(location).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new UncheckedIOException("Không tạo được thư mục upload: " + root, e);
        }
    }

    /** Lưu ảnh, trả về tên file mới; trả về null nếu không có file. */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;

        String type = file.getContentType();
        if (type == null || !type.startsWith("image/")) {
            throw ApiException.badRequest("Chỉ cho phép tải lên tệp ảnh");
        }
        String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
        if (ext != null && !ext.matches("[A-Za-z0-9]{1,5}")) ext = null;
        String name = "p" + UUID.randomUUID() + (ext == null ? "" : "." + ext.toLowerCase());

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, root.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Không lưu được tệp ảnh");
        }
        return name;
    }

    public Optional<Resource> load(String filename) {
        try {
            Path p = root.resolve(filename).normalize();
            if (!p.startsWith(root) || !Files.isReadable(p)) return Optional.empty();
            return Optional.of(new UrlResource(p.toUri()));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
