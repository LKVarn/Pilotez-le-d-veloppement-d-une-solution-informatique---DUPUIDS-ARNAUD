package com.datashare.backend.service;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class FileService {

	private final FileRepository fileRepository;

	public Student createStudent(Student student) {
		return studentRepository.save(student);
		
	}
	
	public List<Student> getAllStudent()
	{
        log.info("Find All Student");
		return studentRepository.findAll();
	}

	public void deleteStudent(Long id) {
		Student student = studentRepository.findById(id)
            .orElseThrow(() ->
                    new IllegalArgumentException("Student not found with id: " + id));

		studentRepository.delete(student);
	}

	public Student getStudentById(Long id) {
		return studentRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Student not found with id: " + id));
	}

	public void updateStudent(Long id, String firstName, String lastName, String section) {
		Student student = studentRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Student not found with id: " + id));
		student.setFirstName(firstName);
		student.setLastName(lastName);
		student.setSection(section);
		studentRepository.save(student);
	}

}