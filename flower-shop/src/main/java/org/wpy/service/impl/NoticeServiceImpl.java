package org.wpy.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.wpy.dto.NoticeDTO;
import org.wpy.entity.Notice;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.NoticeMapper;
import org.wpy.service.NoticeService;

@Service
@RequiredArgsConstructor
public class NoticeServiceImpl implements NoticeService {

    private final NoticeMapper noticeMapper;

    @Override
    public IPage<Notice> pageAll(int page, int size, String keyword, Integer status) {
        return noticeMapper.selectPage(new Page<>(page, size), Wrappers.<Notice>lambdaQuery()
                .like(keyword != null && !keyword.isBlank(), Notice::getTitle, keyword)
                .eq(status != null, Notice::getStatus, status)
                .orderByDesc(Notice::getCreateTime));
    }

    @Override
    public IPage<Notice> pagePublished(int page, int size) {
        return noticeMapper.selectPage(new Page<>(page, size), Wrappers.<Notice>lambdaQuery()
                .eq(Notice::getStatus, 1)
                .orderByDesc(Notice::getCreateTime));
    }

    @Override
    public Notice detailPublished(Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null || !Integer.valueOf(1).equals(notice.getStatus())) {
            throw BusinessException.badRequest("公告不存在或已下架");
        }
        return notice;
    }

    @Override
    public Notice create(NoticeDTO dto) {
        Notice notice = new Notice();
        notice.setTitle(dto.getTitle().trim());
        notice.setContent(dto.getContent());
        notice.setStatus(dto.getStatus() == null ? 0 : dto.getStatus());
        notice.setIsDeleted(0);
        noticeMapper.insert(notice);
        return notice;
    }

    @Override
    public Notice update(NoticeDTO dto) {
        if (dto.getId() == null) {
            throw BusinessException.badRequest("公告 id 不能为空");
        }
        Notice exist = noticeMapper.selectById(dto.getId());
        if (exist == null) {
            throw BusinessException.badRequest("公告不存在");
        }
        exist.setTitle(dto.getTitle().trim());
        exist.setContent(dto.getContent());
        if (dto.getStatus() != null) {
            exist.setStatus(dto.getStatus());
        }
        noticeMapper.updateById(exist);
        return exist;
    }

    @Override
    public void delete(Long id) {
        if (noticeMapper.selectById(id) == null) {
            throw BusinessException.badRequest("公告不存在");
        }
        noticeMapper.deleteById(id);
    }
}
