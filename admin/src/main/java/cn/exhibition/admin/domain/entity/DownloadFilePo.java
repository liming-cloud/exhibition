package cn.exhibition.admin.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 资料下载：后台上传、官网提供下载的文件（如全球海外项目表）
 */
@Data
@TableName(value = "download_file")
public class DownloadFilePo {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /** 显示名，下载时作为文件名 */
    @TableField(value = "name")
    private String name;

    /** 相对上传目录的路径（随机文件名） */
    @TableField(value = "file_path")
    private String filePath;

    /** 上传时的原始文件名 */
    @TableField(value = "original_name")
    private String originalName;

    /** 文件大小（字节） */
    @TableField(value = "file_size")
    private Long fileSize;

    @TableField(value = "enabled")
    private Boolean enabled;

    @TableField(value = "sort")
    private Integer sort;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time")
    private LocalDateTime updateTime;
}
