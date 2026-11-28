package com.examguard.paper.service;

import com.examguard.paper.entity.PaperStatus;
import com.examguard.paper.entity.QuestionPaper;
import com.examguard.paper.repository.QuestionPaperRepository;
import com.examguard.security.encryption.EncryptionService;
import com.examguard.security.integrity.IntegrityService;

import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.List;

@Service
public class QuestionPaperService {

    private final QuestionPaperRepository questionPaperRepository;
    private final EncryptionService encryptionService;
    private final IntegrityService integrityService;
    private final SecretKey encryptionKey;

    public QuestionPaperService(
            QuestionPaperRepository questionPaperRepository,
            EncryptionService encryptionService,
            IntegrityService integrityService,
            SecretKey encryptionKey) {

        this.questionPaperRepository = questionPaperRepository;
        this.encryptionService = encryptionService;
        this.integrityService = integrityService;
        this.encryptionKey = encryptionKey;
    }

    // ==========================================
    // CREATE PAPER
    // ==========================================

    public QuestionPaper createPaper(
            QuestionPaper questionPaper) {

        try {

            String originalContent =
                    questionPaper.getEncryptedContent();

            if (originalContent == null
                    || originalContent.isBlank()) {

                throw new RuntimeException(
                        "Question paper content is required"
                );
            }

            // Generate hash from ORIGINAL content
            String contentHash =
                    integrityService.generateHash(
                            originalContent
                    );

            questionPaper.setContentHash(
                    contentHash
            );

            // Encrypt ORIGINAL content
            String encryptedContent =
                    encryptionService.encrypt(
                            originalContent,
                            encryptionKey
                    );

            questionPaper.setEncryptedContent(
                    encryptedContent
            );

            return questionPaperRepository.save(
                    questionPaper
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to protect question paper",
                    e
            );
        }
    }

    // ==========================================
    // GET ALL PAPERS
    // ==========================================

    public List<QuestionPaper> getAllPapers() {

        return questionPaperRepository.findAll();
    }

    // ==========================================
    // GET PAPER BY ID
    // ==========================================

    public QuestionPaper getPaperById(Long id) {

        return questionPaperRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Question paper not found"
                        ));
    }

    // ==========================================
    // UPDATE PAPER
    // ==========================================

    public QuestionPaper updatePaper(
            Long id,
            QuestionPaper updatedPaper) {

        try {

            QuestionPaper existingPaper =
                    questionPaperRepository.findById(id)
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Question paper not found"
                                    ));

            existingPaper.setTitle(
                    updatedPaper.getTitle()
            );

            existingPaper.setSubject(
                    updatedPaper.getSubject()
            );

            existingPaper.setExamName(
                    updatedPaper.getExamName()
            );

            if (updatedPaper.getEncryptedContent() != null
                    && !updatedPaper
                    .getEncryptedContent()
                    .isBlank()) {

                String originalContent =
                        updatedPaper
                                .getEncryptedContent();

                String contentHash =
                        integrityService.generateHash(
                                originalContent
                        );

                existingPaper.setContentHash(
                        contentHash
                );

                String encryptedContent =
                        encryptionService.encrypt(
                                originalContent,
                                encryptionKey
                        );

                existingPaper.setEncryptedContent(
                        encryptedContent
                );
            }

            return questionPaperRepository.save(
                    existingPaper
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to protect updated question paper",
                    e
            );
        }
    }

    // ==========================================
    // SUBMIT PAPER
    // ==========================================

    public QuestionPaper submitForApproval(
            Long id) {

        QuestionPaper paper =
                questionPaperRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Question paper not found"
                                ));

        if (paper.getStatus()
                != PaperStatus.DRAFT) {

            throw new RuntimeException(
                    "Only DRAFT papers can be submitted for approval"
            );
        }

        paper.setStatus(
                PaperStatus.PENDING_APPROVAL
        );

        return questionPaperRepository.save(
                paper
        );
    }

    // ==========================================
    // APPROVE PAPER
    // ==========================================

    public QuestionPaper approvePaper(
            Long id) {

        QuestionPaper paper =
                questionPaperRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Question paper not found"
                                ));

        if (paper.getStatus()
                != PaperStatus.PENDING_APPROVAL) {

            throw new RuntimeException(
                    "Only PENDING_APPROVAL papers can be approved"
            );
        }

        paper.setStatus(
                PaperStatus.APPROVED
        );

        return questionPaperRepository.save(
                paper
        );
    }

    // ==========================================
    // RELEASE PAPER
    // ==========================================

    public QuestionPaper releasePaper(
            Long id) {

        QuestionPaper paper =
                questionPaperRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Question paper not found"
                                ));

        if (paper.getStatus()
                != PaperStatus.APPROVED) {

            throw new RuntimeException(
                    "Only APPROVED papers can be released"
            );
        }

        paper.setStatus(
                PaperStatus.RELEASED
        );

        return questionPaperRepository.save(
                paper
        );
    }

    // ==========================================
    // DECRYPT PAPER CONTENT
    // ==========================================

    public String decryptPaperContent(
            Long id) {

        try {

            QuestionPaper paper =
                    questionPaperRepository.findById(id)
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Question paper not found"
                                    ));

            if (paper.getEncryptedContent() == null
                    || paper.getEncryptedContent()
                    .isBlank()) {

                throw new RuntimeException(
                        "Question paper has no encrypted content"
                );
            }

            return encryptionService.decrypt(
                    paper.getEncryptedContent(),
                    encryptionKey
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to decrypt question paper",
                    e
            );
        }
    }

    // ==========================================
    // VERIFY PAPER INTEGRITY
    // ==========================================

    public boolean verifyPaperIntegrity(
            Long id) {

        QuestionPaper paper =
                questionPaperRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Question paper not found"
                                ));

        String decryptedContent =
                decryptPaperContent(id);

        String storedHash =
                paper.getContentHash();

        if (storedHash == null
                || storedHash.isBlank()) {

            return false;
        }

        return integrityService.verifyHash(
                decryptedContent,
                storedHash
        );
    }
}