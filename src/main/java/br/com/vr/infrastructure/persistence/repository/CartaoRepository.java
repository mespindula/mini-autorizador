package br.com.vr.infrastructure.persistence.repository;

import br.com.vr.infrastructure.persistence.document.CartaoDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartaoRepository extends MongoRepository<CartaoDocument, String>, CartaoRepositoryCustom {

    Optional<CartaoDocument> findByNumero(String numero);

}