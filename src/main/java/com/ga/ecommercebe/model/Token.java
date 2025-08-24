package com.ga.ecommercebe.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "token")
public class Token extends BaseModel {
    @Column(name = "value", unique = true)
    private String value;

    @ManyToOne
    private User user;

    private Date expiryAt;
}

/*

Token ------ User => M:1

 */
