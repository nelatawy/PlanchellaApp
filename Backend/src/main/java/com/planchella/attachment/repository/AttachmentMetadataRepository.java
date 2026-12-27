package com.planchella.attachment.repository;

import com.planchella.attachment.entity.AttachmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AttachmentMetadataRepository extends JpaRepository<AttachmentEntity, String> {
}
