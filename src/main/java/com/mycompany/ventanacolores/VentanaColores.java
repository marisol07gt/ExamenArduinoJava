/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.ventanacolores;

import com.fazecast.jSerialComm.SerialPort;
import java.awt.Color;
import javax.swing.JFrame;//ventana
import javax.swing.JLabel;//etiquetas
import javax.swing.JPanel;//panel

/**
 *
 * @author M. Tovar
 */
public class VentanaColores extends JFrame {

    private JPanel pnlFondo;//es el fondo de la ventana, donde cambia el color según la temperatura
    private JLabel lblMotor; //estado del motor
    private JLabel lblObstaculo;//sensor IR
    private JLabel lblGolpe;//piezoelectrico
    private JLabel lblTemperatura;//LM35

    private SerialPort puerto;//representa la conexion al puerto COM del Arduino

    public VentanaColores() {
        setTitle("Monitor Arduino por Colores");
        setSize(400, 350);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);//Cuando cierres la ventana, termina el programa
        setLocationRelativeTo(null);

        pnlFondo = new JPanel();
        pnlFondo.setLayout(null);
        pnlFondo.setBounds(0, 0, 400, 350);//Establece el tamaño del panel como toda la ventana
        pnlFondo.setBackground(Color.WHITE);
        add(pnlFondo);

        // Crear etiquetas
        lblMotor = crearEtiqueta("Motor", 50);
        lblObstaculo = crearEtiqueta("Obstáculo", 110);
        lblGolpe = crearEtiqueta("Golpe Piezo", 170);
        lblTemperatura = crearEtiqueta("Temperatura", 230);

        pnlFondo.add(lblMotor);
        pnlFondo.add(lblObstaculo);
        pnlFondo.add(lblGolpe);
        pnlFondo.add(lblTemperatura);
    }

    private JLabel crearEtiqueta(String texto, int y) {
        JLabel lbl = new JLabel(texto, JLabel.CENTER);
        lbl.setOpaque(true);
        lbl.setBackground(Color.GRAY);
        lbl.setBounds(50, y, 300, 50);
        return lbl;
    }

    //Metodo que abre el puerto COM y comienza a escuchar
    public void conectarArduino(String puertoCOM) {

        puerto = SerialPort.getCommPort(puertoCOM);
        puerto.setBaudRate(9600);

        if (!puerto.openPort()) {
            System.out.println("No se pudo abrir el puerto");
            return;
        }

        System.out.println("Conectado a " + puertoCOM);

        Thread hilo = new Thread(() -> {
            while (true) {
                String linea = leerLinea();
                if (linea != null) {
                    System.out.println("LINEA:" + linea);
                    procesarDatos(linea);
                }
            }
        });

        hilo.start();
    }

    private String leerLinea() {
    try {
        StringBuilder sb = new StringBuilder();

        while (true) {

            while (puerto.bytesAvailable() > 0) {   //Si hay bytes disponibles, léelos

                byte[] data = new byte[1];
                puerto.readBytes(data, 1);           //Lee ese byte del Arduino

                char c = (char) data[0];              //Convierte el byte a carácter

                // Cuando llegue el salto de linea, devuelve lo leido
                if (c == '\n') {
                    return sb.toString().trim(); 
                }

                if (c != '\r') {
                    sb.append(c);
                }
            }

            // Pequeña pausa para no congelar la CPU
            Thread.sleep(2);
        }

    } catch (Exception e) {
        return null;
       }

    }

    
    //Este metodo interpreta el mensaje recibido
    private void procesarDatos(String linea) {
        // Formato esperado:
        // TEMP=27.4;OBS=1;EME=0;MOTOR=1

        //MOTOR
        //SVI -Sistema de ventilacion inicado          -AZUL CLARO
        //MDS -Motor detenido por seguridad(obstaculo) -ROJO
        //MR- Motor reactivado                         -VERDE
        //MEA- Activado                                -VERDE
        //MED- Desactivado                             -NARANJA
        //MAE- Motor apagado por emergencia            -ROJO
        //MP- Motor prendido                           -VERDE
        //MA- Motor Apagado                            -ROJO
        //IR
        //ODC - Obstaculo detectado cerca              -AMARILLO
        //OR- Ostaculo retirado                        -NARANJA
        //PIEZOELECTRICO
        //GDP- Golpe detectado en piezo               -AZUL FUERTE
        //LM35
        //TA- Temperatura alta                         -ROSADO
        //TN- Temperatura normal                       -PISTACHE
        try {
            /*
            String[] p = linea.split(";");
            double temp = Double.parseDouble(p[0].split("=")[1]);
            int obs = Integer.parseInt(p[1].split("=")[1]);
            int golpe = Integer.parseInt(p[2].split("=")[1]);
            int motor = Integer.parseInt(p[3].split("=")[1]);
             */

            switch (linea) {

    //MOTOR
    case "SVI": // Sistema de ventilacion iniciado
        lblMotor.setBackground(new Color(150, 200, 255)); // Azul claro
        break;

    case "MDS": // Motor detenido por seguridad
        lblMotor.setBackground(Color.RED);
        break;

    case "MR": // Motor reactivado
        lblMotor.setBackground(Color.GREEN);
        break;

    case "MEA": // Motor activado
        lblMotor.setBackground(Color.GREEN);
        break;

    case "MED": // Motor desactivado
        lblMotor.setBackground(Color.ORANGE);
        break;

    case "MAE": // Motor apagado por emergencia
        lblMotor.setBackground(Color.RED);
        break;

    case "MP": // Motor prendido
        lblMotor.setBackground(Color.GREEN);
        break;

    case "MA": // Motor apagado
        lblMotor.setBackground(Color.RED);
        break;

    //OBSTACULO (IR)
    case "ODC":
        lblObstaculo.setBackground(Color.YELLOW);
        break;

    case "OR":
        lblObstaculo.setBackground(Color.ORANGE);
        break;

    //PIEZO (GOLPES)
    case "GDP": // Golpe detectado
    lblGolpe.setBackground(new Color(0, 0, 180)); // Azul fuerte
    break;

case "GNDP": // No hay golpe
    lblGolpe.setBackground(new Color(150, 200, 255)); // Azul cielo
    break;


    //TEMPERATURA
    case "TN":
        pnlFondo.setBackground(new Color(147, 197, 114)); // Pistache
        break;

    case "TA":
        pnlFondo.setBackground(new Color(255, 150, 180)); // Rosado
        break;

    default:
        // No hacer nada para otros valores.
        break;
}


//PIEZOELECTRICO
/*
            switch (golpe) {
                case 1: // GDP – Golpe detectado (AZUL FUERTE)
                    
                    break;

                case 0: // Normal (VERDE)
                    lblGolpe.setBackground(Color.GREEN);
                    break;

                default:
                    lblGolpe.setBackground(Color.GRAY);
                    break;
            }
             */
// TEMPERATURA (LM35)
/*
            int estadoTemp;

            if (temp < 30) {
                estadoTemp = 0;   // TN Temperatura normal
            } else {
                estadoTemp = 1;   // TA Temperatura alta
            }
            switch (estadoTemp) {

                case 0: // TN – PISTACHE
                    pnlFondo.setBackground(new Color(147, 197, 114));
                    break;

                case 1: // TA – ROSADO
                    pnlFondo.setBackground(new Color(255, 150, 180));
                    break;

                default:
                    pnlFondo.setBackground(Color.WHITE);
                    break;
            }
             */
            //IR / OBSTÁCULO 
            /*
            switch (obs) {
                case 0: // ODC – Obstaculo detectado cerca (AMARILLO)
                    lblObstaculo.setBackground(Color.YELLOW);
                    break;

                case 1: // OR – Obstaculo retirado (NARANJA)
                    lblObstaculo.setBackground(Color.ORANGE);
                    break;

                default:
                    lblObstaculo.setBackground(Color.GRAY);
                    break;
            }
             */
            //  MOTOR 
            /*
            switch (motor) {
                case 1: // MP – Motor prendido (VERDE)
                    lblMotor.setBackground(Color.GREEN);
                    break;

                case 0: // MA – Motor apagado (ROJO)
                    lblMotor.setBackground(Color.RED);
                    break;

                default:
                    lblMotor.setBackground(Color.GRAY);
                    break;
            }
             */
            // Mostrar temperatura
            //   lblTemperatura.setText("Temperatura: " + temp + " °C");
        } catch (Exception e) {
            System.out.println("Error procesando: " + linea);
        }
    }

    public static void main(String[] args) {
        VentanaColores v = new VentanaColores();
        v.setVisible(true);
        v.conectarArduino("COM9");
    }
}
