package br.com.archivium.archiviumapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.archivium.archiviumapi.entity.ArquivoEntity;

@Repository
public interface ArquivoRepository extends JpaRepository<ArquivoEntity, Long> {}
