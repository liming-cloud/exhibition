package cn.exhibition.admin.service.impl;

import cn.exhibition.admin.domain.dto.DownloadFileDto;
import cn.exhibition.admin.domain.entity.DownloadFilePo;
import cn.exhibition.admin.domain.vo.DownloadFileVo;
import cn.exhibition.admin.exception.NotFoundException;
import cn.exhibition.admin.exception.ServiceException;
import cn.exhibition.admin.mapper.DownloadFileMapper;
import cn.exhibition.admin.service.DownloadFileService;
import cn.exhibition.admin.service.FileService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 资料下载：文件按随机名存到上传目录（不按原名，避免同名覆盖），库里记显示名和路径
 */
@Service
@RequiredArgsConstructor
public class DownloadFileServiceImpl implements DownloadFileService {

    private static final String NOT_FOUND = "文件不存在";
    private static final Set<String> ALLOWED = Set.of("xlsx", "xls", "pdf");
    private static final int NAME_MAX = 100;

    private final DownloadFileMapper mapper;
    private final FileService fileService;

    @Override
    public List<DownloadFilePo> listAll() {
        return mapper.selectList(Wrappers.<DownloadFilePo>lambdaQuery()
                .orderByAsc(DownloadFilePo::getSort)
                .orderByAsc(DownloadFilePo::getId));
    }

    @Override
    public List<DownloadFileVo> listEnabled() {
        return mapper.selectList(Wrappers.<DownloadFilePo>lambdaQuery()
                        .eq(DownloadFilePo::getEnabled, true)
                        .orderByAsc(DownloadFilePo::getSort)
                        .orderByAsc(DownloadFilePo::getId))
                .stream().map(po -> {
                    DownloadFileVo vo = new DownloadFileVo();
                    vo.setId(po.getId());
                    vo.setName(po.getName());
                    vo.setFileType(DownloadFileService.extension(po.getFilePath()));
                    vo.setFileSize(po.getFileSize());
                    vo.setUpdateTime(po.getUpdateTime());
                    return vo;
                }).toList();
    }

    @Override
    public void add(String name, MultipartFile file) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) {
            throw new ServiceException("请输入显示名");
        }
        if (trimmed.length() > NAME_MAX) {
            throw new ServiceException("显示名不能超过 100 个字");
        }
        DownloadFilePo po = new DownloadFilePo();
        po.setName(trimmed);
        po.setEnabled(true);
        po.setSort(0);
        store(po, file);
        po.setCreateTime(po.getUpdateTime());
        mapper.insert(po);
    }

    @Override
    public void replace(int id, MultipartFile file) {
        if (mapper.selectById(id) == null) {
            throw new NotFoundException(NOT_FOUND);
        }
        DownloadFilePo po = new DownloadFilePo();
        po.setId(id);
        store(po, file);
        mapper.updateById(po);
    }

    @Override
    public void update(int id, DownloadFileDto dto) {
        DownloadFilePo po = new DownloadFilePo();
        po.setId(id);
        po.setName(dto.getName().trim());
        po.setEnabled(dto.getEnabled());
        po.setSort(dto.getSort());
        po.setUpdateTime(LocalDateTime.now());
        if (mapper.updateById(po) == 0) {
            throw new NotFoundException(NOT_FOUND);
        }
    }

    @Override
    public DownloadFilePo findEnabled(int id) {
        DownloadFilePo po = mapper.selectById(id);
        if (po == null || !Boolean.TRUE.equals(po.getEnabled())) {
            throw new NotFoundException(NOT_FOUND);
        }
        return po;
    }

    /** 校验类型后保存文件，把路径、原始名、大小、更新时间写到 po 上 */
    private void store(DownloadFilePo po, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("请选择文件");
        }
        if (!ALLOWED.contains(DownloadFileService.extension(file.getOriginalFilename()))) {
            throw new ServiceException("只能上传 xlsx、xls、pdf 文件");
        }
        po.setFilePath(fileService.uploadFile(file));
        po.setOriginalName(file.getOriginalFilename());
        po.setFileSize(file.getSize());
        po.setUpdateTime(LocalDateTime.now());
    }
}
