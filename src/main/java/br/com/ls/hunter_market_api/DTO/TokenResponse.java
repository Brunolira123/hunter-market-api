package br.com.ls.hunter_market_api.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
public class TokenResponse {

    private String token;
    private String tipo = "Bearer";

    public TokenResponse(String token) {
        this.token = token;
    }
}
