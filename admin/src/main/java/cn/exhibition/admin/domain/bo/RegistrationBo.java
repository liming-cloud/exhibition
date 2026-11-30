package cn.exhibition.admin.domain.bo;

import cn.exhibition.admin.domain.enums.ContactProgress;
import lombok.Data;

/**
 * 报名列表查询条件，都可不填
 */
@Data
public class RegistrationBo {

    /** 展会名称，模糊匹配 */
    private String exhibitionName;

    /** 联系人，模糊匹配 */
    private String contactName;

    /** 联系进度 */
    private ContactProgress contactProgress;
}
