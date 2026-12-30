package com.sms.repository;

import com.sms.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByStudentNo(String studentNo);

    boolean existsByStudentNo(String studentNo);

    boolean existsByStudentNoAndIdNot(String studentNo, Long id);

    /**
     * 条件查询：某个参数为空时，对应条件不生效。
     * 学号、姓名、班级都使用模糊匹配，方便在页面上输入一部分关键字。
     */
    @Query("""
            SELECT s FROM Student s
            WHERE (:studentNo IS NULL OR :studentNo = '' OR s.studentNo LIKE CONCAT('%', :studentNo, '%'))
              AND (:name IS NULL OR :name = '' OR s.name LIKE CONCAT('%', :name, '%'))
              AND (:className IS NULL OR :className = '' OR s.className LIKE CONCAT('%', :className, '%'))
            """)
    Page<Student> search(@Param("studentNo") String studentNo,
                         @Param("name") String name,
                         @Param("className") String className,
                         Pageable pageable);

    @Query("SELECT s.className, COUNT(s) FROM Student s GROUP BY s.className ORDER BY s.className")
    List<Object[]> countByClass();
}
