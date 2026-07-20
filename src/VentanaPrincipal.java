// package view; // Descomenta esto si tu clase está en el paquete 'view'





import java.sql.Connection;

import java.sql.PreparedStatement;

import java.sql.ResultSet;

import java.sql.SQLException;

import java.awt.*;

import java.awt.event.KeyAdapter;

import java.awt.event.KeyEvent;

import javax.swing.*;

import javax.swing.border.EmptyBorder;

import javax.swing.border.TitledBorder;

import javax.swing.table.DefaultTableModel;



public class VentanaPrincipal extends JFrame {



    // Variable para recordar el código original antes de modificarlo

    private String codigoOriginal = "";



    // Componentes originales de la interfaz

    private JTextField txtCodigo, txtNombre, txtPrecio, txtStock, txtBuscar;

    private JButton btnAgregar, btnModificar, btnEliminar, btnLimpiar, btnBuscar;

    private JTable tablaProductos;



    public VentanaPrincipal() {

        initComponents();

        actualizarTabla();

        buscadorTiempoReal();

        alertaStock();

    }



    private void initComponents() {

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setTitle("Gestión de Productos - Panel de Control");

        setSize(900, 650);

        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        ((JPanel) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));



        // ==================== PANEL SUPERIOR (FORMULARIO) ====================

        // Cambiamos el diseño para que esté arriba en lugar de un lado

        JPanel panelArriba = new JPanel(new GridLayout(2, 4, 15, 10));

        panelArriba.setBorder(BorderFactory.createTitledBorder(

                BorderFactory.createLineBorder(Color.GRAY), "Datos del Producto",

                TitledBorder.CENTER, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14)));



        txtCodigo = new JTextField();

        txtNombre = new JTextField();

        txtPrecio = new JTextField();

        txtStock = new JTextField();



        panelArriba.add(new JLabel("Código de Barras:", SwingConstants.CENTER));

        panelArriba.add(new JLabel("Nombre:", SwingConstants.CENTER));

        panelArriba.add(new JLabel("Precio ($):", SwingConstants.CENTER));

        panelArriba.add(new JLabel("Stock Inicial:", SwingConstants.CENTER));



        panelArriba.add(txtCodigo);

        panelArriba.add(txtNombre);

        panelArriba.add(txtPrecio);

        panelArriba.add(txtStock);



        // ==================== PANEL DERECHO (BOTONES) ====================

        // Botones agrupados a la derecha

        JPanel panelDerecha = new JPanel(new GridLayout(5, 1, 10, 15));

        panelDerecha.setBorder(new EmptyBorder(20, 10, 20, 10));



        btnAgregar = new JButton("Agregar");

        btnModificar = new JButton("Modificar");

        btnEliminar = new JButton("Eliminar");

        btnLimpiar = new JButton("Limpiar Campos");



        Cursor cursorMano = new Cursor(Cursor.HAND_CURSOR);

        JButton[] botones = {btnAgregar, btnModificar, btnEliminar, btnLimpiar};

        for (JButton b : botones) {

            b.setCursor(cursorMano);

            b.setFont(new Font("Segoe UI", Font.BOLD, 12));

            panelDerecha.add(b);

        }



        // ==================== PANEL CENTRAL (TABLA) ====================

        tablaProductos = new JTable();

        tablaProductos.setRowHeight(28);

        tablaProductos.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        tablaProductos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        tablaProductos.getTableHeader().setBackground(new Color(220, 220, 220));

        JScrollPane scrollTabla = new JScrollPane(tablaProductos);



        // ==================== PANEL INFERIOR (BÚSQUEDA) ====================

        // El buscador ahora se encuentra en la parte de abajo

        JPanel panelAbajo = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        panelAbajo.setBorder(BorderFactory.createTitledBorder("Buscador de Inventario"));

        

        txtBuscar = new JTextField(25);

        btnBuscar = new JButton("Buscar");

        btnBuscar.setCursor(cursorMano);



        panelAbajo.add(new JLabel("Buscar (Código/Nombre):"));

        panelAbajo.add(txtBuscar);

        panelAbajo.add(btnBuscar);



        // ==================== AGREGAR TODO A LA VENTANA ====================

        add(panelArriba, BorderLayout.NORTH);

        add(scrollTabla, BorderLayout.CENTER);

        add(panelDerecha, BorderLayout.EAST);

        add(panelAbajo, BorderLayout.SOUTH);



        // ==================== ASIGNACIÓN DE EVENTOS ====================

        btnBuscar.addActionListener(this::btnBuscarActionPerformed);

        btnAgregar.addActionListener(this::btnAgregarActionPerformed);

        btnModificar.addActionListener(this::btnModificarActionPerformed);

        btnEliminar.addActionListener(this::btnEliminarActionPerformed);

        btnLimpiar.addActionListener(e -> limpiarCampos());



        tablaProductos.addMouseListener(new java.awt.event.MouseAdapter() {

            public void mouseClicked(java.awt.event.MouseEvent evt) {

                tablaProductosMouseClicked(evt);

            }

        });

    }



    // ===================== MÉTODOS ORIGINALES MANTENIDOS =====================

    

    private DefaultTableModel getModeloTabla() {

        String[] columnas = {"Código", "Nombre", "Precio ($)", "Stock"};

        return new DefaultTableModel(null, columnas) {

            @Override

            public boolean isCellEditable(int row, int column) {

                return false; 

            }

        };

    }



    private void actualizarTabla() {

        DefaultTableModel modelo = getModeloTabla();

        try (Connection con = Conexion.conectar()) {

            if (con == null) return;

            String sql = "SELECT codigo_barra, nombre, precio, stock FROM productos";

            PreparedStatement pst = con.prepareStatement(sql);

            ResultSet rs = pst.executeQuery();



            while (rs.next()) {

                modelo.addRow(new Object[]{

                    rs.getString("codigo_barra"),

                    rs.getString("nombre"),

                    rs.getDouble("precio"),

                    rs.getInt("stock")

                });

            }

            tablaProductos.setModel(modelo);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this, "Error al cargar tabla: " + e.getMessage());

        }

    }



    private void buscadorTiempoReal() {

        txtBuscar.addKeyListener(new KeyAdapter() {

            @Override

            public void keyReleased(KeyEvent e) {

                filtrar(txtBuscar.getText());

            }

        });

    }



    private void filtrar(String texto) {

        DefaultTableModel modelo = getModeloTabla();

        try (Connection con = Conexion.conectar()) {

            if (con == null) return;

            String sql = "SELECT * FROM productos WHERE nombre LIKE ? OR codigo_barra LIKE ?";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, "%" + texto + "%");

            pst.setString(2, "%" + texto + "%");

            ResultSet rs = pst.executeQuery();



            while (rs.next()) {

                modelo.addRow(new Object[]{

                    rs.getString("codigo_barra"),

                    rs.getString("nombre"),

                    rs.getDouble("precio"),

                    rs.getInt("stock")

                });

            }

            tablaProductos.setModel(modelo);

        } catch (SQLException e) {

            System.out.println("Error en filtro: " + e.getMessage());

        }

    }



    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {

        String textoBusqueda = txtBuscar.getText().trim();

        if (textoBusqueda.isEmpty()) {

            actualizarTabla(); 

            return;

        }

        

        filtrar(textoBusqueda);

        

        if (tablaProductos.getRowCount() == 0) {

            JOptionPane.showMessageDialog(this, "No se encontraron productos con: '" + textoBusqueda + "'");

        } else {

            tablaProductos.setRowSelectionInterval(0, 0);

            

            codigoOriginal = tablaProductos.getValueAt(0, 0).toString();

            txtCodigo.setText(tablaProductos.getValueAt(0, 0).toString());

            txtNombre.setText(tablaProductos.getValueAt(0, 1).toString());

            txtPrecio.setText(tablaProductos.getValueAt(0, 2).toString());

            txtStock.setText(tablaProductos.getValueAt(0, 3).toString());

        }

    }



    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {

        String codigo = txtCodigo.getText().trim();

        String nombre = txtNombre.getText().trim();

        String precioStr = txtPrecio.getText().trim();

        String stockStr = txtStock.getText().trim();



        if (codigo.isEmpty() || nombre.isEmpty() || precioStr.isEmpty() || stockStr.isEmpty()) {

            JOptionPane.showMessageDialog(this, "Por favor, llene todos los campos.");

            return;

        }



        String sql = "INSERT INTO productos(codigo_barra, nombre, precio, stock) VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.conectar();

             PreparedStatement pst = con.prepareStatement(sql)) {



            pst.setString(1, codigo);

            pst.setString(2, nombre);

            pst.setDouble(3, Double.parseDouble(precioStr));

            pst.setInt(4, Integer.parseInt(stockStr));



            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "¡Producto agregado con éxito!");

            actualizarTabla();

            limpiarCampos();



        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this, "El precio y el stock deben ser números válidos.", "Error de Formato", JOptionPane.ERROR_MESSAGE);

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {

                JOptionPane.showMessageDialog(this, 

                    "Error: El código de barras ya le pertenece a otro producto.", 

                    "Código Duplicado", JOptionPane.WARNING_MESSAGE);

            } else {

                JOptionPane.showMessageDialog(this, "Error al agregar: " + e.getMessage(), "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);

            }

        }

    }



    private void btnModificarActionPerformed(java.awt.event.ActionEvent evt) {

        String codigoNuevo = txtCodigo.getText().trim();

        String nombre = txtNombre.getText().trim();

        String precioStr = txtPrecio.getText().trim();

        String stockStr = txtStock.getText().trim();



        if (codigoOriginal.isEmpty()) {

            JOptionPane.showMessageDialog(this, "Por favor, seleccione un producto de la tabla antes de modificar.");

            return;

        }



        int confirmacion = JOptionPane.showConfirmDialog(this, 

            "¿Seguro que desea modificar este producto?", "Confirmar Modificación", JOptionPane.YES_NO_OPTION);



        if (confirmacion != JOptionPane.YES_OPTION) {

            return;

        }



        String sql = "UPDATE productos SET codigo_barra=?, nombre=?, precio=?, stock=? WHERE codigo_barra=?";

        try (Connection con = Conexion.conectar();

             PreparedStatement pst = con.prepareStatement(sql)) {



            pst.setString(1, codigoNuevo);

            pst.setString(2, nombre);

            pst.setDouble(3, Double.parseDouble(precioStr));

            pst.setInt(4, Integer.parseInt(stockStr));

            pst.setString(5, codigoOriginal);



            int filas = pst.executeUpdate();

            if (filas > 0) {

                JOptionPane.showMessageDialog(this, "¡Producto modificado con éxito!");

                actualizarTabla();

                limpiarCampos();

            }



        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this, "El precio y el stock deben ser números válidos.", "Error de Formato", JOptionPane.ERROR_MESSAGE);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this, "Error al modificar: " + e.getMessage());

        }

    }



    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {

        String codigo = codigoOriginal.isEmpty() ? txtCodigo.getText().trim() : codigoOriginal;



        if (codigo.isEmpty()) {

            JOptionPane.showMessageDialog(this, "Seleccione en la tabla el producto que desea eliminar.");

            return;

        }



        int confirmacion = JOptionPane.showConfirmDialog(this, 

            "¿Seguro que desea eliminar este producto?", "Confirmar eliminación", JOptionPane.YES_NO_OPTION);



        if (confirmacion == JOptionPane.YES_OPTION) {

            String sql = "DELETE FROM productos WHERE codigo_barra=?";

            try (Connection con = Conexion.conectar();

                 PreparedStatement pst = con.prepareStatement(sql)) {



                pst.setString(1, codigo);

                if (pst.executeUpdate() > 0) {

                    JOptionPane.showMessageDialog(this, "¡Producto eliminado con éxito!");

                    actualizarTabla();

                    limpiarCampos();

                }

            } catch (SQLException e) {

                JOptionPane.showMessageDialog(this, "Error al eliminar: " + e.getMessage());

            }

        }

    }



    private void tablaProductosMouseClicked(java.awt.event.MouseEvent evt) {

        int fila = tablaProductos.getSelectedRow();

        if (fila >= 0) {

            codigoOriginal = tablaProductos.getValueAt(fila, 0).toString();

            txtCodigo.setText(tablaProductos.getValueAt(fila, 0).toString());

            txtNombre.setText(tablaProductos.getValueAt(fila, 1).toString());

            txtPrecio.setText(tablaProductos.getValueAt(fila, 2).toString());

            txtStock.setText(tablaProductos.getValueAt(fila, 3).toString());

        }

    }



    private void limpiarCampos() {

        codigoOriginal = "";

        txtCodigo.setText("");

        txtNombre.setText("");

        txtPrecio.setText("");

        txtStock.setText("");

        txtBuscar.setText(""); 

        actualizarTabla();     

    }



    private void alertaStock() {

        try (Connection con = Conexion.conectar()) {

            if (con == null) return;

            String sql = "SELECT nombre, stock FROM productos WHERE stock < 5";

            PreparedStatement pst = con.prepareStatement(sql);

            ResultSet rs = pst.executeQuery();



            StringBuilder alertas = new StringBuilder();

            boolean hayAlertas = false;

            while (rs.next()) {

                hayAlertas = true;

                alertas.append("- ").append(rs.getString("nombre"))

                       .append(" (Stock: ").append(rs.getInt("stock")).append(")\n");

            }



            if (hayAlertas) {

                JOptionPane.showMessageDialog(this, 

                    "¡Atención! Los siguientes productos tienen stock bajo:\n\n" + alertas.toString(),

                    "Alerta de Inventario", JOptionPane.WARNING_MESSAGE);

            }

        } catch (SQLException e) {

            System.out.println("Error al comprobar stock: " + e.getMessage());

        }

    }



    public static void main(String[] args) {

        try {

            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"); // Tema moderno

        } catch (Exception ex) {

            System.err.println("No se pudo cargar el tema visual.");

        }

        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));

    }

} 

