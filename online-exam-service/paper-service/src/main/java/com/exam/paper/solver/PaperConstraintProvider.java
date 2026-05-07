package com.exam.paper.solver;

import com.exam.paper.domain.QuestionSlot;
import org.optaplanner.core.api.score.buildin.hardsoft.HardSoftScore;
import org.optaplanner.core.api.score.stream.*;

public class PaperConstraintProvider implements ConstraintProvider {
    @Override
    public Constraint[] defineConstraints(ConstraintFactory factory) {
        return new Constraint[] {
                noDuplicateQuestions(factory), // 硬约束：不许重复
                totalScoreMatch(factory)       // 软约束：总分尽量凑够100
        };
    }

    private Constraint noDuplicateQuestions(ConstraintFactory factory) {
        return factory.forEachUniquePair(QuestionSlot.class,
                        Joiners.equal(QuestionSlot::getQuestion))
                .penalize(HardSoftScore.ONE_HARD)
                .asConstraint("题目重复");
    }

    private Constraint totalScoreMatch(ConstraintFactory factory) {
        return factory.forEach(QuestionSlot.class)
                .groupBy(ConstraintCollectors.sum(slot -> slot.getQuestion().getScore()))
                .penalize(HardSoftScore.ONE_SOFT, sum -> Math.abs(100 - sum))
                .asConstraint("总分偏差");
    }
}
