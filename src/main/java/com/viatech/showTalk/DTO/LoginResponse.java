package com.viatech.showTalk.DTO;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginResponse(
        @Schema(example = "<JWT returned by login>") String accessToken,
        RegisterResponse user
) {}
