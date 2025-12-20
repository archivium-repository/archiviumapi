package br.com.archivium.archiviumapi.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.archivium.archiviumapi.entity.ParametroEntity;


@Repository
public interface ParametroRepository extends JpaRepository<ParametroEntity, Long> {
	
	Optional<ParametroEntity> findByDescricao(String descricao);
	
}
