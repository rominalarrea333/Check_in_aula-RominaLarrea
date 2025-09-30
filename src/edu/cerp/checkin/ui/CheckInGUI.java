package edu.cerp.checkin.ui;

import edu.cerp.checkin.logic.SesionService;
import edu.cerp.checkin.model.Inscripcion;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CheckInGUI extends JFrame {
    private final SesionService service;
    private final JTextField txtNombre = new JTextField(15);
    private final JTextField txtDocumento = new JTextField(15);
    private final JTextField txtCurso = new JTextField(15);
    private final JTextArea areaLista = new JTextArea(10, 40);

    public CheckInGUI(SesionService service) {
        super("Check-in Aula");
        this.service = service;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Panel de entradas
        JPanel panelInputs = new JPanel(new GridLayout(4, 2, 5, 5));
        panelInputs.add(new JLabel("Nombre:"));
        panelInputs.add(txtNombre);
        panelInputs.add(new JLabel("Documento:"));
        panelInputs.add(txtDocumento);
        panelInputs.add(new JLabel("Curso:"));
        panelInputs.add(txtCurso);

        JButton btnRegistrar = new JButton("Registrar");
        JButton btnListar = new JButton("Listar");

        panelInputs.add(btnRegistrar);
        panelInputs.add(btnListar);

        // Área de lista
        areaLista.setEditable(false);
        JScrollPane scroll = new JScrollPane(areaLista);

        add(panelInputs, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        // Acciones
        btnRegistrar.addActionListener(e -> {
            String nombre = txtNombre.getText();
            String documento = txtDocumento.getText();
            String curso = txtCurso.getText();

            if (!nombre.isBlank() && !documento.isBlank() && !curso.isBlank()) {
                service.registrar(nombre, documento, curso);
                txtNombre.setText("");
                txtDocumento.setText("");
                txtCurso.setText("");
                refrescarLista(service.listar());
            } else {
                JOptionPane.showMessageDialog(this,
                        "Completa todos los campos.",
                        "Error",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        btnListar.addActionListener(e -> refrescarLista(service.listar()));

        pack();
        setLocationRelativeTo(null);
    }

    private void refrescarLista(List<Inscripcion> inscripciones) {
        areaLista.setText("");
        for (Inscripcion i : inscripciones) {
            areaLista.append(i.getNombre() + " | " + i.getDocumento() + " | " + i.getCurso() + "\n");
        }
    }

    public static void show(SesionService service) {
        SwingUtilities.invokeLater(() -> new CheckInGUI(service).setVisible(true));
    }
}
