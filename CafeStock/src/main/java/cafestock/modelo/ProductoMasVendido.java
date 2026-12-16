package cafestock.modelo;

public final class ProductoMasVendido {
    private final String nombre;
    private final int unidades;

    public ProductoMasVendido(String nombre, int unidades) {
        this.nombre = nombre;
        this.unidades = unidades;
    }

    public String nombre() {
        return nombre;
    }

    public int unidades() {
        return unidades;
    }
}