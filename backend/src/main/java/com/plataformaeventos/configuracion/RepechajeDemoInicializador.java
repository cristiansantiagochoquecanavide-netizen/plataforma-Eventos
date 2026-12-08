package com.plataformaeventos.configuracion;

import com.plataformaeventos.categorias.modelo.Categoria;
import com.plataformaeventos.categorias.repositorio.CategoriaRepository;
import com.plataformaeventos.cupones.modelo.CuponDescuento;
import com.plataformaeventos.cupones.repositorio.CuponDescuentoRepository;
import com.plataformaeventos.encuestas.modelo.EncuestaSatisfaccion;
import com.plataformaeventos.encuestas.repositorio.EncuestaSatisfaccionRepository;
import com.plataformaeventos.eventos.modelo.EstadoEvento;
import com.plataformaeventos.eventos.modelo.Evento;
import com.plataformaeventos.eventos.modelo.TipoEntrada;
import com.plataformaeventos.eventos.repositorio.EventoRepository;
import com.plataformaeventos.eventos.repositorio.TipoEntradaRepository;
import com.plataformaeventos.inscripciones.modelo.Inscripcion;
import com.plataformaeventos.inscripciones.repositorio.InscripcionRepository;
import com.plataformaeventos.listaespera.modelo.ListaEspera;
import com.plataformaeventos.listaespera.repositorio.ListaEsperaRepository;
import com.plataformaeventos.notificaciones.modelo.AlertaPush;
import com.plataformaeventos.notificaciones.repositorio.AlertaPushRepository;
import com.plataformaeventos.organizaciones.modelo.MembresiaOrganizacion;
import com.plataformaeventos.organizaciones.modelo.Organizacion;
import com.plataformaeventos.organizaciones.repositorio.MembresiaOrganizacionRepository;
import com.plataformaeventos.organizaciones.repositorio.OrganizacionRepository;
import com.plataformaeventos.ponentes.modelo.EventoPonente;
import com.plataformaeventos.ponentes.modelo.Ponente;
import com.plataformaeventos.ponentes.repositorio.EventoPonenteRepository;
import com.plataformaeventos.ponentes.repositorio.PonenteRepository;
import com.plataformaeventos.roles.modelo.Rol;
import com.plataformaeventos.roles.repositorio.RolRepository;
import com.plataformaeventos.usuarios.modelo.EstadoUsuario;
import com.plataformaeventos.usuarios.modelo.Usuario;
import com.plataformaeventos.usuarios.repositorio.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Configuration
@ConditionalOnProperty(name = "demo.seed.enabled", havingValue = "true")
public class RepechajeDemoInicializador {

    private static final Logger LOGGER = LoggerFactory.getLogger(RepechajeDemoInicializador.class);

    static final String EVENTO_WAITLIST = "Masterclass Arquitectura Cloud & IA";
    static final String EVENTO_CUPONES = "Cumbre de Innovacion Digital 2026";
    static final String EVENTO_ENCUESTAS_IA = "Foro Latinoamericano de Arquitectura y Datos 2026";
    static final String EVENTO_ENCUESTA_PENDIENTE = "Taller Practico de Seguridad en la Nube";

    private static final List<BrandingDemo> BRANDING_ORGS = List.of(
            new BrandingDemo("principal", "/branding/logo-principal.svg", "#0b6656", "#d79b24",
                    "Experiencias memorables con gestion inteligente"),
            new BrandingDemo("waow-conciertos", "/branding/logo-waow-conciertos.svg", "#5b21b6", "#f59e0b",
                    "Produccion de conciertos y espectaculos en vivo"),
            new BrandingDemo("demo-universidad-norte", "/branding/logo-demo-universidad-norte.svg", "#1d4ed8", "#38bdf8",
                    "Formacion universitaria e innovacion academica"),
            new BrandingDemo("demo-centro-cultural-sur", "/branding/logo-demo-centro-cultural-sur.svg", "#be123c", "#fbbf24",
                    "Encuentros culturales y expresion artistica"),
            new BrandingDemo("fundacion-suma-qamana", "/branding/logo-fundacion-suma-qamana.svg", "#15803d", "#facc15",
                    "Impacto social y liderazgo comunitario sostenible"),
            new BrandingDemo("nexo-andino-tecnologia", "/branding/logo-nexo-andino-tecnologia.svg", "#0f766e", "#2dd4bf",
                    "Conectando talento tecnologico y startups andinas"),
            new BrandingDemo("casa-cultural-la-estacion", "/branding/logo-casa-cultural-la-estacion.svg", "#9a3412", "#eab308",
                    "Arte, musica y memoria cultural en comunidad"),
            new BrandingDemo("camara-creativa-del-valle", "/branding/logo-camara-creativa-del-valle.svg", "#7c2d12", "#fb923c",
                    "Impulsando negocios creativos y alianzas regionales"),
            new BrandingDemo("club-deportivo-illimani", "/branding/logo-club-deportivo-illimani.svg", "#0369a1", "#fde047",
                    "Deporte, salud y formacion integral en altura")
    );

    private static final List<EncuestaSeed> ENCUESTAS_FORO = List.of(
            new EncuestaSeed("encuesta01@demo.local", "Andrea", "Soliz", 5, 10,
                    "Excelente organizacion general y ponentes de altisimo nivel; las demos de arquitectura fueron muy claras."),
            new EncuestaSeed("encuesta02@demo.local", "Bruno", "Cardenas", 5, 9,
                    "Muy buen balance entre teoria y casos reales. El networking en los descansos aporto mucho valor."),
            new EncuestaSeed("encuesta03@demo.local", "Carla", "Limachi", 5, 10,
                    "El ingreso con codigo QR fue rapidisimo y los materiales compartidos por los expositores fueron excelentes."),
            new EncuestaSeed("encuesta04@demo.local", "Daniel", "Quiroga", 4, 8,
                    "Contenido tecnico solido y bien estructurado, aunque las filas del refrigerio fueron demasiado largas."),
            new EncuestaSeed("encuesta05@demo.local", "Esteban", "Vargas", 4, 8,
                    "Grandes charlas sobre nube y datos. Como mejora, el aire acondicionado del auditorio estuvo muy frio."),
            new EncuestaSeed("encuesta06@demo.local", "Fabiola", "Montes", 4, 7,
                    "Los expositores dominaban cada tema, pero la red Wi-Fi se saturo durante el taller practico."),
            new EncuestaSeed("encuesta07@demo.local", "Gustavo", "Rios", 3, 6,
                    "Temario interesante, sin embargo hubo problemas de audio al inicio y el espacio para preguntas fue muy corto."),
            new EncuestaSeed("encuesta08@demo.local", "Helena", "Arce", 3, 5,
                    "La agenda se retraso veinte minutos y desde las filas traseras costaba leer las diapositivas."),
            new EncuestaSeed("encuesta09@demo.local", "Ivan", "Choque", 2, 4,
                    "La conectividad Wi-Fi fallo varias veces durante los ejercicios guiados y la acreditacion estuvo congestionada."),
            new EncuestaSeed("encuesta10@demo.local", "Jimena", "Terceros", 2, 3,
                    "Esperaba laboratorios con codigo mas avanzado; falto tiempo para resolver dudas y hubo ruido en los pasillos.")
    );

    @Bean
    @Order(200)
    ApplicationRunner inicializarDatosRepechaje(
            OrganizacionRepository organizaciones,
            CategoriaRepository categorias,
            EventoRepository eventos,
            TipoEntradaRepository tiposEntrada,
            UsuarioRepository usuarios,
            RolRepository roles,
            MembresiaOrganizacionRepository membresias,
            PasswordEncoder passwordEncoder,
            PonenteRepository ponentes,
            EventoPonenteRepository eventoPonentes,
            CuponDescuentoRepository cupones,
            InscripcionRepository inscripciones,
            ListaEsperaRepository listaEspera,
            EncuestaSatisfaccionRepository encuestas,
            AlertaPushRepository alertasPush,
            TransactionTemplate tx
    ) {
        return args -> tx.executeWithoutResult(status -> sembrarDatos(
                organizaciones, categorias, eventos, tiposEntrada, usuarios, roles,
                membresias, passwordEncoder, ponentes, eventoPonentes, cupones,
                inscripciones, listaEspera, encuestas, alertasPush
        ));
    }

    void sembrarDatos(
            OrganizacionRepository organizaciones,
            CategoriaRepository categorias,
            EventoRepository eventos,
            TipoEntradaRepository tiposEntrada,
            UsuarioRepository usuarios,
            RolRepository roles,
            MembresiaOrganizacionRepository membresias,
            PasswordEncoder passwordEncoder,
            PonenteRepository ponentes,
            EventoPonenteRepository eventoPonentes,
            CuponDescuentoRepository cupones,
            InscripcionRepository inscripciones,
            ListaEsperaRepository listaEspera,
            EncuestaSatisfaccionRepository encuestas,
            AlertaPushRepository alertasPush
    ) {
        // 1. Branding White-Label por organizacion demo con recursos locales controlados
        for (BrandingDemo b : BRANDING_ORGS) {
            aplicarBrandingSiPorDefecto(organizaciones, b.slug(), b.logoUrl(), b.colorPrimario(), b.colorSecundario(), b.lema());
        }

        Optional<Organizacion> principalOpt = organizaciones.findBySlug("principal");
        if (principalOpt.isEmpty()) {
            return;
        }
        Organizacion org = principalOpt.get();

        Rol rolParticipante = roles.findByNombre("PARTICIPANTE").orElse(null);
        if (rolParticipante == null) {
            return;
        }

        Categoria categoriaTech = categorias.findByOrganizacionIdOrderByNombreAsc(org.getId()).stream()
                .findFirst()
                .orElseGet(() -> categorias.save(new Categoria("Tecnologia", "Eventos de innovacion y tecnologia", org)));

        OffsetDateTime ahora = OffsetDateTime.now(ZoneOffset.UTC).withMinute(0).withSecond(0).withNano(0);

        // 2. Usuarios demo para waitlist (3 inscritos activos + 3 en cola de espera)
        Usuario uInscrito1 = asegurarParticipante(usuarios, membresias, passwordEncoder, org, rolParticipante, "Lucia", "Mendoza", "lucia.waitlist@demo.local");
        Usuario uInscrito2 = asegurarParticipante(usuarios, membresias, passwordEncoder, org, rolParticipante, "Carlos", "Paredes", "carlos.waitlist@demo.local");
        Usuario uInscrito3 = asegurarParticipante(usuarios, membresias, passwordEncoder, org, rolParticipante, "Marcos", "Herrera", "marcos.waitlist@demo.local");
        Usuario uEspera1 = asegurarParticipante(usuarios, membresias, passwordEncoder, org, rolParticipante, "Valeria", "Rojas", "valeria.waitlist@demo.local");
        Usuario uEspera2 = asegurarParticipante(usuarios, membresias, passwordEncoder, org, rolParticipante, "Diego", "Salazar", "diego.waitlist@demo.local");
        Usuario uEspera3 = asegurarParticipante(usuarios, membresias, passwordEncoder, org, rolParticipante, "Camila", "Fuentes", "camila.waitlist@demo.local");
        Usuario participantePrincipal = usuarios.findByCorreo("participanteeventos@gmail.com").orElse(uInscrito1);

        // 3. Escenario 1: Evento publicado con aforo completo (3/3) y 3 personas en lista de espera
        Evento eventoLleno = eventos.findFirstByNombreIgnoreCaseAndOrganizacionId(EVENTO_WAITLIST, org.getId())
                .orElseGet(() -> {
                    Evento e = new Evento(
                            EVENTO_WAITLIST,
                            "Sesion practica intensiva sobre despliegue en nube, contenedores Docker y microservicios de IA aplicados a eventos.",
                            ahora.plusDays(12).withHour(18),
                            ahora.plusDays(12).withHour(21),
                            "Auditorio Central - Piso 2",
                            EstadoEvento.PUBLICADO,
                            categoriaTech,
                            null,
                            3
                    );
                    e.asignarOrganizacion(org);
                    return eventos.save(e);
                });

        if (eventoLleno.getAforoMaximo() != null && eventoLleno.getAforoMaximo() < 3) {
            eventoLleno.configurarProgramacion(eventoLleno.getEspacio(), 3);
            eventoLleno = eventos.save(eventoLleno);
        }

        Evento eventoLlenoFinal = eventoLleno;
        TipoEntrada entradaPro = tiposEntrada.findByEventoIdAndActivoTrueOrderByPrecioAsc(eventoLleno.getId()).stream()
                .findFirst()
                .orElseGet(() -> tiposEntrada.save(new TipoEntrada(org, eventoLlenoFinal, "Entrada Pro", new BigDecimal("120.00"), 3, "Acceso completo + certificado")));
        if (entradaPro.getCupoMaximo() != null && entradaPro.getCupoMaximo() < 3) {
            entradaPro.setCupoMaximo(3);
            entradaPro = tiposEntrada.save(entradaPro);
        }

        asegurarInscripcion(inscripciones, org, eventoLleno, uInscrito1, entradaPro);
        asegurarInscripcion(inscripciones, org, eventoLleno, uInscrito2, entradaPro);
        asegurarInscripcion(inscripciones, org, eventoLleno, uInscrito3, entradaPro);
        asegurarWaitlist(listaEspera, org, eventoLleno, uEspera1, entradaPro);
        asegurarWaitlist(listaEspera, org, eventoLleno, uEspera2, entradaPro);
        asegurarWaitlist(listaEspera, org, eventoLleno, uEspera3, entradaPro);

        // 4. Escenario 3: Evento publicado con cupo y entradas de pago para probar Cupones + Ponentes
        Evento eventoCupones = eventos.findFirstByNombreIgnoreCaseAndOrganizacionId(EVENTO_CUPONES, org.getId())
                .orElseGet(() -> {
                    Evento e = new Evento(
                            EVENTO_CUPONES,
                            "Encuentro anual de tecnologia, emprendimiento y transformacion digital con ponentes internacionales.",
                            ahora.plusDays(20).withHour(9),
                            ahora.plusDays(20).withHour(18),
                            "Centro de Convenciones - Salon Principal",
                            EstadoEvento.PUBLICADO,
                            categoriaTech,
                            null,
                            80
                    );
                    e.asignarOrganizacion(org);
                    return eventos.save(e);
                });

        if (tiposEntrada.findByEventoIdAndActivoTrueOrderByPrecioAsc(eventoCupones.getId()).isEmpty()) {
            tiposEntrada.save(new TipoEntrada(org, eventoCupones, "General", new BigDecimal("150.00"), 60, "Acceso a todas las charlas"));
            tiposEntrada.save(new TipoEntrada(org, eventoCupones, "VIP Networking", new BigDecimal("280.00"), 20, "Primera fila + networking con ponentes"));
        }

        // Cupones solicitados en tenant principal (aislados por organizacion)
        asegurarCupon(cupones, org, null, "DESCUENTO20", "20% de descuento en eventos de la organizacion",
                CuponDescuento.TipoDescuento.PORCENTAJE, new BigDecimal("20.00"), 100, ahora.plusDays(60), true, 0);
        asegurarCupon(cupones, org, null, "VIP50", "Bs 50 de descuento fijo en entradas VIP o General",
                CuponDescuento.TipoDescuento.MONTO_FIJO, new BigDecimal("50.00"), 50, ahora.plusDays(30), true, 0);
        asegurarCupon(cupones, org, null, "VENCIDO10", "Cupon promocional expirado para pruebas de vigencia",
                CuponDescuento.TipoDescuento.PORCENTAJE, new BigDecimal("10.00"), 20, ahora.minusDays(5), true, 0);
        asegurarCupon(cupones, org, null, "AGOTADO", "Cupon activo pero con limite de usos agotado",
                CuponDescuento.TipoDescuento.MONTO_FIJO, new BigDecimal("30.00"), 1, ahora.plusDays(30), true, 1);

        // 5. Escenario 2a: Evento FINALIZADO con 10 encuestas variadas para resumen y analisis IA
        Evento eventoEncuestasIa = eventos.findFirstByNombreIgnoreCaseAndOrganizacionId(EVENTO_ENCUESTAS_IA, org.getId())
                .orElseGet(() -> {
                    Evento e = new Evento(
                            EVENTO_ENCUESTAS_IA,
                            "Congreso tecnico finalizado sobre arquitectura cloud, ingenieria de datos y gobierno de plataformas.",
                            ahora.minusDays(15).withHour(9),
                            ahora.minusDays(15).withHour(18),
                            "Centro de Convenciones - Auditorio A",
                            EstadoEvento.FINALIZADO,
                            categoriaTech,
                            null,
                            120
                    );
                    e.asignarOrganizacion(org);
                    return eventos.save(e);
                });

        for (EncuestaSeed seed : ENCUESTAS_FORO) {
            Usuario asistente = asegurarParticipante(usuarios, membresias, passwordEncoder, org, rolParticipante,
                    seed.nombres(), seed.apellidos(), seed.correo());
            asegurarInscripcion(inscripciones, org, eventoEncuestasIa, asistente, null);
            asegurarEncuesta(encuestas, org, eventoEncuestasIa, asistente, seed.calificacion(), seed.nps(), seed.comentario());
        }

        // 6. Escenario 2b: Evento FINALIZADO con participante inscrito que aun no ha calificado
        Evento eventoEncuestaPendiente = eventos.findFirstByNombreIgnoreCaseAndOrganizacionId(EVENTO_ENCUESTA_PENDIENTE, org.getId())
                .orElseGet(() -> {
                    Evento e = new Evento(
                            EVENTO_ENCUESTA_PENDIENTE,
                            "Taller practico finalizado sobre hardening, gestion de secretos y monitoreo de seguridad en la nube.",
                            ahora.minusDays(7).withHour(14),
                            ahora.minusDays(7).withHour(18),
                            "Laboratorio Cloud - Sala 3",
                            EstadoEvento.FINALIZADO,
                            categoriaTech,
                            null,
                            60
                    );
                    e.asignarOrganizacion(org);
                    return eventos.save(e);
                });

        asegurarInscripcion(inscripciones, org, eventoEncuestaPendiente, participantePrincipal, null);
        asegurarInscripcion(inscripciones, org, eventoEncuestaPendiente, uInscrito1, null);

        // 7. Escenario 4: 7 ponentes ficticios con recursos locales asignados a eventos
        Ponente p1 = asegurarPonente(ponentes, org, "Dra. Sofia Alvarez", "Inteligencia Artificial Aplicada", "DeepTech Andina",
                "Investigadora y arquitecta de soluciones de IA generativa con 12 anos de experiencia en sistemas distribuidos.",
                "/branding/speakers/speaker-sofia-alvarez.svg", "https://linkedin.com/in/sofia-alvarez-demo");
        Ponente p2 = asegurarPonente(ponentes, org, "Ing. Mateo Villarroel", "Arquitectura Cloud & DevOps", "CloudScale Sur",
                "Especialista en Kubernetes, Docker y plataformas SaaS multi-tenant de alta disponibilidad.",
                "/branding/speakers/speaker-mateo-villarroel.svg", "https://linkedin.com/in/mateo-villarroel-demo");
        Ponente p3 = asegurarPonente(ponentes, org, "Lic. Gabriela Torrico", "Experiencia de Usuario y Producto", "Estudio UX Lab",
                "Disenadora principal de productos digitales y estrategias de conversion en eventos masivos.",
                "/branding/speakers/speaker-gabriela-torrico.svg", "https://linkedin.com/in/gabriela-torrico-demo");
        Ponente p4 = asegurarPonente(ponentes, org, "MSc. Rodrigo Montano", "Ciberseguridad y Zero Trust", "Escudo Digital",
                "Consultor en seguridad aplicativa, auditoria criptografica y proteccion de identidades en entornos cloud.",
                "/branding/speakers/speaker-rodrigo-montano.svg", "https://linkedin.com/in/rodrigo-montano-demo");
        Ponente p5 = asegurarPonente(ponentes, org, "Dra. Elena Camacho", "Ingenieria de Datos y Analitica", "DataPulse Latam",
                "Lider de plataformas analiticas en tiempo real y modelos predictivos para operaciones de eventos.",
                "/branding/speakers/speaker-elena-camacho.svg", "https://linkedin.com/in/elena-camacho-demo");
        Ponente p6 = asegurarPonente(ponentes, org, "Ing. Javier Paredes", "Sistemas Distribuidos y Microservicios", "Arquitectura Viva",
                "Arquitecto backend enfocado en resiliencia, mensajeria asincrona y observabilidad de servicios criticos.",
                "/branding/speakers/speaker-javier-paredes.svg", "https://linkedin.com/in/javier-paredes-demo");
        Ponente p7 = asegurarPonente(ponentes, org, "Lic. Natalia Soria", "Estrategia de Eventos y Comunidades Tech", "Comunidad Conecta",
                "Directora de programas de comunidad y experiencias hibridas para congresos tecnologicos en Latinoamerica.",
                "/branding/speakers/speaker-natalia-soria.svg", "https://linkedin.com/in/natalia-soria-demo");

        asegurarPonenteEvento(eventoPonentes, org, eventoLleno, p1, "Agentes de IA en produccion y observabilidad", 1);
        asegurarPonenteEvento(eventoPonentes, org, eventoLleno, p2, "Contenedores eficientes y despliegue en la nube", 2);
        asegurarPonenteEvento(eventoPonentes, org, eventoCupones, p1, "Keynote: El futuro de las plataformas inteligentes", 1);
        asegurarPonenteEvento(eventoPonentes, org, eventoCupones, p2, "Escalabilidad Multi-Tenant sin friccion", 2);
        asegurarPonenteEvento(eventoPonentes, org, eventoCupones, p3, "Diseno de experiencias memorables para asistentes", 3);
        asegurarPonenteEvento(eventoPonentes, org, eventoCupones, p7, "Comunidades tech que trascienden el dia del evento", 4);
        asegurarPonenteEvento(eventoPonentes, org, eventoEncuestasIa, p5, "Pipelines de datos y analitica post-evento", 1);
        asegurarPonenteEvento(eventoPonentes, org, eventoEncuestasIa, p6, "Resiliencia y tolerancia a fallos en picos de trafico", 2);
        asegurarPonenteEvento(eventoPonentes, org, eventoEncuestaPendiente, p4, "Zero Trust, rotacion de llaves y defensa en profundidad", 1);

        // 8. Alertas Push iniciales para pruebas en movil y web
        if (!alertasPush.existsByUsuarioIdAndEventoIdAndTipoAndOrganizacionId(
                participantePrincipal.getId(), eventoEncuestaPendiente.getId(), AlertaPush.TipoAlertaPush.CONFIRMACION_ENTRADA, org.getId())) {
            alertasPush.save(new AlertaPush(org, eventoEncuestaPendiente, participantePrincipal,
                    AlertaPush.TipoAlertaPush.CONFIRMACION_ENTRADA,
                    "Entrada confirmada · " + eventoEncuestaPendiente.getNombre(),
                    "Tu entrada esta confirmada en Laboratorio Cloud - Sala 3. Recuerda calificar tu experiencia."));
        }
        if (!alertasPush.existsByUsuarioIdAndEventoIdAndTipoAndOrganizacionId(
                participantePrincipal.getId(), eventoCupones.getId(), AlertaPush.TipoAlertaPush.APERTURA_PUERTAS, org.getId())) {
            alertasPush.save(new AlertaPush(org, eventoCupones, participantePrincipal,
                    AlertaPush.TipoAlertaPush.APERTURA_PUERTAS,
                    "Inscripciones abiertas · " + eventoCupones.getNombre(),
                    "Usa los cupones promocionales vigentes al registrarte en Centro de Convenciones - Salon Principal."));
        }

        LOGGER.info("Datos demo de repechaje (Branding, Waitlist, Encuestas + IA, Cupones, Ponentes) verificados.");
    }

    private void aplicarBrandingSiPorDefecto(OrganizacionRepository repo, String slug, String logoUrl,
                                             String primario, String secundario, String lema) {
        repo.findBySlug(slug).ifPresent(org -> {
            boolean faltaLema = org.getLema() == null || org.getLema().isBlank();
            boolean faltaLogo = org.getLogoUrl() == null || org.getLogoUrl().isBlank();
            if (faltaLema || faltaLogo) {
                String logoFinal = faltaLogo ? logoUrl : org.getLogoUrl();
                String lemaFinal = faltaLema ? lema : org.getLema();
                String primarioFinal = faltaLema ? primario : org.getColorPrimario();
                String secundarioFinal = faltaLema ? secundario : org.getColorSecundario();
                org.actualizarBranding(logoFinal, primarioFinal, secundarioFinal, lemaFinal);
                repo.save(org);
            }
        });
    }

    private Usuario asegurarParticipante(UsuarioRepository usuarios, MembresiaOrganizacionRepository membresias,
                                         PasswordEncoder encoder, Organizacion org, Rol rol,
                                         String nombres, String apellidos, String correoRaw) {
        String correo = correoRaw.trim().toLowerCase(Locale.ROOT);
        Usuario u = usuarios.findByCorreo(correo).orElseGet(() -> {
            Usuario nuevo = new Usuario(nombres, apellidos, correo, encoder.encode(DemoDatosInicializador.CLAVE_DEMO), EstadoUsuario.ACTIVO);
            nuevo.asignarRoles(Set.of(rol));
            return usuarios.save(nuevo);
        });
        Optional<MembresiaOrganizacion> membresiaOpt = membresias.findByUsuarioIdAndOrganizacionIdConRoles(u.getId(), org.getId());
        if (membresiaOpt.isEmpty()) {
            MembresiaOrganizacion nueva = new MembresiaOrganizacion(u, org);
            nueva.activar();
            nueva.getRoles().add(rol);
            membresias.save(nueva);
        } else {
            MembresiaOrganizacion existente = membresiaOpt.get();
            boolean yaTieneRol = existente.getRoles().stream().anyMatch(r -> rol.getNombre().equals(r.getNombre()));
            if (!existente.estaActiva() || !yaTieneRol) {
                existente.activar();
                existente.getRoles().add(rol);
                membresias.save(existente);
            }
        }
        return u;
    }

    private void asegurarInscripcion(InscripcionRepository repo, Organizacion org, Evento evento, Usuario u, TipoEntrada tipo) {
        if (repo.findByEventoIdAndParticipanteIdAndOrganizacionId(evento.getId(), u.getId(), org.getId()).isPresent()) {
            return;
        }
        String qr = UUID.nameUUIDFromBytes((org.getSlug() + ":" + evento.getNombre() + ":" + u.getCorreo())
                .getBytes(StandardCharsets.UTF_8)).toString();
        Inscripcion ins = new Inscripcion(evento, u, qr);
        ins.asignarOrganizacion(org);
        if (tipo != null) {
            ins.setTipoEntrada(tipo);
        }
        repo.save(ins);
    }

    private void asegurarWaitlist(ListaEsperaRepository repo, Organizacion org, Evento evento, Usuario u, TipoEntrada tipo) {
        if (repo.findByEventoIdAndParticipanteIdAndOrganizacionId(evento.getId(), u.getId(), org.getId()).isPresent()) {
            return;
        }
        repo.save(new ListaEspera(org, evento, u, tipo));
    }

    private Ponente asegurarPonente(PonenteRepository repo, Organizacion org, String nombre, String esp,
                                    String emp, String bio, String foto, String red) {
        return repo.findByOrganizacionIdAndNombreCompletoIgnoreCase(org.getId(), nombre)
                .orElseGet(() -> repo.save(new Ponente(org, nombre, esp, emp, bio, foto, red)));
    }

    private void asegurarPonenteEvento(EventoPonenteRepository repo, Organizacion org, Evento evento,
                                       Ponente p, String tema, int orden) {
        if (repo.findByEventoIdAndPonenteIdAndOrganizacionId(evento.getId(), p.getId(), org.getId()).isPresent()) {
            return;
        }
        repo.save(new EventoPonente(org, evento, p, tema, orden));
    }

    private void asegurarCupon(CuponDescuentoRepository repo, Organizacion org, Evento evento, String codigo, String desc,
                               CuponDescuento.TipoDescuento tipo, BigDecimal valor, Integer cupo,
                               OffsetDateTime exp, boolean activo, int usos) {
        if (repo.findByOrganizacionIdAndCodigoIgnoreCase(org.getId(), codigo).isPresent()) {
            return;
        }
        CuponDescuento c = new CuponDescuento(org, evento, codigo, desc, tipo, valor, cupo, exp);
        c.cambiarEstado(activo);
        for (int i = 0; i < usos; i++) {
            c.registrarUso();
        }
        repo.save(c);
    }

    private void asegurarEncuesta(EncuestaSatisfaccionRepository repo, Organizacion org, Evento evento,
                                  Usuario u, int cal, int nps, String com) {
        if (repo.findByEventoIdAndParticipanteIdAndOrganizacionId(evento.getId(), u.getId(), org.getId()).isPresent()) {
            return;
        }
        repo.save(new EncuestaSatisfaccion(org, evento, u, cal, nps, com));
    }

    private record BrandingDemo(String slug, String logoUrl, String colorPrimario, String colorSecundario, String lema) {}

    private record EncuestaSeed(String correo, String nombres, String apellidos, int calificacion, int nps, String comentario) {}
}
