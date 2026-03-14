package com.back;

import com.back.answer.Answer;
import com.back.answer.AnswerRepository;
import com.back.question.Question;
import com.back.question.QuestionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SbbApplicationTests {

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerRepository answerRepository;

//    @Test
//    @DisplayName("글 작성")
//    void t0() {
//        Question q1 = new Question(
//                "sbb는 무엇인가요?",
//                "sbb에 대해서 알고 싶습니다.",
//                LocalDateTime.now()
//        );
//        this.questionRepository.save(q1);
//
//        Question q2 = new Question(
//                "스프링부트 모델 질문입니다.",
//                "id는 자동으로 생성되나요?",
//                LocalDateTime.now()
//        );
//        this.questionRepository.save(q2);
//    }

    @Test
    @DisplayName("글 목록 조회")
    void t1() {
        List<Question> all = questionRepository.findAll();
        assertEquals(2, all.size());

        Question q = all.get(0);
        assertEquals("sbb는 무엇인가요?", q.getSubject());
    }

    @Test
    @DisplayName("글 상세 조회")
    void t2() {
        Optional<Question> oq = questionRepository.findById(1);
        if(oq.isPresent()) {
            Question q = oq.get();
            assertEquals("sbb는 무엇인가요?", q.getSubject());
        }
    }

    @Test
    @DisplayName("제목으로 글 조회")
    void t3() {
        Question q = questionRepository.findBySubject("sbb는 무엇인가요?");
        assertEquals(1, q.getId());
    }

    @Test
    @DisplayName("제목&내용으로 글 조회")
    void t4() {
        Question q = questionRepository.findBySubjectAndContent(
                "sbb는 무엇인가요?",
                "sbb에 대해서 알고 싶습니다."
        );
        assertEquals(1, q.getId());
    }

    @Test
    @DisplayName("제목에 sbb 포함된 글 조회")
    void t5() {
        List<Question> list = questionRepository.findBySubjectLike("sbb%");
        Question q = list.getFirst();
        assertEquals("sbb는 무엇인가요?", q.getSubject());
    }

    @Test
    @DisplayName("글 수정")
    @Transactional
    void t6() {
        Optional<Question> oq = questionRepository.findById(1);
        assertTrue(oq.isPresent());
        Question q = oq.get();
        q.setSubject("수정된 제목");
        questionRepository.save(q);
        questionRepository.flush();

        Question modified = questionRepository.findById(1).get();
        assertEquals("수정된 제목", modified.getSubject());
    }

    @Test
    @DisplayName("글 삭제")
    @Transactional
    void t7() {
        assertEquals(2, questionRepository.count());
        Optional<Question> oq = questionRepository.findById(1);
        assertTrue(oq.isPresent());
        Question q = oq.get();
        questionRepository.delete(q);
        assertEquals(1, questionRepository.count());
    }

//    @Test
//    @DisplayName("댓글 생성")
//    void t8() {
//        Optional<Question> oq = questionRepository.findById(2);
//        assertTrue(oq.isPresent());
//        Question q = oq.get();
//
//        Answer a = new Answer(
//                "네 자동으로 생성됩니다.",
//                q,
//                LocalDateTime.now());
//        answerRepository.save(a);
//    }

    @Test
    @DisplayName("댓글 조회")
    void t9() {
        Optional<Answer> oa = answerRepository.findById(1);
        assertTrue(oa.isPresent());
        Answer a = oa.get();
        assertEquals(2, a.getQuestion().getId());
    }

    @Test
    @DisplayName("질문에 연결된 답변 조회")
    @Transactional
    void t10() {
        Optional<Question> oq = questionRepository.findById(2);
        assertTrue(oq.isPresent());
        Question q = oq.get();

        List<Answer> answerList = q.getAnswerList();

        assertEquals(1, answerList.size());     // DB 세션 끊어짐 방지 - Transactional 적용
        assertEquals("네 자동으로 생성됩니다.", answerList.getFirst().getContent());
    }
}
