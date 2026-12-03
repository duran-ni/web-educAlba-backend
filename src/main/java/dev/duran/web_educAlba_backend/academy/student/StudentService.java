package dev.duran.web_educAlba_backend.academy.student;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getAll() {
        return studentRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse getById(Long id) {
        Student student = findStudentOrThrow(id);
        return toResponse(student);
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        Student student = Student.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .serviceOfInterest(request.serviceOfInterest())
                .educationalStage(request.educationalStage())
                .age(request.age())
                .phone(request.phone())
                .status(StudentStatus.ACTIVE)
                .build();

        Student savedStudent = studentRepository.save(student);
        return toResponse(savedStudent);
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = findStudentOrThrow(id);

        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setServiceOfInterest(request.serviceOfInterest());
        student.setEducationalStage(request.educationalStage());
        student.setAge(request.age());
        student.setPhone(request.phone());

        Student updatedStudent = studentRepository.save(student);
        return toResponse(updatedStudent);
    }

    @Transactional
    public void delete(Long id) {
        Student student = findStudentOrThrow(id);
        try {
            studentRepository.delete(student);
            studentRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new StudentHasEnrollmentsException(id);
        }
    }

    private Student findStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    private StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getServiceOfInterest(),
                student.getAge(),
                student.getPhone(),
                student.getEducationalStage(),
                student.getStatus());
    }
}
