package com.sabtok.controller;

import com.sabtok.dto.MyTestSearchRequest;
import com.sabtok.entity.MyQuestion;
import org.junit.Test;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.Collections;

import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class MyQuestionSpecificationsV1Test {

    @Test
    public void appliesEveryProvidedFilterAsAnInPredicate() {
        MyTestSearchRequest request = new MyTestSearchRequest();
        request.setCategories(Collections.singletonList("Engineering"));
        request.setSubCategories(Collections.singletonList("API"));
        request.setSkills(Collections.singletonList("Java"));
        request.setSubSkills(Collections.singletonList("Spring"));
        request.setPriorities(Collections.singletonList("High"));
        request.setLevels(Collections.singletonList("Advanced"));

        Root<MyQuestion> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
        Path<Object> field = mock(Path.class);
        Predicate predicate = mock(Predicate.class);

        when(root.get(anyString())).thenReturn(field);
        when(field.in(anyCollection())).thenReturn(predicate);
        when(criteriaBuilder.and(any(Predicate[].class))).thenReturn(predicate);

        Predicate result = MyQuestionSpecificationsV1.getDynamicSearchSpecification(request)
                .toPredicate(root, query, criteriaBuilder);

        assertSame(predicate, result);
        verify(root).get("category");
        verify(root).get("subCategory");
        verify(root).get("skill");
        verify(root).get("subSkill");
        verify(root).get("priority");
        verify(root).get("level");
        verify(field).in(request.getCategories());
        verify(field).in(request.getSubCategories());
        verify(field).in(request.getSkills());
        verify(field).in(request.getSubSkills());
        verify(field).in(request.getPriorities());
        verify(field).in(request.getLevels());
    }

    @Test
    public void emptyFiltersProduceNoInPredicates() {
        Root<MyQuestion> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
        Predicate predicate = mock(Predicate.class);

        when(criteriaBuilder.and(any(Predicate[].class))).thenReturn(predicate);

        Predicate result = MyQuestionSpecificationsV1.getDynamicSearchSpecification(new MyTestSearchRequest())
                .toPredicate(root, query, criteriaBuilder);

        assertSame(predicate, result);
        verify(root, org.mockito.Mockito.never()).get(anyString());
    }
}
