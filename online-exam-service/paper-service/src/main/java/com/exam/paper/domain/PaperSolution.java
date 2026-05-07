package com.exam.paper.domain;

import com.exam.paper.entity.Question;
import org.optaplanner.core.api.domain.solution.*;
import org.optaplanner.core.api.domain.valuerange.ValueRangeProvider;
import org.optaplanner.core.api.score.buildin.hardsoft.HardSoftScore;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@PlanningSolution
public class PaperSolution {
    @ProblemFactCollectionProperty
    @ValueRangeProvider(id = "questionRange")
    private List<Question> questionPool; // 题库池

    @PlanningEntityCollectionProperty
    private List<QuestionSlot> slots; // 试卷上的槽位

    @PlanningScore
    private HardSoftScore score; // AI 计算的分数

    public PaperSolution(List<Question> pool, List<QuestionSlot> slots) {
        this.questionPool = pool;
        this.slots = slots;
    }
}
