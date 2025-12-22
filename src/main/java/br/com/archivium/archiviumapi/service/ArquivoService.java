package br.com.archivium.archiviumapi.service;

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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import br.com.archivium.archiviumapi.entity.ArquivoEntity;
import br.com.archivium.archiviumapi.entity.ParametroEntity;
import br.com.archivium.archiviumapi.enumeration.ParametroEnumeration;
import br.com.archivium.archiviumapi.repository.ArquivoRepository;
import br.com.archivium.archiviumapi.repository.ParametroRepository;
import br.com.archivium.archiviumapi.tranfer.ArquivoDownloadResponseTransfer;
import br.com.archivium.archiviumapi.tranfer.ArquivoUploadResponseTransfer;
import br.com.archivium.archiviumapi.utility.DateUtility;
import jakarta.annotation.PostConstruct;

@Service
public class ArquivoService {

	private static final Logger LOG = LoggerFactory.getLogger(ArquivoService.class);

	private final ArquivoRepository arquivoRepository;
	
	private final ParametroRepository parametroRepository;
	
	private String diretorioParametro = null;

//	private final static String DIRECTORY = System.getProperty("user.home") +
//			File.separator + "Desenvolvimento" +
//			File.separator +  "archiviumarq" +
//			File.separator;

	public ArquivoService(
			ArquivoRepository arquivoRepository,
			ParametroRepository parametroRepository) {
		this.arquivoRepository = arquivoRepository;
		this.parametroRepository = parametroRepository;
	}
	
	@PostConstruct
    public void init() {
        try {
        	
        	String parametro = ParametroEnumeration.DIRETORIO_SERVIDOR.name();
    		
    		diretorioParametro = this.parametroRepository
    				.findByDescricao(parametro)
    				.map(ParametroEntity::getValor)
    				.orElseThrow(() -> new RuntimeException("O parâmetro " + parametro + " não foi encontrado!"));
    		
            Files.createDirectories(Paths.get(diretorioParametro));
            LOG.warn("Diretório de arquivos criado em: " + diretorioParametro);
        } catch (Exception e) {
        	LOG.warn("Erro ao criar diretório de arquivos! {} " + e);
            throw new RuntimeException("Erro ao criar diretório de arquivos!", e);
        }
    }

	public List<ArquivoUploadResponseTransfer> upload(List<MultipartFile> arquivoList) {
		
		List<ArquivoUploadResponseTransfer> arquivoUploadResponseTransferList = new ArrayList<>();
		
		if (arquivoList.size() >= 10) {
			throw new RuntimeException("Não é possível enviar mais de 10 arquivos por requisição!");
		}
		
		try {
			for (MultipartFile multipartFile : arquivoList) {
				
				ArquivoEntity arquivo = configurarArquivo(multipartFile);
				
				this.arquivoRepository.save(arquivo);
				
				gravarArquivoDiretorio(multipartFile, arquivo);
				
				String valorParametro = this.parametroRepository
						.findByDescricao(ParametroEnumeration.ENDPOINT_DOWNLOAD.name())
						.map(ParametroEntity::getValor)
						.orElseThrow(() -> new RuntimeException("O parâmetro " + ParametroEnumeration.ENDPOINT_DOWNLOAD.name() + " não foi encontrado!"));
				
				String endereco = ServletUriComponentsBuilder
	                    .fromCurrentContextPath()
	                    .path(valorParametro)
	                    .path(arquivo.getCodePublic())
	                    .toUriString();
				
				ArquivoUploadResponseTransfer arquivoUploadResponseTransfer = new ArquivoUploadResponseTransfer();
					arquivoUploadResponseTransfer.setCodePublic(arquivo.getCodePublic());
					arquivoUploadResponseTransfer.setCreatedAt(DateUtility.formatarDataHora(arquivo.getCreatedAt(), DateUtility.FORMATO_01));
					arquivoUploadResponseTransfer.setEndereco(endereco);
					arquivoUploadResponseTransfer.setExtensao(arquivo.getExtensao());
					arquivoUploadResponseTransfer.setNome(arquivo.getNome());
					arquivoUploadResponseTransfer.setTamanho(arquivo.getTamanho());
					arquivoUploadResponseTransfer.setUpdatedAt(arquivo.getUpdatedAt());
				
				arquivoUploadResponseTransferList.add(arquivoUploadResponseTransfer);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return arquivoUploadResponseTransferList;
	}

	private ArquivoEntity configurarArquivo(MultipartFile multipartFile) {
		ArquivoEntity arquivo = new ArquivoEntity();
			arquivo.setNome(multipartFile.getOriginalFilename());
			arquivo.setExtensao(this.extrairExtensao(multipartFile));
			arquivo.setTamanho(calcularTamanhoArquivo(multipartFile.getSize()));
			arquivo.setEndereco(this.diretorioParametro + arquivo.getNome());
		return arquivo;
	}
	
	private void gravarArquivoDiretorio(MultipartFile multipartFile, ArquivoEntity arquivo) throws IOException {
		Path storage = Paths.get(diretorioParametro, arquivo.getNome()).toAbsolutePath().normalize();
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

	
	public ArquivoDownloadResponseTransfer download(String codePublic) throws FileNotFoundException {

		ArquivoEntity arquivoEntity = this.arquivoRepository
				.findByCodePublic(codePublic).stream().findFirst()
				.orElseThrow(() -> new RuntimeException("O arquivo pesquisado não foi encontrado!"));

		Path diretorio = Paths.get(arquivoEntity.getEndereco());

		if (!Files.exists(diretorio)) {
			throw new FileNotFoundException(
					"Não foi possível recuperar o arquivo " + arquivoEntity.getNome() + " do diretório!");
		}
		
		try {
			Resource resource = new UrlResource(diretorio.toUri());
			String contentType = Files.probeContentType(diretorio);
			return new ArquivoDownloadResponseTransfer(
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
