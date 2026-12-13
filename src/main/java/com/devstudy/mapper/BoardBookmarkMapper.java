package com.devstudy.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.devstudy.vo.BoardVO;

public interface BoardBookmarkMapper {
    boolean exists(@Param("memberIdx") long memberIdx, @Param("boardIdx") int boardIdx);

    int save(@Param("memberIdx") long memberIdx, @Param("boardIdx") int boardIdx);

    int remove(@Param("memberIdx") long memberIdx, @Param("boardIdx") int boardIdx);

    long countByMember(@Param("memberIdx") long memberIdx);

    List<BoardVO> selectByMember(@Param("memberIdx") long memberIdx,
            @Param("pageSize") int pageSize, @Param("offset") long offset);
}
