
package com.examguard.paper.service;

import com.examguard.paper.entity.PaperStatus;
import com.examguard.paper.entity.QuestionPaper;
import com.examguard.paper.repository.QuestionPaperRepository;
import com.examguard.security.encryption.EncryptionService;
import com.examguard.security.integrity.IntegrityService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.util.List;

@Service
@Transactional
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
    // CREATE QUESTION PAPER
    // ==========================================

    public QuestionPaper createPaper(
            QuestionPaper questionPaper) {

        try {

            String originalContent =
                    questionPaper.getEncryptedContent();

            if (originalContent == null
                    || originalContent.isBlank()) {

                throw new IllegalArgumentException(
                        "Question paper content is required"
                );
            }

            // Generate SHA-256 hash before encryption.
            String contentHash =
                    integrityService.generateHash(
                            originalContent
                    );

            // Encrypt original paper content.
            String encryptedContent =
                    encryptionService.encrypt(
                            originalContent,
                            encryptionKey
                    );

            questionPaper.setContentHash(contentHash);

            questionPaper.setEncryptedContent(
                    encryptedContent
            );

            // Never trust status supplied by frontend.
            questionPaper.setStatus(PaperStatus.DRAFT);

            return questionPaperRepository.save(
                    questionPaper
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to create secure question paper",
                    e
            );
        }
    }

    // ==========================================
    // GET ALL QUESTION PAPERS
    // ==========================================

    @Transactional(readOnly = true)
    public List<QuestionPaper> getAllPapers() {

        return questionPaperRepository.findAll();
    }

    // ==========================================
    // GET QUESTION PAPER BY ID
    // ==========================================

    @Transactional(readOnly = true)
    public QuestionPaper getPaperById(Long id) {

        return questionPaperRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Question paper not found: " + id
                        ));
    }

    // ==========================================
    // UPDATE QUESTION PAPER
    // ONLY DRAFT PAPERS CAN BE UPDATED
    // ==========================================

    public QuestionPaper updatePaper(
            Long id,
            QuestionPaper updatedPaper) {

        try {

            QuestionPaper existingPaper =
                    getPaperById(id);

            if (existingPaper.getStatus()
                    != PaperStatus.DRAFT) {

                throw new IllegalStateException(
                        "Only DRAFT papers can be updated"
                );
            }

            if (updatedPaper.getTitle() == null
                    || updatedPaper.getTitle().isBlank()
                    || updatedPaper.getSubject() == null
                    || updatedPaper.getSubject().isBlank()
                    || updatedPaper.getExamName() == null
                    || updatedPaper.getExamName().isBlank()) {

                throw new IllegalArgumentException(
                        "Title, subject and exam name are required"
                );
            }

            existingPaper.setTitle(
                    updatedPaper.getTitle()
            );

            existingPaper.setSubject(
                    updatedPaper.getSubject()
            );

            existingPaper.setExamName(
                    updatedPaper.getExamName()
            );

            // Update content only when new content is supplied.
            if (updatedPaper.getEncryptedContent() != null
                    && !updatedPaper.getEncryptedContent().isBlank()) {

                String originalContent =
                        updatedPaper.getEncryptedContent();

                String contentHash =
                        integrityService.generateHash(
                                originalContent
                        );

                String encryptedContent =
                        encryptionService.encrypt(
                                originalContent,
                                encryptionKey
                        );

                existingPaper.setContentHash(
                        contentHash
                );

                existingPaper.setEncryptedContent(
                        encryptedContent
                );
            }

            return questionPaperRepository.save(
                    existingPaper
            );

        } catch (IllegalStateException
                 | IllegalArgumentException e) {

            throw e;

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to update question paper",
                    e
            );
        }
    }

    // ==========================================
    // SUBMIT FOR APPROVAL
    // ==========================================

    public QuestionPaper submitForApproval(Long id) {

        QuestionPaper paper = getPaperById(id);

        if (paper.getStatus() != PaperStatus.DRAFT) {

            throw new IllegalStateException(
                    "Only DRAFT papers can be submitted"
            );
        }

        paper.setStatus(PaperStatus.PENDING_APPROVAL);

        return questionPaperRepository.save(paper);
    }

    // ==========================================
    // APPROVE QUESTION PAPER
    // ==========================================

    public QuestionPaper approvePaper(Long id) {

        QuestionPaper paper = getPaperById(id);

        if (paper.getStatus()
                != PaperStatus.PENDING_APPROVAL) {

            throw new IllegalStateException(
                    "Only PENDING_APPROVAL papers can be approved"
            );
        }

        paper.setStatus(PaperStatus.APPROVED);

        return questionPaperRepository.save(paper);
    }

    // ==========================================
    // RELEASE QUESTION PAPER
    // ==========================================

    public QuestionPaper releasePaper(Long id) {

        QuestionPaper paper = getPaperById(id);

        if (paper.getStatus() != PaperStatus.APPROVED) {

            throw new IllegalStateException(
                    "Only APPROVED papers can be released"
            );
        }

        paper.setStatus(PaperStatus.RELEASED);

        return questionPaperRepository.save(paper);
    }

    // ==========================================
    // DECRYPT QUESTION PAPER CONTENT
    // ==========================================

    @Transactional(readOnly = true)
    public String decryptPaperContent(Long id) {

        try {

            QuestionPaper paper = getPaperById(id);

            if (paper.getEncryptedContent() == null
                    || paper.getEncryptedContent().isBlank()) {

                throw new IllegalStateException(
                        "Question paper content is unavailable"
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
    // VERIFY QUESTION PAPER INTEGRITY
    // ==========================================

    @Transactional(readOnly = true)
    public boolean verifyPaperIntegrity(Long id) {

        QuestionPaper paper = getPaperById(id);

        if (paper.getContentHash() == null
                || paper.getContentHash().isBlank()) {

            return false;
        }

        String decryptedContent =
                decryptPaperContent(id);

        return integrityService.verifyHash(
                decryptedContent,
                paper.getContentHash()
        );
    }
}
