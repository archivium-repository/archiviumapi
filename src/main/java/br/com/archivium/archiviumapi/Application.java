package br.com.archivium.archiviumapi;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.archivium.archiviumapi.utility.DateUtility;
import tools.jackson.databind.ObjectMapper;

@SpringBootApplication
@RestController
@RequestMapping({"", "/", "/api"})
public class Application implements CommandLineRunner {
	
	private static final Logger LOG = LoggerFactory.getLogger(Application.class);

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}
	
	@GetMapping
	public LinkedHashMap<String, Object> getInformacao() {
		LinkedHashMap<String, Object> informacao = new LinkedHashMap<>();
			informacao.put("Aplicação", "ArchivumService");
			informacao.put("Ambiente", "Desenvolvimento");
			informacao.put("Porta", "8080");
			informacao.put("Versão", "v1.0.0.0");
			informacao.put("Implantação", this.recuperarDataHoraFormatada(LocalDateTime.now()));
			informacao.put("Produção", "http://www.archivium.com.br/api");
			informacao.put("Demandas", "ARCHIVUM" + DateUtility.formatarDataHora(LocalDateTime.now(), DateUtility.FORMATO_02) + "API");
			LOG.warn("{}", enviarLog(informacao));
		return informacao;
	}

	@Override
	public void run(String... args) throws Exception {
		this.getInformacao();
	}
	
	private String recuperarDataHoraFormatada(LocalDateTime dataHora) {
		DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		return dateTimeFormatter.format(dataHora);
	}
	
	private static String enviarLog(Object object) {
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("Erro ao tentar converter para arquivo '.json'!");
		}
	}

}
