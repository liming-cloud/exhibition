package cn.exhibition.admin.controller;

import cn.exhibition.admin.auth.LoggedIn;
import cn.exhibition.admin.domain.entity.DownloadFilePo;
import cn.exhibition.admin.mapper.DownloadFileMapper;
import cn.exhibition.admin.service.impl.DownloadFileServiceImpl;
import cn.exhibition.admin.service.impl.FileServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DownloadFileController.class)
@Import({DownloadFileServiceImpl.class, FileServiceImpl.class, LoggedIn.class})
class DownloadFileControllerTest {

    private static final String XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    @TempDir
    static Path uploadDir;

    @DynamicPropertySource
    static void uploadDir(DynamicPropertyRegistry registry) {
        registry.add("upload", () -> uploadDir.toString());
    }

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private DownloadFileMapper mapper;

    private static DownloadFilePo stored(String relative, byte[] bytes, boolean enabled) throws Exception {
        Path file = uploadDir.resolve(relative);
        Files.createDirectories(file.getParent());
        Files.write(file, bytes);
        DownloadFilePo po = new DownloadFilePo();
        po.setId(1);
        po.setName("全球海外项目表");
        po.setFilePath(relative);
        po.setFileSize((long) bytes.length);
        po.setEnabled(enabled);
        po.setUpdateTime(LocalDateTime.of(2026, 12, 1, 10, 0));
        return po;
    }

    @Test
    void add_storesUnderRandomNameAndEnables() throws Exception {
        byte[] bytes = {1, 2, 3};
        mvc.perform(multipart("/download/add").file(new MockMultipartFile("file", "项目表.xlsx", XLSX, bytes))
                        .param("name", " 全球海外项目表 "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg").value("上传成功"));

        ArgumentCaptor<DownloadFilePo> saved = ArgumentCaptor.forClass(DownloadFilePo.class);
        verify(mapper).insert(saved.capture());
        DownloadFilePo po = saved.getValue();
        assertThat(po.getName()).isEqualTo("全球海外项目表");
        assertThat(po.getOriginalName()).isEqualTo("项目表.xlsx");
        assertThat(po.getFilePath()).endsWith(".xlsx").doesNotContain("项目表");
        assertThat(po.getFileSize()).isEqualTo(3L);
        assertThat(po.getEnabled()).isTrue();
        assertThat(po.getCreateTime()).isNotNull();
        assertThat(Files.readAllBytes(uploadDir.resolve(po.getFilePath()))).isEqualTo(bytes);
    }

    @Test
    void add_rejectsOtherTypesAndBlankName() throws Exception {
        mvc.perform(multipart("/download/add").file(new MockMultipartFile("file", "a.exe", null, new byte[]{1}))
                        .param("name", "表"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg").value("只能上传 xlsx、xls、pdf 文件"));
        mvc.perform(multipart("/download/add").file(new MockMultipartFile("file", "a.xlsx", XLSX, new byte[]{1}))
                        .param("name", " "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg").value("请输入显示名"));
        verify(mapper, never()).insert(any(DownloadFilePo.class));
    }

    @Test
    void replace_keepsNameAndUpdatesFile() throws Exception {
        when(mapper.selectById(1)).thenReturn(stored("2026/11/old.xlsx", new byte[]{1}, true));

        mvc.perform(multipart("/download/replace/1").file(new MockMultipartFile("file", "新表.pdf", null, new byte[]{9, 9})))
                .andExpect(status().isOk());

        ArgumentCaptor<DownloadFilePo> saved = ArgumentCaptor.forClass(DownloadFilePo.class);
        verify(mapper).updateById(saved.capture());
        assertThat(saved.getValue().getId()).isEqualTo(1);
        assertThat(saved.getValue().getName()).isNull();
        assertThat(saved.getValue().getFilePath()).endsWith(".pdf");
        assertThat(saved.getValue().getFileSize()).isEqualTo(2L);
    }

    @Test
    void replace_returns404ForMissingRecord() throws Exception {
        mvc.perform(multipart("/download/replace/9").file(new MockMultipartFile("file", "a.xlsx", XLSX, new byte[]{1})))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_changesNameAndStatus() throws Exception {
        when(mapper.updateById(any(DownloadFilePo.class))).thenReturn(1);

        mvc.perform(put("/download/update/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"项目表 2027\",\"enabled\":false,\"sort\":2}"))
                .andExpect(status().isOk());

        ArgumentCaptor<DownloadFilePo> saved = ArgumentCaptor.forClass(DownloadFilePo.class);
        verify(mapper).updateById(saved.capture());
        assertThat(saved.getValue().getEnabled()).isFalse();
        assertThat(saved.getValue().getFilePath()).isNull();
    }

    @Test
    void list_returnsTypeAndSizeWithoutPath() throws Exception {
        when(mapper.selectList(any())).thenReturn(List.of(stored("2026/11/abc.xlsx", new byte[]{1, 2}, true)));

        mvc.perform(get("/download/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("全球海外项目表"))
                .andExpect(jsonPath("$.data[0].fileType").value("xlsx"))
                .andExpect(jsonPath("$.data[0].fileSize").value(2))
                .andExpect(jsonPath("$.data[0].updateTime").value("2026-12-01 10:00:00"))
                .andExpect(jsonPath("$.data[0].filePath").doesNotExist());
    }

    @Test
    void download_sendsAttachmentNamedByDisplayName() throws Exception {
        byte[] bytes = {7, 8, 9};
        when(mapper.selectById(1)).thenReturn(stored("2026/11/abc.xlsx", bytes, true));

        mvc.perform(get("/download/1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", XLSX))
                .andExpect(header().string("Content-Disposition", startsWith("attachment;")))
                .andExpect(header().string("Content-Disposition", containsString(
                        "filename*=UTF-8''%E5%85%A8%E7%90%83%E6%B5%B7%E5%A4%96%E9%A1%B9%E7%9B%AE%E8%A1%A8.xlsx")))
                .andExpect(header().string("Cache-Control", "no-cache"))
                .andExpect(content().bytes(bytes));
    }

    @Test
    void download_returns404WhenDisabledOrMissing() throws Exception {
        when(mapper.selectById(1)).thenReturn(stored("2026/11/abc.xlsx", new byte[]{1}, false));
        mvc.perform(get("/download/1")).andExpect(status().isNotFound());

        DownloadFilePo gone = stored("2026/11/abc.xlsx", new byte[]{1}, true);
        gone.setFilePath("2026/11/missing.xlsx");
        when(mapper.selectById(2)).thenReturn(gone);
        mvc.perform(get("/download/2")).andExpect(status().isNotFound());
    }
}
