package com.intern.finance.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BankCardOptionVO {

    private Long id;
    private String cardName;
    private String bankName;
    private String cardNoMasked;
    private Integer isDefault;
}
