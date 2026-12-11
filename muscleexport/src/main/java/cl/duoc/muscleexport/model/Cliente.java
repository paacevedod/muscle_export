package cl.duoc.muscleexport.model;

public class Cliente {
    private String codigoCliente;
    private String nombreEmpresa;
    private String pais;

    public Cliente() {
    }

    public Cliente(String codigoCliente, String nombreEmpresa, String pais) {
        this.codigoCliente = codigoCliente;
        this.nombreEmpresa = nombreEmpresa;
        this.pais = pais;
    }

    public String getCodigoCliente() {
        return codigoCliente;
    }

    public void setCodigoCliente(String codigoCliente) {
        this.codigoCliente = codigoCliente;
    }

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public void setNombreEmpresa(String nombreEmpresa) {
        this.nombreEmpresa = nombreEmpresa;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    @Override
    public String toString() {
        return codigoCliente + " - " + nombreEmpresa + " (" + pais + ")";
    }
}
