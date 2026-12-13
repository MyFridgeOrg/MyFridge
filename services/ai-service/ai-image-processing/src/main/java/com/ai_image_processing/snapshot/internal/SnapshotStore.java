package com.ai_image_processing.snapshot.internal;

import io.awspring.cloud.s3.S3Template;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;

@Component
public class SnapshotStore {

    private final S3Template s3Template;
    private final String bucket;

    public SnapshotStore(S3Template s3Template,
                         @Value("${myfridge.storage.bucket}") String bucket) {
        this.s3Template = s3Template;
        this.bucket = bucket;
    }

    public byte[] load(String storageKey) {
        try {
            return s3Template.download(bucket, storageKey).getContentAsByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load snapshot " + storageKey, e);
        }
    }
}
