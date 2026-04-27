package com.exam.scoring.service.impl; // 修改包名

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.scoring.entity.Score;
import com.exam.scoring.mapper.ScoreMapper;
import com.exam.scoring.service.ScoreService;
import org.springframework.stereotype.Service;

@Service
public class ScoreServiceImpl extends ServiceImpl<ScoreMapper, Score> implements ScoreService {
}