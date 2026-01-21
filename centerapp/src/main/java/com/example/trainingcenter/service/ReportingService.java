package com.example.trainingcenter.service;

import com.example.trainingcenter.entity.Enrollment;
import com.example.trainingcenter.entity.Student;
import com.example.trainingcenter.repository.EnrollmentRepository;
import com.example.trainingcenter.repository.StudentRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportingService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final StatsService statsService;

    public byte[] generateStudentReport(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        Double gpa = statsService.calculateStudentGPA(studentId);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);

            document.open();

            // Font configurations
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            // Title
            Paragraph title = new Paragraph("Rapport de Notes - CenterApp", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Student Info
            document.add(new Paragraph(
                    "Étudiant: " + student.getUser().getFirstName() + " " + student.getUser().getLastName(),
                    headerFont));
            document.add(new Paragraph("Matricule: " + student.getMatricule(), normalFont));
            document.add(new Paragraph("Groupe: " + (student.getGroup() != null ? student.getGroup().getName() : "N/A"),
                    normalFont));
            document.add(new Paragraph(" ")); // Spacer

            // Grades Table
            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);

            // Set Column Widths
            table.setWidths(new float[] { 3f, 1f, 2f });

            // Table Headers
            table.addCell(new PdfPCell(new Phrase("Module", headerFont)));
            table.addCell(new PdfPCell(new Phrase("Note", headerFont)));
            table.addCell(new PdfPCell(new Phrase("Remarque", headerFont)));

            // Table Body
            for (Enrollment enrollment : enrollments) {
                table.addCell(new Phrase(enrollment.getCourse().getTitle(), normalFont));
                String gradeVal = (enrollment.getGrade() != null && enrollment.getGrade().getGradeValue() != null)
                        ? String.format("%.2f", enrollment.getGrade().getGradeValue())
                        : "N/A";
                table.addCell(new Phrase(gradeVal, normalFont));
                table.addCell(new Phrase(enrollment.getGrade() != null ? enrollment.getGrade().getRemark() : "-",
                        normalFont));
            }

            document.add(table);

            // GPA
            Paragraph footer = new Paragraph("Moyenne Générale: " + String.format("%.2f", gpa), headerFont);
            footer.setAlignment(Element.ALIGN_RIGHT);
            document.add(footer);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF report", e);
        }
    }
}
