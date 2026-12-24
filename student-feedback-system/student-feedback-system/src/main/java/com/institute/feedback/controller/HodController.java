package com.institute.feedback.controller;

import com.institute.feedback.config.CustomUserDetails;
import com.institute.feedback.dto.StudentFormDTO;
import com.institute.feedback.entity.*;
import com.institute.feedback.exception.AccessDeniedDepartmentException;
import com.institute.feedback.exception.BusinessRuleException;
import com.institute.feedback.exception.ResourceNotFoundException;
import com.institute.feedback.repository.FeedbackResponseRepository;
import com.institute.feedback.service.HodService;
import com.institute.feedback.service.ReportExportService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/hod")
public class HodController {

    private final HodService hodService;
    private final ReportExportService reportExportService;
    private final FeedbackResponseRepository feedbackResponseRepository;

    public HodController(HodService hodService,
                         ReportExportService reportExportService,
                         FeedbackResponseRepository feedbackResponseRepository) {
        this.hodService = hodService;
        this.reportExportService = reportExportService;
        this.feedbackResponseRepository = feedbackResponseRepository;
    }

    @ModelAttribute
    public void addCommonAttributes(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        if (userDetails != null) {
            model.addAttribute("currentUser", userDetails.getUser());
            model.addAttribute("department", hodService.getHodDepartment(userDetails.getDepartmentId()));
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Long deptId = userDetails.getDepartmentId();
        model.addAttribute("teacherStats", hodService.getTeacherAnalytics(deptId));
        model.addAttribute("subjectStats", hodService.getSubjectAnalytics(deptId));
        model.addAttribute("questionStats", hodService.getQuestionAnalytics(deptId));
        model.addAttribute("studentStats", hodService.getStudentAnalytics(deptId));
        model.addAttribute("teacherCount", hodService.getTeachers(deptId).size());
        model.addAttribute("subjectCount", hodService.getSubjects(deptId).size());
        model.addAttribute("studentCount", hodService.getStudents(deptId).size());
        model.addAttribute("formCount", hodService.getFeedbackForms(deptId).size());
        return "hod/dashboard";
    }

    // Manage Teachers
    @GetMapping("/teachers")
    public String listTeachers(@AuthenticationPrincipal CustomUserDetails userDetails,
                               @RequestParam(required = false) Long editId,
                               Model model) {
        Long deptId = userDetails.getDepartmentId();
        model.addAttribute("teachers", hodService.getTeachers(deptId));
        model.addAttribute("teacherForm", editId != null ? hodService.getTeacher(deptId, editId) : new Teacher());
        return "hod/teachers";
    }

    @PostMapping("/teachers/save")
    public String saveTeacher(@AuthenticationPrincipal CustomUserDetails userDetails,
                              @Valid @ModelAttribute("teacherForm") Teacher teacher,
                              BindingResult result,
                              RedirectAttributes redirectAttributes,
                              Model model) {
        Long deptId = userDetails.getDepartmentId();
        if (result.hasErrors()) {
            model.addAttribute("teachers", hodService.getTeachers(deptId));
            return "hod/teachers";
        }
        try {
            hodService.saveTeacher(deptId, teacher);
            redirectAttributes.addFlashAttribute("successMessage", "Teacher saved successfully.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/hod/teachers";
    }

    @PostMapping("/teachers/{id}/delete")
    public String deleteTeacher(@AuthenticationPrincipal CustomUserDetails userDetails,
                                @PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        hodService.deleteTeacher(userDetails.getDepartmentId(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Teacher removed successfully.");
        return "redirect:/hod/teachers";
    }

    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportCsv(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Long deptId = userDetails.getDepartmentId();
        Department dept = hodService.getHodDepartment(deptId);
        byte[] data = reportExportService.exportHodReportCsv(
                dept.getName(),
                hodService.getTeacherAnalytics(deptId),
                hodService.getSubjectAnalytics(deptId),
                hodService.getQuestionAnalytics(deptId),
                hodService.getStudentAnalytics(deptId)
        );
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=department-feedback-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(data);
    }

    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel(@AuthenticationPrincipal CustomUserDetails userDetails) throws IOException {
        Long deptId = userDetails.getDepartmentId();
        Department dept = hodService.getHodDepartment(deptId);
        List<FeedbackResponse> detailedResponses = feedbackResponseRepository
                .findDetailedResponsesByDepartment(deptId);
        byte[] data = reportExportService.exportHodReportExcel(
                dept.getName(),
                hodService.getTeacherAnalytics(deptId),
                hodService.getSubjectAnalytics(deptId),
                hodService.getQuestionAnalytics(deptId),
                hodService.getStudentAnalytics(deptId),
                detailedResponses
        );
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=department-feedback-report.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }

    // Manage Subjects
    @GetMapping("/subjects")
    public String listSubjects(@AuthenticationPrincipal CustomUserDetails userDetails,
                               @RequestParam(required = false) Long editId,
                               Model model) {
        Long deptId = userDetails.getDepartmentId();
        model.addAttribute("subjects", hodService.getSubjects(deptId));
        model.addAttribute("subjectForm", editId != null ? hodService.getSubject(deptId, editId) : new Subject());
        return "hod/subjects";
    }

    @PostMapping("/subjects/save")
    public String saveSubject(@AuthenticationPrincipal CustomUserDetails userDetails,
                              @Valid @ModelAttribute("subjectForm") Subject subject,
                              BindingResult result,
                              RedirectAttributes redirectAttributes,
                              Model model) {
        Long deptId = userDetails.getDepartmentId();
        if (result.hasErrors()) {
            model.addAttribute("subjects", hodService.getSubjects(deptId));
            return "hod/subjects";
        }
        try {
            hodService.saveSubject(deptId, subject);
            redirectAttributes.addFlashAttribute("successMessage", "Subject saved successfully.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/hod/subjects";
    }

    @PostMapping("/subjects/{id}/delete")
    public String deleteSubject(@AuthenticationPrincipal CustomUserDetails userDetails,
                                @PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        hodService.deleteSubject(userDetails.getDepartmentId(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Subject removed successfully.");
        return "redirect:/hod/subjects";
    }

    // Manage Students
    @GetMapping("/students")
    public String listStudents(@AuthenticationPrincipal CustomUserDetails userDetails,
                               @RequestParam(required = false) Long editId,
                               Model model) {
        Long deptId = userDetails.getDepartmentId();
        model.addAttribute("students", hodService.getStudents(deptId));
        model.addAttribute("studentForm", editId != null ? hodService.getStudentForm(deptId, editId) : new StudentFormDTO());
        return "hod/students";
    }

    @PostMapping("/students/save")
    public String saveStudent(@AuthenticationPrincipal CustomUserDetails userDetails,
                              @Valid @ModelAttribute("studentForm") StudentFormDTO dto,
                              BindingResult result,
                              RedirectAttributes redirectAttributes,
                              Model model) {
        Long deptId = userDetails.getDepartmentId();
        if (result.hasErrors()) {
            model.addAttribute("students", hodService.getStudents(deptId));
            return "hod/students";
        }
        try {
            hodService.saveStudent(deptId, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Student saved successfully.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/hod/students";
    }

    @PostMapping("/students/{id}/delete")
    public String deleteStudent(@AuthenticationPrincipal CustomUserDetails userDetails,
                                @PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        hodService.deleteStudent(userDetails.getDepartmentId(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Student removed successfully.");
        return "redirect:/hod/students";
    }

    // Subject Allocations
    @GetMapping("/allocations")
    public String listAllocations(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Long deptId = userDetails.getDepartmentId();
        model.addAttribute("allocations", hodService.getAllocations(deptId));
        model.addAttribute("subjects", hodService.getSubjects(deptId));
        model.addAttribute("teachers", hodService.getTeachers(deptId));
        return "hod/allocations";
    }

    @PostMapping("/allocations/save")
    public String saveAllocation(@AuthenticationPrincipal CustomUserDetails userDetails,
                                 @RequestParam Long subjectId,
                                 @RequestParam Long teacherId,
                                 @RequestParam String academicYear,
                                 @RequestParam Integer semester,
                                 @RequestParam String section,
                                 RedirectAttributes redirectAttributes) {
        try {
            hodService.createAllocation(userDetails.getDepartmentId(), subjectId, teacherId, academicYear, semester, section);
            redirectAttributes.addFlashAttribute("successMessage", "Subject allocated to teacher successfully.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/hod/allocations";
    }

    @PostMapping("/allocations/{id}/delete")
    public String deleteAllocation(@AuthenticationPrincipal CustomUserDetails userDetails,
                                   @PathVariable Long id,
                                   RedirectAttributes redirectAttributes) {
        hodService.deleteAllocation(userDetails.getDepartmentId(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Allocation deleted.");
        return "redirect:/hod/allocations";
    }

    // Feedback Forms
    @GetMapping("/forms")
    public String listForms(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Long deptId = userDetails.getDepartmentId();
        model.addAttribute("forms", hodService.getFeedbackForms(deptId));
        model.addAttribute("allocations", hodService.getAllocations(deptId));
        return "hod/forms";
    }

    @PostMapping("/forms/create")
    public String createForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                             @RequestParam Long allocationId,
                             @RequestParam String title,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate openDate,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate closeDate,
                             @RequestParam(defaultValue = "false") boolean publishNow,
                             RedirectAttributes redirectAttributes) {
        try {
            hodService.createFeedbackForm(userDetails.getDepartmentId(), allocationId, title, openDate, closeDate, publishNow);
            redirectAttributes.addFlashAttribute("successMessage", publishNow
                    ? "Feedback form created and published to students!"
                    : "Feedback form saved as draft.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/hod/forms";
    }

    @PostMapping("/forms/{id}/publish")
    public String publishForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                              @PathVariable Long id,
                              RedirectAttributes redirectAttributes) {
        hodService.updateFormStatus(userDetails.getDepartmentId(), id, FormStatus.PUBLISHED);
        redirectAttributes.addFlashAttribute("successMessage", "Feedback form published to students.");
        return "redirect:/hod/forms";
    }

    @PostMapping("/forms/{id}/close")
    public String closeForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                            @PathVariable Long id,
                            RedirectAttributes redirectAttributes) {
        hodService.updateFormStatus(userDetails.getDepartmentId(), id, FormStatus.CLOSED);
        redirectAttributes.addFlashAttribute("successMessage", "Feedback form closed.");
        return "redirect:/hod/forms";
    }

    @PostMapping("/forms/{id}/delete")
    public String deleteForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                             @PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        try {
            hodService.deleteFeedbackForm(userDetails.getDepartmentId(), id);
            redirectAttributes.addFlashAttribute("successMessage", "Feedback form deleted successfully.");
        } catch (BusinessRuleException | ResourceNotFoundException | AccessDeniedDepartmentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/hod/forms";
    }

    @GetMapping("/forms/{id}/status")
    public String formSubmissionStatus(@AuthenticationPrincipal CustomUserDetails userDetails,
                                       @PathVariable Long id,
                                       Model model) {
        Map<String, Object> statusData = hodService.getFormSubmissionStatus(userDetails.getDepartmentId(), id);
        model.addAllAttributes(statusData);
        return "hod/submission-status";
    }
}