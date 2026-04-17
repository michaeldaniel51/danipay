package com.dannycodes.danipay.documents.controller;

import com.dannycodes.danipay.documents.dto.DocumentResponse;
import com.dannycodes.danipay.documents.service.DocumentAppService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

	private final DocumentAppService documentAppService;

	@PostMapping(value = "/passport", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public DocumentResponse uploadPassportPhoto(@RequestParam("file") MultipartFile file, HttpServletRequest httpRequest) {
		return documentAppService.uploadPassportPhoto(file, httpRequest);
	}

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public DocumentResponse uploadDocument(@RequestParam("documentType") String documentType, @RequestParam("file") MultipartFile file,
		HttpServletRequest httpRequest) {
		return documentAppService.uploadDocument(documentType, file, httpRequest);
	}

	@GetMapping
	public List<DocumentResponse> listMyDocuments(HttpServletRequest httpRequest) {
		return documentAppService.listMyDocuments(httpRequest);
	}

	@GetMapping("/{documentId}")
	public DocumentResponse getMyDocument(@PathVariable Long documentId, HttpServletRequest httpRequest) {
		return documentAppService.getMyDocument(documentId, httpRequest);
	}

	@GetMapping("/{documentId}/content")
	public ResponseEntity<byte[]> downloadMyDocument(@PathVariable Long documentId, HttpServletRequest httpRequest) {
		DocumentAppService.DocumentContent content = documentAppService.downloadMyDocument(documentId, httpRequest);
		String contentType = (content.contentType() == null || content.contentType().isBlank())
			? MediaType.APPLICATION_OCTET_STREAM_VALUE
			: content.contentType();

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.parseMediaType(contentType));
		headers.setContentDisposition(ContentDisposition.attachment().filename(content.fileName()).build());
		return ResponseEntity.ok()
			.headers(headers)
			.body(content.content());
	}

	@DeleteMapping("/{documentId}")
	public Map<String, Object> deleteMyDocument(@PathVariable Long documentId, HttpServletRequest httpRequest) {
		return documentAppService.deleteMyDocument(documentId, httpRequest);
	}
}
