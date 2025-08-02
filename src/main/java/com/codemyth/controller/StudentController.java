package com.codemyth.controller;

import com.codemyth.entity.Student;
import com.codemyth.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/students")
public class StudentController {

    private final StudentRepository studentRepository;

    @Autowired
    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Redirect /students to /students/all
    @GetMapping
    public String redirectToAllStudents() {
        return "redirect:/students/all";
    }

    // Display all students
    @GetMapping("/all")
    public String getAllStudents(Model model, @ModelAttribute("message") String message) {
        List<Student> students = studentRepository.findAll();
        model.addAttribute("studentList", students);
        model.addAttribute("message", message);
        return "students"; // Make sure students.html exists
    }

    // Show form to add new student
    @GetMapping("/new")
    public String showStudentForm(Model model) {
        Student student = new Student();
        student.setResult(false); // default value
        model.addAttribute("student", student);
        model.addAttribute("pageTitle", "Add New Student");
        return "student_form"; // Make sure student_form.html exists
    }

    // Save new or updated student
    @PostMapping("/save")
    public String saveStudent(@ModelAttribute("student") Student student,
                              RedirectAttributes redirectAttributes) {
        studentRepository.save(student);
        redirectAttributes.addFlashAttribute("message", "Student saved successfully.");
        return "redirect:/students/all";
    }

    // Delete student by ID
    @GetMapping("/delete/{id}")
    public String deleteStudent(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        if (studentRepository.existsById(id)) {
            studentRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "Deleted student with ID " + id + ".");
        } else {
            redirectAttributes.addFlashAttribute("message", "Student not found with ID " + id + ".");
        }
        return "redirect:/students/all";
    }

    // Edit student by ID
    @GetMapping("/{id}")
    public String editStudent(@PathVariable Long id,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        Optional<Student> optionalStudent = studentRepository.findById(id);
        if (optionalStudent.isPresent()) {
            model.addAttribute("student", optionalStudent.get());
            model.addAttribute("pageTitle", "Edit Student (ID: " + id + ")");
            return "student_form";
        } else {
            redirectAttributes.addFlashAttribute("message", "Student not found.");
            return "redirect:/students/all";
        }
    }

    // Update student's result status (Pass/Fail)
    @GetMapping("/{id}/result/{status}")
    public String updateResultStatus(@PathVariable Long id,
                                     @PathVariable boolean status,
                                     RedirectAttributes redirectAttributes) {
        Optional<Student> optionalStudent = studentRepository.findById(id);
        if (optionalStudent.isPresent()) {
            Student student = optionalStudent.get();
            student.setResult(status);
            studentRepository.save(student);

            String result = status ? "Pass" : "Fail";
            redirectAttributes.addFlashAttribute("message", "Updated result to '" + result + "' for student ID " + id + ".");
        } else {
            redirectAttributes.addFlashAttribute("message", "Student with ID " + id + " not found.");
        }
        return "redirect:/students/all";
    }

    // Search students by keyword (name)
    @GetMapping("/keyword")
    public String searchByKeyword(@RequestParam("keyword") String keyword,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        List<Student> studentList = studentRepository.findByNameContainingIgnoreCase(keyword);

        if (studentList.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "No students found for keyword: " + keyword);
            return "redirect:/students/all";
        } else {
            model.addAttribute("studentList", studentList);
            model.addAttribute("message", "Results for keyword: " + keyword);
            return "students";
        }
    }
}
