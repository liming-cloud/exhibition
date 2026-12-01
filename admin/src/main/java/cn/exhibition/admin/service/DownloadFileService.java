package cn.exhibition.admin.service;

import cn.exhibition.admin.domain.dto.DownloadFileDto;
import cn.exhibition.admin.domain.entity.DownloadFilePo;
import cn.exhibition.admin.domain.vo.DownloadFileVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 资料下载
 */
public interface DownloadFileService {

    /** 后台：全部文件，按排序 */
    List<DownloadFilePo> listAll();

    /** 官网：启用的文件，按排序 */
    List<DownloadFileVo> listEnabled();

    /** 上传新文件，默认启用 */
    void add(String name, MultipartFile file);

    /** 替换文件内容，显示名、启用状态不变 */
    void replace(int id, MultipartFile file);

    void update(int id, DownloadFileDto dto);

    /** 官网下载：只返回启用的文件，否则 404 */
    DownloadFilePo findEnabled(int id);

    /** 文件扩展名（小写、不含点），没有则返回空串 */
    static String extension(String fileName) {
        int dot = fileName == null ? -1 : fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase();
    }
}
