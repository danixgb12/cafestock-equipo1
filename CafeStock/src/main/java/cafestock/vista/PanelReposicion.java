/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cafestock.vista;

import cafestock.controlador.ReposicionControlador;
import cafestock.modelo.SugerenciaReposicion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PanelReposicion extends JPanel {

    // Estilos utilizados en CaféStock.
    private static final Color FONDO = new Color(247, 243, 237);
    private static final Color VERDE = new Color(35, 70, 56);
    private static final Color ROJO = new Color(185, 64, 64);

    private static final Font FUENTE =
            new Font("Segoe UI", Font.PLAIN, 15);

    private final ReposicionControlador controlador;

    private final JTextField txtDias = new JTextField("5", 6);

    private final JLabel lblEstado =
            new JLabel("Ingresa los días y calcula las sugerencias.");

    // Tabla de consulta, sin permitir edición de los resultados.
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{
                "Código",
                "Producto",
                "Stock actual",
                "Vendidas (7 días)",
                "Unidades sugeridas"
            }, 0) {

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    public PanelReposicion(ReposicionControlador controlador) {

        this.controlador = controlador;

        setLayout(new BorderLayout(0, 18));
        setBackground(FONDO);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Encabezado.
        JLabel titulo = new JLabel("Sugerencia de reposición");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(VERDE);

        JLabel descripcion = new JLabel(
                "Calcula las unidades a comprar según las ventas "
                + "de los últimos siete días.");

        descripcion.setFont(FUENTE);

        JPanel encabezado = new JPanel();
        encabezado.setLayout(
                new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        encabezado.setOpaque(false);

        encabezado.add(titulo);
        encabezado.add(Box.createVerticalStrut(8));
        encabezado.add(descripcion);
        encabezado.add(Box.createVerticalStrut(18));

        // Panel para ingresar los días.
        JPanel consulta = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 14, 14));

        consulta.setBackground(Color.WHITE);

        JLabel etiqueta = new JLabel(
                "Días hasta el próximo pedido (1–30):");

        etiqueta.setFont(FUENTE);
        etiqueta.setLabelFor(txtDias);
        txtDias.setFont(FUENTE);

        JButton btnCalcular =
                new JButton("Calcular sugerencias");

        btnCalcular.setFont(
                new Font("Segoe UI", Font.BOLD, 14));

        btnCalcular.setBackground(VERDE);
        btnCalcular.setForeground(Color.WHITE);
        btnCalcular.setFocusPainted(false);
        btnCalcular.setOpaque(true);
        btnCalcular.setBorderPainted(false);
        btnCalcular.setPreferredSize(new Dimension(200, 38));

        consulta.add(etiqueta);
        consulta.add(txtDias);
        consulta.add(btnCalcular);

        encabezado.add(consulta);
        add(encabezado, BorderLayout.NORTH);

        // Tabla de sugerencias.
        JTable tabla = new JTable(modelo);
        tabla.setFont(FUENTE);
        tabla.setRowHeight(34);

        tabla.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 14));

        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setFillsViewportHeight(true);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(Color.WHITE);

        add(scroll, BorderLayout.CENTER);

        // Mensajes de estado.
        lblEstado.setFont(FUENTE);
        lblEstado.setForeground(VERDE);

        add(lblEstado, BorderLayout.SOUTH);

        // Eventos.
        btnCalcular.addActionListener(e -> calcular());
        txtDias.addActionListener(e -> calcular());
    }

    private void calcular() {

        // Limpiar los resultados anteriores.
        modelo.setRowCount(0);

        try {
            int dias = Integer.parseInt(txtDias.getText().trim());

            List<SugerenciaReposicion> resultados =
                    controlador.calcular(dias);

            for (SugerenciaReposicion s : resultados) {

                modelo.addRow(new Object[]{
                    s.codigo(),
                    s.nombre(),
                    s.stockActual(),
                    s.unidadesVendidas(),
                    s.unidadesSugeridas()
                });
            }

            lblEstado.setForeground(VERDE);

            lblEstado.setText(resultados.isEmpty()
                    ? "No hay productos registrados."
                    : "Sugerencias calculadas correctamente.");

        } catch (NumberFormatException ex) {

            lblEstado.setForeground(ROJO);
            lblEstado.setText(
                    "Ingrese un número entero entre 1 y 30.");

        } catch (IllegalArgumentException ex) {

            lblEstado.setForeground(ROJO);
            lblEstado.setText(ex.getMessage());
        }
    }
}
