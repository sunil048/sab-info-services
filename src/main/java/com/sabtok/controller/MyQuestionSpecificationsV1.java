package com.sabtok.controller;

import com.sabtok.dto.MyTestSearchRequest;
import com.sabtok.entity.MyQuestion;
import com.sabtok.entity.MyTest;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class MyQuestionSpecificationsV1 {

    public static Specification<MyQuestion> getDynamicSearchSpecification(MyTestSearchRequest request) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (request == null) {
                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }

            if (request.getCategories() != null && !request.getCategories().isEmpty()) {
                predicates.add(root.get("category").in(request.getCategories()));
            }

            if (request.getSubCategories() != null && !request.getSubCategories().isEmpty()) {
                predicates.add(root.get("subCategory").in(request.getSubCategories()));
            }

            if (request.getSkills() != null && !request.getSkills().isEmpty()) {
                predicates.add(root.get("skill").in(request.getSkills()));
            }

            if (request.getSubSkills() != null && !request.getSubSkills().isEmpty()) {
                predicates.add(root.get("subSkill").in(request.getSubSkills()));
            }

            if (request.getPriorities() != null && !request.getPriorities().isEmpty()) {
                predicates.add(root.get("priority").in(request.getPriorities()));
            }

            if (request.getLevels() != null && !request.getLevels().isEmpty()) {
                predicates.add(root.get("level").in(request.getLevels()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

}
