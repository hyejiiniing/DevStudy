package com.devstudy.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devstudy.mapper.BoardBookmarkMapper;
import com.devstudy.vo.BoardVO;

@Service
public class BoardBookmarkService {
    private final BoardBookmarkMapper mapper;

    public BoardBookmarkService(BoardBookmarkMapper mapper) {
        this.mapper = mapper;
    }

    public boolean isSaved(long memberIdx, int boardIdx) {
        return mapper.exists(memberIdx, boardIdx);
    }

    public void setSaved(long memberIdx, int boardIdx, boolean saved) {
        if (saved) {
            mapper.save(memberIdx, boardIdx);
        } else {
            mapper.remove(memberIdx, boardIdx);
        }
    }

    public record BookmarkPage(List<BoardVO> posts, long total, long page, long pages) {}

    @Transactional(readOnly = true)
    public BookmarkPage listByMember(long memberIdx, long requestedPage) {
        final int pageSize = 10;
        long total = mapper.countByMember(memberIdx);
        long pages = Math.max(1, Math.ceilDiv(total, pageSize));
        long page = Math.max(1, Math.min(requestedPage, pages));
        List<BoardVO> posts = total == 0 ? List.of()
                : mapper.selectByMember(memberIdx, pageSize, (page - 1) * pageSize);
        return new BookmarkPage(posts, total, page, pages);
    }
}
