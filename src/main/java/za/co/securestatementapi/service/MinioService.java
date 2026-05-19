package za.co.securestatementapi.service;

import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class MinioService {

    @Value("${minio.bucket}")
    private String bucketName;

    @Value("${app.signed-url-expiry-minutes}")
    private int expiryMinutes;

    @Autowired
    MinioClient minioClient;


    /**
     * Upload statement file to bucket
     * @param name - object name to be stored to bucket
     * @param file - PDF statement file to upload
     * @return signedUrl to the stored document/ object in the bucket
     * **/
    public String uploadStatementFile(String name, MultipartFile file)  {

        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(name)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType("application/pdf")
                            .build()

            );

            return buildSecureSignedUrl(name);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public String buildSecureSignedUrl(String objectName) throws Exception {
        if (objectName != null && !objectName.isEmpty()) {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(objectName)
                            .expiry(5, TimeUnit.MINUTES)
                            .build()
            );
        }
        throw new RuntimeException("Invalid/ missing object name");
    }

}
