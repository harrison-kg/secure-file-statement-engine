package za.co.securestatementapi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import za.co.securestatementapi.dto.StatementResponse;
import za.co.securestatementapi.dto.UploadStatementResponse;
import za.co.securestatementapi.entity.Statement;
import za.co.securestatementapi.repository.StatementRepository;

import java.io.FileNotFoundException;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SecureStatementService {
    @Autowired
    private final MinioService minioService;
    @Autowired
    StatementRepository repository;
    @Autowired
    AuditService auditService;

    public UploadStatementResponse uploadStatement(String userId, MultipartFile file) throws Exception {
        final UUID transactionID= UUID.randomUUID();

        log.info("{} -- incoming upload request for user : {}",transactionID,userId);
        validate(file,transactionID);

        log.info("{} -- generating object name from file [{}]", transactionID,file.getOriginalFilename());
        String objectName = generateS3ObjectName(userId, Objects.requireNonNull(file.getOriginalFilename()),transactionID);

        Statement savedStatement;
        log.info("{} -- uploading object name {} to statement bucket",transactionID,objectName);
        String signedUrl = minioService.uploadStatementFile(objectName, file);

        if (signedUrl != null && !signedUrl.isEmpty()) {
            log.info("{} -- uploading object name {} to statement bucket completed successfully",transactionID,objectName);

            log.info("{} -- storing metadata to statement table for file {}",transactionID,file.getOriginalFilename());
            savedStatement = storeStatementMetadataToDatabase(userId, file, objectName);

            log.info("{} -- statement metadata stored successfully",transactionID);
        } else {
            return UploadStatementResponse.builder()
                    .message("UPLOAD_FAILED")
                    .build();
        }

        auditService.log(userId, "UPLOAD", savedStatement.getId());
        return UploadStatementResponse.builder()
                .message("UPLOADED_SUCCESSFULLY")
                .id(savedStatement.getId().toString())
                .build();
    }

    private @NonNull Statement storeStatementMetadataToDatabase(String userId, MultipartFile file, String objectName) {
        Statement statement = Statement.builder()
                .userId(userId)
                .fileName(file.getOriginalFilename())
                .objectName(objectName)
                .contentType(file.getContentType())
                .size(file.getSize())
                .uploadedAt(LocalDateTime.now())
                .build();
         return repository.save(statement);
    }

    private void validate(MultipartFile file,UUID transactionId) {
        log.info("{} -- validating file {}",file.getOriginalFilename(),transactionId);
        if (file.isEmpty()) {
            log.error("{} -- validation failed due to : Empty File",transactionId);
            throw new RuntimeException("File is empty");
        }

        if (!"application/pdf".equalsIgnoreCase(file.getContentType())) {
            log.error("{} -- validation failed due to : Incorrect File format",transactionId);
            throw new RuntimeException("Only PDF allowed");
        }

        if (!file.getOriginalFilename().endsWith(".pdf")) {
            throw new RuntimeException("Invalid file");
        }

        log.info("{} -- file [{}] validated successfully",transactionId,file.getOriginalFilename());
    }

    private String generateS3ObjectName(String customerId, String fileName,UUID transactionId) {

        String objectName= String.format(
                "%s/%s.pdf",
                customerId,
                transactionId
        );

        log.info("{} -- generated object name for file [{}] --> [{}]",transactionId,fileName,objectName);
        return objectName;
    }

    @NonNull
    public ResponseEntity<StatementResponse> getStatementFile(UUID id, String userId) throws Exception {
        log.info("incoming get statement request for id  {} ",id);

        Optional<Statement> statement = repository.findById(id);

        if(statement.isEmpty()) {
            log.error("{} -- no file found",id);
            throw new FileNotFoundException();
        }

        if (!statement.isEmpty() && !statement.get().getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        String signedUrl = minioService.buildSecureSignedUrl(statement.get().getObjectName());

        auditService.log(userId, "Download", statement.get().getId());

        return ResponseEntity.ok(new StatementResponse(statement.get().getFileName(), signedUrl));
    }
}