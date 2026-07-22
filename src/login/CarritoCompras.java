
package login;

import javax.swing.JOptionPane;

import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import sistema_venta_electronico.dbConecction;



public class CarritoCompras extends javax.swing.JFrame {

private DefaultTableModel modeloCarrito;

public CarritoCompras() {
    initComponents();
    setLocationRelativeTo(null);
    configurarCarrito();
   
    
}

            private void configurarCarrito() {
    modeloCarrito = new DefaultTableModel(
        new Object[]{"Producto", "Cantidad", "Precio", "Subtotal"}, 0
    ) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return columna == 1; // Solo permite modificar la cantidad
        }

        @Override
        public Class<?> getColumnClass(int columna) {
            switch (columna) {
                case 1:
                    return Integer.class;
                case 2:
                case 3:
                    return Double.class;
                default:
                    return String.class;
            }
        }
    };

    tblCarrito.setModel(modeloCarrito);
    txtTotal.setEditable(false);
    txtTotal.setText("S/ 0.00");

    modeloCarrito.addTableModelListener(e -> {
        if (e.getColumn() == 1) {
            actualizarSubtotal(e.getFirstRow());
        }
    });
}

public void agregarProducto(String producto, int cantidad, double precio) {
    if (cantidad <= 0 || precio < 0) {
        JOptionPane.showMessageDialog(
            this,
            "La cantidad y el precio no son válidos.",
            "Datos incorrectos",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    // Si el producto ya existe, aumenta su cantidad
    for (int fila = 0; fila < modeloCarrito.getRowCount(); fila++) {
        String productoActual = modeloCarrito.getValueAt(fila, 0).toString();

        if (productoActual.equalsIgnoreCase(producto)) {
            int cantidadActual = ((Number)
                modeloCarrito.getValueAt(fila, 1)).intValue();

            int nuevaCantidad = cantidadActual + cantidad;

            modeloCarrito.setValueAt(nuevaCantidad, fila, 1);
            modeloCarrito.setValueAt(
                nuevaCantidad * precio, fila, 3
            );

            calcularTotal();
            return;
        }
    }

    double subtotal = cantidad * precio;

    modeloCarrito.addRow(new Object[]{
        producto,
        cantidad,
        precio,
        subtotal
    });

    calcularTotal();
}

private void actualizarSubtotal(int fila) {
    if (fila < 0 || fila >= modeloCarrito.getRowCount()) {
        return;
    }

    try {
        int cantidad = ((Number)
            modeloCarrito.getValueAt(fila, 1)).intValue();

        double precio = ((Number)
            modeloCarrito.getValueAt(fila, 2)).doubleValue();

        if (cantidad <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "La cantidad debe ser mayor que cero."
            );

            modeloCarrito.setValueAt(1, fila, 1);
            cantidad = 1;
        }

        modeloCarrito.setValueAt(cantidad * precio, fila, 3);
        calcularTotal();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(
            this,
            "Ingrese una cantidad válida.",
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}

private void calcularTotal() {
    double total = 0;

    for (int fila = 0; fila < modeloCarrito.getRowCount(); fila++) {
        Object valorSubtotal = modeloCarrito.getValueAt(fila, 3);

        if (valorSubtotal instanceof Number) {
            total += ((Number) valorSubtotal).doubleValue();
        }
    }

    txtTotal.setText(String.format("S/ %.2f", total));
}
 private void registrarCompraEnBD() {
    Connection conexion = null;

    try {
        if (SesionUsuario.idCliente <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "Debe iniciar sesión antes de comprar."
            );
            return;
        }

        double total = 0;

        for (int fila = 0; fila < modeloCarrito.getRowCount(); fila++) {
            total += ((Number)
                modeloCarrito.getValueAt(fila, 3)).doubleValue();
        }

        conexion = dbConecction.conectar();

        if (conexion == null) {
            throw new SQLException("No se pudo conectar con MySQL.");
        }

        // Inicia la transacción
        conexion.setAutoCommit(false);

        String sqlPedido =
            "INSERT INTO Pedido (id_cliente, total, estado) "
            + "VALUES (?, ?, ?)";

        int idPedido;

        try (PreparedStatement pedido = conexion.prepareStatement(
                sqlPedido, Statement.RETURN_GENERATED_KEYS)) {

            pedido.setInt(1, SesionUsuario.idCliente);
            pedido.setDouble(2, total);
            pedido.setString(3, "REALIZADO");
            pedido.executeUpdate();

            try (ResultSet claves = pedido.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException(
                        "No se pudo obtener el ID del pedido."
                    );
                }

                idPedido = claves.getInt(1);
            }
        }

        for (int fila = 0;
                fila < modeloCarrito.getRowCount();
                fila++) {

            String nombre = modeloCarrito
                .getValueAt(fila, 0).toString();

            int cantidad = ((Number)
                modeloCarrito.getValueAt(fila, 1)).intValue();

            double precio = ((Number)
                modeloCarrito.getValueAt(fila, 2)).doubleValue();

            double subtotal = cantidad * precio;

            int idProducto;
            int stockDisponible;

            String sqlProducto =
                "SELECT id, stock FROM Producto "
                + "WHERE nombre = ? LIMIT 1 FOR UPDATE";

            try (PreparedStatement producto =
                    conexion.prepareStatement(sqlProducto)) {

                producto.setString(1, nombre);

                try (ResultSet resultado =
                        producto.executeQuery()) {

                    if (!resultado.next()) {
                        throw new SQLException(
                            "No se encontró el producto: "
                            + nombre
                        );
                    }

                    idProducto = resultado.getInt("id");
                    stockDisponible =
                        resultado.getInt("stock");
                }
            }

            if (cantidad > stockDisponible) {
                throw new SQLException(
                    "Stock insuficiente para " + nombre
                    + ". Disponible: " + stockDisponible
                );
            }

            String sqlDetalle =
                "INSERT INTO DetallePedido "
                + "(id_pedido, id_producto, cantidad, "
                + "precio, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement detalle =
                    conexion.prepareStatement(sqlDetalle)) {

                detalle.setInt(1, idPedido);
                detalle.setInt(2, idProducto);
                detalle.setInt(3, cantidad);
                detalle.setDouble(4, precio);
                detalle.setDouble(5, subtotal);
                detalle.executeUpdate();
            }

            String sqlStock =
                "UPDATE Producto SET stock = stock - ? "
                + "WHERE id = ?";

            try (PreparedStatement actualizar =
                    conexion.prepareStatement(sqlStock)) {

                actualizar.setInt(1, cantidad);
                actualizar.setInt(2, idProducto);
                actualizar.executeUpdate();
            }
        }

        conexion.commit();

        JOptionPane.showMessageDialog(
            this,
            "Compra registrada correctamente.\n"
            + "Pedido N.° " + idPedido
        );

        modeloCarrito.setRowCount(0);
        calcularTotal();

    } catch (Exception e) {
        if (conexion != null) {
            try {
                conexion.rollback();
            } catch (SQLException ex) {
                // No se pudo revertir
            }
        }

        JOptionPane.showMessageDialog(
            this,
            "No se pudo registrar la compra: "
            + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE
        );

    } finally {
        if (conexion != null) {
            try {
                conexion.setAutoCommit(true);
                conexion.close();
            } catch (SQLException e) {
                // La conexión ya terminó
            }
        }
    }
}   
      

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblCarrito = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        txtTotal = new javax.swing.JTextField();
        btnEliminar = new javax.swing.JButton();
        btnVaciar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();
        btnConfirmar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("EDITAR PRODUCTO");

        jLabel1.setText("CARRITO DE COMPRAS");

        tblCarrito.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Producto", "Cantidad", "Precio", "Subtotal"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.Integer.class, java.lang.Double.class, java.lang.Double.class
            };
            boolean[] canEdit = new boolean [] {
                true, true, false, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblCarrito);

        jLabel2.setText("Total:");

        txtTotal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTotalActionPerformed(evt);
            }
        });

        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        btnVaciar.setText("Vaciar Carrito");
        btnVaciar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVaciarActionPerformed(evt);
            }
        });

        btnVolver.setText("Volver");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });

        btnConfirmar.setText("Confirmar Compra");
        btnConfirmar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConfirmarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(148, 148, 148)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(45, 45, 45)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 434, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(44, 44, 44)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnEliminar)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(91, 91, 91)
                                .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(47, 47, 47)
                                .addComponent(btnVaciar)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 41, Short.MAX_VALUE)
                                .addComponent(btnVolver)
                                .addGap(29, 29, 29)
                                .addComponent(btnConfirmar)))))
                .addGap(45, 45, 45))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(36, 36, 36)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(40, 40, 40)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEliminar)
                    .addComponent(btnVaciar)
                    .addComponent(btnVolver)
                    .addComponent(btnConfirmar))
                .addContainerGap(65, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtTotalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
int filaSeleccionada = tblCarrito.getSelectedRow();
    if (filaSeleccionada == -1) {
        JOptionPane.showMessageDialog(
            this,
            "Seleccione un producto de la tabla.",
            "Producto no seleccionado",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    int respuesta = JOptionPane.showConfirmDialog(
        this,
        "¿Desea eliminar el producto seleccionado?",
        "Confirmar eliminación",
        JOptionPane.YES_NO_OPTION
    );

    if (respuesta == JOptionPane.YES_OPTION) {
        modeloCarrito.removeRow(filaSeleccionada);
        calcularTotal();

        JOptionPane.showMessageDialog(
            this,
            "Producto eliminado del carrito."
        );
    }

    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnVaciarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVaciarActionPerformed

    if (modeloCarrito.getRowCount() == 0) {
        JOptionPane.showMessageDialog(
            this,
            "El carrito ya está vacío."
        );
        return;
    }

    int respuesta = JOptionPane.showConfirmDialog(
        this,
        "¿Desea eliminar todos los productos?",
        "Vaciar carrito",
        JOptionPane.YES_NO_OPTION
    );

    if (respuesta == JOptionPane.YES_OPTION) {
        modeloCarrito.setRowCount(0);
        calcularTotal();

        JOptionPane.showMessageDialog(
            this,
            "El carrito fue vaciado."
        );
    }

    }//GEN-LAST:event_btnVaciarActionPerformed

    private void btnConfirmarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmarActionPerformed
if (modeloCarrito.getRowCount() == 0) {
    JOptionPane.showMessageDialog(
        this,
        "El carrito está vacío."
    );
    return;
}

int respuesta = JOptionPane.showConfirmDialog(
    this,
    "Total de la compra: " + txtTotal.getText()
        + "\n¿Desea confirmar la compra?",
    "Confirmar compra",
    JOptionPane.YES_NO_OPTION
);

if (respuesta == JOptionPane.YES_OPTION) {
    registrarCompraEnBD();
    JOptionPane.showMessageDialog(
        this,
        "Compra confirmada correctamente."
    );

  modeloCarrito.setRowCount(0);
calcularTotal();
}
    
    }//GEN-LAST:event_btnConfirmarActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
dispose();        // TODO add your handling code here:
    }//GEN-LAST:event_btnVolverActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(CarritoCompras.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CarritoCompras.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CarritoCompras.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CarritoCompras.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CarritoCompras().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnConfirmar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnVaciar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblCarrito;
    private javax.swing.JTextField txtTotal;
    // End of variables declaration//GEN-END:variables
}
