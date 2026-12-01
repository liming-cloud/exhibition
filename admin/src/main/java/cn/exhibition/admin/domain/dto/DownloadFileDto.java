package cn.exhibition.admin.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 资料下载修改请求：改显示名、启用停用、排序（换文件走单独的上传接口）
 */
@Data
public class DownloadFileDto {

    @NotBlank(message = "请输入显示名")
    @Size(max = 100, message = "显示名不能超过 100 个字")
    private String name;

    @NotNull(message = "请选择是否启用")
    private Boolean enabled;

    @NotNull(message = "排序不能为空")
    @Min(value = 0, message = "排序范围 0-999")
    @Max(value = 999, message = "排序范围 0-999")
    private Integer sort;
}
