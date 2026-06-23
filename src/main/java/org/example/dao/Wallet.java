package org.example.dao;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.models.KycType;
import org.example.models.WalletState;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wallet {

    private String userId;
    private String walletId;
    private WalletState walletState;
    private KycType kycType;
    private double balance;
    private String kycId;
    private Date createdAt;
    private Date updatedAt;
}
