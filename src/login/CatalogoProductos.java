/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package login;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import sistema_venta_electronico.dbConecction;
import login.CarritoCompras;

public class CatalogoProductos extends javax.swing.JFrame {
private final CarritoCompras carrito = new CarritoCompras();
   
public CatalogoProductos() {
    initComponents();
    setLocationRelativeTo(null);
    cargarProductos();
}
private void cargarProductos() {
    DefaultTableModel modelo = new DefaultTableModel(
        new String[]{"Código", "Nombre", "Categoría", "Precio", "Stock"}, 0
    );

    jTable1.setModel(modelo);

    String sql = "SELECT id, nombre, categoria, precio, stock FROM Producto";

    try (
        Connection conexion = dbConecction.conectar();
        PreparedStatement consulta = conexion.prepareStatement(sql);
        ResultSet resultado = consulta.executeQuery()
    ) {
        while (resultado.next()) {
            modelo.addRow(new Object[]{
                resultado.getInt("id"),
                resultado.getString("nombre"),
                resultado.getString("categoria"),
                resultado.getDouble("precio"),
                resultado.getInt("stock")
            });
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(
            this,
            "Error al cargar productos: " + e.getMessage()
        );
    }
}
        
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btnBuscar = new javax.swing.JButton();
        btnAgregar = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();
        btnAgregarCarrito = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("CATÁLOGO DE PRODUCTOS");

        jButton1.setText("jButton1");

        jButton2.setText("jButton2");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Código", "Nombre", "Categoría", "Precio", "Stock"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Double.class, java.lang.Integer.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jTable1.setToolTipText("");
        jScrollPane1.setViewportView(jTable1);

        btnBuscar.setText("Buscar");
        btnBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarActionPerformed(evt);
            }
        });

        btnAgregar.setText("Agregar");
        btnAgregar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarActionPerformed(evt);
            }
        });

        btnEditar.setText("Editar");
        btnEditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarActionPerformed(evt);
            }
        });

        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        btnVolver.setText("Volver");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });

        btnAgregarCarrito.setText("Agregar al carrito");
        btnAgregarCarrito.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarCarritoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(181, 181, 181)
                        .addComponent(jLabel1))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(39, 39, 39)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(59, 59, 59)
                                .addComponent(btnAgregarCarrito, javax.swing.GroupLayout.PREFERRED_SIZE, 314, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnBuscar)
                                .addGap(18, 18, 18)
                                .addComponent(btnAgregar)
                                .addGap(18, 18, 18)
                                .addComponent(btnEditar)
                                .addGap(18, 18, 18)
                                .addComponent(btnEliminar)
                                .addGap(51, 51, 51)
                                .addComponent(btnVolver))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 501, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(409, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel1)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 78, Short.MAX_VALUE)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 389, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(26, 26, 26)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnBuscar)
                            .addComponent(btnAgregar)
                            .addComponent(btnEditar)
                            .addComponent(btnEliminar)
                            .addComponent(btnVolver))
                        .addGap(18, 18, 18)
                        .addComponent(btnAgregarCarrito)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        String texto = JOptionPane.showInputDialog(
    this,
    "Ingrese el nombre o categoría del producto:"
);

if (texto == null) {
    return;
}

DefaultTableModel modelo = (DefaultTableModel) jTable1.getModel();
modelo.setRowCount(0);

String sql = "SELECT id, nombre, categoria, precio, stock "
           + "FROM Producto "
           + "WHERE nombre LIKE ? OR categoria LIKE ?";

try (
    Connection conexion = dbConecction.conectar();
    PreparedStatement consulta = conexion.prepareStatement(sql)
) {
    consulta.setString(1, "%" + texto.trim() + "%");
    consulta.setString(2, "%" + texto.trim() + "%");

    try (ResultSet resultado = consulta.executeQuery()) {
        while (resultado.next()) {
            modelo.addRow(new Object[]{
                resultado.getInt("id"),
                resultado.getString("nombre"),
                resultado.getString("categoria"),
                resultado.getDouble("precio"),
                resultado.getInt("stock")
            });
        }
    }

    if (modelo.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "No se encontraron productos.");
    }

} catch (Exception e) {
    JOptionPane.showMessageDialog(
        this,
        "Error al buscar: " + e.getMessage()
    );
}
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
MenuPrincipal menu = new MenuPrincipal();
menu.setLocationRelativeTo(this);
menu.setVisible(true);
this.dispose();
        
    }//GEN-LAST:event_btnVolverActionPerformed

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
       RegistrarProducto registrar = new RegistrarProducto();
registrar.setVisible(true);
        
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
    int fila = jTable1.getSelectedRow();

if (fila == -1) {
    JOptionPane.showMessageDialog(
        this,
        "Seleccione un producto de la tabla."
    );
    return;
}

int id = Integer.parseInt(jTable1.getValueAt(fila, 0).toString());

String nombreActual = jTable1.getValueAt(fila, 1).toString();
String categoriaActual = jTable1.getValueAt(fila, 2).toString();
String precioActual = jTable1.getValueAt(fila, 3).toString();
String stockActual = jTable1.getValueAt(fila, 4).toString();

String nombre = JOptionPane.showInputDialog(
    this, "Nombre:", nombreActual
);

if (nombre == null) {
    return;
}

String categoria = JOptionPane.showInputDialog(
    this, "Categoría:", categoriaActual
);

if (categoria == null) {
    return;
}

String precio = JOptionPane.showInputDialog(
    this, "Precio:", precioActual
);

if (precio == null) {
    return;
}

String stock = JOptionPane.showInputDialog(
    this, "Stock:", stockActual
);

if (stock == null) {
    return;
}

if (nombre.trim().isEmpty() || categoria.trim().isEmpty()
        || precio.trim().isEmpty() || stock.trim().isEmpty()) {
    JOptionPane.showMessageDialog(this, "Ningún campo puede estar vacío.");
    return;
}

String sql = "UPDATE Producto "
           + "SET nombre = ?, categoria = ?, precio = ?, stock = ? "
           + "WHERE id = ?";

try (
    Connection conexion = dbConecction.conectar();
    PreparedStatement consulta = conexion.prepareStatement(sql)
) {
    consulta.setString(1, nombre.trim());
    consulta.setString(2, categoria.trim());
    consulta.setDouble(3, Double.parseDouble(precio.trim()));
    consulta.setInt(4, Integer.parseInt(stock.trim()));
    consulta.setInt(5, id);

    consulta.executeUpdate();

    JOptionPane.showMessageDialog(
        this,
        "Producto actualizado correctamente."
    );

    cargarProductos();

} catch (NumberFormatException e) {
    JOptionPane.showMessageDialog(
        this,
        "El precio y el stock deben ser números válidos."
    );
} catch (Exception e) {
    JOptionPane.showMessageDialog(
        this,
        "Error al editar producto: " + e.getMessage()
    );
}
    }//GEN-LAST:event_btnEditarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
  int fila = jTable1.getSelectedRow();

if (fila == -1) {
    JOptionPane.showMessageDialog(
        this,
        "Seleccione el producto que desea eliminar."
    );
    return;
}

int id = Integer.parseInt(jTable1.getValueAt(fila, 0).toString());
String nombre = jTable1.getValueAt(fila, 1).toString();

int confirmacion = JOptionPane.showConfirmDialog(
    this,
    "¿Está seguro de eliminar el producto \"" + nombre + "\"?",
    "Confirmar eliminación",
    JOptionPane.YES_NO_OPTION,
    JOptionPane.WARNING_MESSAGE
);

if (confirmacion != JOptionPane.YES_OPTION) {
    return;
}

String sql = "DELETE FROM Producto WHERE id = ?";

try (
    Connection conexion = dbConecction.conectar();
    PreparedStatement consulta = conexion.prepareStatement(sql)
) {
    consulta.setInt(1, id);

    int filasEliminadas = consulta.executeUpdate();

    if (filasEliminadas > 0) {
        JOptionPane.showMessageDialog(
            this,
            "Producto eliminado correctamente."
        );

        cargarProductos();
    } else {
        JOptionPane.showMessageDialog(
            this,
            "No se encontró el producto."
        );
    }

} catch (Exception e) {
    JOptionPane.showMessageDialog(
        this,
        "No se pudo eliminar el producto: " + e.getMessage()
    );
}
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnAgregarCarritoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarCarritoActionPerformed
   int fila = jTable1.getSelectedRow();

if (fila == -1) {
    JOptionPane.showMessageDialog(
        this,
        "Seleccione un producto de la tabla."
    );
    return;
}

String nombre = jTable1.getValueAt(fila, 1).toString();
double precio = Double.parseDouble(
    jTable1.getValueAt(fila, 3).toString()
);

int stock = Integer.parseInt(
    jTable1.getValueAt(fila, 4).toString()
);

if (stock <= 0) {
    JOptionPane.showMessageDialog(
        this,
        "Este producto no tiene stock disponible."
    );
    return;
}

String entrada = JOptionPane.showInputDialog(
    this,
    "Ingrese la cantidad:",
    "1"
);

if (entrada == null) {
    return;
}

try {
    int cantidad = Integer.parseInt(entrada);

    if (cantidad <= 0) {
        JOptionPane.showMessageDialog(
            this,
            "La cantidad debe ser mayor que cero."
        );
        return;
    }

    if (cantidad > stock) {
        JOptionPane.showMessageDialog(
            this,
            "Stock disponible: " + stock
        );
        return;
    }

  
   carrito.agregarProducto(nombre, cantidad, precio);
carrito.setLocationRelativeTo(this);
carrito.setVisible(true);
carrito.toFront();

JOptionPane.showMessageDialog(
    this,
    "Producto agregado correctamente al carrito."
);

} catch (NumberFormatException e) {
    JOptionPane.showMessageDialog(
        this,
        "Ingrese una cantidad válida."
    );
}
    }//GEN-LAST:event_btnAgregarCarritoActionPerformed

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
            java.util.logging.Logger.getLogger(CatalogoProductos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CatalogoProductos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CatalogoProductos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CatalogoProductos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CatalogoProductos().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnAgregarCarrito;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
