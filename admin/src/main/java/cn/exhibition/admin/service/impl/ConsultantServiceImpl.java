package cn.exhibition.admin.service.impl;

import cn.exhibition.admin.domain.dto.ConsultantDto;
import cn.exhibition.admin.domain.entity.ConsultantPo;
import cn.exhibition.admin.exception.NotFoundException;
import cn.exhibition.admin.mapper.ConsultantMapper;
import cn.exhibition.admin.service.ConsultantService;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConsultantServiceImpl implements ConsultantService {

    private static final String NOT_FOUND = "顾问不存在";

    /**
     * 展会详情显示的顾问人数
     */
    private static final int EXHIBITION_LIMIT = 2;

    private final ConsultantMapper consultantMapper;

    @Override
    public List<ConsultantPo> list() {
        return consultantMapper.selectList(Wrappers.<ConsultantPo>lambdaQuery()
                .orderByAsc(ConsultantPo::getSort)
                .orderByAsc(ConsultantPo::getId));
    }

    @Override
    public List<ConsultantPo> forContinent(String continentCode) {
        List<ConsultantPo> all = list();
        List<ConsultantPo> regional = all.stream()
                .filter(c -> c.getContinents() != null && c.getContinents().contains(continentCode))
                .limit(EXHIBITION_LIMIT)
                .toList();
        if (!regional.isEmpty()) {
            return regional;
        }
        return all.stream()
                .filter(c -> c.getContinents() == null || c.getContinents().isEmpty())
                .limit(EXHIBITION_LIMIT)
                .toList();
    }

    @Override
    public void add(ConsultantDto dto) {
        consultantMapper.insert(BeanUtil.copyProperties(dto, ConsultantPo.class));
    }

    @Override
    public void update(Integer id, ConsultantDto dto) {
        ConsultantPo consultant = BeanUtil.copyProperties(dto, ConsultantPo.class);
        consultant.setId(id);
        if (consultantMapper.updateById(consultant) == 0) {
            throw new NotFoundException(NOT_FOUND);
        }
    }

    @Override
    public void delete(Integer id) {
        if (consultantMapper.deleteById(id) == 0) {
            throw new NotFoundException(NOT_FOUND);
        }
    }
}
