package com.devstudy.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.devstudy.mapper.BoardCommentMapper;
import com.devstudy.vo.BoardCommentVO;

@Service
public class BoardCommentService {
    private final BoardCommentMapper mapper;

    public BoardCommentService(BoardCommentMapper mapper) {
        this.mapper = mapper;
    }

    public List<BoardCommentVO> list(int boardIdx) {
        return mapper.selectByBoard(boardIdx);
    }

    public record CommentPage(List<BoardCommentVO> comments, long total, long page, long pages) {}

    @Transactional(readOnly = true)
    public CommentPage listByMember(long memberIdx, long requestedPage) {
        final int pageSize = 10;
        long total = mapper.countByMember(memberIdx);
        long pages = Math.max(1, Math.ceilDiv(total, pageSize));
        long page = Math.max(1, Math.min(requestedPage, pages));
        List<BoardCommentVO> comments = total == 0 ? List.of()
                : mapper.selectByMember(memberIdx, pageSize, (page - 1) * pageSize);
        return new CommentPage(comments, total, page, pages);
    }

    public boolean create(int boardIdx, long memberIdx, String content) {
        return mapper.insert(boardIdx, memberIdx, validateContent(content)) == 1;
    }

    public boolean update(int boardIdx, long commentIdx, long memberIdx, String content) {
        return mapper.update(boardIdx, commentIdx, memberIdx, validateContent(content)) == 1;
    }

    public boolean delete(int boardIdx, long commentIdx, long memberIdx) {
        return mapper.delete(boardIdx, commentIdx, memberIdx) == 1;
    }

    private String validateContent(String content) {
        String value = content.strip();
        if (value.isEmpty() || value.codePointCount(0, value.length()) > 1000) {
            throw new IllegalArgumentException("댓글은 1~1,000자로 입력해주세요.");
        }
        return value;
    }
}
