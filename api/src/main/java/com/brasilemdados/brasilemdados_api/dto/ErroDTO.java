package com.brasilemdados.brasilemdados_api.dto;

import java.time.Instant;

public record ErroDTO(Instant momento,
                      int status,
                      String erro,
                      String mensagem,
                      String caminho)
{}
