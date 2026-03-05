package com.mysite.sbb.answer;

import com.mysite.sbb.question.Question;
import com.mysite.sbb.user.SiteUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnswerRepository extends JpaRepository<Answer, Integer> {
    // 질문에 달린 답변 목록을 페이징해서 가져오는 메서드
    Page<Answer> findByQuestion(Question question, Pageable pageable);
    List<Answer> findByAuthor(SiteUser author);
}
