package kr.hs.dgsw.awss3springbootec2;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetUrlRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.InputStream;
import java.time.Instant;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ImageBoardController {
    private final ImageBoardRepository imageBoardRepository;
    private final S3Client s3Client;


    @Value("${spring.cloud.aws.s3.bucket}")
    private String bucketName;

    @GetMapping("boards_imgs")
    public ResponseEntity<List<ImageBoard>> getBoards() {
        List<ImageBoard> all = imageBoardRepository.findAll();

        return ResponseEntity.ok().body(all);
    }
    @PostMapping("boards_imgs")
    public ResponseEntity<ImageBoard> createBoard(
            @RequestPart("title") String title,
            @RequestPart("content") String content,
            @RequestPart("image") MultipartFile imageFile
    ) {
        String originalFilename = imageFile.getOriginalFilename();
        String substring = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = Instant.now().getEpochSecond() + substring;
        String imgUrl = "";
        try {
            InputStream inputStream = imageFile.getInputStream();

            s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucketName)
                            .key(fileName)
                            .contentType(imageFile.getContentType())
                            .build(),
                    RequestBody.fromInputStream(inputStream, imageFile.getSize())
            );

            imgUrl = s3Client.utilities().getUrl(
                    GetUrlRequest.builder().bucket(bucketName).key(fileName).build()
            ).toString();

        }
        catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("failed to create image");
        }

        ImageBoard imageBoard = new ImageBoard(title, content, imgUrl);
        imageBoardRepository.save(imageBoard);
        return ResponseEntity.ok().body(imageBoard);

    }

}
