package com.tecsup.dto;

import java.time.LocalDate;

public record PedidoRemoto(Long idPedido, LocalDate fecha, Double total) {}
