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
            if (request == null) {
                return criteriaBuilder.conjunction();
            }

            List<Predicate> andPredicates = new ArrayList<>();
            List<Predicate> topicPredicates = new ArrayList<>();

            // Group skill & subSkill together with OR
            if (request.getSkills() != null && !request.getSkills().isEmpty()) {
                topicPredicates.add(root.get("skill").in(request.getSkills()));
            }
            if (request.getSubSkills() != null && !request.getSubSkills().isEmpty()) {
                topicPredicates.add(root.get("subSkill").in(request.getSubSkills()));
            }
            if (!topicPredicates.isEmpty()) {
                andPredicates.add(criteriaBuilder.or(topicPredicates.toArray(new Predicate[0])));
            }

            // Apply remaining filters with AND
            if (request.getCategories() != null && !request.getCategories().isEmpty()) {
                andPredicates.add(root.get("category").in(request.getCategories()));
            }
            if (request.getSubCategories() != null && !request.getSubCategories().isEmpty()) {
                andPredicates.add(root.get("subCategory").in(request.getSubCategories()));
            }
            if (request.getPriorities() != null && !request.getPriorities().isEmpty()) {
                andPredicates.add(root.get("priority").in(request.getPriorities()));
            }
            if (request.getLevels() != null && !request.getLevels().isEmpty()) {
                andPredicates.add(root.get("level").in(request.getLevels()));
            }

            return andPredicates.isEmpty()
                    ? criteriaBuilder.conjunction()
                    : criteriaBuilder.and(andPredicates.toArray(new Predicate[0]));
        };
    }


    public static Specification<MyQuestion> getDynamicSearchSpecification1(MyTestSearchRequest request) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (request.getSkills() != null && !request.getSkills().isEmpty()) {
                predicates.add(root.get("skill").in(request.getSkills()));
            }

            // 2. Multiple Values Match (WHERE category IN (...))
            if (request.getCategories() != null && !request.getCategories().isEmpty()) {
                predicates.add(root.get("category").in(request.getCategories()));
            }

            // 3. Multiple Values Match (WHERE priority IN (...))
            if (request.getPriorities() != null && !request.getPriorities().isEmpty()) {
                predicates.add(root.get("priority").in(request.getPriorities()));
            }

            // 4. Multiple Values Match (WHERE level IN (...))
            if (request.getLevels() != null && !request.getLevels().isEmpty()) {
                predicates.add(root.get("level").in(request.getLevels()));
            }

            // 3. Multiple Values Match (WHERE priority IN (...))
            if (request.getSubCategories() != null && !request.getSubCategories().isEmpty()) {
                predicates.add(root.get("subCategory").in(request.getSubCategories()));
            }

            if (request.getSubSkills() != null && !request.getSubSkills().isEmpty()) {
                predicates.add(root.get("subSkill").in(request.getSubSkills()));
            }

            // Combine all active predicates with an AND condition
            return criteriaBuilder.or(predicates.toArray(new Predicate[0]));
        };
    }

}
