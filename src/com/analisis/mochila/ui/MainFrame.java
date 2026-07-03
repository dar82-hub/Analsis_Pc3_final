package com.analisis.mochila.ui;

import com.analisis.mochila.algoritmo.ControlEjecucion;
import com.analisis.mochila.algoritmo.EventoAlgoritmo;
import com.analisis.mochila.algoritmo.ModoAlgoritmo;
import com.analisis.mochila.algoritmo.SolucionadorMochila;
import com.analisis.mochila.algoritmo.TipoEvento;
import com.analisis.mochila.io.ArchivoObjetos;
import com.analisis.mochila.io.DatosArchivo;
import com.analisis.mochila.model.ObjetoMochila;
import com.analisis.mochila.model.ResultadoMochila;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

public final class MainFrame extends JFrame {
    private static final Color FONDO = new Color(246, 249, 252);
    private static final Color SUPERFICIE = Color.WHITE;
    private static final Color AZUL = new Color(28, 112, 168);
    private static final Color AZUL_CLARO = new Color(221, 239, 250);
    private static final Color VERDE = new Color(40, 142, 89);
    private static final Color VERDE_CLARO = new Color(220, 245, 230);
    private static final Color NARANJA = new Color(238, 145, 36);
    private static final Color NARANJA_CLARO = new Color(255, 238, 211);
    private static final Color ROJO = new Color(190, 57, 52);
    private static final Color ROJO_CLARO = new Color(255, 226, 224);
    private static final Color MORADO = new Color(119, 72, 161);
    private static final Color MORADO_CLARO = new Color(239, 229, 249);
    private static final Color TEXTO = new Color(32, 45, 55);
    private static final Color BORDE = new Color(194, 207, 218);

    private final ObjetoTableModel modeloObjetos = new ObjetoTableModel();
    private final ArchivoObjetos archivoObjetos = new ArchivoObjetos();
    private final SolucionadorMochila solucionador = new SolucionadorMochila();
    private final List<ResultadoMochila> ultimosResultados = new ArrayList<>();

    private JTable tablaObjetos;
    private JTextField txtNombre;
    private JSpinner spnPeso;
    private JSpinner spnBeneficio;
    private JSpinner spnCapacidad;
    private JComboBox<ModoAlgoritmo> cmbAlgoritmo;
    private JCheckBox chkAnimar;
    private JSlider sldVelocidad;
    private JTextPane txtProceso;
    private JPanel pnlMochila;
    private JLabel lblObjetoActual;
    private JLabel lblPesoActual;
    private JLabel lblBeneficioActual;
    private JLabel lblEstado;
    private DefaultTableModel modeloResultados;
    private JList<String> listaSeleccionados;
    private JButton btnAgregar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnResolver;
    private JButton btnPausar;
    private JButton btnDetener;
    private JButton btnGuardarResultado;

    private TareaResolucion tareaActual;
    private ControlEjecucion controlActual;
    private int filaEnEdicion = -1;

    public MainFrame() {
        super("Mochila 0/1 - Recursividad, Backtracking y Seleccion Optima");
        construirInterfaz();
        configurarVentana();
        cargarEjemploInicial();
    }

    public static void aplicarEstiloGlobal() {
        FontUIResource fuente = new FontUIResource("SansSerif", Font.PLAIN, 14);
        Enumeration<Object> claves = UIManager.getDefaults().keys();
        while (claves.hasMoreElements()) {
            Object clave = claves.nextElement();
            Object valor = UIManager.get(clave);
            if (valor instanceof FontUIResource) {
                UIManager.put(clave, fuente);
            }
        }
        UIManager.put("OptionPane.messageFont", fuente);
        UIManager.put("OptionPane.buttonFont", fuente);
        UIManager.put("TableHeader.font", new FontUIResource("SansSerif", Font.BOLD, 14));
    }

    private void configurarVentana() {
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 720));
        setSize(1440, 880);
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });
    }

    private void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout(10, 10));
        raiz.setBackground(FONDO);
        raiz.setBorder(new EmptyBorder(10, 12, 10, 12));
        setContentPane(raiz);

        raiz.add(crearEncabezado(), BorderLayout.NORTH);

        JSplitPane divisionPrincipal = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, crearZonaObjetos(), crearZonaProceso());
        divisionPrincipal.setResizeWeight(0.40);
        divisionPrincipal.setDividerLocation(540);
        divisionPrincipal.setBorder(null);
        divisionPrincipal.setContinuousLayout(true);
        raiz.add(divisionPrincipal, BorderLayout.CENTER);
        raiz.add(crearBarraInferior(), BorderLayout.SOUTH);
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel(new BorderLayout(12, 4));
        panel.setBackground(AZUL_CLARO);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(156, 201, 228)),
                new EmptyBorder(10, 14, 10, 14)));

        JLabel titulo = new JLabel("PROBLEMA DE LA MOCHILA 0/1");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(new Color(20, 77, 115));

        JLabel subtitulo = new JLabel(
                "Recursividad + vuelta atras + seleccion de la mejor combinacion");
        subtitulo.setForeground(TEXTO);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 3));
        textos.setOpaque(false);
        textos.add(titulo);
        textos.add(subtitulo);
        panel.add(textos, BorderLayout.WEST);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        acciones.setOpaque(false);
        acciones.add(crearBoton("Cargar lista", AZUL, Color.WHITE, e -> cargarLista()));
        acciones.add(crearBoton("Guardar lista", VERDE, Color.WHITE, e -> guardarLista()));
        acciones.add(crearBoton("Nueva lista", NARANJA, Color.BLACK, e -> nuevaLista()));
        panel.add(acciones, BorderLayout.EAST);
        return panel;
    }

    private JPanel crearZonaObjetos() {
        JPanel zona = new JPanel(new BorderLayout(8, 8));
        zona.setBackground(FONDO);
        zona.add(crearPanelFormulario(), BorderLayout.NORTH);

        tablaObjetos = new JTable(modeloObjetos);
        tablaObjetos.setRowHeight(30);
        tablaObjetos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaObjetos.setGridColor(new Color(220, 228, 235));
        tablaObjetos.setSelectionBackground(AZUL_CLARO);
        tablaObjetos.setSelectionForeground(TEXTO);
        tablaObjetos.getColumnModel().getColumn(0).setPreferredWidth(45);
        tablaObjetos.getColumnModel().getColumn(1).setPreferredWidth(230);
        tablaObjetos.getColumnModel().getColumn(2).setPreferredWidth(80);
        tablaObjetos.getColumnModel().getColumn(3).setPreferredWidth(95);
        tablaObjetos.setDefaultRenderer(Integer.class, new RendererCentrado());
        tablaObjetos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaObjetos.getSelectedRow() >= 0) {
                cargarObjetoEnFormulario(tablaObjetos.getSelectedRow());
            }
        });

        JScrollPane scroll = new JScrollPane(tablaObjetos);
        scroll.setBorder(crearBordeTitulado("Objetos disponibles"));
        scroll.getViewport().setBackground(SUPERFICIE);
        zona.add(scroll, BorderLayout.CENTER);
        zona.add(crearPanelConfiguracion(), BorderLayout.SOUTH);
        return zona;
    }

    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(SUPERFICIE);
        panel.setBorder(crearBordeTitulado("Crear o editar objeto"));
        GridBagConstraints c = restricciones();

        txtNombre = new JTextField(16);
        spnPeso = new JSpinner(new SpinnerNumberModel(1, 1, 1_000_000, 1));
        spnBeneficio = new JSpinner(new SpinnerNumberModel(1, 0, 1_000_000, 1));

        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 0;
        panel.add(new JLabel("Nombre:"), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(txtNombre, c);

        c.gridx = 0;
        c.gridy = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Peso:"), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(spnPeso, c);

        c.gridx = 0;
        c.gridy = 2;
        c.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Beneficio:"), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(spnBeneficio, c);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        botones.setOpaque(false);
        btnAgregar = crearBoton("Agregar", VERDE, Color.WHITE, e -> agregarObjeto());
        btnActualizar = crearBoton("Actualizar", AZUL, Color.WHITE, e -> actualizarObjeto());
        btnEliminar = crearBoton("Eliminar", ROJO, Color.WHITE, e -> eliminarObjeto());
        JButton btnCancelar = crearBoton("Cancelar edicion",
                new Color(224, 230, 235), TEXTO, e -> limpiarFormulario());
        botones.add(btnAgregar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnCancelar);

        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(botones, c);
        actualizarEstadoEdicion();
        return panel;
    }

    private JPanel crearPanelConfiguracion() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(SUPERFICIE);
        panel.setBorder(crearBordeTitulado("Configuracion de la ejecucion"));
        GridBagConstraints c = restricciones();

        spnCapacidad = new JSpinner(new SpinnerNumberModel(10, 1, 10_000_000, 1));
        cmbAlgoritmo = new JComboBox<>(ModoAlgoritmo.values());
        cmbAlgoritmo.setSelectedItem(ModoAlgoritmo.BACKTRACKING_PODA);
        chkAnimar = new JCheckBox("Animar paso a paso", true);
        chkAnimar.setBackground(SUPERFICIE);
        sldVelocidad = new JSlider(0, 300, 35);
        sldVelocidad.setBackground(SUPERFICIE);
        sldVelocidad.setMajorTickSpacing(100);
        sldVelocidad.setPaintTicks(true);
        sldVelocidad.setToolTipText("0 = ejecucion inmediata; 300 = mas lenta");
        sldVelocidad.addChangeListener(e -> {
            if (controlActual != null) {
                controlActual.setDemoraMilisegundos(
                        chkAnimar.isSelected() ? sldVelocidad.getValue() : 0);
            }
        });
        chkAnimar.addActionListener(e -> {
            sldVelocidad.setEnabled(chkAnimar.isSelected());
            if (controlActual != null) {
                controlActual.setDemoraMilisegundos(
                        chkAnimar.isSelected() ? sldVelocidad.getValue() : 0);
            }
        });

        agregarCampo(panel, c, 0, "Capacidad:", spnCapacidad);
        agregarCampo(panel, c, 1, "Algoritmo:", cmbAlgoritmo);
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(chkAnimar, c);
        c.gridy = 3;
        panel.add(new JLabel("Velocidad (rapida  \u2190  \u2192  lenta):"), c);
        c.gridy = 4;
        panel.add(sldVelocidad, c);
        return panel;
    }

    private JPanel crearZonaProceso() {
        JPanel zona = new JPanel(new BorderLayout(8, 8));
        zona.setBackground(FONDO);
        zona.add(crearPanelEstadoVisual(), BorderLayout.NORTH);

        txtProceso = new JTextPane();
        txtProceso.setEditable(false);
        txtProceso.setBackground(SUPERFICIE);
        txtProceso.setForeground(TEXTO);
        txtProceso.setMargin(new Insets(8, 10, 8, 10));
        JScrollPane scrollProceso = new JScrollPane(txtProceso);
        scrollProceso.setBorder(crearBordeTitulado("Proceso logico del algoritmo"));

        JSplitPane division = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT, scrollProceso, crearPanelResultados());
        division.setResizeWeight(0.61);
        division.setDividerLocation(375);
        division.setBorder(null);
        division.setContinuousLayout(true);
        zona.add(division, BorderLayout.CENTER);
        zona.add(crearPanelConceptos(), BorderLayout.SOUTH);
        return zona;
    }

    private JPanel crearPanelEstadoVisual() {
        JPanel panel = new JPanel(new BorderLayout(10, 8));
        panel.setBackground(SUPERFICIE);
        panel.setBorder(crearBordeTitulado("Estado actual de la mochila"));

        JPanel indicadores = new JPanel(new GridLayout(1, 3, 8, 0));
        indicadores.setOpaque(false);
        lblObjetoActual = crearIndicador("Objeto: -", AZUL_CLARO);
        lblPesoActual = crearIndicador("Peso: 0", VERDE_CLARO);
        lblBeneficioActual = crearIndicador("Beneficio: 0", MORADO_CLARO);
        indicadores.add(lblObjetoActual);
        indicadores.add(lblPesoActual);
        indicadores.add(lblBeneficioActual);
        panel.add(indicadores, BorderLayout.NORTH);

        pnlMochila = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 5));
        pnlMochila.setBackground(new Color(250, 252, 254));
        pnlMochila.setBorder(BorderFactory.createLineBorder(BORDE));
        pnlMochila.setPreferredSize(new Dimension(200, 54));
        mostrarMochila(Collections.emptyList());
        panel.add(pnlMochila, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelResultados() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(SUPERFICIE);
        panel.setBorder(crearBordeTitulado("Mejor combinacion y comparacion"));

        modeloResultados = new DefaultTableModel(
                new Object[]{"Algoritmo", "Beneficio", "Peso", "Llamadas",
                    "Combinaciones", "Podas", "Tiempo (ms)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tablaResultados = new JTable(modeloResultados);
        tablaResultados.setRowHeight(27);
        tablaResultados.setGridColor(new Color(220, 228, 235));
        tablaResultados.getTableHeader().setReorderingAllowed(false);
        JScrollPane scrollTabla = new JScrollPane(tablaResultados);
        scrollTabla.setPreferredSize(new Dimension(400, 105));
        panel.add(scrollTabla, BorderLayout.CENTER);

        listaSeleccionados = new JList<>(new String[]{"Todavia no hay una solucion."});
        listaSeleccionados.setVisibleRowCount(3);
        listaSeleccionados.setBackground(new Color(250, 252, 254));
        JScrollPane scrollLista = new JScrollPane(listaSeleccionados);
        scrollLista.setBorder(crearBordeTitulado("Objetos de la solucion optima"));
        scrollLista.setPreferredSize(new Dimension(400, 90));
        panel.add(scrollLista, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelConceptos() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 8, 0));
        panel.setBackground(FONDO);
        panel.add(crearConcepto("RECURSIVIDAD",
                "La funcion se llama para evaluar el siguiente objeto.", AZUL_CLARO));
        panel.add(crearConcepto("BACKTRACKING",
                "Deshace una eleccion y explora otra posibilidad.", NARANJA_CLARO));
        panel.add(crearConcepto("SELECCION OPTIMA",
                "Conserva la combinacion con mayor beneficio.", VERDE_CLARO));
        return panel;
    }

    private JPanel crearBarraInferior() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setBackground(FONDO);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        acciones.setOpaque(false);
        btnResolver = crearBoton("Resolver", VERDE, Color.WHITE, e -> resolver());
        btnPausar = crearBoton("Pausar", NARANJA, Color.BLACK, e -> pausarContinuar());
        btnDetener = crearBoton("Detener", ROJO, Color.WHITE, e -> detener());
        btnGuardarResultado = crearBoton(
                "Guardar mejor combinacion", MORADO, Color.WHITE, e -> guardarResultado());
        JButton btnLimpiar = crearBoton(
                "Limpiar proceso", new Color(224, 230, 235), TEXTO, e -> limpiarProceso());
        JButton btnSalir = crearBoton("Salir", new Color(89, 100, 109),
                Color.WHITE, e -> salir());
        acciones.add(btnResolver);
        acciones.add(btnPausar);
        acciones.add(btnDetener);
        acciones.add(btnGuardarResultado);
        acciones.add(btnLimpiar);
        acciones.add(btnSalir);
        panel.add(acciones, BorderLayout.WEST);

        lblEstado = new JLabel("Listo para comenzar.");
        lblEstado.setFont(lblEstado.getFont().deriveFont(Font.BOLD));
        lblEstado.setForeground(AZUL);
        panel.add(lblEstado, BorderLayout.EAST);
        establecerEjecucionActiva(false);
        return panel;
    }

    private void agregarObjeto() {
        try {
            modeloObjetos.agregar(leerFormulario());
            limpiarFormulario();
            lblEstado.setText("Objeto agregado a la lista.");
        } catch (IllegalArgumentException ex) {
            advertir(ex.getMessage());
        }
    }

    private void actualizarObjeto() {
        if (filaEnEdicion < 0) {
            advertir("Seleccione primero un objeto de la tabla.");
            return;
        }
        try {
            modeloObjetos.actualizar(filaEnEdicion, leerFormulario());
            limpiarFormulario();
            lblEstado.setText("Objeto actualizado.");
        } catch (IllegalArgumentException ex) {
            advertir(ex.getMessage());
        }
    }

    private void eliminarObjeto() {
        int fila = tablaObjetos.getSelectedRow();
        if (fila < 0) {
            advertir("Seleccione el objeto que desea eliminar.");
            return;
        }
        modeloObjetos.eliminar(fila);
        limpiarFormulario();
        lblEstado.setText("Objeto eliminado.");
    }

    private ObjetoMochila leerFormulario() {
        return new ObjetoMochila(
                txtNombre.getText(),
                ((Number) spnPeso.getValue()).intValue(),
                ((Number) spnBeneficio.getValue()).intValue());
    }

    private void cargarObjetoEnFormulario(int fila) {
        ObjetoMochila objeto = modeloObjetos.getObjeto(fila);
        filaEnEdicion = fila;
        txtNombre.setText(objeto.getNombre());
        spnPeso.setValue(objeto.getPeso());
        spnBeneficio.setValue(objeto.getBeneficio());
        actualizarEstadoEdicion();
    }

    private void limpiarFormulario() {
        filaEnEdicion = -1;
        tablaObjetos.clearSelection();
        txtNombre.setText("");
        spnPeso.setValue(1);
        spnBeneficio.setValue(1);
        actualizarEstadoEdicion();
        txtNombre.requestFocusInWindow();
    }

    private void actualizarEstadoEdicion() {
        if (btnAgregar == null) {
            return;
        }
        btnAgregar.setEnabled(filaEnEdicion < 0);
        btnActualizar.setEnabled(filaEnEdicion >= 0);
        btnEliminar.setEnabled(filaEnEdicion >= 0);
    }

    private void cargarLista() {
        JFileChooser selector = crearSelector("Cargar lista de objetos");
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            DatosArchivo datos = archivoObjetos.cargar(selector.getSelectedFile().toPath());
            Object[] opciones = {"Reemplazar lista", "Agregar a la lista", "Cancelar"};
            int eleccion = JOptionPane.showOptionDialog(
                    this,
                    "Se encontraron " + datos.getObjetos().size()
                            + " objetos. ¿Como desea cargarlos?",
                    "Cargar lista",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    opciones,
                    opciones[0]);
            if (eleccion == 0) {
                modeloObjetos.reemplazarTodos(datos.getObjetos());
            } else if (eleccion == 1) {
                for (ObjetoMochila objeto : datos.getObjetos()) {
                    modeloObjetos.agregar(objeto);
                }
            } else {
                return;
            }
            if (datos.getCapacidad() != null && datos.getCapacidad() > 0) {
                spnCapacidad.setValue(datos.getCapacidad());
            }
            limpiarFormulario();
            lblEstado.setText("Lista cargada correctamente.");
        } catch (IOException ex) {
            mostrarError("No se pudo cargar el archivo:\n" + ex.getMessage());
        }
    }

    private void guardarLista() {
        if (modeloObjetos.getRowCount() == 0) {
            advertir("No hay objetos para guardar.");
            return;
        }
        JFileChooser selector = crearSelector("Guardar lista de objetos");
        selector.setSelectedFile(new File("objetos_mochila.txt"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path ruta = asegurarExtensionTxt(selector.getSelectedFile()).toPath();
        try {
            archivoObjetos.guardar(
                    ruta,
                    modeloObjetos.getObjetos(),
                    ((Number) spnCapacidad.getValue()).intValue());
            lblEstado.setText("Lista guardada en " + ruta.getFileName() + ".");
        } catch (IOException ex) {
            mostrarError("No se pudo guardar la lista:\n" + ex.getMessage());
        }
    }

    private void nuevaLista() {
        if (!confirmar("Se eliminaran los objetos y resultados actuales. ¿Continuar?")) {
            return;
        }
        detener();
        modeloObjetos.limpiar();
        limpiarFormulario();
        limpiarProcesoSinConfirmar();
        spnCapacidad.setValue(10);
        lblEstado.setText("Nueva lista preparada.");
    }

    private void resolver() {
        if (tareaActual != null && !tareaActual.isDone()) {
            advertir("Ya existe una ejecucion en curso.");
            return;
        }
        if (modeloObjetos.getRowCount() == 0) {
            advertir("Agregue o cargue al menos un objeto.");
            return;
        }
        if (modeloObjetos.getRowCount() > 24
                && !confirmar("La busqueda puede crecer como 2^n y hay mas de 24 objetos."
                        + "\n¿Desea continuar?")) {
            return;
        }

        limpiarProcesoSinConfirmar();
        int demora = chkAnimar.isSelected() ? sldVelocidad.getValue() : 0;
        controlActual = new ControlEjecucion(demora);
        ModoAlgoritmo modo = (ModoAlgoritmo) cmbAlgoritmo.getSelectedItem();
        int capacidad = ((Number) spnCapacidad.getValue()).intValue();
        tareaActual = new TareaResolucion(modeloObjetos.getObjetos(), capacidad, modo);
        establecerEjecucionActiva(true);
        lblEstado.setText("Ejecutando " + modo + "...");
        agregarLinea("=== INICIO DE LA EJECUCION ===", MORADO, true);
        tareaActual.execute();
    }

    private void pausarContinuar() {
        if (controlActual == null) {
            return;
        }
        boolean pausar = !controlActual.isPausado();
        controlActual.setPausado(pausar);
        btnPausar.setText(pausar ? "Continuar" : "Pausar");
        lblEstado.setText(pausar ? "Ejecucion pausada." : "Ejecucion reanudada.");
    }

    private void detener() {
        if (controlActual != null) {
            controlActual.cancelar();
        }
        if (tareaActual != null && !tareaActual.isDone()) {
            tareaActual.cancel(true);
            lblEstado.setText("Deteniendo la ejecucion...");
        }
    }

    private void guardarResultado() {
        if (ultimosResultados.isEmpty()) {
            advertir("Primero debe resolver el problema.");
            return;
        }
        JFileChooser selector = crearSelector("Guardar mejor combinacion");
        selector.setSelectedFile(new File("resultado_mochila.txt"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path ruta = asegurarExtensionTxt(selector.getSelectedFile()).toPath();
        try {
            archivoObjetos.guardarResultado(
                    ruta,
                    ((Number) spnCapacidad.getValue()).intValue(),
                    modeloObjetos.getObjetos(),
                    ultimosResultados);
            lblEstado.setText("Resultado guardado en " + ruta.getFileName() + ".");
        } catch (IOException ex) {
            mostrarError("No se pudo guardar el resultado:\n" + ex.getMessage());
        }
    }

    private void limpiarProceso() {
        if (tareaActual != null && !tareaActual.isDone()) {
            advertir("Detenga la ejecucion antes de limpiar el proceso.");
            return;
        }
        limpiarProcesoSinConfirmar();
        lblEstado.setText("Proceso y resultados limpiados.");
    }

    private void limpiarProcesoSinConfirmar() {
        ultimosResultados.clear();
        if (txtProceso != null) {
            txtProceso.setText("");
        }
        if (modeloResultados != null) {
            modeloResultados.setRowCount(0);
        }
        if (listaSeleccionados != null) {
            listaSeleccionados.setListData(new String[]{"Todavia no hay una solucion."});
        }
        if (lblObjetoActual != null) {
            lblObjetoActual.setText("Objeto: -");
            lblObjetoActual.setBackground(AZUL_CLARO);
            lblPesoActual.setText("Peso: 0");
            lblBeneficioActual.setText("Beneficio: 0");
            mostrarMochila(Collections.emptyList());
        }
    }

    private void procesarEvento(EventoAlgoritmo evento) {
        Color color = colorEvento(evento.getTipo());
        boolean negrita = evento.getTipo() == TipoEvento.MEJOR_SOLUCION
                || evento.getTipo() == TipoEvento.PODA
                || evento.getTipo() == TipoEvento.INICIO
                || evento.getTipo() == TipoEvento.FIN;
        String sangria = repetir("  ", Math.min(evento.getProfundidad(), 10));
        agregarLinea(sangria + evento.getMensaje(), color, negrita);

        lblObjetoActual.setText("Objeto: "
                + (evento.getObjeto() == null ? "-" : evento.getObjeto().getNombre()));
        lblObjetoActual.setBackground(colorClaroEvento(evento.getTipo()));
        lblPesoActual.setText("Peso: " + evento.getPesoActual()
                + " / " + spnCapacidad.getValue());
        lblBeneficioActual.setText("Beneficio: " + evento.getBeneficioActual());
        mostrarMochila(evento.getSeleccionActual());
    }

    private void mostrarResultados(List<ResultadoMochila> resultados) {
        ultimosResultados.clear();
        ultimosResultados.addAll(resultados);
        modeloResultados.setRowCount(0);
        for (ResultadoMochila resultado : resultados) {
            modeloResultados.addRow(new Object[]{
                resultado.getAlgoritmo(),
                resultado.getBeneficioTotal(),
                resultado.getPesoTotal(),
                resultado.getLlamadasRecursivas(),
                resultado.getCombinacionesEvaluadas(),
                resultado.getRamasPodadas(),
                String.format("%.4f", resultado.getTiempoMilisegundos())
            });
        }

        ResultadoMochila mejor = resultados.stream()
                .max((a, b) -> Integer.compare(a.getBeneficioTotal(), b.getBeneficioTotal()))
                .orElse(null);
        if (mejor != null) {
            List<String> filas = new ArrayList<>();
            for (ObjetoMochila objeto : mejor.getSeleccionados()) {
                filas.add(objeto.getNombre() + "  |  peso: " + objeto.getPeso()
                        + "  |  beneficio: " + objeto.getBeneficio());
            }
            if (filas.isEmpty()) {
                filas.add("(No se seleccionaron objetos)");
            }
            listaSeleccionados.setListData(filas.toArray(new String[0]));
            mostrarMochila(mejor.getSeleccionados());
            lblPesoActual.setText("Peso optimo: " + mejor.getPesoTotal()
                    + " / " + spnCapacidad.getValue());
            lblBeneficioActual.setText("Beneficio maximo: " + mejor.getBeneficioTotal());
        }
    }

    private void mostrarMochila(List<ObjetoMochila> seleccion) {
        pnlMochila.removeAll();
        if (seleccion.isEmpty()) {
            JLabel vacia = new JLabel("Mochila vacia");
            vacia.setForeground(new Color(102, 113, 122));
            pnlMochila.add(vacia);
        } else {
            for (ObjetoMochila objeto : seleccion) {
                JLabel etiqueta = new JLabel(objeto.getNombre() + " (" + objeto.getPeso() + ")");
                etiqueta.setOpaque(true);
                etiqueta.setBackground(VERDE_CLARO);
                etiqueta.setForeground(new Color(25, 91, 56));
                etiqueta.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(121, 193, 151)),
                        new EmptyBorder(4, 7, 4, 7)));
                pnlMochila.add(etiqueta);
            }
        }
        pnlMochila.revalidate();
        pnlMochila.repaint();
    }

    private void agregarLinea(String texto, Color color, boolean negrita) {
        StyledDocument documento = txtProceso.getStyledDocument();
        SimpleAttributeSet estilo = new SimpleAttributeSet();
        StyleConstants.setForeground(estilo, color);
        StyleConstants.setBold(estilo, negrita);
        StyleConstants.setFontSize(estilo, 14);
        try {
            if (documento.getLength() > 150_000) {
                documento.remove(0, 30_000);
            }
            documento.insertString(documento.getLength(), texto + "\n", estilo);
            txtProceso.setCaretPosition(documento.getLength());
        } catch (BadLocationException ignored) {
            // El documento solo se modifica desde el hilo de eventos de Swing.
        }
    }

    private void establecerEjecucionActiva(boolean activa) {
        if (btnResolver == null) {
            return;
        }
        btnResolver.setEnabled(!activa);
        btnPausar.setEnabled(activa);
        btnDetener.setEnabled(activa);
        btnGuardarResultado.setEnabled(!activa && !ultimosResultados.isEmpty());
        btnPausar.setText("Pausar");
        tablaObjetos.setEnabled(!activa);
        btnAgregar.setEnabled(!activa && filaEnEdicion < 0);
        btnActualizar.setEnabled(!activa && filaEnEdicion >= 0);
        btnEliminar.setEnabled(!activa && filaEnEdicion >= 0);
        cmbAlgoritmo.setEnabled(!activa);
        spnCapacidad.setEnabled(!activa);
    }

    private void salir() {
        if (!confirmar("¿Desea cerrar el programa?")) {
            return;
        }
        detener();
        dispose();
    }

    private void cargarEjemploInicial() {
        modeloObjetos.agregar(new ObjetoMochila("Laptop", 3, 4));
        modeloObjetos.agregar(new ObjetoMochila("Camara", 2, 3));
        modeloObjetos.agregar(new ObjetoMochila("Libro", 4, 5));
        modeloObjetos.agregar(new ObjetoMochila("Botella", 1, 1));
        spnCapacidad.setValue(5);
    }

    private JButton crearBoton(
            String texto,
            Color fondo,
            Color frente,
            java.awt.event.ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.setUI(new BasicButtonUI());
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setFocusPainted(false);
        boton.setBorderPainted(true);
        boton.setBackground(fondo);
        boton.setForeground(frente);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(fondo.darker()),
                new EmptyBorder(7, 11, 7, 11)));
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        boton.addActionListener(accion);
        return boton;
    }

    private JLabel crearIndicador(String texto, Color fondo) {
        JLabel etiqueta = new JLabel(texto, SwingConstants.CENTER);
        etiqueta.setOpaque(true);
        etiqueta.setBackground(fondo);
        etiqueta.setForeground(TEXTO);
        etiqueta.setFont(etiqueta.getFont().deriveFont(Font.BOLD));
        etiqueta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(7, 8, 7, 8)));
        return etiqueta;
    }

    private JPanel crearConcepto(String titulo, String descripcion, Color fondo) {
        JPanel panel = new JPanel(new BorderLayout(2, 3));
        panel.setBackground(fondo);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(7, 9, 7, 9)));
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD));
        lblTitulo.setForeground(TEXTO);
        JLabel lblDescripcion = new JLabel("<html>" + descripcion + "</html>");
        lblDescripcion.setFont(lblDescripcion.getFont().deriveFont(12f));
        lblDescripcion.setForeground(TEXTO);
        panel.add(lblTitulo, BorderLayout.NORTH);
        panel.add(lblDescripcion, BorderLayout.CENTER);
        return panel;
    }

    private TitledBorder crearBordeTitulado(String titulo) {
        TitledBorder borde = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDE), titulo);
        borde.setTitleFont(new Font("SansSerif", Font.BOLD, 14));
        borde.setTitleColor(new Color(42, 75, 96));
        return borde;
    }

    private GridBagConstraints restricciones() {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 5, 4, 5);
        c.anchor = GridBagConstraints.WEST;
        return c;
    }

    private void agregarCampo(
            JPanel panel,
            GridBagConstraints c,
            int fila,
            String etiqueta,
            Component campo) {
        c.gridx = 0;
        c.gridy = fila;
        c.gridwidth = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(etiqueta), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(campo, c);
    }

    private JFileChooser crearSelector(String titulo) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle(titulo);
        selector.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Archivos de texto (*.txt)", "txt"));
        return selector;
    }

    private File asegurarExtensionTxt(File archivo) {
        return archivo.getName().toLowerCase().endsWith(".txt")
                ? archivo
                : new File(archivo.getParentFile(), archivo.getName() + ".txt");
    }

    private boolean confirmar(String mensaje) {
        return JOptionPane.showConfirmDialog(
                this, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE)
                == JOptionPane.YES_OPTION;
    }

    private void advertir(String mensaje) {
        JOptionPane.showMessageDialog(
                this, mensaje, "Atencion", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private String repetir(String texto, int veces) {
        StringBuilder resultado = new StringBuilder();
        for (int i = 0; i < veces; i++) {
            resultado.append(texto);
        }
        return resultado.toString();
    }

    private Color colorEvento(TipoEvento tipo) {
        switch (tipo) {
            case INCLUIR:
                return VERDE;
            case EXCLUIR:
                return new Color(173, 91, 15);
            case PODA:
                return ROJO;
            case MEJOR_SOLUCION:
                return MORADO;
            case BACKTRACKING:
                return new Color(91, 103, 112);
            case INICIO:
            case FIN:
                return new Color(24, 86, 128);
            default:
                return AZUL;
        }
    }

    private Color colorClaroEvento(TipoEvento tipo) {
        switch (tipo) {
            case INCLUIR:
            case MEJOR_SOLUCION:
                return VERDE_CLARO;
            case EXCLUIR:
            case BACKTRACKING:
                return NARANJA_CLARO;
            case PODA:
                return ROJO_CLARO;
            default:
                return AZUL_CLARO;
        }
    }

    private final class TareaResolucion
            extends SwingWorker<List<ResultadoMochila>, EventoAlgoritmo> {
        private final List<ObjetoMochila> objetos;
        private final int capacidad;
        private final ModoAlgoritmo modo;

        private TareaResolucion(
                List<ObjetoMochila> objetos,
                int capacidad,
                ModoAlgoritmo modo) {
            this.objetos = objetos;
            this.capacidad = capacidad;
            this.modo = modo;
        }

        @Override
        protected List<ResultadoMochila> doInBackground() {
            List<ResultadoMochila> resultados = new ArrayList<>();
            if (modo == ModoAlgoritmo.COMPARAR) {
                resultados.add(solucionador.resolver(
                        objetos, capacidad, ModoAlgoritmo.RECURSIVO_EXHAUSTIVO,
                        this::publicar, controlActual));
                if (!controlActual.isCancelado()) {
                    publicar(new EventoAlgoritmo(
                            TipoEvento.INICIO,
                            "----- SEGUNDO ALGORITMO DE LA COMPARACION -----",
                            null, 0, 0, 0, Collections.emptyList()));
                    resultados.add(solucionador.resolver(
                            objetos, capacidad, ModoAlgoritmo.BACKTRACKING_PODA,
                            this::publicar, controlActual));
                }
            } else {
                resultados.add(solucionador.resolver(
                        objetos, capacidad, modo, this::publicar, controlActual));
            }
            return resultados;
        }

        private void publicar(EventoAlgoritmo evento) {
            publish(evento);
        }

        @Override
        protected void process(List<EventoAlgoritmo> eventos) {
            for (EventoAlgoritmo evento : eventos) {
                procesarEvento(evento);
            }
        }

        @Override
        protected void done() {
            establecerEjecucionActiva(false);
            try {
                if (isCancelled() || controlActual.isCancelado()) {
                    agregarLinea("=== EJECUCION DETENIDA ===", ROJO, true);
                    lblEstado.setText("Ejecucion detenida.");
                } else {
                    List<ResultadoMochila> resultados = get();
                    mostrarResultados(resultados);
                    agregarLinea("=== SOLUCION ENCONTRADA ===", VERDE, true);
                    lblEstado.setText("Proceso finalizado correctamente.");
                    btnGuardarResultado.setEnabled(true);
                }
            } catch (CancellationException ex) {
                lblEstado.setText("Ejecucion detenida.");
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                mostrarError("La ejecucion fue interrumpida.");
            } catch (ExecutionException ex) {
                mostrarError("No se pudo resolver el problema:\n"
                        + ex.getCause().getMessage());
                lblEstado.setText("Ocurrio un error.");
            } finally {
                btnPausar.setText("Pausar");
                controlActual = null;
            }
        }
    }

    private static final class RendererCentrado extends DefaultTableCellRenderer {
        private RendererCentrado() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }
    }
}
