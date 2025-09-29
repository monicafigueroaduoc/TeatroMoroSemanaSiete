/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package teatromorosemanasiete;

import java.util.List;
import java.util.ArrayList;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;
import java.util.Timer;
import java.util.TimerTask;

/**
 *
 * @author figue
 */
public class TeatroMoroSemanaSiete {

    
    //CONSTANTES (Configuración del teatro)
    public static final String NOMBRE_TEATRO = "Teatro Moro";
    public static final int FILAS = 10; //Filas A-J
    public static final int COLUMNAS = 10; //Columnas 1-10
    public static final int CAPACIDAD_SALA = FILAS * COLUMNAS; // 100 asientos
    public static final int MAX_ASIENTOS_POR_RESERVA = 10;
    public static final int TIEMPO_EXPIRACION = 5 * 60 * 1000; //5 minutos en ms
    
    
     //ESTADÍSTICAS GLOBALES (Compartodas entre instancias)
    public static int totalAsientosDisponibles = CAPACIDAD_SALA;
    public static int totalAsientosReservados = 0;
    public static int totalAsientosVendidos = 0;
    public static double ingresosTotales = 0.0;
    
    //DATOS DEL SISTEMA (Estado interno)
    private String[] estadoAsientos = new String [CAPACIDAD_SALA]; //DISPONIBLE, RESERVADO, VENDIDO
    private String nombreObraActual = "Romeo y Julieta";
    
    //Reservas (antes de confirmar)
    private List<Integer> reservasID = new ArrayList<>();
    private List<String> reservasNombreCliente = new ArrayList<>();
    private List<String> reservasTipoCliente = new ArrayList<>();
    private List<List<Integer>> reservasAsientos = new ArrayList<>();
    private List<Boolean> reservasConvertidas = new ArrayList<>();
    private List<Timer> reservasTimer = new ArrayList<>();
    private int contadorReservas = 1;
    
    //Boletas (Ventas confirmadas)
    private List<Integer> boletasID = new ArrayList<>();
    private List<String> boletasNombreCliente = new ArrayList<>();
    private List<String> boletasTipoCliente = new ArrayList<>();
    private List<List<Integer>> boletasAsientos = new ArrayList<>();
    private List<Double> boletasTotal = new ArrayList<>();
    private List<Date> boletasFecha = new ArrayList<>();
    private int contadorBoletas = 1;
    
    //Historial ventas por asiento
    private List<String> ventasUbicacion = new ArrayList<>();
    private List<Double> ventasCostoFinal = new ArrayList<>();
    private List<Double> ventasDescuento = new ArrayList<>();
    
 
    //CONSTRUCTOR
    public TeatroMoroSemanaSiete() {
        inicializarAsientos();
    }
    
    //Inicializar todos los asientos como disponibles
    private void inicializarAsientos () {
        for (int i = 0; i < CAPACIDAD_SALA; i++) estadoAsientos[i] = "DISPONIBLE";
    }
        
    
    //MÉTODOS AUXILIARES
    
    //Convertir fila (letra) y columna (número) a índice
    private int convertirFilaColumnaAIndice(char fila, int columna) {
        int filaNum = fila - 'A'; // A=0, B=1...
        if (filaNum < 0 || filaNum >= FILAS || columna < 1 || columna > COLUMNAS)
            return - 1; //Retorna -1 si los valores no son válidos
        return filaNum * COLUMNAS + (columna - 1);
    }
    
    //Determinar la zona (VIP, PLatea y Balcón) según el índice del asiento
    private String determinarUbicacion(int asiento) { 
        int fila = asiento / COLUMNAS;
        if (fila <= 1) return "VIP";
        if (fila <= 4) return "Platea";
            return "Balcon";        
    }
    
    //Devuelve el precio base según la zona(sin considerar los descuentos)
    private double obtenerPrecioBase(String zona) { //Precio base por zona
        if ("VIP".equalsIgnoreCase(zona)) return 15000.0;
        if ("Platea".equalsIgnoreCase(zona)) return 12000.0;
            return 10000.0;
    }        
    
    //Calcula el descuento según tipo de cliente (Estudiante, Tercera Edad y General)
    private double calcularDescuento(String tipoCliente, double precioBase) {
       if ("Estudiante".equalsIgnoreCase(tipoCliente)) return precioBase * 0.10;
        if ("Tercera Edad".equalsIgnoreCase(tipoCliente)) return precioBase * 0.15;
            return 0.0;  
    }
    
    
     //Leer entero desde Scanner con manejo de error en caso de entradas no numéricas
    private int leerEnteroSeguro(Scanner sc) {
        while (true) {            
            try {
                String linea = sc.nextLine().trim();
                return Integer.parseInt(linea);                
            } catch (NumberFormatException e) {    
                System.out.println("Entrada invalida. Intente de nuevo");
            }
        }       
    } 
        
     //Selección tipo de cliente para aplicar descuento
    private String seleccionarTipoCliente(Scanner sc) {
 
        while (true) {
            System.out.println("Tipo de cliente"); 
            System.out.println("1. Estudiante (10% de descuento)");
            System.out.println("2. Tercera Edad (15% de descuento)");
            System.out.println("3. General (Sin descuento)");
            System.out.print("Seleccione opcion: ");
            int opcion = leerEnteroSeguro (sc);
            switch (opcion) {
                case 1-> { return "Estudiante"; }
                case 2 -> { return "Tercera Edad"; }
                case 3 -> { return "General"; }
                default -> { System.out.println("Opcion invalida. Intente nuevamente");
                }
            }
        }    
    }    
        
        
     //Mostrar mapa de asientos con filas (letras) y columnas (números)
    private void mostrarMapa() {
        System.out.println("\n         --- MAPA DE ASIENTOS ---");
        System.out.print("          ");
        
        //Imprimir cabecera de columnas
        for (int columna = 1; columna <= COLUMNAS; columna++) {
            System.out.printf("%5d",columna);
        }
        System.out.println();
        
        //Mostrar cada fila con su letra
        for (int fila = 0; fila < FILAS; fila++) {
            char letraFila = (char) ('A' + fila);
           
            //Determinar zona según la fila
            String zona = switch (fila) {
                case 0, 1 -> "VIP";
                case 2, 3, 4 -> "Platea";
                default -> "Balcon";
            };
            
            //Imprimir letra de fila, zona y separación
            System.out.printf("%c [%-7s] ", letraFila, zona);
            
            //Imprimir estado de cada asiento
            for (int columna = 0; columna < COLUMNAS; columna++) {
                int index = fila * COLUMNAS + columna;
                char simbolo = switch (estadoAsientos[index]) {
                    case "DISPONIBLE" -> 'D'; 
                    case "RESERVADO" -> 'R';
                    case "VENDIDO" -> 'V';
                    default -> '?';
                };
                System.out.printf(" [%c] ", simbolo);
            }
            System.out.println();
        }
        
        //Leyenda y contadores
        System.out.println("D = DISPONIBLE, R = RESERVADO, V = VENDIDO");
        System.out.printf("DISPONIBLES: %d | RESERVADOS: %d | VENDIDOS: %d%n",
                totalAsientosDisponibles, totalAsientosReservados, totalAsientosVendidos);       
    } 
      
    //RESERVA DE ASIENTOS
    private void reservarAsiento(Scanner sc) {
        System.out.println("\n---RESERVAR ASIENTO---");
        if (totalAsientosDisponibles == 0) {
            System.out.println("No hay asientos disponibles");
            return;
        }
        
        //Se pide el nombre del cliente y se valida que no esté vacío
       String nombreCliente;
        do {
        System.out.print("Nombre del cliente: ");
        nombreCliente =  sc.nextLine().trim();
      
            if (nombreCliente.isEmpty()) {
                System.out.println("El nombre no puede estar vacío. Intente nuevamente");
                continue;
            }
            
            //Validar que el nombre no esté ya en una reserva activa (no convertida)
            boolean nombreDuplicado = false;
            for (int i = 0; i < reservasNombreCliente.size(); i++) {
                if (!reservasConvertidas.get(i) && reservasNombreCliente.get(i).equalsIgnoreCase(nombreCliente)) {
                    nombreDuplicado = true;
                    break;
                }           
            }
            if (nombreDuplicado) {
                System.out.println("Ya existe una reserva activa con ese nombre. Ingrese otro");
                nombreCliente = ""; //Para forzar repetir
            }
            
        }while (nombreCliente.isEmpty());
        
        String tipoCliente = seleccionarTipoCliente(sc);
        
        //Pedir cantidad de asientos a reservar (definir filas límite según zona elegida)
        int cantidadAsientos;
        while (true) {
            System.out.print("Cantidad de asientos a reservar (max. 10): ");
            cantidadAsientos= leerEnteroSeguro(sc);
            if (cantidadAsientos >= 1 && cantidadAsientos <= MAX_ASIENTOS_POR_RESERVA && cantidadAsientos <= totalAsientosDisponibles) {
                break;
            }    
            System.out.println("Cantidad invalida. Asegurese de que sea entre 1 y 10 y que haya suficientes asientos disponibles");
        }
        
        //Selección de zona de reserva
        int zonaElegida;
        while (true) {
            System.out.println("\nSeleccione zona para reservar");
            System.out.println("1. VIP (Filas A-B)");
            System.out.println("2. Platea (Filas C-E)");
            System.out.println("3. Balcon (Filas F-J)");
            System.out.print("Opcion: ");
            zonaElegida = leerEnteroSeguro (sc);
            if (zonaElegida >= 1 && zonaElegida <= 3 ) break;
            System.out.println("Zona invalida. Intente nuevamente");
        }
        //Definir rango de filas según zona
        char filaMin = 'A';
        char filaMax = 'J';
        switch ( zonaElegida) {
            case 1 -> { filaMin = 'A'; filaMax = 'B'; } //VIP
            case 2 -> { filaMin = 'C'; filaMax = 'E'; } //Platea
            case 3 -> { filaMin = 'F'; filaMax = 'J'; } //Balcón
        }
        
        //Lista para guardar los índice de los asientos seleccionados
        List<Integer> asientosSeleccionados = new ArrayList<>();
        
        while (asientosSeleccionados.size() < cantidadAsientos) {
            mostrarMapa();
            System.out.printf("Seleccione asiento %d de %d%n", asientosSeleccionados.size() + 1, cantidadAsientos);
             
            //Validar fila dentro de rango permitido
            char fila;
            while (true) {
                System.out.printf("Ingrese fila (%c-%c): ", filaMin, filaMax);
                String filaStr = sc.nextLine().toUpperCase();
                if (filaStr.length() == 1) {
                    fila = filaStr.charAt(0);
                    if (fila >= filaMin && fila <= filaMax) {
                        break;
                    }
                }       
                System.out.printf("Fila invalida ´para la zona seleccionada (%c-%c). Intente nuevamente.%n", filaMin, filaMax);                             
             }
          
             //Pedir columna
             System.out.print("Ingrese columna 1-10: ");
             int columna = leerEnteroSeguro(sc);
             int index = convertirFilaColumnaAIndice(fila, columna);
             if (index == -1 || !"DISPONIBLE".equalsIgnoreCase(estadoAsientos[index])) {
                System.out.println("Asiento invalido o no DISPONIBLE");
                continue;
            }
             if (asientosSeleccionados.contains(index)) {
                 System.out.println("Asiento ya seleccionado");
                 continue;
             }
             
             //Validación pasada, asiento aceptado
             asientosSeleccionados.add(index);
             estadoAsientos[index] = "RESERVADO";
             totalAsientosDisponibles--;
             totalAsientosReservados++;
             
        }
        //Asignar ID de reserva y registrar datos
        int idReserva = contadorReservas++;
        reservasID.add(idReserva);
        reservasNombreCliente.add(nombreCliente);
        reservasTipoCliente.add(tipoCliente);
        reservasAsientos.add(asientosSeleccionados);
        reservasConvertidas.add(false);
        
        //Crear timer por reserva y guardarlo en reservasTimer para expiración automática
                Timer timer = new Timer ();
        reservasTimer.add(timer);
        
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                expirarReserva(idReserva);
            }
        },    TIEMPO_EXPIRACION);
        
        System.out.println("Reserva creada exitosamente. ID: " + idReserva);
        System.out.printf("La reserva expirara en %d minutos sino se confirma .%n", TIEMPO_EXPIRACION / 60000);
        //Expira la reserva con idReserva: Libera asientos y elimina la reserva   
    }
    
        private void expirarReserva(int idReserva) {
            int index = reservasID.indexOf(idReserva);
            if (index == -1) return;  //Ya fue eliminada o no existe
            
            
            //Si ya fue convertida a venta solo cancelar timer (si existe) y salir
            if (index < reservasConvertidas.size() && reservasConvertidas.get(index)) {
                if(index < reservasTimer.size()) {
                    Timer t = reservasTimer.get(index);
                    if (t != null) {
                        t.cancel();
                        t.purge();
                        reservasTimer.set(index, null);
                    }
                }
                return;
            }
            //Eliminar reserva (libera asientos, cancela timer y remueve entradas)
            eliminarReservaPorIndice(index, true, "La reserva con ID " + idReserva + " ha expirado automáticamente y fue eliminada");                
        }
        
        //Eliminar reserva específica según su índice
        private void eliminarReservaPorIndice(int index, boolean mostrarMensaje, String mensaje){
            if (index < 0 || index >= reservasID.size()) return; //Protección inicial
            
            //Liberar asientos (si existen)
            if (index < reservasAsientos.size()) {
            List<Integer> asientos = reservasAsientos.get(index);
                if(asientos != null){
                    for (int asiento : asientos) {
                        if ("RESERVADO".equalsIgnoreCase(estadoAsientos[asiento])) {
                        estadoAsientos[asiento] = "DISPONIBLE";
                        totalAsientosReservados--;
                        totalAsientosDisponibles++;
                        }    
                    }
                }
            }
            
            //Cancelar y remover timer si existe (y purgar)
            if (index < reservasTimer.size()) {
                Timer t = reservasTimer.get(index);
                if (t != null) {
                    t.cancel();
                    t.purge();
                }
                //Remover la referencia al timer si existe
                reservasTimer.remove(index);
            }
            
            //Remover información de la reserva en todas las listas paralelas
            if (index < reservasID.size()) reservasID.remove(index);
            if (index < reservasNombreCliente.size()) reservasNombreCliente.remove(index);
            if (index < reservasTipoCliente.size())reservasTipoCliente.remove(index);
            if (index < reservasAsientos.size())reservasAsientos.remove(index);   
            if (index < reservasConvertidas.size())reservasConvertidas.remove(index);
            
            //Mostrar mensaje si corresponde
            if (mostrarMensaje && mensaje != null && !mensaje.isEmpty()) {
                System.out.println("\n" + mensaje);
            }
        }
        
           
        //MODIFICAR RESERVA  
    private void modificarReserva(Scanner sc) {
        System.out.println("\n---MODIFICAR RESERVA---");
        System.out.print("Ingrese ID de reserva: ");
        int id = leerEnteroSeguro(sc);
            
        
        int index = reservasID.indexOf(id);
         
        if (index == -1) {
            System.out.println("Reserva no encontrada");
            return;
        }
        if (reservasConvertidas.get(index)) {
            System.out.print("La reserva ya fue convertida en venta, no se puede modificar ");
            return;
        }
        
        //Liberar asientos actuales temporalmente
        List<Integer> actuales = reservasAsientos.get(index);
        
        //Detectar zona original desde el primer asiento
        int asientoReferencia = actuales.get(0);
        String zonaOriginal = determinarUbicacion(asientoReferencia);
        
        //Establecer rango permitido de filas según la zona
        char filaMin ='A', filaMax = 'J';
        switch (zonaOriginal.toUpperCase()) {
            case "VIP" ->  { filaMin = 'A'; filaMax = 'B'; }
            case "Platea" ->  { filaMin = 'C'; filaMax = 'E'; }
            case "Balcon" ->  { filaMin = 'F'; filaMax = 'J'; }
            default -> { System.out.println("Zona desconocida"); }
        }
                for (int a : actuales) {
                    estadoAsientos[a] = "DISPONIBLE";
                    totalAsientosDisponibles++;
                    totalAsientosReservados--;
                }
                //Solicitar nuevos asientos
                System.out.println("Ingrese nueva cantidad de asientos (max " + MAX_ASIENTOS_POR_RESERVA + "): ");
                int cantidad = leerEnteroSeguro(sc);
                if (cantidad < 1 || cantidad > MAX_ASIENTOS_POR_RESERVA || cantidad > totalAsientosDisponibles) {
                    System.out.println("Cantidad invalida. Se mantienen los asientos anteriores"); 
                    //Volver a reservar los anteriores para no perderlos
                    for (int a : actuales) {
                        estadoAsientos[a] = "RESERVADO";
                        totalAsientosDisponibles--;
                        totalAsientosReservados++;  
                    }
                    return;
                }
                
                List<Integer> nuevos = new ArrayList<>();
                while (nuevos.size() < cantidad) {
                    mostrarMapa(); 
                    System.out.printf("Seleccione nuevo asiento %d de %d%n", nuevos.size() + 1, cantidad);
                
                    //Validar fila según zona original
                    char fila;
                    while (true) {
                        System.out.printf("Ingrese fila permitida (%c-%c) segun zona %s: ", filaMin, filaMax, zonaOriginal);
                        String filaStr = sc.nextLine().trim().toUpperCase();
                
                        if (filaStr.length() == 1) {
                            fila = filaStr.charAt(0);
                            if (fila >= filaMin && fila <= filaMax) {
                            break;
                            }
                        }
                            System.out.printf("Fila invalida para la zona %s (%c-%c). Intente nuevamente.%n", zonaOriginal, filaMin, filaMax);    
                    }
                    
                    System.out.print("Ingrese columna (1-10): ");
                    int columna = leerEnteroSeguro(sc);
                    
                    int indice = convertirFilaColumnaAIndice(fila, columna);
                    if (indice == -1 || !"DISPONIBLE".equalsIgnoreCase(estadoAsientos[indice])) {
                        System.out.println("Asiento invalido o no disponible");
                        continue;
                    }
                    if (nuevos.contains(indice)) {
                        System.out.println("Asiento ya seleccionado");
                        continue;
                    }
                    nuevos.add(indice);
                    estadoAsientos[indice] = "RESERVADO";
                    totalAsientosDisponibles--;
                    totalAsientosReservados++;
                
                }
                
                //Actualizar reservas con nuevos asientos
                reservasAsientos.set(index, nuevos);
                
                //Reiniciar timer de expiracion (cancelar el anterior y crear uno nuevo)
                if (index < reservasTimer.size()) {
                    Timer antiguo = reservasTimer.get(index);
                    if (antiguo != null) {
                        antiguo.cancel();
                        antiguo.purge();
                    } 
                    Timer nuevoTimer = new Timer ();
                    reservasTimer.set(index, nuevoTimer);
                    int idReserva = reservasID.get(index);
                    nuevoTimer.schedule(new TimerTask(){
                    @Override
                    public void run() {
                        expirarReserva(idReserva);
                    }
                }, TIEMPO_EXPIRACION);
            }
            System.out.println("Reserva modificada correctamente");
    }
            
    //CANCELAR RESERVA INGRESANDO SU ID
    private void cancelarReserva(Scanner sc) {
        System.out.println("\n---CANCELAR RESERVA---");
        System.out.print("Ingrese ID de reserva a cancelar: ");
        int id = leerEnteroSeguro(sc);
        
        int index = reservasID.indexOf(id);
        if (index == -1) {
            System.out.println("Reserva no encontrada");
            return;
        }
        if (reservasConvertidas.get(index)) {
            System.out.println("La reserva ya fue convertida en venta, no se puede cancelar");
            return;
        }
        
        eliminarReservaPorIndice(index, true, "Reserva cancelada correctamente");   
    }
    
    //Muestra todas las reservas activas (no expiradas y no convertidas en boletas)
    private void listarReservas() {
        System.out.println("\n---RESERVAS ACTIVAS---");
        boolean hayReservas = false;
        for (int i = 0; i < reservasID.size(); i++) {
            if (!reservasConvertidas.get(i)) {
                int id = reservasID.get(i);
                String nombre = reservasNombreCliente.get(i);
                String tipo = reservasTipoCliente.get(i);
                List<Integer> asientos = reservasAsientos.get(i);
                int cantidad = asientos.size();
                
                System.out.printf("ID: %d | Cliente: %s | Tipo: %s |Asientos: %d%n", id, nombre, tipo, cantidad);
                hayReservas = true;
            }
        }
        if (!hayReservas) {
            System.out.println("No hay reservas activas actualmente");
        }
    }
    
    //COMPRAR ENTRADAS DESDE UNA RESERVA EXISTENTE CONVIRTIÉNDOLA EN BOLETA
    private void comprarEntradas(Scanner sc) {
        System.out.println("\n---COMPRAR ENTRADAS---");
        System.out.print("Ingrese ID de reserva: ");
        int id = leerEnteroSeguro(sc);
        
        int index = reservasID.indexOf(id);
        if (index == -1) {
            System.out.println("Reserva no encontrada");
            return;
        }
        if (reservasConvertidas.get(index)) {
            System.out.println("Reserva ya convertida en venta");
            return;
        }
       
        String cliente = reservasNombreCliente.get(index);
        String tipoCliente = reservasTipoCliente.get(index);
        List<Integer> asientos = reservasAsientos.get(index);
        
        double totalBoleta = 0.0;
        
        for (int asiento : asientos) {
            String ubicacion = determinarUbicacion(asiento);
            double precioBase = obtenerPrecioBase(ubicacion);
            double descuento = calcularDescuento(tipoCliente, precioBase);
            double precioFinal = precioBase - descuento;
            
            //Guardar en historial registro de esta venta
            ventasUbicacion.add(ubicacion);
            ventasCostoFinal.add(precioFinal);
            ventasDescuento.add(descuento);
            
            //Mascar como vendido y actualizar contadores
            estadoAsientos[asiento] = "VENDIDO";
            totalAsientosReservados--;
            totalAsientosVendidos++;
            ingresosTotales += precioFinal;
            
            totalBoleta += precioFinal;           
        }
        
        //Crear boleta con ID propio
        int idBoleta = contadorBoletas++;
        boletasID.add(idBoleta); 
        boletasNombreCliente.add(cliente);
        boletasTipoCliente.add(tipoCliente);
        boletasAsientos.add(new ArrayList<>(asientos));
        boletasTotal.add(totalBoleta);
        boletasFecha.add(new Date());
       
        //Cancelar el timer de la reserva (si existe) 
        if (index < reservasTimer.size()) {
            Timer t = reservasTimer.get(index);
            if (t != null) {
                t.cancel();
                t.purge();
                reservasTimer.set(index, null); //Se deja la posición para mantener alineamiento de listas
            }
        }
        //Marcar reserva como convertida para que no pueda volver a usarse
        reservasConvertidas.set(index, true);
       
         
          System.out.printf("Compra realizada con exito.ID de boleta: %d | Total pagado: $%.2f%n", idBoleta, totalBoleta);
    }
    
    //IMPRIMIR BOLETA DETALLADA 
    private void imprimirBoleta(Scanner sc) {
        System.out.println("\n---IMPRIMIR BOLETA---");
        System.out.print("Ingrese ID de boleta: ");
        int idBoleta = leerEnteroSeguro(sc);
        int index = boletasID.indexOf(idBoleta);
        if (index == -1) {
        System.out.println("Boleta no encontrada");
        return;
        }
        
        String cliente = boletasNombreCliente.get(index);
        String tipoCliente = boletasTipoCliente.get(index);
        List<Integer> asientos = boletasAsientos.get(index);
        double totalFinal = boletasTotal.get(index);
        Date fechaCompra = boletasFecha.get(index);
        
        double totalBase = 0.0;
        double totalDescuento = 0.0;
        
       
        System.out.println("==========================================");
                System.out.println("======= TEATRO MORO BOLETA=======");
        System.out.println("==========================================");
        System.out.println("ID BOLETA: " + idBoleta);
                System.out.println("Obra: " + nombreObraActual);
                System.out.println("Nombre cliente: "+ cliente);
                System.out.println("Tipo Cliente: "+ tipoCliente);
                System.out.println("Fecha compra: "+ new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(fechaCompra));
        System.out.println("--------------------------------------------");
                System.out.println("Cantidad asientos: "+ asientos.size());
                System.out.println("Detalle de Asiento(s): ");
                for (int asiento : asientos) {
                   String ubicacion = determinarUbicacion(asiento);
                   double precioBase = obtenerPrecioBase(ubicacion);
                   double descuento = calcularDescuento(tipoCliente, precioBase);
                   double finalPorAsiento = precioBase - descuento;

                   totalBase += precioBase;
                   totalDescuento += descuento;

                    char fila = (char) ('A' + (asiento / COLUMNAS));
                    int columna = (asiento % COLUMNAS) +1;

                    System.out.printf("Asiento: %c%d (%s) | Base: $%.2f | Descuento: $%.2f | Final: $%.2f%n", fila,
                            columna, ubicacion, precioBase, descuento, finalPorAsiento);
                }
        
        System.out.println("---------------------------------------------------");
                System.out.printf("TOTAL BASE: $%.2f%n", totalBase);
                System.out.printf("DESCUENTO TOTAL: -$%.2f%n", totalDescuento);
                System.out.printf("TOTAL FINAL PAGADO: $%.2f%n", totalFinal);
        System.out.println("----------------------------------------------------");
        System.out.println("Gracias por su visita a " + NOMBRE_TEATRO );
        System.out.println("============================================");       
    }
    
    //Para acceder al historial de boletas
    private void listarBoletas() {
        System.out.println("\n---HISTORIAL DE BOLETAS---");
        
        if (boletasID.isEmpty()) {
            System.out.println("No hay boletas resgistradas");
            return;
        }
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        
        for (int i = 0; i < boletasID.size(); i++) {
            int id = boletasID.get(i);
            String nombre = boletasNombreCliente.get(i);
            double total = boletasTotal.get(i);
            Date fecha = boletasFecha.get(i);
            
            System.out.printf("ID Boleta: %d | Cliente %s | Total: $%.2f | Fecha: %s%n",
                    id, nombre, total, sdf.format(fecha));
        }
    }
    
    //MOSTRAR HISTORIAL DE VENTAS E INGRESOS ACUMULADOS
    private void mostrarVentas() {
        System.out.println("\n---HISTORIAL DE VENTAS---");
        
        if (ventasUbicacion.isEmpty()) {
            System.out.println("No se han registrado ventas");
            return;
        }
        for (int i = 0; i < ventasUbicacion.size(); i++) {
            System.out.printf("Venta #%d - Ubicacion: %s | Costo Final: $%.2f | Descuento: $%.2f%n",
                    i+1,
                    ventasUbicacion.get(i),
                    ventasCostoFinal.get(i),
                    ventasDescuento.get(i));
        }
        System.out.println("-----------------------------------------------");
                System.out.printf("INGRESO TOTAL ACUMULADO (todas las ventas): $%.2f%n", ingresosTotales);
        System.out.println("------------------------------------------------");    
    }    

    
    //MENÚ PRINCIPAL
    public void mostrarMenu() {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n---Bienvenido a " +NOMBRE_TEATRO +"---");
            System.out.println("\n---MENU PRINCIPAL---");
            System.out.println("1. Mostrar mapa de asientos");
            System.out.println("2. Reservas asiento(s)");
            System.out.println("3. Modificar reserva");
            System.out.println("4. Cancelar reserva");
            System.out.println("5. Comprar entradas ( confirmar reserva)");
            System.out.println("6. Imprimir boleta");
            System.out.println("7. Ver historial de ventas e ingresos acumulados");
            System.out.println("8. Ver reservas activas");
            System.out.println("9. Historial de boletas");
            System.out.println("10. Salir");
            System.out.print("Seleccione opcion: ");
            int opcion = leerEnteroSeguro(sc);
            switch (opcion) {
                case 1 -> mostrarMapa();
                case 2 -> reservarAsiento(sc);
                case 3 -> modificarReserva(sc);
                case 4 -> cancelarReserva(sc);
                case 5 -> comprarEntradas (sc);
                case 6 -> imprimirBoleta(sc);
                case 7 -> mostrarVentas();
                case 8 -> listarReservas();
                case 9 -> listarBoletas();
                case 10 -> {
                    System.out.println("Gracias por usar el sistema.");
                    sc.close();
                    return;
                }    
                default-> System.out.println("Opcion invalida. Intente de nuevo");    
            }
        }
    }
    //MAIN
    public static void main(String[] args) {
        TeatroMoroSemanaSiete sistemaTeatro = new TeatroMoroSemanaSiete();
        sistemaTeatro.mostrarMenu();
    }
    
}

    
    

