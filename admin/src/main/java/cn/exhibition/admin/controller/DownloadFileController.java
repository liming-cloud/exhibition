package cn.exhibition.admin.controller;

import cn.exhibition.admin.auth.PublicApi;
import cn.exhibition.admin.domain.R;
import cn.exhibition.admin.domain.dto.DownloadFileDto;
import cn.exhibition.admin.domain.entity.DownloadFilePo;
import cn.exhibition.admin.domain.vo.DownloadFileVo;
import cn.exhibition.admin.service.DownloadFileService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * 资料下载：后台上传维护，官网列出启用的文件并提供下载
 */
@RestController
@RequestMapping("/download")
@RequiredArgsConstructor
public class DownloadFileController {

    private static final Map<String, String> CONTENT_TYPES = Map.of(
            "xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "xls", "application/vnd.ms-excel",
            "pdf", MediaType.APPLICATION_PDF_VALUE);

    private final DownloadFileService downloadFileService;

    @Value("${upload}")
    private String uploadDir;

    /** 后台：全部文件（含停用的） */
    @GetMapping("/all")
    public R<List<DownloadFilePo>> all() {
        return R.ok(downloadFileService.listAll());
    }

    @PostMapping("/add")
    public R<Void> add(@RequestParam String name, @RequestPart("file") MultipartFile file) {
        downloadFileService.add(name, file);
        return R.ok("上传成功");
    }

    @PostMapping("/replace/{id}")
    public R<Void> replace(@PathVariable Integer id, @RequestPart("file") MultipartFile file) {
        downloadFileService.replace(id, file);
        return R.ok("替换成功");
    }

    @PutMapping("/update/{id}")
    public R<Void> update(@PathVariable Integer id, @Valid @RequestBody DownloadFileDto dto) {
        downloadFileService.update(id, dto);
        return R.ok("修改成功");
    }

    /** 官网：启用的文件 */
    @PublicApi
    @GetMapping("/list")
    public R<List<DownloadFileVo>> list() {
        return R.ok(downloadFileService.listEnabled());
    }

    /** 官网下载：浏览器直接保存，文件名为显示名（RFC 5987 编码，中文不乱码） */
    @PublicApi
    @GetMapping("/{id}")
    public void download(@PathVariable Integer id, HttpServletResponse response) throws IOException {
        DownloadFilePo po = downloadFileService.findEnabled(id);
        Path base = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path file = base.resolve(po.getFilePath()).normalize();
        if (!file.startsWith(base) || !Files.isRegularFile(file)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String ext = DownloadFileService.extension(po.getFilePath());
        response.setContentType(CONTENT_TYPES.getOrDefault(ext, MediaType.APPLICATION_OCTET_STREAM_VALUE));
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                .filename(po.getName() + "." + ext, StandardCharsets.UTF_8).build().toString());
        // 同一地址替换文件后要立即生效，不让浏览器用旧缓存
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-cache");
        response.setContentLengthLong(Files.size(file));
        Files.copy(file, response.getOutputStream());
    }
}
