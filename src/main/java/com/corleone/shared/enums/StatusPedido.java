package com.corleone.shared.enums;

public enum StatusPedido {
    ABERTO,
    EM_PREPARO,
    PRONTO,
    EM_ENTREGA,
    FINALIZADO,
    CANCELADO;

    public boolean permiteTransicaoPara(StatusPedido novoStatus) {
        if (novoStatus == null) {
            return false;
        }

        return switch (this) {
            case ABERTO -> novoStatus == EM_PREPARO || novoStatus == CANCELADO;
            case EM_PREPARO -> novoStatus == PRONTO || novoStatus == CANCELADO;
            case PRONTO -> novoStatus == EM_ENTREGA
                    || novoStatus == FINALIZADO
                    || novoStatus == CANCELADO;
            case EM_ENTREGA -> novoStatus == FINALIZADO;
            case FINALIZADO, CANCELADO -> false;
        };
    }

    public boolean finalizado() {
        return this == FINALIZADO || this == CANCELADO;
    }
}
