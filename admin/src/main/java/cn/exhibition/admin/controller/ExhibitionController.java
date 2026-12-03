package cn.exhibition.admin.controller;

import cn.exhibition.admin.auth.PublicApi;
import cn.exhibition.admin.database.PageQuery;
import cn.exhibition.admin.database.TableDataInfo;
import cn.exhibition.admin.domain.R;
import cn.exhibition.admin.domain.dto.ExhibitionDto;
import cn.exhibition.admin.domain.bo.ExhibitionBo;
import cn.exhibition.admin.domain.entity.ConsultantPo;
import cn.exhibition.admin.domain.entity.ExhibitionDetailPo;
import cn.exhibition.admin.domain.entity.GlobalAreaPo;
import cn.exhibition.admin.domain.vo.CountryStatVo;
import cn.exhibition.admin.domain.vo.ExhibitionListVo;
import cn.exhibition.admin.mapper.GlobalAreaMapper;
import cn.exhibition.admin.service.ExhibitionDetailService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author slm
 * @description
 */
@RestController
@RequestMapping("/exhibition")
@RequiredArgsConstructor
public class ExhibitionController {

    private final ExhibitionDetailService exhibitionService;
    private final GlobalAreaMapper globalAreaMapper;

    @PostMapping("/add")
    public R<Void> add(@Valid @RequestBody ExhibitionDto dto) {
        exhibitionService.add(dto);
        return R.ok();
    }

    @PutMapping("/update/{id}")
    public R<Void> update(@PathVariable Integer id, @Valid @RequestBody ExhibitionDto dto) {
        exhibitionService.update(id, dto);
        return R.ok();
    }

    @DeleteMapping("/delete/{id}")
    public R<Void> deleteById(@PathVariable Integer id) {
        exhibitionService.delete(id);
        return R.ok();
    }

    @PublicApi

    @GetMapping("/detail/{id}")
    public R<ExhibitionDetailPo> detail(@PathVariable Integer id) {
        return R.ok(exhibitionService.findById(id));
    }

    /**
     * 展会详情页显示的顾问：展会所在大洲的顾问按 sort 取前 2 位，没有则取通用顾问前 2 位
     */
    @PublicApi
    @GetMapping("/consultants/{id}")
    public R<List<ConsultantPo>> consultants(@PathVariable Integer id) {
        return R.ok(exhibitionService.consultants(id));
    }

    /**
     * 列表不含正文。筛选参数见 {@link ExhibitionBo}
     */
    @PublicApi
    @GetMapping("/page")
    public TableDataInfo<ExhibitionListVo> pageList(PageQuery pageQuery, ExhibitionBo query) {
        IPage<ExhibitionListVo> page = exhibitionService.page(pageQuery, query);
        return TableDataInfo.build(page);
    }

    /**
     * 主推展会：默认只要未结束的；includeEnded=true 时含已结束（首页重点展会），未结束的在前
     */
    @PublicApi
    @GetMapping("/featured")
    public R<List<ExhibitionListVo>> featured(@RequestParam(defaultValue = "false") boolean includeEnded) {
        return R.ok(exhibitionService.featured(includeEnded));
    }

    @PublicApi

    @GetMapping("/area")
    public R<List<GlobalAreaPo>> findGlobalArea() {
        return R.ok(globalAreaMapper.selectList());
    }

    /**
     * 有展会的国家及展会数量
     */
    @PublicApi
    @GetMapping("/countries")
    public R<List<CountryStatVo>> countries() {
        return R.ok(exhibitionService.countryStats());
    }

    /**
     * 有展会的年份
     */
    @PublicApi
    @GetMapping("/years")
    public R<List<Integer>> years() {
        return R.ok(exhibitionService.years());
    }


}
