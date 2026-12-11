package cl.duoc.muscleexport.model;

import java.time.LocalDate;

public class MaquinaCardio extends Maquina {
    private int velocidadMaxima;
    private String tipoPantalla;

    public MaquinaCardio() {
    }

    public MaquinaCardio(String codigo, String modelo, int precioBase, LocalDate fechaEnvio, String estado, Cliente cliente, int velocidadMaxima, String tipoPantalla) {
        super(codigo, modelo, precioBase, fechaEnvio, estado, cliente);
        this.velocidadMaxima = velocidadMaxima;
        this.tipoPantalla = tipoPantalla;
    }

    public int getVelocidadMaxima() {
        return velocidadMaxima;
    }

    public void setVelocidadMaxima(int velocidadMaxima) {
        this.velocidadMaxima = velocidadMaxima;
    }

    public String getTipoPantalla() {
        return tipoPantalla;
    }

    public void setTipoPantalla(String tipoPantalla) {
        this.tipoPantalla = tipoPantalla;
    }

    @Override
    public String getTipo() {
        return "CARDIO";
    }

    @Override
    public int calcularCostoTotal() {
        int extra = 0;
        if (tipoPantalla.equals("Táctil")) {
            extra = 50;
        }
        return precioBase + 100 + extra;
    }

    @Override
    public String toString() {
        return super.toString() + "MaquinaCardio{" +
                "velocidadMaxima=" + velocidadMaxima +
                ", tipoPantalla='" + tipoPantalla + '\'' +
                '}';
    }
}
