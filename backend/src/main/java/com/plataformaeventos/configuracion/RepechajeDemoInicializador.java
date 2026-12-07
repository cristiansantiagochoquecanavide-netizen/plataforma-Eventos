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
import java.time.OffsetDateTime;
import java.util.*;

@Configuration
@ConditionalOnProperty(name = "demo.seed.enabled", havingValue = "true")
public class RepechajeDemoInicializador {

    private static final Logger LOGGER = LoggerFactory.getLogger(RepechajeDemoInicializador.class);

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
        return args -> tx.executeWithoutResult(status -> {
            // 1. Branding White-Label por organizacion
            aplicarBrandingSiPorDefecto(organizaciones, "principal", "#0b6656", "#d79b24", "Experiencias memorables con gestion inteligente");
            aplicarBrandingSiPorDefecto(organizaciones, "waow-conciertos", "#5b21b6", "#f59e0b", "Produccion de conciertos y espectaculos en vivo");
            aplicarBrandingSiPorDefecto(organizaciones, "casa-cultural-la-estacion", "#9a3412", "#eab308", "Arte, musica y cultura en comunidad");
            aplicarBrandingSiPorDefecto(organizaciones, "camara-innovacion-tecnologica", "#1d4ed8", "#06b6d4", "Impulsando el ecosistema tech y startups");

            Optional<Organizacion> principalOpt = organizaciones.findBySlug("principal");
            if (principalOpt.isEmpty()) return;
            Organizacion org = principalOpt.get();

            Rol rolParticipante = roles.findByNombre("PARTICIPANTE").orElse(null);
            if (rolParticipante == null) return;

            Categoria categoriaTech = categorias.findByOrganizacionIdOrderByNombreAsc(org.getId()).stream()
                    .findFirst()
                    .orElseGet(() -> categorias.save(new Categoria("Tecnologia", "Eventos de innovacion y tecnologia", org)));

            // 2. Usuarios auxiliares para llenar aforo y poblar waitlist/encuestas
            Usuario u1 = asegurarParticipante(usuarios, membresias, passwordEncoder, org, rolParticipante, "Lucia", "Mendoza", "lucia.waitlist@demo.local");
            Usuario u2 = asegurarParticipante(usuarios, membresias, passwordEncoder, org, rolParticipante, "Carlos", "Paredes", "carlos.waitlist@demo.local");
            Usuario u3 = asegurarParticipante(usuarios, membresias, passwordEncoder, org, rolParticipante, "Valeria", "Rojas", "valeria.waitlist@demo.local");
            Usuario u4 = asegurarParticipante(usuarios, membresias, passwordEncoder, org, rolParticipante, "Diego", "Salazar", "diego.waitlist@demo.local");
            Usuario participantePrincipal = usuarios.findByCorreo("participanteeventos@gmail.com").orElse(u1);

            // 3. Evento con aforo lleno (2/2) para probar Waitlist en Web y Movil
            Evento eventoLleno = eventos.findFirstByNombreIgnoreCaseAndOrganizacionId("Masterclass Arquitectura Cloud & IA", org.getId())
                    .orElseGet(() -> {
                        Evento e = new Evento(
                                "Masterclass Arquitectura Cloud & IA",
                                "Sesion practica intensiva sobre despliegue en nube, contenedores Docker y microservicios de IA aplicados a eventos.",
                                OffsetDateTime.now().plusDays(12).withHour(18).withMinute(0),
                                OffsetDateTime.now().plusDays(12).withHour(21).withMinute(0),
                                "Auditorio Central - Piso 2",
                                EstadoEvento.PUBLICADO,
                                categoriaTech,
                                null,
                                2
                        );
                        e.asignarOrganizacion(org);
                        return eventos.save(e);
                    });

            TipoEntrada entradaVip = tiposEntrada.findByEventoIdAndActivoTrueOrderByPrecioAsc(eventoLleno.getId()).stream()
                    .findFirst()
                    .orElseGet(() -> tiposEntrada.save(new TipoEntrada(org, eventoLleno, "Entrada Pro", new BigDecimal("120.00"), 2, "Acceso completo + certificado")));

            // Inscribir u1 y u2 para llenar el aforo (2/2)
            asegurarInscripcion(inscripciones, org, eventoLleno, u1, entradaVip);
            asegurarInscripcion(inscripciones, org, eventoLleno, u2, entradaVip);
            // Poner u3 y u4 en lista de espera (participanteeventos@gmail.com queda libre para probar unirse desde movil/web)
            asegurarWaitlist(listaEspera, org, eventoLleno, u3, entradaVip);
            asegurarWaitlist(listaEspera, org, eventoLleno, u4, entradaVip);

            // 4. Evento con cupo disponible y precio para probar Cupones + Ponentes
            Evento eventoCupones = eventos.findFirstByNombreIgnoreCaseAndOrganizacionId("Cumbre de Innovacion Digital 2026", org.getId())
                    .orElseGet(() -> {
                        Evento e = new Evento(
                                "Cumbre de Innovacion Digital 2026",
                                "Encuentro anual de tecnologia, emprendimiento y transformacion digital con ponentes internacionales.",
                                OffsetDateTime.now().plusDays(20).withHour(9).withMinute(0),
                                OffsetDateTime.now().plusDays(20).withHour(18).withMinute(0),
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

            // 5. Ponentes y asignacion a eventos
            Ponente p1 = asegurarPonente(ponentes, org, "Dra. Sofia Alvarez", "Inteligencia Artificial Aplicada", "DeepTech Latam",
                    "Investigadora y arquitecta de soluciones de IA generativa con 12 anos de experiencia en sistemas distribuidos.",
                    "https://ui-avatars.com/api/?name=Sofia+Alvarez&background=0b6656&color=fff&size=200", "https://linkedin.com/in/sofia-alvarez");
            Ponente p2 = asegurarPonente(ponentes, org, "Ing. Mateo Villarroel", "Arquitectura Cloud & DevOps", "CloudScale",
                    "Especialista en Kubernetes, Docker y plataformas SaaS multi-tenant de alta disponibilidad.",
                    "https://ui-avatars.com/api/?name=Mateo+Villarroel&background=1d4ed8&color=fff&size=200", "https://linkedin.com/in/mateo-villarroel");
            Ponente p3 = asegurarPonente(ponentes, org, "Lic. Gabriela Torrico", "Experiencia de Usuario y Producto", "Studio UX",
                    "Disenadora principal de productos digitales y estrategias de conversion en eventos masivos.",
                    "https://ui-avatars.com/api/?name=Gabriela+Torrico&background=9a3412&color=fff&size=200", "https://linkedin.com/in/gabriela-torrico");

            asegurarPonenteEvento(eventoPonentes, org, eventoLleno, p1, "Agentes de IA en produccion y observabilidad", 1);
            asegurarPonenteEvento(eventoPonentes, org, eventoLleno, p2, "Contenedores eficientes y despliegue en la nube", 2);
            asegurarPonenteEvento(eventoPonentes, org, eventoCupones, p1, "Keynote: El futuro de las plataformas inteligentes", 1);
            asegurarPonenteEvento(eventoPonentes, org, eventoCupones, p2, "Escalabilidad Multi-Tenant sin friccion", 2);
            asegurarPonenteEvento(eventoPonentes, org, eventoCupones, p3, "Diseno de experiencias memorables para asistentes", 3);

            // 6. Cupones de descuento (activos, vencido y agotado)
            asegurarCupon(cupones, org, null, "BIENVENIDA20", "20% de descuento en cualquier evento", CuponDescuento.TipoDescuento.PORCENTAJE, new BigDecimal("20.00"), 100, OffsetDateTime.now().plusDays(60), true, 0);
            asegurarCupon(cupones, org, eventoCupones, "CUMBRE50", "Bs 50 de descuento para Cumbre Digital", CuponDescuento.TipoDescuento.MONTO_FIJO, new BigDecimal("50.00"), 50, OffsetDateTime.now().plusDays(30), true, 0);
            asegurarCupon(cupones, org, null, "EXPIRADO10", "Cupon promocional ya vencido", CuponDescuento.TipoDescuento.PORCENTAJE, new BigDecimal("10.00"), 20, OffsetDateTime.now().minusDays(5), true, 0);
            asegurarCupon(cupones, org, null, "AGOTADO", "Cupon con limite alcanzado", CuponDescuento.TipoDescuento.MONTO_FIJO, new BigDecimal("30.00"), 1, OffsetDateTime.now().plusDays(30), true, 1);

            // 7. Encuestas de satisfaccion para probar resumen + analisis IA
            asegurarInscripcion(inscripciones, org, eventoCupones, participantePrincipal, null);
            asegurarInscripcion(inscripciones, org, eventoCupones, u1, null);
            asegurarInscripcion(inscripciones, org, eventoCupones, u2, null);
            asegurarInscripcion(inscripciones, org, eventoCupones, u3, null);
            asegurarInscripcion(inscripciones, org, eventoCupones, u4, null);

            asegurarEncuesta(encuestas, org, eventoCupones, u1, 5, 10, "Excelente organizacion y ponentes muy claros, el contenido de IA fue super util.");
            asegurarEncuesta(encuestas, org, eventoCupones, u2, 5, 9, "Genial dinamica de charlas y buen networking. Recomendado totalmente.");
            asegurarEncuesta(encuestas, org, eventoCupones, u3, 4, 8, "Muy buen nivel tecnico de los expositores, aunque el audio en la sala tuvo un pequeno retraso al inicio.");
            asegurarEncuesta(encuestas, org, eventoCupones, u4, 3, 7, "Contenido interesante pero el tiempo para preguntas fue un poco corto y el wifi estuvo lento.");

            // 8. Alertas Push iniciales para probar en movil y web
            if (!alertasPush.existsByUsuarioIdAndEventoIdAndTipoAndOrganizacionId(
                    participantePrincipal.getId(), eventoCupones.getId(), AlertaPush.TipoAlertaPush.CONFIRMACION_ENTRADA, org.getId())) {
                alertasPush.save(new AlertaPush(org, eventoCupones, participantePrincipal,
                        AlertaPush.TipoAlertaPush.CONFIRMACION_ENTRADA,
                        "Entrada confirmada · " + eventoCupones.getNombre(),
                        "Tu entrada esta confirmada en Centro de Convenciones - Salon Principal. Lleva tu codigo QR listo."));
            }
            if (!alertasPush.existsByUsuarioIdAndEventoIdAndTipoAndOrganizacionId(
                    participantePrincipal.getId(), eventoCupones.getId(), AlertaPush.TipoAlertaPush.APERTURA_PUERTAS, org.getId())) {
                alertasPush.save(new AlertaPush(org, eventoCupones, participantePrincipal,
                        AlertaPush.TipoAlertaPush.APERTURA_PUERTAS,
                        "Apertura de puertas · " + eventoCupones.getNombre(),
                        "Las puertas del Salon Principal abren 30 minutos antes del inicio. Presenta tu credencial QR en el ingreso."));
            }

            LOGGER.info("Datos demo de repechaje (Branding, Waitlist, Encuestas, Cupones, Ponentes, Alertas Push) verificados.");
        });
    }

    private void aplicarBrandingSiPorDefecto(OrganizacionRepository repo, String slug, String primario, String secundario, String lema) {
        repo.findBySlug(slug).ifPresent(org -> {
            if (org.getLema() == null || org.getLema().isBlank()) {
                org.actualizarBranding(org.getLogoUrl(), primario, secundario, lema);
                repo.save(org);
            }
        });
    }

    private Usuario asegurarParticipante(UsuarioRepository usuarios, MembresiaOrganizacionRepository membresias,
                                         PasswordEncoder encoder, Organizacion org, Rol rol,
                                         String nombres, String apellidos, String correo) {
        Usuario u = usuarios.findByCorreo(correo).orElseGet(() -> {
            Usuario nuevo = new Usuario(nombres, apellidos, correo, encoder.encode("Demo1234"), EstadoUsuario.ACTIVO);
            nuevo.asignarRoles(Set.of(rol));
            return usuarios.save(nuevo);
        });
        MembresiaOrganizacion m = membresias.findByUsuarioIdAndOrganizacionIdConRoles(u.getId(), org.getId())
                .orElseGet(() -> new MembresiaOrganizacion(u, org));
        m.activar();
        m.getRoles().add(rol);
        membresias.save(m);
        return u;
    }

    private void asegurarInscripcion(InscripcionRepository repo, Organizacion org, Evento evento, Usuario u, TipoEntrada tipo) {
        if (repo.findByEventoIdAndParticipanteIdAndOrganizacionId(evento.getId(), u.getId(), org.getId()).isPresent()) return;
        Inscripcion ins = new Inscripcion(evento, u, "INS-" + evento.getId() + "-" + u.getId() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        ins.asignarOrganizacion(org);
        if (tipo != null) ins.setTipoEntrada(tipo);
        repo.save(ins);
    }

    private void asegurarWaitlist(ListaEsperaRepository repo, Organizacion org, Evento evento, Usuario u, TipoEntrada tipo) {
        if (repo.findByEventoIdAndParticipanteIdAndOrganizacionId(evento.getId(), u.getId(), org.getId()).isPresent()) return;
        repo.save(new ListaEspera(org, evento, u, tipo));
    }

    private Ponente asegurarPonente(PonenteRepository repo, Organizacion org, String nombre, String esp, String emp, String bio, String foto, String red) {
        return repo.findByOrganizacionIdAndNombreCompletoIgnoreCase(org.getId(), nombre)
                .orElseGet(() -> repo.save(new Ponente(org, nombre, esp, emp, bio, foto, red)));
    }

    private void asegurarPonenteEvento(EventoPonenteRepository repo, Organizacion org, Evento evento, Ponente p, String tema, int orden) {
        if (repo.findByEventoIdAndPonenteIdAndOrganizacionId(evento.getId(), p.getId(), org.getId()).isPresent()) return;
        repo.save(new EventoPonente(org, evento, p, tema, orden));
    }

    private void asegurarCupon(CuponDescuentoRepository repo, Organizacion org, Evento evento, String codigo, String desc,
                               CuponDescuento.TipoDescuento tipo, BigDecimal valor, Integer cupo,
                               OffsetDateTime exp, boolean activo, int usos) {
        if (repo.findByOrganizacionIdAndCodigoIgnoreCase(org.getId(), codigo).isPresent()) return;
        CuponDescuento c = new CuponDescuento(org, evento, codigo, desc, tipo, valor, cupo, exp);
        c.cambiarEstado(activo);
        for (int i = 0; i < usos; i++) c.registrarUso();
        repo.save(c);
    }

    private void asegurarEncuesta(EncuestaSatisfaccionRepository repo, Organizacion org, Evento evento, Usuario u, int cal, int nps, String com) {
        if (repo.findByEventoIdAndParticipanteIdAndOrganizacionId(evento.getId(), u.getId(), org.getId()).isPresent()) return;
        repo.save(new EncuestaSatisfaccion(org, evento, u, cal, nps, com));
    }
}
