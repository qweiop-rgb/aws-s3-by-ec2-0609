package kr.hs.dgsw.awss3springbootec2;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.InstanceProfileCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;

@Configuration
public class S3Config {

    @Value("${spring.cloud.aws.region.static}")
    private String region;

    @Value("${spring.aws.credentials.acccess-key")
    private String accessKey;

    @Value("${spring.aws.credentials.secret-key}")
    private String secretKey;

    @Profile("local")
    @Bean
    public S3Client s3Client() {
        if( accessKey.isEmpty() || secretKey.isEmpty() ) {
            throw new IllegalArgumentException("Access Key and Secret Key cannot be empty");
        }

        return S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(
                        StaticCredentialsProvider.create(
                                AwsBasicCredentials.create(accessKey, secretKey))
                )
                .build();
    }


    @Profile({"dev", "prod"})
    @Bean
    public S3Client s3ClientDev() {
        return S3Client.builder().region(Region.of(region))
                .credentialsProvider(InstanceProfileCredentialsProvider.create())  .build();
    }


}
