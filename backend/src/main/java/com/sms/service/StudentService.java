package com.sms.service;

import com.sms.dto.ClassCount;
import com.sms.dto.PageResult;
import com.sms.dto.StudentRequest;
import com.sms.entity.Student;
import com.sms.exception.BusinessException;
import com.sms.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public PageResult<Student> search(String studentNo, String name, String className, int page, int size) {
        int pageIndex = Math.max(page, 1) - 1;
        int pageSize = size <= 0 ? 10 : Math.min(size, 100);
        PageRequest pageable = PageRequest.of(pageIndex, pageSize, Sort.by(Sort.Direction.DESC, "id"));
        Page<Student> result = studentRepository.search(trimToNull(studentNo), trimToNull(name), trimToNull(className), pageable);
        return new PageResult<>(result.getContent(), result.getTotalElements(), pageIndex + 1, pageSize);
    }

    public Student getById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("学生不存在"));
    }

    @Transactional
    public Student create(StudentRequest request) {
        if (studentRepository.existsByStudentNo(request.getStudentNo())) {
            throw new BusinessException("学号已存在");
        }
        Student student = new Student();
        fill(student, request);
        return studentRepository.save(student);
    }

    @Transactional
    public Student update(Long id, StudentRequest request) {
        Student student = getById(id);
        if (studentRepository.existsByStudentNoAndIdNot(request.getStudentNo(), id)) {
            throw new BusinessException("学号已存在");
        }
        fill(student, request);
        return studentRepository.save(student);
    }

    @Transactional
    public void delete(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new BusinessException("学生不存在");
        }
        studentRepository.deleteById(id);
    }

    public List<ClassCount> countByClass() {
        return studentRepository.countByClass().stream()
                .map(row -> new ClassCount((String) row[0], (Long) row[1]))
                .toList();
    }

    private void fill(Student student, StudentRequest request) {
        student.setStudentNo(request.getStudentNo().trim());
        student.setName(request.getName().trim());
        student.setGender(request.getGender());
        student.setClassName(request.getClassName().trim());
        String phone = request.getPhone();
        student.setPhone(phone == null || phone.isBlank() ? null : phone.trim());
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
