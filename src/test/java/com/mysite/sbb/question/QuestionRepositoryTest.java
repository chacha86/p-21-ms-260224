package com.mysite.sbb.question;

import com.mysite.sbb.answer.Answer;
import com.mysite.sbb.answer.AnswerRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class QuestionRepositoryTest {

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerRepository answerRepository;

    @Test
    @DisplayName("findAll")
    void t1() {
        List<Question> all = questionRepository.findAll();
        assertThat(all.size()).isEqualTo(2);

        Question q = all.getFirst();
        assertThat(q.getSubject()).isEqualTo("sbb가 무엇인가요?");
    }

    @Test
    @DisplayName("findById")
    void t2() {
        Optional<Question> oq = questionRepository.findById(1);

        assertThat(oq.isPresent()).isTrue();

        Question q = oq.get();
        assertThat(q.getSubject()).isEqualTo("sbb가 무엇인가요?");
    }

    @Test
    @DisplayName("findBySubject")
    void t3() {
        Optional<Question> oq = questionRepository.findBySubject("sbb가 무엇인가요?");
        assertThat(oq.isPresent()).isTrue();

        Question q = oq.get();
        assertThat(q.getId()).isEqualTo(1);
    }

    @Test
    @DisplayName("findBySubjectAndContent")
    void t4() {
        Optional<Question> oq = questionRepository.findBySubjectAndContent("sbb가 무엇인가요?", "sbb에 대해서 알고 싶습니다.");
        assertThat(oq.isPresent()).isTrue();

        Question q = oq.get();
        assertThat(q.getId()).isEqualTo(1);
    }

    @Test
    @DisplayName("findBySubjectLike")
    void t5() {
        List<Question> qList = questionRepository.findBySubjectLike("sbb%");
        assertThat(qList.size()).isEqualTo(1);

        Question q = qList.getFirst();
        assertThat(q.getSubject()).isEqualTo("sbb가 무엇인가요?");
    }

    @Test
    @DisplayName("데이터 수정")
    void t6() {
        Optional<Question> oq = questionRepository.findById(1);
        assertThat(oq.isPresent()).isTrue();
        Question q = oq.get();
        q.setSubject("수정된 제목");

        questionRepository.save(q);

        Question q2 = questionRepository.findById(1).get();
        assertThat(q2.getSubject()).isEqualTo("수정된 제목");
    }

    @Test
    @DisplayName("데이터 삭제")
    void t7() {
        assertThat(questionRepository.count()).isEqualTo(2);
        Optional<Question> oq = questionRepository.findById(1);
        assertThat(oq.isPresent()).isTrue();
        Question q = oq.get();
        questionRepository.delete(q);
        assertThat(questionRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("답변 데이터 생성 - repository 버전")
    void t8() {
        Question question = questionRepository.findById(2).get();

        Answer answer = new Answer();
        answer.setContent("네 자동으로 생성됩니다.");
        answer.setCreatedDate(LocalDateTime.now());
        answer.setQuestion(question);
        answerRepository.save(answer);
    }

    @Test
    @DisplayName("답변 데이터 생성 - OneToMany 버전")
    @Transactional
    @Rollback(false)
    void t9() {
        Question question = questionRepository.findById(2).get();

        int beforeSize = question.getAnswerList().size();
        question.addAnswer("네 자동으로 생성됩니다.");

        int afterSize = question.getAnswerList().size();
        assertThat(beforeSize + 1).isEqualTo(afterSize);
    }

    @Test
    @DisplayName("2번 질문의 답글 조회")
    @Transactional
    void t10() {
        Question question = questionRepository.findById(2).get();
        Answer answer = question.getAnswerList().getFirst();

        System.out.println("answer = " + answer.getContent());
    }
}
