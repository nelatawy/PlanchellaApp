package com.planchella.attachment.controller;


import com.planchella.attachment.dto.AttachmentDTO;
import com.planchella.attachment.dto.AttachmentIdResponse;
import com.planchella.attachment.enums.MimeType;
import com.planchella.attachment.service.AttachmentService;
import com.planchella.shared.exception.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.InputStream;

@RestController
@RequestMapping("/api/v1/attachments")
@CrossOrigin(origins = "http://localhost:4200/")
public class AttachmentController {

    @Autowired
    AttachmentService attachmentService;

    @GetMapping("/ids")
    public AttachmentIdResponse getValidAttachmentId() {
        return new AttachmentIdResponse(attachmentService.generateAttachmentId(true));
    }

    @GetMapping("/{attachment_id}")
    public void getAttachment(@PathVariable("attachment_id") String attachmentId,
            HttpServletResponse response) throws IOException {
        AttachmentDTO metadata = attachmentService.getAttachmentMetadata(attachmentId);
        InputStream inputStream = attachmentService.getAttachmentStream(attachmentId);
        if (metadata == null || inputStream == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Attachment not found");
        }
        response.setContentType(metadata.getMimeType().toString());
        inputStream.transferTo(response.getOutputStream());
    }

    @PutMapping("")
    public AttachmentDTO saveAttachment(@RequestParam(required = false) String id,
            @RequestParam String fileName, HttpServletRequest request) throws IOException {
        String mimeStr = request.getHeader("Content-Type");
        String extStr = fileName.split("\\.")[1];

        long size = request.getContentLengthLong();
        if (size > 10 * 1024 * 1024) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You can't upload a file of size more than 10MBs");
        }

        MimeType mimeType = MimeType.fromValue(mimeStr);
        if (mimeType != MimeType.fromFileExtension(extStr)) {
            throw new ApiException(HttpStatus.CONFLICT, "Content-Type does not match file extension");
        }

        AttachmentDTO data = (id == null || id.trim().isEmpty())
                ? attachmentService.saveAttachment(mimeType, fileName, request.getInputStream())
                : attachmentService.saveAttachment(id, mimeType, fileName, request.getInputStream());

        if (data == null) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Invalid or expired attachment ID");
        }
        return data;
    }

    @DeleteMapping("/{attachment_id}")
    public void deleteAttachment(@PathVariable("attachment_id") String attachmentId) {
    }
}
