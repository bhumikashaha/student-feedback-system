package com.institute.feedback.service.impl;

import com.institute.feedback.dto.RatingStatDTO;
import com.institute.feedback.entity.FeedbackAnswer;
import com.institute.feedback.entity.FeedbackForm;
import com.institute.feedback.entity.FeedbackResponse;
import com.institute.feedback.entity.Student;
import com.institute.feedback.entity.Subject;
import com.institute.feedback.entity.SubjectAllocation;
import com.institute.feedback.service.ReportExportService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class ReportExportServiceImpl implements ReportExportService {

    private String escapeCsv(Object val) {
        if (val == null) return "";
        String s = String.valueOf(val);
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    @Override
    public byte[] exportPrincipalReportCsv(String academicYear, Integer semester,
                                           Double overallAvg,
                                           List<RatingStatDTO> deptStats,
                                           List<RatingStatDTO> topTeachers,
                                           List<RatingStatDTO> lowestTeachers) {
        StringBuilder sb = new StringBuilder();
        sb.append("INSTITUTE FEEDBACK ANALYTICS REPORT\n");
        sb.append("Academic Year,").append(escapeCsv(academicYear == null || academicYear.isBlank() ? "All" : academicYear)).append("\n");
        sb.append("Semester,").append(escapeCsv(semester == null ? "All" : semester)).append("\n");
        sb.append("Overall Institute Average,").append(overallAvg).append("\n\n");

        sb.append("DEPARTMENT-WISE AVERAGE RATINGS\n");
        sb.append("Department,Responses,Average Rating\n");
        for (RatingStatDTO d : deptStats) {
            sb.append(escapeCsv(d.getLabel())).append(",")
                    .append(d.getResponseCount()).append(",")
                    .append(d.getAverageRating()).append("\n");
        }

        sb.append("\nTOP-PERFORMING TEACHERS\n");
        sb.append("Teacher,Department,Responses,Average Rating\n");
        for (RatingStatDTO t : topTeachers) {
            sb.append(escapeCsv(t.getLabel())).append(",")
                    .append(escapeCsv(t.getSubLabel())).append(",")
                    .append(t.getResponseCount()).append(",")
                    .append(t.getAverageRating()).append("\n");
        }

        sb.append("\nLOWEST-PERFORMING TEACHERS\n");
        sb.append("Teacher,Department,Responses,Average Rating\n");
        for (RatingStatDTO t : lowestTeachers) {
            sb.append(escapeCsv(t.getLabel())).append(",")
                    .append(escapeCsv(t.getSubLabel())).append(",")
                    .append(t.getResponseCount()).append(",")
                    .append(t.getAverageRating()).append("\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public byte[] exportPrincipalReportExcel(String academicYear, Integer semester,
                                             Double overallAvg,
                                             List<RatingStatDTO> deptStats,
                                             List<RatingStatDTO> topTeachers,
                                             List<RatingStatDTO> lowestTeachers,
                                             List<FeedbackResponse> detailedResponses) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            CellStyle headerStyle = createHeaderStyle(workbook);

            Sheet deptSheet = workbook.createSheet("Departments");
            Row meta1 = deptSheet.createRow(0);
            meta1.createCell(0).setCellValue("Academic Year: " + (academicYear == null || academicYear.isBlank() ? "All" : academicYear));
            meta1.createCell(1).setCellValue("Semester: " + (semester == null ? "All" : semester));
            meta1.createCell(2).setCellValue("Overall Average: " + overallAvg);

            createHeaderRow(deptSheet, 2, headerStyle, "Department", "Responses", "Average Rating");
            int rowIdx = 3;
            for (RatingStatDTO d : deptStats) {
                Row r = deptSheet.createRow(rowIdx++);
                r.createCell(0).setCellValue(d.getLabel());
                r.createCell(1).setCellValue(d.getResponseCount());
                r.createCell(2).setCellValue(d.getAverageRating());
            }
            autoSizeColumns(deptSheet, 3);

            Sheet topSheet = workbook.createSheet("Top Teachers");
            createHeaderRow(topSheet, 0, headerStyle, "Teacher", "Department", "Responses", "Average Rating");
            rowIdx = 1;
            for (RatingStatDTO t : topTeachers) {
                Row r = topSheet.createRow(rowIdx++);
                r.createCell(0).setCellValue(t.getLabel());
                r.createCell(1).setCellValue(t.getSubLabel() != null ? t.getSubLabel() : "");
                r.createCell(2).setCellValue(t.getResponseCount());
                r.createCell(3).setCellValue(t.getAverageRating());
            }
            autoSizeColumns(topSheet, 4);

            Sheet lowSheet = workbook.createSheet("Needs Attention");
            createHeaderRow(lowSheet, 0, headerStyle, "Teacher", "Department", "Responses", "Average Rating");
            rowIdx = 1;
            for (RatingStatDTO t : lowestTeachers) {
                Row r = lowSheet.createRow(rowIdx++);
                r.createCell(0).setCellValue(t.getLabel());
                r.createCell(1).setCellValue(t.getSubLabel() != null ? t.getSubLabel() : "");
                r.createCell(2).setCellValue(t.getResponseCount());
                r.createCell(3).setCellValue(t.getAverageRating());
            }
            autoSizeColumns(lowSheet, 4);

            addDetailedResponsesSheet(workbook, headerStyle, detailedResponses, true);

            workbook.write(out);
            return out.toByteArray();
        }
    }

    @Override
    public byte[] exportHodReportCsv(String departmentName,
                                     List<RatingStatDTO> teacherStats,
                                     List<RatingStatDTO> subjectStats,
                                     List<RatingStatDTO> questionStats,
                                     List<RatingStatDTO> studentStats) {
        StringBuilder sb = new StringBuilder();
        sb.append("DEPARTMENT FEEDBACK ANALYTICS REPORT\n");
        sb.append("Department,").append(escapeCsv(departmentName)).append("\n\n");

        sb.append("TEACHER RATINGS\n");
        sb.append("Teacher,Responses,Average Rating\n");
        for (RatingStatDTO t : teacherStats) {
            sb.append(escapeCsv(t.getLabel())).append(",")
                    .append(t.getResponseCount()).append(",")
                    .append(t.getAverageRating()).append("\n");
        }

        sb.append("\nSUBJECT RATINGS\n");
        sb.append("Subject,Class,Responses,Average Rating\n");
        for (RatingStatDTO s : subjectStats) {
            sb.append(escapeCsv(s.getLabel())).append(",")
                    .append(escapeCsv(s.getSubLabel())).append(",")
                    .append(s.getResponseCount()).append(",")
                    .append(s.getAverageRating()).append("\n");
        }

        sb.append("\nQUESTION-WISE RATINGS\n");
        sb.append("Question,Total Answers,Average Rating\n");
        for (RatingStatDTO q : questionStats) {
            sb.append(escapeCsv(q.getLabel())).append(",")
                    .append(q.getResponseCount()).append(",")
                    .append(q.getAverageRating()).append("\n");
        }

        sb.append("\nSTUDENT PARTICIPATION\n");
        sb.append("Roll No,Student Name,Forms Submitted,Average Given\n");
        for (RatingStatDTO st : studentStats) {
            sb.append(escapeCsv(st.getSubLabel())).append(",")
                    .append(escapeCsv(st.getLabel())).append(",")
                    .append(st.getResponseCount()).append(",")
                    .append(st.getAverageRating()).append("\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public byte[] exportHodReportExcel(String departmentName,
                                       List<RatingStatDTO> teacherStats,
                                       List<RatingStatDTO> subjectStats,
                                       List<RatingStatDTO> questionStats,
                                       List<RatingStatDTO> studentStats,
                                       List<FeedbackResponse> detailedResponses) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            CellStyle headerStyle = createHeaderStyle(workbook);

            Sheet tSheet = workbook.createSheet("Teachers");
            createHeaderRow(tSheet, 0, headerStyle, "Teacher Name", "Responses", "Average Rating");
            int rIdx = 1;
            for (RatingStatDTO t : teacherStats) {
                Row r = tSheet.createRow(rIdx++);
                r.createCell(0).setCellValue(t.getLabel());
                r.createCell(1).setCellValue(t.getResponseCount());
                r.createCell(2).setCellValue(t.getAverageRating());
            }
            autoSizeColumns(tSheet, 3);

            Sheet sSheet = workbook.createSheet("Subjects");
            createHeaderRow(sSheet, 0, headerStyle, "Subject", "Code / Class", "Responses", "Average Rating");
            rIdx = 1;
            for (RatingStatDTO s : subjectStats) {
                Row r = sSheet.createRow(rIdx++);
                r.createCell(0).setCellValue(s.getLabel());
                r.createCell(1).setCellValue(s.getSubLabel() != null ? s.getSubLabel() : "");
                r.createCell(2).setCellValue(s.getResponseCount());
                r.createCell(3).setCellValue(s.getAverageRating());
            }
            autoSizeColumns(sSheet, 4);

            Sheet qSheet = workbook.createSheet("Questions");
            createHeaderRow(qSheet, 0, headerStyle, "Question", "Total Answers", "Average Rating");
            rIdx = 1;
            for (RatingStatDTO q : questionStats) {
                Row r = qSheet.createRow(rIdx++);
                r.createCell(0).setCellValue(q.getLabel());
                r.createCell(1).setCellValue(q.getResponseCount());
                r.createCell(2).setCellValue(q.getAverageRating());
            }
            autoSizeColumns(qSheet, 3);

            Sheet stSheet = workbook.createSheet("Students");
            createHeaderRow(stSheet, 0, headerStyle, "Roll No", "Student Name", "Forms Submitted", "Average Given");
            rIdx = 1;
            for (RatingStatDTO st : studentStats) {
                Row r = stSheet.createRow(rIdx++);
                r.createCell(0).setCellValue(st.getSubLabel() != null ? st.getSubLabel() : "");
                r.createCell(1).setCellValue(st.getLabel());
                r.createCell(2).setCellValue(st.getResponseCount());
                r.createCell(3).setCellValue(st.getAverageRating());
            }
            autoSizeColumns(stSheet, 4);

            addDetailedResponsesSheet(workbook, headerStyle, detailedResponses, false);

            workbook.write(out);
            return out.toByteArray();
        }
    }

    private void addDetailedResponsesSheet(Workbook workbook, CellStyle headerStyle,
                                           List<FeedbackResponse> responses, boolean includeDepartment) {
        Sheet sheet = workbook.createSheet("Detailed Responses");
        Row header = sheet.createRow(0);
        int col = 0;

        String[] headers = includeDepartment
                ? new String[]{"Department", "Academic Year", "Sem / Sec", "Roll No", "Student Name",
                "Form Title", "Subject", "Teacher", "Question Breakdown", "Avg Rating", "Comments"}
                : new String[]{"Academic Year", "Sem / Sec", "Roll No", "Student Name",
                "Form Title", "Subject", "Teacher", "Question Breakdown", "Avg Rating", "Comments"};

        for (String h : headers) {
            Cell cell = header.createCell(col++);
            cell.setCellValue(h);
            cell.setCellStyle(headerStyle);
        }

        CellStyle wrapStyle = workbook.createCellStyle();
        wrapStyle.setWrapText(true);
        wrapStyle.setVerticalAlignment(VerticalAlignment.TOP);

        int rowIdx = 1;
        if (responses != null) {
            for (FeedbackResponse r : responses) {
                Row row = sheet.createRow(rowIdx++);
                int cIdx = 0;

                FeedbackForm form = r.getForm();
                SubjectAllocation sa = (form != null) ? form.getAllocation() : null;
                Subject sub = (sa != null) ? sa.getSubject() : null;
                Student st = r.getStudent();

                if (includeDepartment) {
                    String deptName = (sub != null && sub.getDepartment() != null)
                            ? sub.getDepartment().getName() : "";
                    row.createCell(cIdx++).setCellValue(deptName);
                }

                row.createCell(cIdx++).setCellValue(sa != null && sa.getAcademicYear() != null ? sa.getAcademicYear() : "");
                row.createCell(cIdx++).setCellValue(sa != null
                        ? "Sem " + sa.getSemester() + " - " + (sa.getSection() != null ? sa.getSection() : "")
                        : "");
                row.createCell(cIdx++).setCellValue(st != null && st.getRollNo() != null ? st.getRollNo() : "");
                row.createCell(cIdx++).setCellValue(st != null && st.getUser() != null && st.getUser().getFullName() != null
                        ? st.getUser().getFullName() : "");
                row.createCell(cIdx++).setCellValue(form != null && form.getTitle() != null ? form.getTitle() : "");
                row.createCell(cIdx++).setCellValue(sub != null
                        ? (sub.getCode() != null ? sub.getCode() + " - " : "") + (sub.getName() != null ? sub.getName() : "")
                        : "");
                row.createCell(cIdx++).setCellValue(sa != null && sa.getTeacher() != null && sa.getTeacher().getName() != null
                        ? sa.getTeacher().getName() : "");

                StringBuilder qBreakdown = new StringBuilder();
                double sum = 0;
                int count = 0;
                int qIndex = 1;
                if (r.getAnswers() != null) {
                    for (FeedbackAnswer ans : r.getAnswers()) {
                        if (qBreakdown.length() > 0) {
                            qBreakdown.append(" | ");
                        }
                        String qLabel = (ans.getQuestion() != null && ans.getQuestion().getQuestionText() != null)
                                ? "Q" + qIndex + " (" + ans.getQuestion().getQuestionText() + ")"
                                : "Q" + qIndex;
                        Integer rating = ans.getRating();
                        qBreakdown.append(qLabel).append(": ").append(rating != null ? rating : 0).append("/5");
                        if (rating != null) {
                            sum += rating;
                            count++;
                        }
                        qIndex++;
                    }
                }

                Cell qCell = row.createCell(cIdx++);
                qCell.setCellValue(qBreakdown.toString());
                qCell.setCellStyle(wrapStyle);

                double avg = count > 0 ? Math.round((sum / count) * 100.0) / 100.0 : 0.0;
                row.createCell(cIdx++).setCellValue(avg);
                row.createCell(cIdx++).setCellValue(r.getComment() != null ? r.getComment() : "");
            }
        }

        autoSizeColumns(sheet, headers.length);
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private void createHeaderRow(Sheet sheet, int rowIndex, CellStyle style, String... headers) {
        Row row = sheet.createRow(rowIndex);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(style);
        }
    }

    private void autoSizeColumns(Sheet sheet, int count) {
        for (int i = 0; i < count; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}