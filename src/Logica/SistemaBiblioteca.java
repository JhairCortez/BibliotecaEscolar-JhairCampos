package Logica;

import Datos.dArchivoTexto;
import Datos.dConexion;
import Datos.dRepositorioBinario;
import Datos.daoDevolucion;
import Datos.daoLibro;
import Datos.daoMulta;
import Datos.daoPrestamo;
import Datos.daoSocio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Fachada principal de la capa Lógica del Sistema de Gestión de Biblioteca Escolar.
 * Centraliza reglas de negocio, validaciones de unicidad, límites de préstamos,
 * aplicación polimórfica de multas y coordinación con la capa Datos.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class SistemaBiblioteca {

    private String nombreBiblioteca;
    private List<Libro> catalogoLibros;
    private List<Socio> listaSocios;
    private List<Prestamo> historialPrestamos;

    // Colaboradores de la capa de Datos (la capa Presentación nunca los importa)
    private final daoLibro libroDAO;
    private final daoSocio socioDAO;
    private final daoPrestamo prestamoDAO;
    private final daoDevolucion devolucionDAO;
    private final daoMulta multaDAO;
    private final dArchivoTexto archivoTexto;
    private final dRepositorioBinario repositorioBinario;

    private boolean conectadoBD;
    private String ultimoMensajeConexion;

    public SistemaBiblioteca() {
        this("Biblioteca Escolar — UCB San Pablo");
    }

    public SistemaBiblioteca(String nombreBiblioteca) {
        this.nombreBiblioteca = (nombreBiblioteca == null || nombreBiblioteca.trim().isEmpty())
                ? "Biblioteca Escolar — UCB San Pablo"
                : nombreBiblioteca.trim();
        this.catalogoLibros = new ArrayList<>();
        this.listaSocios = new ArrayList<>();
        this.historialPrestamos = new ArrayList<>();

        this.libroDAO = new daoLibro();
        this.socioDAO = new daoSocio();
        this.prestamoDAO = new daoPrestamo();
        this.devolucionDAO = new daoDevolucion();
        this.multaDAO = new daoMulta();
        this.archivoTexto = new dArchivoTexto();
        this.repositorioBinario = new dRepositorioBinario();

        this.conectadoBD = false;
        this.ultimoMensajeConexion = "Sin verificar";
        inicializarSistema();
    }

    private void inicializarSistema() {
        try {
            sincronizarDesdeBD();
            archivoTexto.registrarBitacora("Inicio del sistema con conexión activa a MySQL (db_biblioteca_escolar).");
        } catch (Exception ex) {
            this.conectadoBD = false;
            this.ultimoMensajeConexion = ex.getMessage();
            archivoTexto.registrarBitacora("Inicio del sistema sin conexión a MySQL: " + ex.getMessage());
        }
    }

    // =========================================================================
    // CONEXIÓN Y SINCRONIZACIÓN CON MYSQL
    // =========================================================================

    public boolean estaConectadoBD() {
        return conectadoBD;
    }

    public String getUltimoMensajeConexion() {
        return ultimoMensajeConexion;
    }

    public String probarConexionBD() {
        String diagnostico = dConexion.diagnosticarConexion();
        this.conectadoBD = dConexion.probarConexion();
        this.ultimoMensajeConexion = diagnostico;
        archivoTexto.registrarBitacora("Prueba de conexión BD: " + (conectadoBD ? "CONECTADO" : "SIN CONEXIÓN"));
        if (conectadoBD) {
            try {
                sincronizarDesdeBD();
            } catch (Exception ex) {
                return diagnostico + "\nAdvertencia al sincronizar datos: " + ex.getMessage();
            }
        }
        return diagnostico;
    }

    public void sincronizarDesdeBD() throws Exception {
        if (!dConexion.probarConexion()) {
            this.conectadoBD = false;
            this.ultimoMensajeConexion = dConexion.diagnosticarConexion();
            throw new IllegalStateException("No hay conexión disponible con MySQL en XAMPP.");
        }

        List<Libro> librosBD = libroDAO.listarTodos();
        List<Socio> sociosBD = socioDAO.listarTodos();
        List<Prestamo> prestamosBD = prestamoDAO.listarTodos(sociosBD, librosBD);
        Map<Integer, Devolucion> devolucionesPorPrestamo = devolucionDAO.listarPorPrestamo();

        for (Prestamo p : prestamosBD) {
            Devolucion dev = devolucionesPorPrestamo.get(p.getIdPrestamo());
            if (dev != null) {
                p.setDevolucion(dev);
                if (dev.getMulta() != null) {
                    Multa m = dev.getMulta();
                    m.setIdPrestamo(p.getIdPrestamo());
                    if (p.getSocio() != null) {
                        m.setNombreSocio(p.getSocio().getNombreCompleto());
                        m.setCiSocio(p.getSocio().getCi());
                    }
                }
            }
        }

        this.catalogoLibros = librosBD;
        this.listaSocios = sociosBD;
        this.historialPrestamos = prestamosBD;
        this.conectadoBD = true;
        this.ultimoMensajeConexion = "Conectado correctamente a db_biblioteca_escolar.";
    }

    private void verificarConexionActiva() {
        if (!conectadoBD && !dConexion.probarConexion()) {
            throw new IllegalStateException(
                    "MySQL no está conectado. Inicie el servicio MySQL en XAMPP y presione 'Probar Conexión BD'.");
        }
        this.conectadoBD = true;
    }

    // =========================================================================
    // GETTERS GENERALES
    // =========================================================================

    public String getNombreBiblioteca() {
        return nombreBiblioteca;
    }

    public void setNombreBiblioteca(String nombreBiblioteca) {
        if (nombreBiblioteca != null && !nombreBiblioteca.trim().isEmpty()) {
            this.nombreBiblioteca = nombreBiblioteca.trim();
        }
    }

    public List<Libro> getCatalogoLibros() {
        return Collections.unmodifiableList(catalogoLibros);
    }

    public List<Socio> getListaSocios() {
        return Collections.unmodifiableList(listaSocios);
    }

    public List<Prestamo> getHistorialPrestamos() {
        return Collections.unmodifiableList(historialPrestamos);
    }

    // =========================================================================
    // BÚSQUEDAS Y GESTIÓN DE LIBROS (MÉTODOS DEL DIAGRAMA PLANTUML + CRUD)
    // =========================================================================

    public List<Libro> buscarPorTitulo(String titulo) {
        List<Libro> resultados = new ArrayList<>();
        String filtro = normalizarTexto(titulo);
        for (Libro libro : catalogoLibros) {
            if (filtro.isEmpty() || normalizarTexto(libro.getTitulo()).contains(filtro)) {
                resultados.add(libro);
            }
        }
        return resultados;
    }

    public List<Libro> buscarPorAutor(String autor) {
        List<Libro> resultados = new ArrayList<>();
        String filtro = normalizarTexto(autor);
        for (Libro libro : catalogoLibros) {
            if (filtro.isEmpty() || normalizarTexto(libro.getAutor()).contains(filtro)) {
                resultados.add(libro);
            }
        }
        return resultados;
    }

    public List<Libro> buscarPorCategoria(String categoria) {
        List<Libro> resultados = new ArrayList<>();
        String filtro = normalizarTexto(categoria);
        for (Libro libro : catalogoLibros) {
            if (filtro.isEmpty() || normalizarTexto(libro.getCategoria()).contains(filtro)) {
                resultados.add(libro);
            }
        }
        return resultados;
    }

    public Libro buscarLibroPorId(int idLibro) {
        for (Libro libro : catalogoLibros) {
            if (libro.getIdLibro() == idLibro) {
                return libro;
            }
        }
        return null;
    }

    public void agregarLibro(Libro libro) throws Exception {
        if (libro == null) {
            throw new IllegalArgumentException("El libro no puede ser nulo.");
        }
        verificarConexionActiva();
        validarUnicidadIsbn(libro.getIsbn(), 0);
        int idGenerado = libroDAO.insertar(libro);
        libro.setIdLibro(idGenerado);
        catalogoLibros.add(libro);
        archivoTexto.registrarBitacora("Libro registrado: #" + idGenerado + " - " + libro.getTitulo() + " (ISBN: " + libro.getIsbn() + ")");
    }

    public void actualizarLibro(Libro libro) throws Exception {
        if (libro == null || libro.getIdLibro() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un libro válido para editar.");
        }
        verificarConexionActiva();
        validarUnicidadIsbn(libro.getIsbn(), libro.getIdLibro());
        libroDAO.actualizar(libro);
        sincronizarDesdeBD();
        archivoTexto.registrarBitacora("Libro actualizado: #" + libro.getIdLibro() + " - " + libro.getTitulo());
    }

    public void eliminarLibro(int idLibro) throws Exception {
        verificarConexionActiva();
        Libro objetivo = buscarLibroPorId(idLibro);
        if (objetivo == null) {
            throw new IllegalArgumentException("No se encontró el libro seleccionado.");
        }
        for (Prestamo p : historialPrestamos) {
            for (DetallePrestamo d : p.getDetalles()) {
                if (d.getLibro() != null && d.getLibro().getIdLibro() == idLibro) {
                    throw new IllegalStateException(
                            "No se puede eliminar el libro porque figura en el historial de préstamos (Préstamo #" + p.getIdPrestamo() + ").");
                }
            }
        }
        libroDAO.eliminar(idLibro);
        sincronizarDesdeBD();
        archivoTexto.registrarBitacora("Libro eliminado: #" + idLibro + " - " + objetivo.getTitulo());
    }

    private void validarUnicidadIsbn(String isbn, int idExcluir) {
        String isbnNorm = isbn.replaceAll("[\\-\\s]", "").toUpperCase(Locale.ROOT);
        for (Libro l : catalogoLibros) {
            if (l.getIdLibro() != idExcluir) {
                String existente = l.getIsbn().replaceAll("[\\-\\s]", "").toUpperCase(Locale.ROOT);
                if (existente.equals(isbnNorm)) {
                    throw new IllegalArgumentException("Ya existe un libro registrado con el ISBN: " + isbn);
                }
            }
        }
    }

    // =========================================================================
    // GESTIÓN DE SOCIOS (ESTUDIANTE / DOCENTE)
    // =========================================================================

    public Socio buscarSocioPorId(int idSocio) {
        for (Socio s : listaSocios) {
            if (s.getIdSocio() == idSocio) {
                return s;
            }
        }
        return null;
    }

    public List<Socio> buscarSocios(String criterio) {
        List<Socio> resultados = new ArrayList<>();
        String filtro = normalizarTexto(criterio);
        for (Socio s : listaSocios) {
            if (filtro.isEmpty()) {
                resultados.add(s);
                continue;
            }
            String extra = (s instanceof Estudiante)
                    ? ((Estudiante) s).getRude() + " " + ((Estudiante) s).getCurso() + " estudiante"
                    : ((Docente) s).getItem() + " " + ((Docente) s).getEspecialidad() + " docente";
            String combinado = normalizarTexto(s.getCi() + " " + s.getNombreCompleto() + " " + s.getTelefono() + " " + extra);
            if (combinado.contains(filtro)) {
                resultados.add(s);
            }
        }
        return resultados;
    }

    public void agregarSocio(Socio socio) throws Exception {
        if (socio == null) {
            throw new IllegalArgumentException("El socio no puede ser nulo.");
        }
        verificarConexionActiva();
        validarUnicidadSocio(socio, 0);
        int idGenerado = socioDAO.insertar(socio);
        socio.setIdSocio(idGenerado);
        listaSocios.add(socio);
        archivoTexto.registrarBitacora("Socio registrado: #" + idGenerado + " - " + socio.getNombreCompleto() + " (CI: " + socio.getCi() + ")");
    }

    public void actualizarSocio(Socio socio) throws Exception {
        if (socio == null || socio.getIdSocio() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un socio válido para actualizar.");
        }
        verificarConexionActiva();
        validarUnicidadSocio(socio, socio.getIdSocio());
        socioDAO.actualizar(socio);
        sincronizarDesdeBD();
        archivoTexto.registrarBitacora("Socio actualizado: #" + socio.getIdSocio() + " - " + socio.getNombreCompleto());
    }

    public void cambiarEstadoSocio(int idSocio, boolean activo) throws Exception {
        verificarConexionActiva();
        Socio s = buscarSocioPorId(idSocio);
        if (s == null) {
            throw new IllegalArgumentException("No se encontró el socio seleccionado.");
        }
        if (s.isEstadoActivo() == activo) {
            throw new IllegalStateException("El socio ya se encuentra " + (activo ? "activo." : "inactivo."));
        }
        socioDAO.actualizarEstado(idSocio, activo);
        sincronizarDesdeBD();
        archivoTexto.registrarBitacora("Estado de socio #" + idSocio + " (" + s.getNombreCompleto() + ") cambiado a: "
                + (activo ? "ACTIVO" : "INACTIVO"));
    }

    public void eliminarSocio(int idSocio) throws Exception {
        verificarConexionActiva();
        Socio s = buscarSocioPorId(idSocio);
        if (s == null) {
            throw new IllegalArgumentException("No se encontró el socio seleccionado.");
        }
        for (Prestamo p : historialPrestamos) {
            if (p.getSocio() != null && p.getSocio().getIdSocio() == idSocio) {
                throw new IllegalStateException(
                        "No se puede eliminar al socio porque tiene préstamos registrados en el historial. Puede desactivarlo en su lugar.");
            }
        }
        socioDAO.eliminar(idSocio);
        sincronizarDesdeBD();
        archivoTexto.registrarBitacora("Socio eliminado: #" + idSocio + " - " + s.getNombreCompleto());
    }

    private void validarUnicidadSocio(Socio candidato, int idExcluir) {
        String ciNorm = candidato.getCi().trim().toUpperCase(Locale.ROOT);
        for (Socio s : listaSocios) {
            if (s.getIdSocio() == idExcluir) {
                continue;
            }
            if (s.getCi().trim().toUpperCase(Locale.ROOT).equals(ciNorm)) {
                throw new IllegalArgumentException("Ya existe un socio registrado con el CI: " + candidato.getCi());
            }
            if (candidato instanceof Estudiante && s instanceof Estudiante) {
                String rudeCand = ((Estudiante) candidato).getRude().trim().toUpperCase(Locale.ROOT);
                String rudeEx = ((Estudiante) s).getRude().trim().toUpperCase(Locale.ROOT);
                if (rudeCand.equals(rudeEx)) {
                    throw new IllegalArgumentException("Ya existe un estudiante registrado con el RUDE: "
                            + ((Estudiante) candidato).getRude());
                }
            }
            if (candidato instanceof Docente && s instanceof Docente) {
                String itemCand = ((Docente) candidato).getItem().trim().toUpperCase(Locale.ROOT);
                String itemEx = ((Docente) s).getItem().trim().toUpperCase(Locale.ROOT);
                if (itemCand.equals(itemEx)) {
                    throw new IllegalArgumentException("Ya existe un docente registrado con el Ítem: "
                            + ((Docente) candidato).getItem());
                }
            }
        }
    }

    public int contarPrestamosActivosSocio(int idSocio) {
        int count = 0;
        for (Prestamo p : historialPrestamos) {
            if (p.estaActivo() && p.getSocio() != null && p.getSocio().getIdSocio() == idSocio) {
                count++;
            }
        }
        return count;
    }

    public int contarMultasPendientesSocio(int idSocio) {
        int count = 0;
        for (Prestamo p : historialPrestamos) {
            if (p.getSocio() != null && p.getSocio().getIdSocio() == idSocio
                    && p.getDevolucion() != null && p.getDevolucion().getMulta() != null) {
                Multa m = p.getDevolucion().getMulta();
                if (!m.isPagada() && m.getMontoTotal() > 0) {
                    count++;
                }
            }
        }
        return count;
    }

    public boolean tieneMultasPendientes(int idSocio) {
        return contarMultasPendientesSocio(idSocio) > 0;
    }

    // =========================================================================
    // GESTIÓN DE PRÉSTAMOS (MÉTODO DEL DIAGRAMA PLANTUML + VALIDACIONES)
    // =========================================================================

    public void registrarPrestamo(Prestamo prestamo) {
        if (prestamo == null) {
            throw new IllegalArgumentException("El préstamo no puede ser nulo.");
        }
        verificarConexionActiva();

        Socio socioRef = prestamo.getSocio();
        if (socioRef == null) {
            throw new IllegalArgumentException("Debe seleccionar un socio para registrar el préstamo.");
        }
        Socio socioActual = buscarSocioPorId(socioRef.getIdSocio());
        if (socioActual == null) {
            throw new IllegalArgumentException("El socio seleccionado no está registrado en el sistema.");
        }
        if (!socioActual.isEstadoActivo()) {
            throw new IllegalStateException(
                    "Préstamo bloqueado: el socio \"" + socioActual.getNombreCompleto() + "\" se encuentra INACTIVO.");
        }
        if (tieneMultasPendientes(socioActual.getIdSocio())) {
            throw new IllegalStateException(
                    "Préstamo bloqueado: el socio \"" + socioActual.getNombreCompleto()
                            + "\" tiene " + contarMultasPendientesSocio(socioActual.getIdSocio())
                            + " multa(s) pendiente(s) de pago.");
        }
        int activosActuales = contarPrestamosActivosSocio(socioActual.getIdSocio());
        int limite = socioActual.obtenerLimitePrestamos();
        if (activosActuales >= limite) {
            throw new IllegalStateException(
                    "Préstamo bloqueado: el socio \"" + socioActual.getNombreCompleto()
                            + "\" alcanzó su límite máximo de " + limite + " préstamo(s) activo(s) simultáneo(s).");
        }
        if (prestamo.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("Debe agregar al menos un libro al préstamo.");
        }

        // Validar disponibilidad de cada libro
        for (DetallePrestamo detalle : prestamo.getDetalles()) {
            if (detalle.getLibro() == null) {
                throw new IllegalArgumentException("Uno de los detalles no tiene un libro válido.");
            }
            Libro libroActual = buscarLibroPorId(detalle.getLibro().getIdLibro());
            if (libroActual == null) {
                throw new IllegalArgumentException("El libro \"" + detalle.getLibro().getTitulo() + "\" no existe en el catálogo.");
            }
            detalle.setLibro(libroActual);
            if (!libroActual.verificarDisponibilidad() || !detalle.validarCantidad()) {
                throw new IllegalStateException(
                        "Stock insuficiente para \"" + libroActual.getTitulo()
                                + "\". Solicitado: " + detalle.getCantidad()
                                + ", Disponible: " + libroActual.getStockDisponible() + ".");
            }
        }

        prestamo.setSocio(socioActual);
        prestamo.setEstado(Prestamo.ESTADO_ACTIVO);

        try {
            int idGenerado = prestamoDAO.insertar(prestamo);
            prestamo.setIdPrestamo(idGenerado);
            sincronizarDesdeBD();
            archivoTexto.registrarBitacora("Préstamo #" + idGenerado + " registrado para "
                    + socioActual.getNombreCompleto() + " (" + prestamo.getTotalEjemplares() + " ejemplar/es).");
        } catch (RuntimeException rex) {
            throw rex;
        } catch (Exception ex) {
            throw new IllegalStateException("Error al guardar el préstamo en MySQL: " + ex.getMessage(), ex);
        }
    }

    public List<Prestamo> obtenerPrestamosActivos() {
        List<Prestamo> activos = new ArrayList<>();
        for (Prestamo p : historialPrestamos) {
            if (p.estaActivo()) {
                activos.add(p);
            }
        }
        return activos;
    }

    public List<Prestamo> obtenerPrestamosVencidos() {
        List<Prestamo> vencidos = new ArrayList<>();
        for (Prestamo p : historialPrestamos) {
            if (p.estaVencido()) {
                vencidos.add(p);
            }
        }
        return vencidos;
    }

    public Prestamo buscarPrestamoPorId(int idPrestamo) {
        for (Prestamo p : historialPrestamos) {
            if (p.getIdPrestamo() == idPrestamo) {
                return p;
            }
        }
        return null;
    }

    // =========================================================================
    // DEVOLUCIONES Y MULTAS
    // =========================================================================

    public String previsualizarDevolucion(int idPrestamo, LocalDate fechaReal, ICalculoMulta estrategia) {
        Prestamo prestamo = buscarPrestamoPorId(idPrestamo);
        if (prestamo == null) {
            throw new IllegalArgumentException("No se encontró el préstamo #" + idPrestamo);
        }
        LocalDate entrega = fechaReal != null ? fechaReal : LocalDate.now();
        Devolucion temporal = new Devolucion(0, entrega, "");
        int dias = temporal.calcularDiasRetraso(prestamo.getFechaDevolucionPrevista());
        double monto = (dias > 0 && estrategia != null) ? estrategia.calcularMonto(dias) : 0.0;

        StringBuilder sb = new StringBuilder();
        sb.append("Préstamo #").append(prestamo.getIdPrestamo())
                .append(" — Socio: ").append(prestamo.getSocio().getNombreCompleto()).append("\n");
        sb.append("Fecha prevista: ").append(prestamo.getFechaDevolucionPrevista())
                .append(" | Fecha real: ").append(entrega).append("\n");
        sb.append("Días de retraso: ").append(dias).append(" día(s)\n");
        if (dias == 0) {
            sb.append("Resultado: Devolución puntual — Sin multa (Bs. 0.00).");
        } else {
            sb.append("Estrategia: ").append(estrategia).append("\n");
            sb.append(String.format(Locale.US, "Monto calculado: Bs. %.2f", monto));
            if (estrategia instanceof MultaExonerada) {
                sb.append(" (EXONERADA)");
            }
        }
        return sb.toString();
    }

    public Devolucion registrarDevolucion(int idPrestamo, LocalDate fechaReal,
                                          String observaciones, ICalculoMulta estrategia) throws Exception {
        verificarConexionActiva();
        Prestamo prestamo = buscarPrestamoPorId(idPrestamo);
        if (prestamo == null) {
            throw new IllegalArgumentException("No se encontró el préstamo #" + idPrestamo);
        }
        if (!prestamo.estaActivo()) {
            throw new IllegalStateException("El préstamo #" + idPrestamo + " ya fue devuelto anteriormente.");
        }

        LocalDate entrega = fechaReal != null ? fechaReal : LocalDate.now();
        if (entrega.isBefore(prestamo.getFechaPrestamo())) {
            throw new IllegalArgumentException("La fecha real de entrega no puede ser anterior a la fecha del préstamo ("
                    + prestamo.getFechaPrestamo() + ").");
        }

        Devolucion devolucion = new Devolucion(0, entrega, observaciones);
        int diasRetraso = devolucion.calcularDiasRetraso(prestamo.getFechaDevolucionPrevista());

        Multa multaGenerada = null;
        if (diasRetraso > 0) {
            ICalculoMulta estrategiaUsar = estrategia != null ? estrategia : new MultaEstandar();
            multaGenerada = devolucion.generarMulta(estrategiaUsar);
            multaGenerada.setIdPrestamo(prestamo.getIdPrestamo());
            multaGenerada.setNombreSocio(prestamo.getSocio().getNombreCompleto());
            multaGenerada.setCiSocio(prestamo.getSocio().getCi());
        }

        int idDev = devolucionDAO.registrarDevolucionTransaccional(prestamo, devolucion, multaGenerada);
        devolucion.setIdDevolucion(idDev);

        sincronizarDesdeBD();

        String detalleMulta = (multaGenerada == null)
                ? "Sin multa"
                : String.format(Locale.US, "Multa %s Bs. %.2f (%d día/s)",
                multaGenerada.obtenerDescripcionEstado(), multaGenerada.getMontoTotal(), diasRetraso);
        archivoTexto.registrarBitacora("Devolución #" + idDev + " registrada para Préstamo #" + idPrestamo + " — " + detalleMulta);

        Prestamo actualizado = buscarPrestamoPorId(idPrestamo);
        return actualizado != null && actualizado.getDevolucion() != null ? actualizado.getDevolucion() : devolucion;
    }

    public List<Multa> obtenerListaMultas() {
        List<Multa> multas = new ArrayList<>();
        for (Prestamo p : historialPrestamos) {
            if (p.getDevolucion() != null && p.getDevolucion().getMulta() != null) {
                multas.add(p.getDevolucion().getMulta());
            }
        }
        return multas;
    }

    public Multa buscarMultaPorId(int idMulta) {
        for (Multa m : obtenerListaMultas()) {
            if (m.getIdMulta() == idMulta) {
                return m;
            }
        }
        return null;
    }

    public void registrarPagoMulta(int idMulta) throws Exception {
        verificarConexionActiva();
        Multa multa = buscarMultaPorId(idMulta);
        if (multa == null) {
            throw new IllegalArgumentException("No se encontró la multa #" + idMulta);
        }
        multa.registrarPago();
        multaDAO.marcarComoPagada(idMulta);
        sincronizarDesdeBD();
        archivoTexto.registrarBitacora(String.format(Locale.US,
                "Pago registrado para Multa #%d (Socio: %s, Monto: Bs. %.2f).",
                idMulta, multa.getNombreSocio(), multa.getMontoTotal()));
    }

    // =========================================================================
    // REPORTES, EXPORTACIÓN UTF-8, BITÁCORA Y RESPALDO BINARIO (.dat)
    // =========================================================================

    public ReporteLibrosSolicitados generarReporteMasSolicitados() {
        return generarReporteMasSolicitados(LocalDate.now().minusDays(30), LocalDate.now());
    }

    public ReporteLibrosSolicitados generarReporteMasSolicitados(LocalDate fechaInicio, LocalDate fechaFin) {
        ReporteLibrosSolicitados reporte = new ReporteLibrosSolicitados(fechaInicio, fechaFin);
        reporte.procesarRanking(historialPrestamos);
        archivoTexto.registrarBitacora("Reporte de libros más solicitados generado ("
                + reporte.getTotalPrestamosPeriodo() + " préstamo/s analizado/s).");
        return reporte;
    }

    public String exportarReporteTexto(IReportable reportable, String rutaArchivo) throws Exception {
        if (reportable == null) {
            throw new IllegalArgumentException("No hay contenido reportable para exportar.");
        }
        String rutaFinal = archivoTexto.exportarReporte(reportable, rutaArchivo);
        archivoTexto.registrarBitacora("Archivo TXT exportado en UTF-8: " + rutaFinal);
        return rutaFinal;
    }

    public String exportarComprobantePrestamo(Prestamo prestamo, String rutaArchivo) throws Exception {
        if (prestamo == null) {
            throw new IllegalArgumentException("Debe seleccionar un préstamo para exportar.");
        }
        IReportable adaptador = prestamo::generarComprobanteTexto;
        return exportarReporteTexto(adaptador, rutaArchivo);
    }

    public String leerBitacora() throws Exception {
        return archivoTexto.leerBitacora();
    }

    public String guardarRespaldoBinario(String rutaArchivo) throws Exception {
        String rutaFinal = repositorioBinario.guardarRespaldo(
                rutaArchivo, nombreBiblioteca, catalogoLibros, listaSocios, historialPrestamos);
        archivoTexto.registrarBitacora("Respaldo binario (.dat) guardado en: " + rutaFinal);
        return rutaFinal;
    }

    public String leerRespaldoBinario(String rutaArchivo) throws Exception {
        String resumen = repositorioBinario.leerRespaldoResumen(rutaArchivo);
        archivoTexto.registrarBitacora("Respaldo binario (.dat) leído desde: " + rutaArchivo);
        return resumen;
    }

    // =========================================================================
    // MÉTRICAS KPI PARA DASHBOARD
    // =========================================================================

    public int getTotalTitulos() {
        return catalogoLibros.size();
    }

    public int getTotalEjemplaresDisponibles() {
        int total = 0;
        for (Libro l : catalogoLibros) {
            total += l.getStockDisponible();
        }
        return total;
    }

    public int getTotalSociosActivos() {
        int total = 0;
        for (Socio s : listaSocios) {
            if (s.isEstadoActivo()) {
                total++;
            }
        }
        return total;
    }

    public int getTotalPrestamosActivos() {
        return obtenerPrestamosActivos().size();
    }

    public int getTotalPrestamosVencidos() {
        return obtenerPrestamosVencidos().size();
    }

    public int getTotalMultasPendientes() {
        int total = 0;
        for (Multa m : obtenerListaMultas()) {
            if (!m.isPagada() && m.getMontoTotal() > 0) {
                total++;
            }
        }
        return total;
    }

    public double getMontoMultasPendientes() {
        double suma = 0.0;
        for (Multa m : obtenerListaMultas()) {
            if (!m.isPagada() && m.getMontoTotal() > 0) {
                suma += m.getMontoTotal();
            }
        }
        return Math.round(suma * 100.0) / 100.0;
    }

    private String normalizarTexto(String texto) {
        return texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
    }
}
