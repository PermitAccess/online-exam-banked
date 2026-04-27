package com.exam.paper.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.exam.paper.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface QuestionMapper extends BaseMapper<Question> {

    // 自定义 SQL：联表查询某张试卷下的所有题目
    @Select("SELECT q.* FROM question q INNER JOIN paper_question pq ON q.id = pq.question_id WHERE pq.paper_id = #{paperId} ORDER BY pq.sort ASC")
    List<Question> selectQuestionsByPaperId(@Param("paperId") Long paperId);
}