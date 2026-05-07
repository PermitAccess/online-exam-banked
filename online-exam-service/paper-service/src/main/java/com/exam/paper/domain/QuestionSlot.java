package com.exam.paper.domain;

import com.exam.paper.entity.Question;
import org.optaplanner.core.api.domain.entity.PlanningEntity;
import org.optaplanner.core.api.domain.variable.PlanningVariable;
import org.optaplanner.core.api.domain.lookup.PlanningId; // 必须有
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@PlanningEntity
public class QuestionSlot {
    @PlanningId
    private Integer id;

    @PlanningVariable(valueRangeProviderRefs = "questionRange")
    private Question question;

    public QuestionSlot(Integer id) { this.id = id; }
}