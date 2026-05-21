package de.gedoplan.showcase.model;

import lombok.Data;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Data
public class Info {
  private LocalDateTime created;
  private String location;
  private String contentType;

  public String getKey() {
    return created.format(DateTimeFormatter.ofPattern("yyyy/MM/dd/HHmmss"));
  }

  public void encodeKey(String key) {
    this.created = LocalDateTime.parse(key, DateTimeFormatter.ofPattern("yyyy/MM/dd/HHmmss"));
  }
}
