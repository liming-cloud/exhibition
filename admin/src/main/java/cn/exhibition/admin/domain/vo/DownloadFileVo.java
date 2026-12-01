package cn.exhibition.admin.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 官网资料下载列表项：不暴露存储路径，下载走 GET /download/{id}
 */
@Data
public class DownloadFileVo {

    private Integer id;

    private String name;

    /** 扩展名，如 xlsx */
    private String fileType;

    /** 文件大小（字节） */
    private Long fileSize;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
