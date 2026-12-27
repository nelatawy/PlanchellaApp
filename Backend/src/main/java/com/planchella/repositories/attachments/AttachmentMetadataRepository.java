package com.planchella.repositories.attachments;

import com.planchella.entities.AttachmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AttachmentMetadataRepository extends JpaRepository<AttachmentEntity, String> {
}
