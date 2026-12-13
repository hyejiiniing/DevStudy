package com.devstudy.mapper;

import org.apache.ibatis.annotations.Param;

public interface StudyApplicationMapper {
    String findStatus(@Param("boardIdx") int boardIdx, @Param("memberIdx") long memberIdx);

    int apply(@Param("boardIdx") int boardIdx, @Param("memberIdx") long memberIdx);
}
