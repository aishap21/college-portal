package com.portal.college_portal.controller;

import com.portal.college_portal.entity.FeePayment;
import com.portal.college_portal.entity.FeeStructure;
import com.portal.college_portal.entity.Student;
import com.portal.college_portal.exception.ResourceNotFoundException;
import com.portal.college_portal.repository.FeePaymentRepository;
import com.portal.college_portal.repository.FeeStructureRepository;
import com.portal.college_portal.repository.StudentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/fees")
@Tag(name = "Fees", description = "Admin sets fee structure. Students view and pay fees.")
@SecurityRequirement(name = "bearerAuth")
public class FeeController {

    @Autowired private FeeStructureRepository feeStructureRepo;
    @Autowired private FeePaymentRepository feePaymentRepo;
    @Autowired private StudentRepository studentRepo;

    @Operation(
        summary = "Create fee structure for a branch and semester (Admin only)",
        description = "Sets tuition, hostel, library and lab fees. Total is auto-calculated. " +
                      "Body: { branch, semester, tuitionFee, hostelFee, libraryFee, labFee, dueDate: YYYY-MM-DD }"
    )
    @PostMapping("/structure")
    public ResponseEntity<?> createFeeStructure(@RequestBody FeeStructure feeStructure) {
        BigDecimal total = feeStructure.getTuitionFee()
                .add(feeStructure.getHostelFee())
                .add(feeStructure.getLibraryFee())
                .add(feeStructure.getLabFee());
        feeStructure.setTotalFee(total);
        feeStructureRepo.save(feeStructure);
        return ResponseEntity.ok(feeStructure);
    }

    @Operation(
        summary = "View fee structure by branch and semester",
        description = "Example: GET /api/fees/structure/CSE/3 — shows fee breakdown for CSE semester 3."
    )
    @GetMapping("/structure/{branch}/{semester}")
    public ResponseEntity<?> getFeeStructure(@PathVariable String branch,
                                              @PathVariable Integer semester) {
        FeeStructure fs = feeStructureRepo.findByBranchAndSemester(branch, semester)
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found for " + branch + " sem " + semester));
        return ResponseEntity.ok(fs);
    }

    @Operation(
        summary = "Pay fee (Student only)",
        description = "Student pays their semester fee. A unique receipt number is auto-generated. " +
                      "Body: { feeStructureId, amountPaid, transactionId }"
    )
    @PostMapping("/pay")
    public ResponseEntity<?> payFee(@RequestBody Map<String, Object> body,
                                    Authentication auth) {
        String email = auth.getName();
        Student student = studentRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Long fsId = Long.valueOf(body.get("feeStructureId").toString());
        FeeStructure fs = feeStructureRepo.findById(fsId)
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found"));

        FeePayment payment = new FeePayment();
        payment.setStudent(student);
        payment.setFeeStructure(fs);
        payment.setAmountPaid(new BigDecimal(body.get("amountPaid").toString()));
        payment.setPaymentDate(LocalDateTime.now());
        payment.setTransactionId(body.get("transactionId").toString());
        payment.setPaymentStatus("COMPLETED");
        payment.setReceiptNumber("RCPT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        feePaymentRepo.save(payment);

        return ResponseEntity.ok(Map.of(
                "message", "Payment successful",
                "receiptNumber", payment.getReceiptNumber(),
                "amountPaid", payment.getAmountPaid()
        ));
    }

    @Operation(
        summary = "View my payment history (Student only)",
        description = "Returns all fee payments made by the logged-in student including receipt numbers."
    )
    @GetMapping("/my-payments")
    public ResponseEntity<?> myPayments(Authentication auth) {
        String email = auth.getName();
        Student student = studentRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        List<FeePayment> payments = feePaymentRepo.findByStudentId(student.getId());
        return ResponseEntity.ok(payments);
    }
}
