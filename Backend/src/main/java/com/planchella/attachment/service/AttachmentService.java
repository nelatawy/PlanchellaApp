package com.planchella.attachment.service;

import com.planchella.attachment.dto.AttachmentDTO;
import com.planchella.attachment.entity.AttachmentEntity;
import com.planchella.attachment.enums.MimeType;
import com.planchella.attachment.mapper.AttachmentMapper;
import com.planchella.attachment.repository.AttachmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AttachmentService {

    @Autowired
    AttachmentRepository attachmentRepository;
    @Autowired
    AttachmentMapper attachmentMapper;
    Map<String, Date> generatedIds;
    Map<String, Date> acknowledged;

    public AttachmentService() {
        this.generatedIds = new ConcurrentHashMap<>();
        this.acknowledged = new ConcurrentHashMap<>();
    }

    @Scheduled(cron = "0 */10 * * * *")
    private void cleanupIdTracker() {
        for (Map.Entry<String, Date> entry : this.generatedIds.entrySet()) {
            if (entry.getValue().after(new Date()))
                continue;
            this.generatedIds.remove(entry.getKey());
        }
    }

    @Scheduled(cron = "0 */15 * * * *")
    private void cleanupAcknowledgement() {
        for (Map.Entry<String, Date> entry : this.generatedIds.entrySet()) {
            if (entry.getValue().after(new Date()))
                continue;
            this.generatedIds.remove(entry.getKey());
        }
    }

    @Transactional
    public AttachmentDTO saveAttachment(String id, MimeType mimeType, String fileName, InputStream inputStream) {
        if (!isValidAttachmentId(id))
            return null;

        generatedIds.remove(id);
        long expirationTime = (long) (new Date().getTime() + 60 * 1e3 * 5);
        this.acknowledged.put(id, new Date(expirationTime));

        AttachmentEntity entity = new AttachmentEntity(
                id, fileName, mimeType, attachmentRepository.saveAttachment(id, inputStream));
        attachmentRepository.saveAttachmentMetadata(entity);
        return attachmentMapper.toDto(entity);
    }

    @Transactional
    public AttachmentDTO saveAttachment(MimeType mimeType, String fileName, InputStream inputStream) {
        String id = this.generateAttachmentId(false);
        long size = attachmentRepository.saveAttachment(id, inputStream);

        if (size > 0) {
            long expirationTime = (long) (new Date().getTime() + 60 * 1e3 * 5);
            this.acknowledged.put(id, new Date(expirationTime));
        }
        AttachmentEntity entity = new AttachmentEntity(id, fileName, mimeType, size);
        attachmentRepository.saveAttachmentMetadata(entity);
        return attachmentMapper.toDto(entity);
    }

    public InputStream getAttachmentStream(String attachment_id) {
        return attachmentRepository.getAttachmentStream(attachment_id);
    }

    @Transactional(readOnly = true)
    public AttachmentDTO getAttachmentMetadata(String attachment_id) {
        return attachmentMapper.toDto(attachmentRepository.getAttachmentMetadata(attachment_id));
    }

    public String generateAttachmentId(boolean track_id) {
        String uuid = UUID.randomUUID().toString();
        if (track_id) {
            long expirationTime = (long) (new Date().getTime() + 60 * 1e3 * 5);
            generatedIds.put(uuid, new Date(expirationTime));
        }
        return uuid;
    }

    public boolean isValidAttachmentId(String id) {
        return generatedIds.containsKey(id) && (new Date().before(generatedIds.get(id)));
    }

    @Transactional(readOnly = true)
    public boolean isAcknowledged(String attachment_id) {
        return acknowledged.containsKey(attachment_id) || attachmentRepository.attachmentExists(attachment_id);
    }
}
