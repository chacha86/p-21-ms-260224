package com.back.jtstproject;

import com.back.jtstproject.answer.Answer;
import com.back.jtstproject.answer.AnswerRepository;
import com.back.jtstproject.question.Question;
import com.back.jtstproject.question.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDateTime;

@Profile("test")
@Configuration
@RequiredArgsConstructor
public class TestInitData {
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;

    @Bean
    ApplicationRunner initDataRunner() {
        return args -> {
            System.out.println("테스트 모드 - 초기 데이터 로딩");
            if(this.questionRepository.count() > 0) {
                return;
            }

            Question q1 = new Question();
            q1.setSubject("sbb가 무엇인가요?");
            q1.setContent("sbb에 대해서 알고 싶습니다.");
            this.questionRepository.save(q1);  // 첫번째 질문 저장

            Question q2 = new Question();
            q2.setSubject("스프링부트 모델 질문입니다.");
            q2.setContent("id는 자동으로 생성되나요?");
            this.questionRepository.save(q2);  // 두번째 질문 저장

            Answer a = new Answer();
            a.setContent("네 자동으로 생성됩니다.");
            a.setQuestion(q2);  // 어떤 질문의 답변인지 알기위해서 Question 객체가 필요하다.
            a.setCreateDate(LocalDateTime.now());
            this.answerRepository.save(a);
        };
    }
}
