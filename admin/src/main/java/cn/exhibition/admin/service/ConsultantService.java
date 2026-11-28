package cn.exhibition.admin.service;

import cn.exhibition.admin.domain.dto.ConsultantDto;
import cn.exhibition.admin.domain.entity.ConsultantPo;

import java.util.List;

/**
 * 顾问联系人
 */
public interface ConsultantService {

    /**
     * 全部顾问，按 sort、id 升序
     */
    List<ConsultantPo> list();

    void add(ConsultantDto dto);

    /**
     * 记录不存在时抛 NotFoundException
     */
    void update(Integer id, ConsultantDto dto);

    void delete(Integer id);
}
