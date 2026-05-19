package za.co.securestatementapi.controller;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import za.co.securestatementapi.dto.StatementResponse;
import za.co.securestatementapi.entity.Statement;
import za.co.securestatementapi.repository.StatementRepository;
import za.co.securestatementapi.service.MinioService;
import za.co.securestatementapi.service.SecureStatementService;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("api/statements")
@AllArgsConstructor
public class SecureStatementController {

    @Autowired
    private final SecureStatementService statementService;
    @Autowired
    StatementRepository repository;
    @Autowired
    MinioService minioService;

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file, Authentication authentication) throws Exception {


        String userId = (String) authentication.getPrincipal();

        return ResponseEntity.ok(statementService.uploadStatement(userId, file));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StatementResponse> getStatement(@PathVariable UUID id,Authentication authentication) throws Exception {
        String userId = (String) authentication.getPrincipal();

        return statementService.getStatementFile(id,userId);
    }

}
