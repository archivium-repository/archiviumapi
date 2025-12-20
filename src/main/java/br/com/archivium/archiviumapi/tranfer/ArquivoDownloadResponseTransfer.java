package br.com.archivium.archiviumapi.tranfer;

import org.springframework.core.io.Resource;

public class ArquivoDownloadResponseTransfer {
	
	private final Resource resource;
	
    private final String nomeArquivo;
    
    private final String contentType;

	public ArquivoDownloadResponseTransfer(Resource resource, String nomeArquivo, String contentType) {
		this.resource = resource;
		this.nomeArquivo = nomeArquivo;
		this.contentType = contentType;
	}

	public Resource getResource() {
		return resource;
	}

	public String getNomeArquivo() {
		return nomeArquivo;
	}

	public String getContentType() {
		return contentType;
	}

}
