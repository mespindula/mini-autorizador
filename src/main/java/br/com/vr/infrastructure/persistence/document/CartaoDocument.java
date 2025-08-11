package br.com.vr.infrastructure.persistence.document;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "cartoes")
public class  CartaoDocument {

    @Id
    private String id;
    private String numero;
    private String senhaHash;
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal saldo;
}
