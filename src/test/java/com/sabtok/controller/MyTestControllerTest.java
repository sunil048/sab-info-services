package com.sabtok.controller;

import com.sabtok.dao.MyQuestionDao;
import com.sabtok.dao.MyTestDao;
import com.sabtok.dto.MyTestSearchRequest;
import com.sabtok.entity.MyQuestion;
import com.sabtok.entity.MyTest;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MyTestControllerTest {

    @Mock
    private MyTestDao myTestDao;

    @Mock
    private MyQuestionDao myQuestionDao;

    @InjectMocks
    private MyTestController myTestController;

    @Test
    public void generateTestUsesRequestedFiltersAndQuestionCount() {
        MyTestSearchRequest request = new MyTestSearchRequest();
        request.setName("backend test");
        request.setTestType("practice");
        request.setCategories(Arrays.asList("Engineering", "Product"));
        request.setSubCategories(Collections.singletonList("API"));
        request.setSkills(Collections.singletonList("Java"));
        request.setSubSkills(Collections.singletonList("Spring"));
        request.setPriorities(Collections.singletonList("High"));
        request.setLevels(Collections.singletonList("Advanced"));
        request.setNoOfQuestions(1);

        MyQuestion question = new MyQuestion();
        question.setQuestionId(42L);
        question.setQuestion("What is dependency injection?");
        when(myQuestionDao.findAll(any(Specification.class))).thenReturn(Collections.singletonList(question));
        when(myTestDao.save(any(MyTest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MyTest generated = myTestController.generateTest1(request);

        assertEquals("Engineering, Product", generated.getCategory());
        assertEquals("API", generated.getSubCategory());
        assertEquals("Java", generated.getSkill());
        assertEquals("Spring", generated.getSubSkill());
        assertEquals("High", generated.getPriority());
        assertEquals("Advanced", generated.getLevel());
        assertEquals(Integer.valueOf(1), generated.getNoOfQuestions());
        assertEquals(1, generated.getQuestions().size());
        assertEquals(42L, generated.getQuestions().get(0).getQuestionId());
        assertFalse(generated.getQuestions().get(0).getIsAnswered());
        verify(myQuestionDao).findAll(any(Specification.class));
    }

    @Test
    public void generateTestDefaultsToFiveAndAllowsMissingFilters() {
        MyTestSearchRequest request = new MyTestSearchRequest();
        when(myQuestionDao.findAll(any(Specification.class))).thenReturn(Collections.<MyQuestion>emptyList());
        when(myTestDao.save(any(MyTest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MyTest generated = myTestController.generateTest1(request);

        assertEquals(Integer.valueOf(5), generated.getNoOfQuestions());
        assertNull(generated.getCategory());
        assertEquals(0, generated.getQuestions().size());
    }

    @Test(expected = ResponseStatusException.class)
    public void generateTestRejectsNonPositiveQuestionCount() {
        MyTestSearchRequest request = new MyTestSearchRequest();
        request.setNoOfQuestions(0);

        myTestController.generateTest1(request);
    }

    @Test(expected = ResponseStatusException.class)
    public void generateTestRejectsMissingRequest() {
        myTestController.generateTest1(null);
    }
}
