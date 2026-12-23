package cafestock.vista;

import cafestock.controlador.VentaControlador;
import cafestock.modelo.Producto;
import cafestock.modelo.Venta;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla de la pestaña Ventas. Muestra el formulario y el total antes de confirmar.
 * La lógica de negocio está en VentaControlador.
 */
public class PanelVentas extends JPanel {
    // Colores de la app (mismos de VentanaPrincipal).
    private static final Color FONDO = new Color(247, 243, 237);
    private static final Color VERDE = new Color(35, 70, 56);
    private static final Color BORDE_TARJETA = new Color(225, 219, 208);
    private static final Color TEXTO = new Color(45, 45, 45);
    // Fuentes del formulario.
    private static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 15);
    private static final Font FUENTE_ETIQUETA = new Font("Segoe UI", Font.BOLD, 14);
    // Formato de fecha que ve y escribe el usuario (igual que en Reportes).
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    // El controlador hace los cálculos y guarda las ventas; la vista solo lo llama.
    private final VentaControlador controlador;
    private final JComboBox<Producto> cmbProducto = new JComboBox<>();
    private final JTextField txtCantidad = new JTextField();
    // La fecha arranca con la de hoy, pero el usuario puede cambiarla.
    private final JTextField txtFecha = new JTextField(LocalDate.now().format(FORMATO_FECHA));
    // Muestra el total calculado antes de confirmar la venta.
    private final JLabel lblTotal = new JLabel("$0.00");
    // Muestra los mensajes de éxito o de error junto al botón.
    private final JLabel lblMensaje = new JLabel(" ");
    // Tabla con las ventas confirmadas.
    private final DefaultTableModel modeloHistorial = new DefaultTableModel(
            new Object[]{"N.º", "Fecha", "Producto", "Cantidad", "Total (USD)"}, 0) {
        @Override public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tablaHistorial = new JTable(modeloHistorial);

    /**
     * Arma la pantalla, llena la lista de productos y conecta los cambios
     * del formulario con el cálculo del total.
     */
    public PanelVentas(VentaControlador controlador) {
        this.controlador = controlador;

        recargarProductos();

        // Cada vez que se muestra la pestaña, el combo se vuelve a llenar con los productos actuales.
        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) {
                recargarProductos();
                recargarHistorial();
            }
        });

        // Cada cambio de producto o de cantidad recalcula el total en pantalla.
        cmbProducto.addActionListener(e -> actualizarTotal());
        txtCantidad.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { actualizarTotal(); }
            @Override public void removeUpdate(DocumentEvent e) { actualizarTotal(); }
            @Override public void changedUpdate(DocumentEvent e) { actualizarTotal(); }
        });

        setLayout(new BorderLayout(10, 10));
        setBackground(FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Tarjeta blanca con borde suave. GridLayout de 2 columnas: etiqueta y campo por fila.
        JPanel tarjeta = new JPanel(new GridLayout(0, 2, 20, 18));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE_TARJETA),
            BorderFactory.createEmptyBorder(24, 24, 24, 24)));
        // Tamaño fijo para que la tarjeta no se estire a todo el ancho de la ventana.
        tarjeta.setPreferredSize(new Dimension(820, 330));
        tarjeta.setMaximumSize(new Dimension(820, 330));
        tarjeta.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblProducto = new JLabel("Producto:");
        JLabel lblCantidad = new JLabel("Cantidad:");
        JLabel lblFecha = new JLabel("Fecha (dd/mm/aaaa):");
        JLabel lblTotalTexto = new JLabel("Total (USD):");
        for (JLabel etiqueta : new JLabel[]{lblProducto, lblCantidad, lblFecha, lblTotalTexto}) {
            etiqueta.setFont(FUENTE_ETIQUETA);
            etiqueta.setForeground(TEXTO);
        }
        cmbProducto.setFont(FUENTE);
        txtCantidad.setFont(FUENTE);
        txtFecha.setFont(FUENTE);
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotal.setForeground(VERDE);

        // El orden de add() define la posición: etiqueta, campo, etiqueta, campo...
        tarjeta.add(lblProducto);
        tarjeta.add(cmbProducto);
        tarjeta.add(lblCantidad);
        tarjeta.add(txtCantidad);
        tarjeta.add(lblFecha);
        tarjeta.add(txtFecha);
        tarjeta.add(lblTotalTexto);
        tarjeta.add(lblTotal);

        // El botón llama a registrarVenta() cada vez que se presiona.
        JButton btnRegistrar = new JButton("Registrar venta");
        btnRegistrar.addActionListener(e -> registrarVenta());
        btnRegistrar.setBackground(VERDE);
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRegistrar.setFocusPainted(false);
        // setOpaque y setBorderPainted hacen que el color verde se vea con el look and feel Nimbus.
        btnRegistrar.setOpaque(true);
        btnRegistrar.setBorderPainted(false);
        btnRegistrar.setPreferredSize(new Dimension(180, 40));

        lblMensaje.setForeground(VERDE);
        lblMensaje.setFont(FUENTE);

        // Fila del botón y del mensaje, justo debajo de la tarjeta.
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        fila.setBackground(FONDO);
        fila.setAlignmentX(LEFT_ALIGNMENT);
        fila.add(btnRegistrar);
        fila.add(lblMensaje);

        // BoxLayout vertical: tarjeta, espacio y fila del botón, todo alineado a la izquierda.
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(FONDO);
        contenido.add(tarjeta);
        contenido.add(Box.createVerticalStrut(18));
        contenido.add(fila);
        contenido.add(Box.createVerticalStrut(18));
        contenido.add(crearHistorial());

        add(new EncabezadoModulo("VENTAS", "Registro de ventas de la cafetería",
                "Registrar venta",
                "Registra una venta y revisa el historial de ventas confirmadas."), BorderLayout.NORTH);
        add(contenido, BorderLayout.CENTER);

        // Calcula el total inicial con el primer producto de la lista.
        actualizarTotal();
    }

    /**
     * Vuelve a llenar el combo con los productos actuales, conservando el elegido
     * si sigue existiendo. Así los productos nuevos aparecen sin reiniciar la app.
     */
    private void recargarProductos() {
        Object seleccionado = cmbProducto.getSelectedItem();
        cmbProducto.removeAllItems();
        for (Producto p : controlador.obtenerProductos()) cmbProducto.addItem(p);
        if (seleccionado != null) cmbProducto.setSelectedItem(seleccionado);
        actualizarTotal();
    }

    /** Vuelve a llenar la tabla con las ventas confirmadas, de la más reciente a la más antigua. */
    private void recargarHistorial() {
        modeloHistorial.setRowCount(0);
        List<Venta> ventas = controlador.obtenerVentas().stream()
            .sorted(Comparator.comparingInt(Venta::getNumero).reversed())
            .collect(Collectors.toList());
        for (Venta v : ventas) {
            modeloHistorial.addRow(new Object[]{
                v.getNumero(),
                v.getFecha().format(FORMATO_FECHA),
                v.getProducto().getNombre(),
                v.getCantidad(),
                "$" + v.getTotal()
            });
        }
    }

    /** Arma la sección del historial con el mismo título y fondo de las demás secciones. */
    private JPanel crearHistorial() {
        JLabel lblHistorial = new JLabel("Historial de ventas");
        lblHistorial.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblHistorial.setForeground(VERDE);
        lblHistorial.setAlignmentX(LEFT_ALIGNMENT);

        tablaHistorial.setFont(FUENTE);
        tablaHistorial.setRowHeight(24);
        tablaHistorial.getTableHeader().setFont(FUENTE_ETIQUETA);
        tablaHistorial.getTableHeader().setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(tablaHistorial);
        scroll.setPreferredSize(new Dimension(820, 200));
        scroll.setMaximumSize(new Dimension(820, 200));
        scroll.setAlignmentX(LEFT_ALIGNMENT);

        JPanel historial = new JPanel();
        historial.setLayout(new BoxLayout(historial, BoxLayout.Y_AXIS));
        historial.setBackground(FONDO);
        historial.setAlignmentX(LEFT_ALIGNMENT);
        historial.add(lblHistorial);
        historial.add(Box.createVerticalStrut(8));
        historial.add(scroll);
        return historial;
    }

    /** Muestra un mensaje de éxito en verde. */
    private void mostrarExito(String texto) {
        lblMensaje.setForeground(VERDE);
        lblMensaje.setText(texto);
    }

    /** Muestra un mensaje de error en rojo. */
    private void mostrarError(String texto) {
        lblMensaje.setForeground(new Color(185, 64, 64));
        lblMensaje.setText(texto);
    }

    /** Pide al controlador el total con los datos del formulario y lo muestra. */
    private void actualizarTotal() {
        Producto producto = (Producto) cmbProducto.getSelectedItem();
        // Texto no numérico (letras o vacío): no se calcula total todavía.
        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException ex) {
            lblTotal.setText("$0.00");
            return;
        }
        if (producto == null) {
            lblTotal.setText("$0.00");
            return;
        }
        lblTotal.setText("$" + controlador.calcularTotal(producto, cantidad));
    }

    /**
     * Revisa el formato de lo que escribe el usuario y pide al controlador registrar la venta.
     * Si algo no es válido, muestra el mensaje y no registra nada.
     */
    private void registrarVenta() {
        Producto producto = (Producto) cmbProducto.getSelectedItem();
        if (producto == null) {
            mostrarError("Seleccione un producto.");
            return;
        }

        // La cantidad se lee como texto y se convierte a entero.
        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarError("La cantidad debe ser un número entero.");
            return;
        }

        // La fecha se lee en dd/MM/yyyy y se convierte a LocalDate antes de llegar al controlador.
        LocalDate fecha;
        try {
            fecha = LocalDate.parse(txtFecha.getText().trim(), FORMATO_FECHA);
        } catch (DateTimeParseException ex) {
            mostrarError("La fecha debe tener formato dd/mm/aaaa.");
            return;
        }
        if (fecha.isAfter(LocalDate.now())) {
            mostrarError("La fecha no puede ser posterior a hoy.");
            return;
        }

        try {
            Venta venta = controlador.registrar(producto, cantidad, fecha);
            mostrarExito("Venta registrada: " + producto.getNombre() + " x" + cantidad
                + " — total $" + venta.getTotal());
            // Solo se limpia la cantidad. La fecha se conserva para registrar más ventas del mismo día.
            txtCantidad.setText("");
            // Vuelve a cargar los productos para que el combo muestre el stock descontado.
            recargarProductos();
            recargarHistorial();
        } catch (IllegalArgumentException ex) {
            // La clase Venta y el controlador rechazan cantidades inválidas o stock insuficiente; el mensaje viene de ellos.
            mostrarError(ex.getMessage());
        } catch (IOException ex) {
            mostrarError("No se pudo guardar la venta: " + ex.getMessage());
        }
    }
}