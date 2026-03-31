package com.roma.conversor;

public abstract class EstadoUI {
    private final String mensaje;

    public EstadoUI(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getMensaje() {
        return mensaje;
    }
}

class EstadoCargando extends EstadoUI {
    public EstadoCargando() {
        super("Cargando...");
    }
}

class EstadoError extends EstadoUI {
    public EstadoError(String mensaje) {
        super(mensaje);
    }
}

class EstadoExito extends EstadoUI {
    public EstadoExito(String mensaje) {
        super(mensaje);
    }
}
