package br.com.archivium.archiviumapi.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import br.com.archivium.archiviumapi.entity.ArquivoEntity;
import br.com.archivium.archiviumapi.service.ArquivoService;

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
	

}
