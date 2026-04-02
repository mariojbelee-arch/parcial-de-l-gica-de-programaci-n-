import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.*;

public class FrmLogistica extends JFrame {

    private JTextField txtCodigo, txtCliente, txtPeso, txtDistancia, txtBuscar;
    private JComboBox<String> cbTipo;
    private JTable tabla;
    private DefaultTableModel modelo;

    private Envio[] envios = new Envio[100];
    private int contador = 0;

    public FrmLogistica(){

        setTitle("Operador Logístico");
        setSize(750,450);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new java.awt.Color(240,240,240));

        JMenuBar barra = new JMenuBar();
        JMenu menu = new JMenu("Archivo");
        JMenuItem guardar = new JMenuItem("Guardar");
        JMenuItem salir = new JMenuItem("Salir");

        menu.add(guardar);
        menu.add(salir);
        barra.add(menu);
        setJMenuBar(barra);

        guardar.addActionListener(e -> guardarArchivo());
        salir.addActionListener(e -> System.exit(0));

        addLabel("Código:",10,10);
        txtCodigo = addText(100,10);

        addLabel("Cliente:",10,40);
        txtCliente = addText(100,40);

        addLabel("Peso:",10,70);
        txtPeso = addText(100,70);

        addLabel("Distancia:",10,100);
        txtDistancia = addText(100,100);

        addLabel("Tipo:",250,10);
        cbTipo = new JComboBox<>();
        cbTipo.setBounds(300,10,120,25);
        cbTipo.addItem("Terrestre");
        cbTipo.addItem("Aereo");
        cbTipo.addItem("Maritimo");
        add(cbTipo);

        txtBuscar = new JTextField();
        txtBuscar.setBounds(340,90,150,25);
        add(txtBuscar);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setBounds(500,90,150,25);
        add(btnBuscar);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.setBounds(250,50,100,30);
        add(btnGuardar);

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.setBounds(360,50,100,30);
        add(btnEliminar);

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setBounds(470,50,100,30);
        add(btnCancelar);

        JButton btnOrdenar = new JButton("Ordenar");
        btnOrdenar.setBounds(580,50,120,30);
        add(btnOrdenar);

        modelo = new DefaultTableModel();
        modelo.addColumn("Tipo");
        modelo.addColumn("Código");
        modelo.addColumn("Cliente");
        modelo.addColumn("Peso");
        modelo.addColumn("Distancia");
        modelo.addColumn("Costo");

        tabla = new JTable(modelo);
        tabla.setRowHeight(25);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBounds(10,150,710,250);
        add(scroll);

        btnGuardar.addActionListener(e -> guardar());
        btnEliminar.addActionListener(e -> eliminar());
        btnCancelar.addActionListener(e -> limpiar());
        btnBuscar.addActionListener(e -> buscar(txtBuscar.getText()));
        btnOrdenar.addActionListener(e -> ordenar());

        tabla.addMouseListener(new java.awt.event.MouseAdapter(){
            public void mouseClicked(java.awt.event.MouseEvent e){
                if(e.getClickCount() == 2){
                    int fila = tabla.getSelectedRow();

                    txtCodigo.setText(modelo.getValueAt(fila,1).toString());
                    txtCliente.setText(modelo.getValueAt(fila,2).toString());
                    txtPeso.setText(modelo.getValueAt(fila,3).toString());
                    txtDistancia.setText(modelo.getValueAt(fila,4).toString());
                    cbTipo.setSelectedItem(modelo.getValueAt(fila,0).toString());

                    eliminar();
                }
            }
        });

        cargarArchivo();
    }

    private void guardar(){

        if(txtCodigo.getText().trim().equals("") ||
           txtCliente.getText().trim().equals("") ||
           txtPeso.getText().trim().equals("") ||
           txtDistancia.getText().trim().equals("")){
            JOptionPane.showMessageDialog(null,"Complete todos los campos");
            return;
        }

        double peso, distancia;

        try{
            peso = Double.parseDouble(txtPeso.getText());
            distancia = Double.parseDouble(txtDistancia.getText());
        }catch(Exception e){
            JOptionPane.showMessageDialog(null,"Datos inválidos");
            return;
        }

        String codigo = txtCodigo.getText();

        for(int i=0;i<contador;i++){
            if(envios[i].getCodigo().equals(codigo)){
                JOptionPane.showMessageDialog(null,"Código repetido");
                return;
            }
        }

        String cliente = txtCliente.getText();
        String tipo = cbTipo.getSelectedItem().toString();

        Envio envio;

        if(tipo.equals("Terrestre"))
            envio = new Terrestre(codigo,cliente,peso,distancia);
        else if(tipo.equals("Aereo"))
            envio = new Aereo(codigo,cliente,peso,distancia);
        else
            envio = new Maritimo(codigo,cliente,peso,distancia);

        envios[contador++] = envio;

        modelo.addRow(new Object[]{
            tipo,codigo,cliente,peso,distancia,envio.calcularTarifa()
        });

        guardarArchivo();
        limpiar();
    }

    private void eliminar(){

        int fila = tabla.getSelectedRow();

        if(fila < 0){
            JOptionPane.showMessageDialog(null,"Seleccione una fila");
            return;
        }

        for(int i=fila;i<contador-1;i++){
            envios[i] = envios[i+1];
        }

        contador--;
        modelo.removeRow(fila);
        guardarArchivo();
    }

    private void buscar(String codigo){

        for(int i=0;i<contador;i++){
            if(envios[i].getCodigo().equals(codigo)){
                tabla.setRowSelectionInterval(i,i);
                JOptionPane.showMessageDialog(null,
                        "Cliente: "+envios[i].getCliente()+
                        "\nCosto: "+envios[i].calcularTarifa());
                return;
            }
        }

        JOptionPane.showMessageDialog(null,"No encontrado");
    }

    private void ordenar(){

        for(int i=0;i<contador-1;i++){
            for(int j=i+1;j<contador;j++){

                if(envios[i].calcularTarifa() > envios[j].calcularTarifa()){
                    Envio aux = envios[i];
                    envios[i] = envios[j];
                    envios[j] = aux;
                }
            }
        }

        actualizarTabla();
    }

    private void actualizarTabla(){

        modelo.setRowCount(0);

        for(int i=0;i<contador;i++){
            Envio e = envios[i];

            modelo.addRow(new Object[]{
                e.getClass().getSimpleName(),
                e.getCodigo(),
                e.getCliente(),
                e.getPeso(),
                e.getDistancia(),
                e.calcularTarifa()
            });
        }
    }

    private void guardarArchivo(){

        try{
            BufferedWriter bw = new BufferedWriter(new FileWriter("envios.txt"));

            for(int i=0;i<contador;i++){
                Envio e = envios[i];

                bw.write(e.getClass().getSimpleName()+","+
                        e.getCodigo()+","+
                        e.getCliente()+","+
                        e.getPeso()+","+
                        e.getDistancia());

                bw.newLine();
            }

            bw.close();

        }catch(Exception e){
            JOptionPane.showMessageDialog(null,"Error al guardar");
        }
    }

    private void cargarArchivo(){

        try{
            BufferedReader br = new BufferedReader(new FileReader("envios.txt"));

            String linea;

            while((linea = br.readLine()) != null){

                String[] d = linea.split(",");

                Envio e;

                if(d[0].equals("Terrestre"))
                    e = new Terrestre(d[1],d[2],Double.parseDouble(d[3]),Double.parseDouble(d[4]));
                else if(d[0].equals("Aereo"))
                    e = new Aereo(d[1],d[2],Double.parseDouble(d[3]),Double.parseDouble(d[4]));
                else
                    e = new Maritimo(d[1],d[2],Double.parseDouble(d[3]),Double.parseDouble(d[4]));

                envios[contador++] = e;

                modelo.addRow(new Object[]{
                    d[0],d[1],d[2],d[3],d[4],e.calcularTarifa()
                });
            }

            br.close();

        }catch(Exception e){
        }
    }

    private void limpiar(){
        txtCodigo.setText("");
        txtCliente.setText("");
        txtPeso.setText("");
        txtDistancia.setText("");
    }

    private void addLabel(String t,int x,int y){
        JLabel l = new JLabel(t);
        l.setBounds(x,y,80,25);
        add(l);
    }

    private JTextField addText(int x,int y){
        JTextField t = new JTextField();
        t.setBounds(x,y,120,25);
        add(t);
        return t;
    }
}