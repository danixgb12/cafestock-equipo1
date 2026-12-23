/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cafestock.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class EncabezadoModulo extends JPanel {

    public EncabezadoModulo(String modulo, String subtitulo,
            String titulo, String descripcion) {

        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        // Encabezado institucional de CaféStock.
        JPanel encabezado = new JPanel(new BorderLayout(12, 0));
        encabezado.setBackground(new Color(35, 70, 56));
        encabezado.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 14, 21));

        // Marca de la aplicación.
        JLabel lblMarca = new JLabel("CAFÉSTOCK");
        lblMarca.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblMarca.setForeground(Color.WHITE);

        JLabel lblSubtitulo = new JLabel(subtitulo);
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(new Color(232, 238, 233));

        JPanel pnlMarca = new JPanel();
        pnlMarca.setLayout(new BoxLayout(pnlMarca, BoxLayout.Y_AXIS));
        pnlMarca.setOpaque(false);
        pnlMarca.add(lblMarca);
        pnlMarca.add(Box.createVerticalStrut(6));
        pnlMarca.add(lblSubtitulo);

        // Etiqueta del módulo actual.
        JLabel lblModulo = new JLabel(modulo);
        lblModulo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblModulo.setForeground(Color.WHITE);
        lblModulo.setBackground(new Color(200, 141, 88));
        lblModulo.setOpaque(true);
        lblModulo.setBorder(
                BorderFactory.createEmptyBorder(3, 9, 3, 9));

        JPanel pnlModulo = new JPanel(new GridBagLayout());
        pnlModulo.setOpaque(false);
        pnlModulo.add(lblModulo);

        encabezado.add(pnlMarca, BorderLayout.CENTER);
        encabezado.add(pnlModulo, BorderLayout.EAST);

        // Título y descripción de la pantalla.
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(39, 55, 46));

        JLabel lblDescripcion = new JLabel(descripcion);
        lblDescripcion.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDescripcion.setForeground(new Color(113, 128, 119));

        JPanel pnlDescripcion = new JPanel();
        pnlDescripcion.setLayout(
                new BoxLayout(pnlDescripcion, BoxLayout.Y_AXIS));
        pnlDescripcion.setOpaque(false);
        pnlDescripcion.add(lblTitulo);
        pnlDescripcion.add(Box.createVerticalStrut(6));
        pnlDescripcion.add(lblDescripcion);

        add(encabezado, BorderLayout.NORTH);
        add(pnlDescripcion, BorderLayout.CENTER);
    }
}
