package com.planchella.attachment.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.planchella.attachment.enums.MimeType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentDTO {
    private String id;
    private String fileName;
    private MimeType mimeType;
    private long size;
}
