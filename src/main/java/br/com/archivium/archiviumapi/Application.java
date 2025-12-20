package br.com.archivium.archiviumapi;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootApplication
public class Application implements CommandLineRunner {
	
	private static final Logger LOG = LoggerFactory.getLogger(Application.class);

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		LinkedHashMap<String, Object> informacao = new LinkedHashMap();
			informacao.put("Aplicação", "ArchivumAPI");
			informacao.put("Ambiente", "Desenvolvimento");
			informacao.put("Porta", "8080");
			informacao.put("Versão", "v1.0.0.0");
			informacao.put("Implantação", this.recuperarDataHoraFormatada(LocalDateTime.now()));
			informacao.put("Produção", "http://www.archivium.com.br/api");
		LOG.warn("{}", enviarLog(informacao));
	}
	
	private String recuperarDataHoraFormatada(LocalDateTime dataHora) {
		DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		return dateTimeFormatter.format(dataHora);
	}
	
	private static String enviarLog(Object object) throws JsonProcessingException {
		ObjectMapper objectMapper = new ObjectMapper();
		return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
	}

}
