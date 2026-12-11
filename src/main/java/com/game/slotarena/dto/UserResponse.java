package com.game.slotarena.dto;

import java.math.BigDecimal;

public record UserResponse(Long id, String username, BigDecimal balance) { }
