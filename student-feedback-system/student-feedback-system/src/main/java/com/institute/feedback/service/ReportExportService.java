package com.institute.feedback.service;

import com.institute.feedback.dto.RatingStatDTO;
import com.institute.feedback.entity.FeedbackResponse;

import java.io.IOException;
import java.util.List;

public interface ReportExportService {
    byte[] exportPrincipalReportCsv(String academicYear, Integer semester,
                                    Double overallAvg,
                                    List<RatingStatDTO> deptStats,
                                    List<RatingStatDTO> topTeachers,
                                    List<RatingStatDTO> lowestTeachers);

    byte[] exportPrincipalReportExcel(String academicYear, Integer semester,
                                      Double overallAvg,
                                      List<RatingStatDTO> deptStats,
                                      List<RatingStatDTO> topTeachers,
                                      List<RatingStatDTO> lowestTeachers ,
                                      List<FeedbackResponse> detailedResponses) throws IOException;

    byte[] exportHodReportCsv(String departmentName,
                              List<RatingStatDTO> teacherStats,
                              List<RatingStatDTO> subjectStats,
                              List<RatingStatDTO> questionStats,
                              List<RatingStatDTO> studentStats);

    byte[] exportHodReportExcel(String departmentName,
                                List<RatingStatDTO> teacherStats,
                                List<RatingStatDTO> subjectStats,
                                List<RatingStatDTO> questionStats,
                                List<RatingStatDTO> studentStats ,
                                List<FeedbackResponse> detailedResponses) throws IOException;
}