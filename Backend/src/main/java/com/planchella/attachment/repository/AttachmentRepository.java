package com.planchella.attachment.repository;

import com.planchella.attachment.encryption.EncryptedInputStream;
import com.planchella.attachment.encryption.EncryptedOutputStream;
import com.planchella.attachment.entity.AttachmentEntity;
import com.planchella.attachment.enums.MimeType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@Repository
public class AttachmentRepository {
    @Value("${mail.attachment-root:data/attachment}")
    private String attachmentRoot;

    @Autowired
    private AttachmentMetadataRepository metadataRepository;

    public Long saveAttachment(String id, InputStream in) {
        long size = 0L;
        try {
            Files.createDirectories(Paths.get(attachmentRoot));
            Path dir = Path.of(attachmentRoot, id + "." + "bin");
            try (OutputStream out = new EncryptedOutputStream(new FileOutputStream(dir.toFile()))) {
                size = in.transferTo(out);
            }
        } catch (Exception e) {
            System.err.println("Error saving attachment to file" + e.getMessage());
        }
        return size;
    }

    public InputStream getAttachmentStream(String attachmentId) {

        try {
            Path path = Path.of(attachmentRoot, attachmentId + "." + "bin");
            File src = path.toFile();
            if (src.exists()) {
                return new EncryptedInputStream(new FileInputStream(src));
            } else {
                String ext = MimeType.toFileExtension(
                        getAttachmentMetadata(attachmentId).getMimeType());
                path = Path.of(attachmentRoot, attachmentId + "." + ext);
                return new FileInputStream(path.toFile());
            }
        } catch (Exception e) {
            System.err.println("Error getting attachment stream" + e.getMessage());
        }
        return null;
    }

    /**
     * Support for File-System based metadata storing
     */

    // public void saveAttachmentMetadata(AttachmentMetadata data){
    // try {
    // Path path = Path.of(attachmentRoot, data.getId() + ".json");
    // String strData = objectMapper.writeValueAsString(data);
    // Files.writeString(path, strData, StandardCharsets.UTF_8);
    // }catch(Exception e){
    // System.err.println("Error saving attachment metadata to file" +
    // e.getMessage());
    // }
    //
    // }
    //
    // public AttachmentMetadata getAttachmentMetadata(String attachmentId){
    // Path dir = Path.of(attachmentRoot, attachmentId + ".json");
    // try {
    // return objectMapper.readValue(dir.toFile(), AttachmentMetadata.class);
    // } catch (Exception e) {
    // System.err.println("Error getting attachment metadata" + e.getMessage());
    // }
    // return null;
    // }

    //
    // public boolean attachmentExists(String attachmentId) {
    // try {
    // Path path = Paths.get(attachmentRoot, attachmentId + ".json");
    // return path.toFile().exists();
    // } catch (Exception e) {
    // System.err.println("Error getting attachment stream" + e.getMessage());
    // return false;
    // }
    //
    // }

    /**
     * Support for DB-based metadata storing
     * 
     * @param data the attachment's metadata
     */
    @Transactional
    public void saveAttachmentMetadata(AttachmentEntity data) {
        metadataRepository.save(data);
    }

    /**
     * retrieves the attachment metadata
     * 
     * @param attachmentId the id of the required attachment
     * @return the attachment entity
     */
    @Transactional(readOnly = true)
    public AttachmentEntity getAttachmentMetadata(String attachmentId) {
        return metadataRepository.findById(attachmentId).orElse(null);
    }

    /**
     * checks whether the attachment exist
     * 
     * @param attachmentId the id of the required attachment
     * @return a boolean indicating whether the attachment exists
     */
    @Transactional(readOnly = true)
    public boolean attachmentExists(String attachmentId) {
        return metadataRepository.existsById(attachmentId);
    }

}
