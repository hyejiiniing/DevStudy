package com.devstudy.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.devstudy.vo.BoardCommentVO;

public interface BoardCommentMapper {
    List<BoardCommentVO> selectByBoard(@Param("boardIdx") int boardIdx);

    long countByMember(@Param("memberIdx") long memberIdx);

    List<BoardCommentVO> selectByMember(@Param("memberIdx") long memberIdx,
            @Param("pageSize") int pageSize, @Param("offset") long offset);

    int insert(@Param("boardIdx") int boardIdx, @Param("memberIdx") long memberIdx,
               @Param("content") String content);

    int update(@Param("boardIdx") int boardIdx, @Param("commentIdx") long commentIdx,
               @Param("memberIdx") long memberIdx, @Param("content") String content);

    int delete(@Param("boardIdx") int boardIdx, @Param("commentIdx") long commentIdx,
               @Param("memberIdx") long memberIdx);
}
