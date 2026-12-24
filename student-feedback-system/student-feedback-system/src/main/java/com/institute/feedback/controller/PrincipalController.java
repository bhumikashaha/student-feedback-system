package com.institute.feedback.controller;

import com.institute.feedback.config.CustomUserDetails;
import com.institute.feedback.dto.RatingStatDTO;
import com.institute.feedback.entity.Department;
import com.institute.feedback.entity.FeedbackResponse;
import com.institute.feedback.entity.Subject;
import com.institute.feedback.entity.User;
import com.institute.feedback.exception.BusinessRuleException;
import com.institute.feedback.repository.FeedbackResponseRepository;
import com.institute.feedback.service.PrincipalService;
import com.institute.feedback.service.ReportExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/principal")
public class PrincipalController {

    private final PrincipalService principalService;
    private final ReportExportService reportExportService;
    private final FeedbackResponseRepository feedbackResponseRepository;

    public PrincipalController(PrincipalService principalService,
                               ReportExportService reportExportService,
                               FeedbackResponseRepository feedbackResponseRepository) {
        this.principalService = principalService;
        this.reportExportService = reportExportService;
        this.feedbackResponseRepository = feedbackResponseRepository;
    }

    @ModelAttribute
    public void addCommonAttributes(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        if (userDetails != null) {
            model.addAttribute("currentUser", userDetails.getUser());
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String academicYear,
                            @RequestParam(required = false) Integer semester,
                            Model model) {
        List<RatingStatDTO> deptStats = principalService.getDepartmentWiseRatings(academicYear, semester);
        model.addAttribute("overallAverage", principalService.getOverallInstituteAverage(academicYear, semester));
        model.addAttribute("deptStats", deptStats);
        model.addAttribute("topTeachers", principalService.getTopPerformingTeachers(academicYear, semester, 5));
        model.addAttribute("lowestTeachers", principalService.getLowestPerformingTeachers(academicYear, semester, 5));
        model.addAttribute("academicYears", principalService.getAcademicYears());
        model.addAttribute("semesters", principalService.getSemesters());
        model.addAttribute("selectedYear", academicYear != null ? academicYear : "");
        model.addAttribute("selectedSemester", semester);
        return "principal/dashboard";
    }

    @GetMapping("/academics")
    public String academicsPage(Model model) {
        model.addAttribute("departments", principalService.getAllDepartments());
        model.addAttribute("subjects", principalService.getAllSubjects());
        model.addAttribute("hods", principalService.getHodUsers());
        return "principal/academics";
    }

    @PostMapping("/departments/create")
    public String createDepartment(@RequestParam String name,
                                   RedirectAttributes redirectAttributes) {
        try {
            Department created = principalService.createDepartment(name);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Department added: " + created.getName());
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/principal/academics";
    }

    @PostMapping("/subjects/create")
    public String createSubject(@RequestParam Long departmentId,
                                @RequestParam String name,
                                @RequestParam String code,
                                @RequestParam Integer semester,
                                RedirectAttributes redirectAttributes) {
        try {
            Subject created = principalService.createSubject(departmentId, name, code, semester);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Course added: " + created.getCode() + " - " + created.getName()
                            + " (Semester " + created.getSemester() + ")");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/principal/academics";
    }

    @PostMapping("/hods/create")
    public String createHod(@RequestParam String username,
                            @RequestParam String password,
                            @RequestParam String fullName,
                            @RequestParam String email,
                            @RequestParam Long departmentId,
                            RedirectAttributes redirectAttributes) {
        try {
            User created = principalService.createHod(username, password, fullName, email, departmentId);
            String deptName = created.getDepartment() != null ? created.getDepartment().getName() : "";
            redirectAttributes.addFlashAttribute("successMessage",
                    "HOD account created: " + created.getFullName() + " (" + created.getUsername() + ") for " + deptName);
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/principal/academics";
    }

    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportCsv(@RequestParam(required = false) String academicYear,
                                            @RequestParam(required = false) Integer semester) {
        Double overallAvg = principalService.getOverallInstituteAverage(academicYear, semester);
        List<RatingStatDTO> deptStats = principalService.getDepartmentWiseRatings(academicYear, semester);
        List<RatingStatDTO> topTeachers = principalService.getTopPerformingTeachers(academicYear, semester, 5);
        List<RatingStatDTO> lowestTeachers = principalService.getLowestPerformingTeachers(academicYear, semester, 5);

        byte[] data = reportExportService.exportPrincipalReportCsv(
                academicYear, semester, overallAvg, deptStats, topTeachers, lowestTeachers);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=institute-feedback-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(data);
    }

    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel(@RequestParam(required = false) String academicYear,
                                              @RequestParam(required = false) Integer semester) throws IOException {
        Double overallAvg = principalService.getOverallInstituteAverage(academicYear, semester);
        List<RatingStatDTO> deptStats = principalService.getDepartmentWiseRatings(academicYear, semester);
        List<RatingStatDTO> topTeachers = principalService.getTopPerformingTeachers(academicYear, semester, 5);
        List<RatingStatDTO> lowestTeachers = principalService.getLowestPerformingTeachers(academicYear, semester, 5);
        List<FeedbackResponse> detailedResponses = feedbackResponseRepository
                .findDetailedResponsesForPrincipal(academicYear, semester);

        byte[] data = reportExportService.exportPrincipalReportExcel(
                academicYear, semester, overallAvg, deptStats, topTeachers, lowestTeachers, detailedResponses);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=institute-feedback-report.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }

    @GetMapping("/departments/{deptId}")
    public String departmentDetails(@PathVariable Long deptId,
                                    @RequestParam(required = false) Long teacherId,
                                    @RequestParam(required = false) Long subjectId,
                                    @RequestParam(required = false) String academicYear,
                                    @RequestParam(required = false) Integer semester,
                                    Model model) {
        model.addAttribute("department", principalService.getDepartmentById(deptId));
        model.addAttribute("teachers", principalService.getDepartmentTeachers(deptId, academicYear, semester));
        model.addAttribute("subjects", principalService.getTeacherSubjects(deptId, teacherId, academicYear, semester));
        model.addAttribute("questions", principalService.getQuestionBreakdown(deptId, teacherId, subjectId, academicYear, semester));
        model.addAttribute("selectedTeacher", teacherId != null ? principalService.getTeacherById(teacherId) : null);
        model.addAttribute("selectedSubject", subjectId != null ? principalService.getSubjectById(subjectId) : null);
        model.addAttribute("academicYears", principalService.getAcademicYears());
        model.addAttribute("semesters", principalService.getSemesters());
        model.addAttribute("selectedYear", academicYear != null ? academicYear : "");
        model.addAttribute("selectedSemester", semester);
        return "principal/department-details";
    }
}