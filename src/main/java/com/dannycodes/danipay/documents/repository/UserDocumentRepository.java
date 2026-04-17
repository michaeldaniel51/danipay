package com.dannycodes.danipay.documents.repository;

import com.dannycodes.danipay.documents.entity.DocumentCategory;
import com.dannycodes.danipay.documents.entity.UserDocument;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserDocumentRepository extends JpaRepository<UserDocument, Long> {
	List<UserDocument> findAllBySubjectIdOrderByCreatedAtDesc(Long subjectId);
	Optional<UserDocument> findByIdAndSubjectId(Long id, Long subjectId);
	List<UserDocument> findAllBySubjectIdAndCategory(Long subjectId, DocumentCategory category);
}
