package ru.agropayback.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "operation_type")
public class OperationTypeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true,
            columnDefinition = "text")
    private String code;

    @Column(name = "name", nullable = false,
            columnDefinition = "text")
    private String name;

    @Column(name = "calculation_method", nullable = false,
            columnDefinition = "text")
    private String calculationMethod;

    protected OperationTypeEntity() {
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getCalculationMethod() {
        return calculationMethod;
    }
}
