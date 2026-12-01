package cn.exhibition.admin.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 顾问新增、修改请求
 */
@Data
public class ConsultantDto {

    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名不能超过 50 个字")
    private String name;

    @NotBlank(message = "负责区域不能为空")
    @Size(max = 50, message = "负责区域不能超过 50 个字")
    private String title;

    @NotBlank(message = "电话不能为空")
    @Size(max = 30, message = "电话不能超过 30 个字")
    private String phone;

    @Size(max = 50, message = "微信号不能超过 50 个字")
    private String wechat;

    /**
     * 负责大洲编码，如 EU；不选为通用顾问
     */
    private List<@Pattern(regexp = "[A-Z]{2}", message = "负责大洲不正确") String> continents;

    @NotNull(message = "排序不能为空")
    @Min(value = 0, message = "排序范围 0-999")
    @Max(value = 999, message = "排序范围 0-999")
    private Integer sort;
}
