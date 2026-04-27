package com.exam.scoring.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.exam.scoring.entity.Score;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ScoreMapper extends BaseMapper<Score> {
}