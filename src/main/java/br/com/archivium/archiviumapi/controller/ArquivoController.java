package br.com.archivium.archiviumapi.controller;

import java.io.FileNotFoundException;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import br.com.archivium.archiviumapi.entity.ArquivoEntity;
import br.com.archivium.archiviumapi.service.ArquivoService;
import br.com.archivium.archiviumapi.tranfer.ArquivoDownloadTransfer;

@RestController
@RequestMapping("/api/arquivo")
public class ArquivoController {
	
	private final ArquivoService arquivoService;

	public ArquivoController(ArquivoService arquivoService) {
		this.arquivoService = arquivoService;
	}
	
	@PostMapping("/upload")
	public ResponseEntity<List<ArquivoEntity>> upload(
			@RequestParam List<MultipartFile> arquivoList) {
		return ResponseEntity.status(201).body(this.arquivoService.upload(arquivoList));
	}

	@GetMapping("/download/{code_public}")
	public ResponseEntity<Resource> download(@PathVariable("code_public") String codePublic) throws FileNotFoundException {
		ArquivoDownloadTransfer arquivoDownlodTransfer = arquivoService.download(codePublic);
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(arquivoDownlodTransfer.getContentType()))
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + arquivoDownlodTransfer.getNomeArquivo() + "\"")
				.body(arquivoDownlodTransfer.getResource());
	}

}
