package com.ga.ecommercebe.dto.user;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class LogOutRequestDto {
    private String tokenValue;
}
