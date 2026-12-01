package cn.exhibition.admin.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 顾问联系人
 */
@Data
@TableName(value = "consultant", autoResultMap = true)
public class ConsultantPo {
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 姓名
     */
    @TableField(value = "`name`")
    private String name;

    /**
     * 负责区域，如「欧洲展会顾问」
     */
    @TableField(value = "title")
    private String title;

    @TableField(value = "phone")
    private String phone;

    /**
     * 微信号，可不填；修改时传空会清空
     */
    @TableField(value = "wechat", updateStrategy = FieldStrategy.ALWAYS)
    private String wechat;

    /**
     * 负责大洲编码（global_area.continent_code），为空是通用顾问；修改时传空会清空
     */
    @TableField(value = "continents", typeHandler = JacksonTypeHandler.class, updateStrategy = FieldStrategy.ALWAYS)
    private List<String> continents;

    /**
     * 排序，小的在前
     */
    @TableField(value = "sort")
    private Integer sort;

    /**
     * 创建时间，新增时由后端填写
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间，新增、修改时由后端填写
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
