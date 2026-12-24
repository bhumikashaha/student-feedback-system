package com.institute.feedback.controller;

import com.institute.feedback.config.CustomUserDetails;
import com.institute.feedback.dto.FeedbackSubmissionDTO;
import com.institute.feedback.entity.FeedbackForm;
import com.institute.feedback.entity.Student;
import com.institute.feedback.exception.BusinessRuleException;
import com.institute.feedback.service.StudentService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @ModelAttribute
    public void addCommonAttributes(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        if (userDetails != null) {
            Student student = studentService.getLoggedInStudent(userDetails.getUsername());
            model.addAttribute("currentUser", userDetails.getUser());
            model.addAttribute("student", student);
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Student student = studentService.getLoggedInStudent(userDetails.getUsername());
        model.addAttribute("allocations", studentService.getCurrentSemesterSubjects(student));
        model.addAttribute("pendingCount", studentService.getPendingForms(student).size());
        model.addAttribute("submittedCount", studentService.getSubmittedResponses(student).size());
        return "student/dashboard";
    }

    @GetMapping("/pending")
    public String pendingForms(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Student student = studentService.getLoggedInStudent(userDetails.getUsername());
        model.addAttribute("pendingForms", studentService.getPendingForms(student));
        return "student/pending";
    }

    @GetMapping("/submitted")
    public String submittedForms(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Student student = studentService.getLoggedInStudent(userDetails.getUsername());
        model.addAttribute("responses", studentService.getSubmittedResponses(student));
        return "student/submitted";
    }

    @GetMapping("/submitted/{responseId}")
    public String viewSubmittedDetail(@AuthenticationPrincipal CustomUserDetails userDetails,
                                      @PathVariable Long responseId,
                                      Model model) {
        Student student = studentService.getLoggedInStudent(userDetails.getUsername());
        model.addAttribute("response", studentService.getSubmittedResponseDetail(student, responseId));
        return "student/submitted-detail";
    }

    @GetMapping("/feedback/{formId}")
    public String openFeedbackForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                                   @PathVariable Long formId,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        Student student = studentService.getLoggedInStudent(userDetails.getUsername());
        try {
            FeedbackForm form = studentService.validateAndGetFormForSubmission(student, formId);
            FeedbackSubmissionDTO dto = new FeedbackSubmissionDTO();
            dto.setFormId(formId);
            model.addAttribute("form", form);
            model.addAttribute("questions", studentService.getActiveQuestions());
            model.addAttribute("submission", dto);
            return "student/feedback-form";
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/student/pending";
        }
    }

    @PostMapping("/feedback/submit")
    public String submitFeedback(@AuthenticationPrincipal CustomUserDetails userDetails,
                                 @ModelAttribute("submission") FeedbackSubmissionDTO submission,
                                 RedirectAttributes redirectAttributes) {
        Student student = studentService.getLoggedInStudent(userDetails.getUsername());
        try {
            studentService.submitFeedback(student, submission);
            redirectAttributes.addFlashAttribute("successMessage", "Thank you! Your feedback has been submitted.");
            return "redirect:/student/submitted";
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/student/pending";
        }
    }
}
