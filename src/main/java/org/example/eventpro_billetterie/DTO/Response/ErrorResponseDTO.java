package org.example.eventpro_billetterie.DTO.Response;

import lombok.*;

import java.time.Instant;


@Getter
@Builder
public class ErrorResponseDTO {

    private Instant timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

}