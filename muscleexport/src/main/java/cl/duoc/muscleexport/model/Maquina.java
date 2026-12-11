package cl.duoc.muscleexport.model;

import java.time.LocalDate;

public abstract class Maquina implements IExportable {
    protected String codigo;
    protected String modelo;
    protected int precioBase;
    protected LocalDate fechaEnvio;
    protected String estado;
    protected Cliente cliente;

    public Maquina() {
    }

    public Maquina(String codigo, String modelo, int precioBase, LocalDate fechaEnvio, String estado, Cliente cliente) {
        this.codigo = codigo;
        this.modelo = modelo;
        this.precioBase = precioBase;
        this.fechaEnvio = fechaEnvio;
        this.estado = estado;
        this.cliente = cliente;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {
        this.precioBase = precioBase;
    }

    public LocalDate getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(LocalDate fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getNombreCliente() {
        if (cliente != null) {
            return cliente.getNombreEmpresa();
        }
        return "";
    }

    public abstract String getTipo();

    @Override
    public int calcularImpuestoAduana() {
        return (int) (precioBase * 0.10);
    }

    public int getImpuestoAduana() {
        return calcularImpuestoAduana();
    }

    public int getCostoTotal() {
        return calcularCostoTotal();
    }

    @Override
    public String toString() {
        return "Maquina{" +
                "codigo='" + codigo + '\'' +
                ", modelo='" + modelo + '\'' +
                ", precioBase=" + precioBase +
                ", fechaEnvio=" + fechaEnvio +
                ", estado='" + estado + '\'' +
                '}';
    }
}
