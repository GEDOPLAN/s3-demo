package de.gedoplan.showcase.service;

import de.gedoplan.showcase.model.Info;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.util.List;
import java.util.Map;

@ApplicationScoped
public class FotoService {
  @Inject
  S3Client s3Client;

  @Inject
  @ConfigProperty(name = "bucket.name")
  String bucketName;

  public List<Info> list() {
    var request = ListObjectsRequest.builder()
        .bucket(bucketName)
        .build();
    return s3Client.listObjects(request)
        .contents()
        .stream()
        .map(this::createInfo)
        .toList();
  }

  private Info createInfo(S3Object object) {
    var info = new Info();
    var request = HeadObjectRequest.builder()
            .bucket(bucketName)
            .key(object.key())
            .build();
    var response = s3Client.headObject(request);
    info.encodeKey(object.key());
    info.setLocation(response.metadata().get("location"));
    info.setContentType(response.contentType());
    return info;
  }

  public byte[] get(String key) {
    var request = GetObjectRequest.builder()
        .bucket(bucketName)
        .key(key)
        .build();
    return s3Client.getObjectAsBytes(request).asByteArray();
  }

  public String upload(Info info, byte[] image, String contentType) {
    var request = PutObjectRequest.builder()
        .bucket(bucketName)
        .key(info.getKey())
        .contentType(contentType)
        .metadata(Map.of("location", info.getLocation()))
        .build();
    s3Client.putObject(request, RequestBody.fromBytes(image));
    return info.getKey();
  }
}
