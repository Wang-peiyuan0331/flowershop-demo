package org.wpy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.wpy.dto.NoticeDTO;
import org.wpy.entity.Notice;

public interface NoticeService {

    IPage<Notice> pageAll(int page, int size, String keyword, Integer status);

    /** 前台：已发布的公告分页 */
    IPage<Notice> pagePublished(int page, int size);

    /** 前台：公告详情（仅已发布） */
    Notice detailPublished(Long id);

    Notice create(NoticeDTO dto);

    Notice update(NoticeDTO dto);

    void delete(Long id);
}
