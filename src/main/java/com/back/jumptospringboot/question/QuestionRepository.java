package com.back.jumptospringboot.question;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Integer> {
    Question findBySubject(String Object);
    Question findBySubjectAndContent(String subject, String content);
    List<Question> findBySubjectLike(String subject);
//Question엔티티로 리포지터리를 생성함을 의미함
}
