package cn.exhibition.admin.domain.entity;

import cn.exhibition.admin.domain.enums.ExhibitionType;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName(value = "exhibition_detail", autoResultMap = true)
public class ExhibitionDetailPo {
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 名称
     */
    @TableField(value = "`name`")
    private String name;

    /**
     * 位置
     */
    @TableField(value = "`location`")
    private String location;

    /**
     * 开始日期
     */
    @TableField(value = "start_date")
    private LocalDate startDate;

    /**
     * 结束日期
     */
    @TableField(value = "end_date")
    private LocalDate endDate;

    /**
     * 排序
     */
    @TableField(value = "sort")
    private Integer sort;

    @TableField(value = "content")
    private String content;

    /**
     * 展会国家
     */
    @TableField(value = "country")
    private Integer country;

    /**
     * 国家名称
     */
    @TableField(value = "country_name")
    private String countryName;

    /**
     * 展会类型
     */
    @TableField(value = "exhibition_type")
    private ExhibitionType exhibitionType;

    /**
     * 主推展会：未结束的在列表里排最前
     */
    @TableField(value = "featured")
    private Boolean featured;

    /**
     * 封面图，上传接口返回的相对路径；修改时传空会清空
     */
    @TableField(value = "cover_url", updateStrategy = FieldStrategy.ALWAYS)
    private String coverUrl;

    /**
     * 展会 Logo，上传接口返回的相对路径，显示在官网展会列表左侧；修改时传空会清空（#73）
     */
    @TableField(value = "logo_url", updateStrategy = FieldStrategy.ALWAYS)
    private String logoUrl;

    /**
     * 一句话介绍；修改时传空会清空
     */
    @TableField(value = "summary", updateStrategy = FieldStrategy.ALWAYS)
    private String summary;

    /**
     * 主办单位；修改时传空会清空
     */
    @TableField(value = "organizer", updateStrategy = FieldStrategy.ALWAYS)
    private String organizer;

    /**
     * 举办周期，如「每年一届」；修改时传空会清空
     */
    @TableField(value = "cycle", updateStrategy = FieldStrategy.ALWAYS)
    private String cycle;

    /**
     * 展会图片（上传接口返回的相对路径），按显示顺序；旧展会为 null
     */
    @TableField(value = "gallery", typeHandler = JacksonTypeHandler.class, updateStrategy = FieldStrategy.ALWAYS)
    private List<String> gallery;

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
