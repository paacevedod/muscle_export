package cl.duoc.muscleexport.model;

import java.time.LocalDate;

public class MaquinaFuerza extends Maquina {
    private int pesoCargaMax;
    private String zonaMuscular;

    public MaquinaFuerza() {
    }

    public MaquinaFuerza(String codigo, String modelo, int precioBase, LocalDate fechaEnvio, String estado, Cliente cliente, int pesoCargaMax, String zonaMuscular) {
        super(codigo, modelo, precioBase, fechaEnvio, estado, cliente);
        this.pesoCargaMax = pesoCargaMax;
        this.zonaMuscular = zonaMuscular;
    }

    public int getPesoCargaMax() {
        return pesoCargaMax;
    }

    public void setPesoCargaMax(int pesoCargaMax) {
        this.pesoCargaMax = pesoCargaMax;
    }

    public String getZonaMuscular() {
        return zonaMuscular;
    }

    public void setZonaMuscular(String zonaMuscular) {
        this.zonaMuscular = zonaMuscular;
    }

    @Override
    public String getTipo() {
        return "FUERZA";
    }

    @Override
    public int calcularCostoTotal() {
        return precioBase + (pesoCargaMax * 2);
    }

    @Override
    public String toString() {
        return super.toString() + "MaquinaFuerza{" +
                "pesoCargaMax=" + pesoCargaMax +
                ", zonaMuscular='" + zonaMuscular + '\'' +
                '}';
    }
}
