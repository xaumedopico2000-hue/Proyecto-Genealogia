package view;

import service.GenealogiaService;
import model.Persona;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ArbolGenealogoGUI extends JFrame {
    private GenealogiaService service;
    
    private JTextField txtId, txtNombre;
    private JComboBox<Persona> comboPadres, comboHijos, comboPersonaA, comboPersonaB;
    private JTable tablaPersonas;
    private DefaultTableModel modelTabla;
    private JTextArea txtResultados;

    public ArbolGenealogoGUI() {
        service = new GenealogiaService();
        setTitle("ArbIndex - Gestor de Árbol Genealógico Completo (DAG)");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- PANEL SUPERIOR: REGISTRO ---
        JPanel panelRegistro = new JPanel(new GridLayout(1, 5, 5, 5));
        panelRegistro.setBorder(BorderFactory.createTitledBorder("1. Registrar Integrante"));
        panelRegistro.add(new JLabel("ID Único:"));
        txtId = new JTextField();
        panelRegistro.add(txtId);
        panelRegistro.add(new JLabel("Nombre Completo:"));
        txtNombre = new JTextField();
        panelRegistro.add(txtNombre);
        JButton btnRegistrar = new JButton("Registrar");
        panelRegistro.add(btnRegistrar);
        add(panelRegistro, BorderLayout.NORTH);

        // --- PANEL CENTRAL ---
        JPanel panelCentral = new JPanel(new GridLayout(1, 2, 10, 10));
        JPanel panelLogica = new JPanel(new GridLayout(2, 1, 10, 10));
        
        // Vincular parentescos
        JPanel panelRelacion = new JPanel(new GridLayout(3, 2, 5, 5));
        panelRelacion.setBorder(BorderFactory.createTitledBorder("2. Vincular Progenitor (Padre/Madre -> Hijo)"));
        comboPadres = new JComboBox<>();
        comboHijos = new JComboBox<>();
        panelRelacion.add(new JLabel("Progenitor:"));
        panelRelacion.add(comboPadres);
        panelRelacion.add(new JLabel("Hijo(a):"));
        panelRelacion.add(comboHijos);
        JButton btnVincular = new JButton("Establecer Parentesco");
        panelRelacion.add(new JLabel());
        panelRelacion.add(btnVincular);
        panelLogica.add(panelRelacion);

        // Análisis consanguíneo
        JPanel panelConsultas = new JPanel(new GridLayout(3, 2, 5, 5));
        panelConsultas.setBorder(BorderFactory.createTitledBorder("3. Análisis de Paradojas y LCA"));
        comboPersonaA = new JComboBox<>();
        comboPersonaB = new JComboBox<>();
        panelConsultas.add(new JLabel("Pariente A:"));
        panelConsultas.add(comboPersonaA);
        panelConsultas.add(new JLabel("Pariente B:"));
        panelConsultas.add(comboPersonaB);
        JButton btnAnalizar = new JButton("Calcular Parentesco Crítico");
        panelConsultas.add(new JLabel());
        panelConsultas.add(btnAnalizar);
        panelLogica.add(panelConsultas);
        
        panelCentral.add(panelLogica);

        // Tabla de personas
        String[] columnas = {"ID", "Nombre Integrante"};
        modelTabla = new DefaultTableModel(columnas, 0);
        tablaPersonas = new JTable(modelTabla);
        JScrollPane scrollTabla = new JScrollPane(tablaPersonas);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Miembros Activos"));
        panelCentral.add(scrollTabla);

        add(panelCentral, BorderLayout.CENTER);

        // --- PANEL INFERIOR ---
        JPanel panelResultados = new JPanel(new BorderLayout());
        panelResultados.setBorder(BorderFactory.createTitledBorder("Resultados del Análisis de Grafo"));
        txtResultados = new JTextArea(8, 50);
        txtResultados.setEditable(false);
        txtResultados.setFont(new Font("Monospaced", Font.PLAIN, 12));
        panelResultados.add(new JScrollPane(txtResultados), BorderLayout.CENTER);
        add(panelResultados, BorderLayout.SOUTH);

        // --- EVENTOS ---
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String id = txtId.getText().trim();
                String nombre = txtNombre.getText().trim();
                if(!id.isEmpty() && !nombre.isEmpty() && service.registrarPersona(id, nombre)) {
                    Persona p = service.buscarPersona(id);
                    modelTabla.addRow(new Object[]{p.getId(), p.getNombre()});
                    comboPadres.addItem(p); comboHijos.addItem(p);
                    comboPersonaA.addItem(p); comboPersonaB.addItem(p);
                    txtId.setText(""); txtNombre.setText("");
                    txtResultados.setText("Miembro registrado con éxito: " + nombre);
                } else {
                    JOptionPane.showMessageDialog(null, "ID duplicado o campos vacíos.", "Error de Entrada", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnVincular.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Persona p = (Persona) comboPadres.getSelectedItem();
                Persona h = (Persona) comboHijos.getSelectedItem();
                if (p != null && h != null) {
                    if (service.agregarRelacion(p.getId(), h.getId())) {
                        txtResultados.setText("Relación añadida:\n" + p.getNombre() + " ahora es padre/madre de " + h.getNombre());
                    } else {
                        JOptionPane.showMessageDialog(null, 
                            "¡PARADOJA TEMPORAL DETECTADA O LÍMITE SUPERADO!\n" +
                            "No se puede agregar la relación porque causaría un ciclo infinito o el hijo ya tiene 2 padres biológicos.", 
                            "Restricción de Grafo (Ciclo)", JOptionPane.WARNING_MESSAGE);
                    }
                }
            }
        });

        btnAnalizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Persona a = (Persona) comboPersonaA.getSelectedItem();
                Persona b = (Persona) comboPersonaB.getSelectedItem();
                if (a != null && b != null) {
                    Persona lca = service.obtenerAncestroComunMasCercano(a.getId(), b.getId());
                    double cons = service.calcularConsanguineidad(a.getId(), b.getId());

                    StringBuilder sb = new StringBuilder();
                    sb.append("=== ANÁLISIS DE GRAFO GENEALÓGICO ===\n");
                    sb.append("Sujeto A: ").append(a.getNombre()).append("\n");
                    sb.append("Sujeto B: ").append(b.getNombre()).append("\n-------------------------------------\n");
                    sb.append("Ancestro Común Más Cercano (LCA): ").append(lca != null ? lca.getNombre() : "Líneas de sangre independientes").append("\n");
                    sb.append("Coeficiente de Consanguineidad: ").append(cons * 100).append("%\n");
                    txtResultados.setText(sb.toString());
                }
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ArbolGenealogoGUI().setVisible(true));
    }
}