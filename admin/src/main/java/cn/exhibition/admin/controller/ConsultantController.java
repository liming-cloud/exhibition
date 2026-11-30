package cn.exhibition.admin.controller;

import cn.exhibition.admin.auth.PublicApi;
import cn.exhibition.admin.domain.R;
import cn.exhibition.admin.domain.dto.ConsultantDto;
import cn.exhibition.admin.domain.entity.ConsultantPo;
import cn.exhibition.admin.service.ConsultantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 顾问联系人：官网联系我们、关于我们、展会详情展示
 */
@RestController
@RequestMapping("/contact/consultants")
@RequiredArgsConstructor
public class ConsultantController {

    private final ConsultantService consultantService;

    /**
     * 全部顾问，按 sort 排序；人数少，不分页
     */
    @PublicApi
    @GetMapping
    public R<List<ConsultantPo>> list() {
        return R.ok(consultantService.list());
    }

    @PostMapping("/add")
    public R<Void> add(@Valid @RequestBody ConsultantDto dto) {
        consultantService.add(dto);
        return R.ok();
    }

    @PutMapping("/update/{id}")
    public R<Void> update(@PathVariable Integer id, @Valid @RequestBody ConsultantDto dto) {
        consultantService.update(id, dto);
        return R.ok();
    }

    @DeleteMapping("/delete/{id}")
    public R<Void> deleteById(@PathVariable Integer id) {
        consultantService.delete(id);
        return R.ok();
    }
}
