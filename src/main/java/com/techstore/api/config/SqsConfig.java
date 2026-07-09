package com.techstore.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;

@Configuration
public class SqsConfig {

    @Bean
    public SqsAsyncClient sqsAsyncClient(@Value("${aws.region}") String awsRegion) {
        return SqsAsyncClient.builder()
                .region(Region.of(awsRegion))
                .build();
    }
}
