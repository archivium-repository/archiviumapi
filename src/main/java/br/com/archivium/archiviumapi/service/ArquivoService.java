package br.com.archivium.archiviumapi.service;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import br.com.archivium.archiviumapi.entity.ArquivoEntity;
import br.com.archivium.archiviumapi.repository.ArquivoRepository;
import br.com.archivium.archiviumapi.tranfer.ArquivoDownloadTransfer;
import jakarta.annotation.PostConstruct;

@Service
public class ArquivoService {

	private static final Logger LOG = LoggerFactory.getLogger(ArquivoService.class);

	private final ArquivoRepository arquivoRepository;

	private final static String DIRECTORY = System.getProperty("user.home") +
			File.separator + "Desenvolvimento" +
			File.separator +  "archiviumarq" +
			File.separator;

	public ArquivoService(ArquivoRepository arquivoRepository) {
		this.arquivoRepository = arquivoRepository;
	}
	
	@PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(DIRECTORY));
            LOG.warn("Diretório de arquivos criado em: " + DIRECTORY);
        } catch (Exception e) {
        	LOG.warn("Erro ao criar diretório de arquivos! {} " + e);
            throw new RuntimeException("Erro ao criar diretório de arquivos!", e);
        }
    }

	// TODO: Implementar validação de quantidade máxima de dez arquivos por vez
	public List<ArquivoEntity> upload(List<MultipartFile> arquivoList) {
		List<ArquivoEntity> arquivoEntityList = new ArrayList<>();
		try {
			for (MultipartFile multipartFile : arquivoList) {
				ArquivoEntity arquivo = configurarArquivo(multipartFile);
				this.arquivoRepository.save(arquivo);
				arquivoEntityList.add(arquivo);
				gravarArquivoDiretorio(multipartFile, arquivo);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return arquivoEntityList;
	}

	private ArquivoEntity configurarArquivo(MultipartFile multipartFile) {
		ArquivoEntity arquivo = new ArquivoEntity();
			arquivo.setNome(multipartFile.getOriginalFilename());
			arquivo.setExtensao(this.extrairExtensao(multipartFile));
			arquivo.setTamanho(calcularTamanhoArquivo(multipartFile.getSize()));
			arquivo.setEndereco(DIRECTORY + arquivo.getNome());
		return arquivo;
	}
	
	private void gravarArquivoDiretorio(MultipartFile multipartFile, ArquivoEntity arquivo) throws IOException {
		Path storage = Paths.get(DIRECTORY, arquivo.getNome()).toAbsolutePath().normalize();
		Files.copy(multipartFile.getInputStream(), storage, StandardCopyOption.REPLACE_EXISTING);
	}
	
	private String extrairExtensao(MultipartFile arquivo) {
		String nome = arquivo.getOriginalFilename();
		if (nome != null && nome.contains(".")) {
		    return nome.substring(nome.lastIndexOf(".") + 1);
		} else {
			throw new RuntimeException("Não foi possível extrair a extensão do arquivo!");
		}
	}
	
	private static String calcularTamanhoArquivo(long bytes) {
		if (bytes < 1024) return bytes + " B";
	    int exp = (int) (Math.log(bytes) / Math.log(1024));
	    char unidade = "KMGTPE".charAt(exp - 1);
	    double tamanho = bytes / Math.pow(1024, exp);
	    return String.format(java.util.Locale.US, "%.2f %sB", tamanho, unidade);
	}

	
	public ArquivoDownloadTransfer download(String codePublic) throws FileNotFoundException {

		ArquivoEntity arquivoEntity = this.arquivoRepository
				.findByCodePublic(codePublic).stream().findFirst()
				.orElseThrow(() -> new RuntimeException("O arquivo procutado não existe na base de dados!"));

		Path diretorio = Paths.get(arquivoEntity.getEndereco());

		if (!Files.exists(diretorio)) {
			throw new FileNotFoundException(
					"Não foi possível recuperar o arquivo " + arquivoEntity.getNome() + " do diretório!");
		}
		
		try {
			Resource resource = new UrlResource(diretorio.toUri());
			String contentType = Files.probeContentType(diretorio);
			return new ArquivoDownloadTransfer(
					resource, 
					arquivoEntity.getNome(),
					contentType != null ? contentType : MediaType.APPLICATION_OCTET_STREAM_VALUE);
		} catch (MalformedURLException e) {
			throw new RuntimeException("Erro ao criar o recurso do arquivo para download: " + arquivoEntity.getNome(), e);
		} catch (IOException e) {
			throw new RuntimeException("Erro ao identificar o tipo de conteúdo do arquivo: " + arquivoEntity.getNome(), e);
		}
	}

}
