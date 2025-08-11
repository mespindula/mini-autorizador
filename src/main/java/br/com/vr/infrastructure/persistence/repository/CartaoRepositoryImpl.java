package br.com.vr.infrastructure.persistence.repository;

import br.com.vr.infrastructure.persistence.document.CartaoDocument;
import org.bson.types.Decimal128;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.math.BigDecimal;

@Repository
public class CartaoRepositoryImpl implements CartaoRepositoryCustom {

    private final MongoOperations mongoOperations;

    public CartaoRepositoryImpl(MongoOperations mongoOperations) {
        this.mongoOperations = mongoOperations;
    }

    @Override
    /**
    * Método que realiza a atualização atômica do saldo do cartão.
     * */
    public CartaoDocument debitarSaldoSeSuficiente(String numeroCartao, BigDecimal valor) {
        Query query = new Query(Criteria.where("numero").is(numeroCartao)
                .and("saldo").gte(valor));

        Update update = new Update().inc("saldo", valor.negate());
        FindAndModifyOptions options  = new FindAndModifyOptions();
        options.upsert(false);
        options.returnNew(true);

        return mongoOperations.findAndModify(query, update, options, CartaoDocument.class);
    }
}
