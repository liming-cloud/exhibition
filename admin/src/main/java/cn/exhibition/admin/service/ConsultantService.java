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

    /**
     * 负责该大洲的顾问前 2 位；没有时取通用顾问（未选大洲）前 2 位
     */
    List<ConsultantPo> forContinent(String continentCode);

    void add(ConsultantDto dto);

    /**
     * 记录不存在时抛 NotFoundException
     */
    void update(Integer id, ConsultantDto dto);

    void delete(Integer id);
}
