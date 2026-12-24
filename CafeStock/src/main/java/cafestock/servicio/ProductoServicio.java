package cafestock.servicio;

import cafestock.modelo.Producto;
import cafestock.persistencia.ProductoRepositorioCsv;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Locale;

/** Inventario en memoria sincronizado con productos.csv. */
public class ProductoServicio {
    private final ProductoRepositorioCsv repositorio;
    private final List<Producto> productos;

    public ProductoServicio(ProductoRepositorioCsv repositorio) throws IOException {
        this.repositorio = repositorio;
        this.productos = new ArrayList<>(repositorio.leerTodos());
    }

    public java.nio.file.Path rutaArchivo() {
        return repositorio.rutaArchivo();
    }

    /** Recarga el estado confirmado desde el archivo después de una recuperación. */
    public void recargar() throws IOException {
        List<Producto> actuales = repositorio.leerTodos();
        productos.clear();
        productos.addAll(actuales);
    }

    public List<Producto> listar() {
        return List.copyOf(productos);
    }

    public void registrar(Producto producto) throws IOException {

        // Validar el stock inicial de productos nuevos.
        if (producto.getStock() <= 1) {
            throw new IllegalArgumentException(
                "El stock inicial del producto debe ser mayor a 1."
            );
        }

        // Comprobar que el código sea único.
        if (productos.stream().anyMatch(p ->
                p.getCodigo().equalsIgnoreCase(producto.getCodigo()))) {

            throw new IllegalArgumentException(
                "Ya existe un producto con el código "
                + producto.getCodigo()
            );
        }

        List<Producto> actualizados = new ArrayList<>(productos);
        actualizados.add(producto);

        // Guardar en el CSV antes de actualizar la memoria.
        repositorio.escribirTodos(actualizados);
        productos.add(producto);
    }
    
    
    public void actualizar(String codigo, String nombre,
            java.math.BigDecimal precio, int stock, int stockMinimo)
            throws IOException {

        int indice = -1;

        // Buscar el producto por su código.
        for (int i = 0; i < productos.size(); i++) {
            if (productos.get(i).getCodigo().equalsIgnoreCase(codigo)) {
                indice = i;
                break;
            }
        }

        if (indice == -1) {
            throw new IllegalArgumentException(
                "No existe un producto con el código " + codigo
            );
        }

        // Crear el producto actualizado conservando su código.
        Producto actualizado = productos.get(indice).conCambios(
            nombre, precio, stock, stockMinimo
        );

        // Preparar los cambios sin alterar todavía el inventario.
        List<Producto> nuevaLista = new ArrayList<>(productos);
        nuevaLista.set(indice, actualizado);

        // Guardar primero en el archivo CSV.
        repositorio.escribirTodos(nuevaLista);

        // Actualizar la memoria solamente si se guardó correctamente.
        productos.set(indice, actualizado);
    }
    
    private String generarCodigo() {
    BigInteger mayor = BigInteger.ZERO;

    // Buscar el mayor código numérico del inventario.
    for (Producto p : productos) {
        String codigo = p.getCodigo();

        if (codigo.matches("(?i)P[0-9]+")) {
            BigInteger numero =
                    new BigInteger(codigo.substring(1));

            mayor = mayor.max(numero);
        }
    }

    // Generar el siguiente código disponible.
    return String.format(
            Locale.ROOT, "P%03d", mayor.add(BigInteger.ONE)
        );
    }
    
    public Producto registrar(String nombre, BigDecimal precio,
        int stock, int stockMinimo) throws IOException {

    Producto producto = new Producto(
            generarCodigo(),
            nombre,
            precio,
            stock,
            stockMinimo
        );

    registrar(producto);

    return producto;
    }

}
