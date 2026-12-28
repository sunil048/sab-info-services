package com.sabtok.controller;

import com.sabtok.dao.MyQuestionDao;
import com.sabtok.dao.MyTestDao;
import com.sabtok.dto.MyTestSearchRequest;
import com.sabtok.entity.MyQuestion;
import com.sabtok.entity.MyTest;
import com.sabtok.entity.TestQuestion;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/test")
@CrossOrigin
public class MyTestController {

    @Autowired
    private MyTestDao myTestDao;

    @Autowired
    private MyQuestionDao myQuestionDao;

    @PostMapping("/generate")
    public MyTest generateTest(@RequestBody MyTest myTest) {

        int numberOfQuestionsForTest = 5;
        if (myTest.getNoOfQuestions() != null) {
            numberOfQuestionsForTest = myTest.getNoOfQuestions();
        }
        Specification<MyQuestion> spec = MyQuestionSpecifications.matchTestCriteria(myTest);
        List<MyQuestion> questions = myQuestionDao.findAll(spec);
        Collections.shuffle(questions);
        List<TestQuestion> selectedQuestions = questions.stream()
                .limit(numberOfQuestionsForTest)
                .map(qu -> TestQuestion.builder()
                        .id(UUID.randomUUID().toString())
                        .questionId(qu.getQuestionId())
                        .questionName(qu.getQuestion())
                        .isAnswered(false)
                        .myTest(myTest)
                        .build())
                .collect(Collectors.toList());

        myTest.setQuestions(selectedQuestions);
        return myTestDao.save(myTest);
    }

    @PostMapping("/generate1")
    public MyTest generateTest1(@RequestBody MyTestSearchRequest myTestSearchRequest) {
        if (myTestSearchRequest == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question filters are required");
        }

        int numberOfQuestionsForTest = myTestSearchRequest.getNoOfQuestions() == null
                ? 5 : myTestSearchRequest.getNoOfQuestions();
        if (numberOfQuestionsForTest <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Number of questions must be greater than zero");
        }

        MyTest myTest = MyTest.builder()
                .name(myTestSearchRequest.getName())
                .testType(myTestSearchRequest.getTestType())
                .date(myTestSearchRequest.getDate())
                .category(joinFilterValues(myTestSearchRequest.getCategories()))
                .subCategory(joinFilterValues(myTestSearchRequest.getSubCategories()))
                .skill(joinFilterValues(myTestSearchRequest.getSkills()))
                .subSkill(joinFilterValues(myTestSearchRequest.getSubSkills()))
                .noOfQuestions(numberOfQuestionsForTest)
                .comments(myTestSearchRequest.getComments())
                .priority(joinFilterValues(myTestSearchRequest.getPriorities()))
                .level(joinFilterValues(myTestSearchRequest.getLevels()))
                .build();

        Specification<MyQuestion> spec = MyQuestionSpecificationsV1.getDynamicSearchSpecification(myTestSearchRequest);
        List<MyQuestion> questions = new ArrayList<>(myQuestionDao.findAll(spec));
        Collections.shuffle(questions);
        List<TestQuestion> selectedQuestions = questions.stream()
                .limit(numberOfQuestionsForTest)
                .map(qu -> TestQuestion.builder()
                        .id(UUID.randomUUID().toString())
                        .questionId(qu.getQuestionId())
                        .questionName(qu.getQuestion())
                        .isAnswered(false)
                        .myTest(myTest)
                        .build())
                .collect(Collectors.toList());

        myTest.setQuestions(selectedQuestions);
        return myTestDao.save(myTest);
    }

    private String joinFilterValues(List<String> values) {
        return values == null || values.isEmpty() ? null : String.join(", ", values);
    }


    @GetMapping("/data")
    public MyTest getMyTest(){

        MyTest myTest = MyTest.builder()
                .name("test")
                .category("mock")
                .date(LocalDateTime.now())
                .build();
        List<MyQuestion> questions = myQuestionDao.findAllByCategory("Interview");
        Collections.shuffle(questions);
        List<TestQuestion> selectedQuestions = questions.stream()
                .limit(5) // Safely stops at 5 or the list size automatically
                .map(qu -> TestQuestion.builder()
                        .id(UUID.randomUUID().toString())
                        .questionId(qu.getQuestionId())
                        .questionName(qu.getQuestion())
                        .isAnswered(false)
                        .myTest(myTest)
                        .build())
                .collect(Collectors.toList());

        myTest.setQuestions(selectedQuestions);
        myTestDao.save(myTest);
        return myTest;
    }

    @PostMapping("/save")
    public MyTest saveTestResult(@RequestBody MyTest myTest) {
        myTest.setIsCompleted(Boolean.TRUE);
        List<TestQuestion> testQuestions = myTest.getQuestions();
        testQuestions.forEach(testQuestion -> {testQuestion.setTestId(myTest.getId());
        testQuestion.setMyTest(myTest);});
        return myTestDao.save(myTest);
    }

    @GetMapping("/")
    public List<MyTest> getAllTest(){
        return myTestDao.findAll();
    }

    @GetMapping("/{id}")
    public Optional<MyTest> getAllTest(@PathVariable("id") Long id){
        return myTestDao.findById(id);
    }

}


