package com.mysite.sbb.question;

import com.mysite.sbb.user.SiteUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Integer> {
    Question findBySubject(String subject);
    Question findBySubjectAndContent(String subject, String content);
    List<Question> findBySubjectLike(String subject);
    Page<Question> findAll(Pageable pageable);
    Page<Question> findAll(Specification<Question> spec, Pageable pageable);
    List<Question> findByAuthor(SiteUser author);

    @Query("select "
            + "distinct q "
            + "from Question q "
            + "left outer join SiteUser u1 on q.author=u1 "
            + "left outer join Answer a on a.question=q "
            + "left outer join SiteUser u2 on a.author=u2 "
            + "where "
            + "   q.subject like %:kw% "
            + "   or q.content like %:kw% "
            + "   or u1.username like %:kw% "
            + "   or a.content like %:kw% "
            + "   or u2.username like %:kw% ")
    Page<Question> findAllByKeyword(@Param("kw") String kw, Pageable pageable);

    @Query("select "
            + "distinct q "
            + "from Question q "
            + "left outer join SiteUser u1 on q.author=u1 "
            + "left outer join Answer a on a.question=q "
            + "left outer join SiteUser u2 on a.author=u2 "
            + "where "
            + "   (q.subject like %:kw% "
            + "   or q.content like %:kw% "
            + "   or u1.username like %:kw% "
            + "   or a.content like %:kw% "
            + "   or u2.username like %:kw%) "
            + "   and q.category.id = :categoryId ")
    Page<Question> findAllByKeyword(@Param("kw") String kw, @Param("categoryId") Integer categoryId, Pageable pageable);

    @Query("select q from Question q "
            + "where q.id in ("
            + "   select distinct q2.id from Question q2 "
            + "   left outer join SiteUser u1 on q2.author=u1 "
            + "   left outer join Answer a on a.question=q2 "
            + "   left outer join SiteUser u2 on a.author=u2 "
            + "   where "
            + "   (q2.subject like %:kw% "
            + "   or q2.content like %:kw% "
            + "   or u1.username like %:kw% "
            + "   or a.content like %:kw% "
            + "   or u2.username like %:kw%) "
            + "   and q2.category.id = :categoryId) "
            + "order by (select max(a2.createDate) from Answer a2 where a2.question=q) desc nulls last")
    Page<Question> findAllByKeywordOrderByRecentAnswer(@Param("kw") String kw, @Param("categoryId") Integer categoryId, Pageable pageable);

    @Query("select q from Question q "
            + "where q.id in ("
            + "   select distinct q2.id from Question q2 "
            + "   left outer join SiteUser u1 on q2.author=u1 "
            + "   left outer join Answer a on a.question=q2 "
            + "   left outer join SiteUser u2 on a.author=u2 "
            + "   where "
            + "   (q2.subject like %:kw% "
            + "   or q2.content like %:kw% "
            + "   or u1.username like %:kw% "
            + "   or a.content like %:kw% "
            + "   or u2.username like %:kw%) "
            + "   and q2.category.id = :categoryId) "
            + "order by (select max(c.createDate) from Comment c where c.question=q) desc nulls last")
    Page<Question> findAllByKeywordOrderByRecentComment(@Param("kw") String kw, @Param("categoryId") Integer categoryId, Pageable pageable);
}
