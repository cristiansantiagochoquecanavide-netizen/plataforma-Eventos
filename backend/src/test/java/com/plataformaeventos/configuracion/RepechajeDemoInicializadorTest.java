package com.plataformaeventos.configuracion;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.plataformaeventos.asistencias.repositorio.AsistenciaRepository;
import com.plataformaeventos.categorias.repositorio.CategoriaRepository;
import com.plataformaeventos.cupones.dto.CuponDtos.ValidacionCuponRespuesta;
import com.plataformaeventos.cupones.dto.CuponDtos.ValidarCuponSolicitud;
import com.plataformaeventos.cupones.repositorio.CuponDescuentoRepository;
import com.plataformaeventos.cupones.servicio.CuponDescuentoService;
import com.plataformaeventos.encuestas.dto.EncuestaDtos.EnviarEncuestaSolicitud;
import com.plataformaeventos.encuestas.dto.EncuestaDtos.ResumenEncuestasRespuesta;
import com.plataformaeventos.encuestas.repositorio.EncuestaSatisfaccionRepository;
import com.plataformaeventos.encuestas.servicio.EncuestaSatisfaccionService;
import com.plataformaeventos.eventos.modelo.EstadoEvento;
import com.plataformaeventos.eventos.modelo.Evento;
import com.plataformaeventos.eventos.repositorio.EventoRepository;
import com.plataformaeventos.eventos.repositorio.TipoEntradaRepository;
import com.plataformaeventos.inscripciones.modelo.EstadoInscripcion;
import com.plataformaeventos.inscripciones.modelo.Inscripcion;
import com.plataformaeventos.inscripciones.repositorio.InscripcionRepository;
import com.plataformaeventos.inscripciones.servicio.InscripcionService;
import com.plataformaeventos.listaespera.modelo.ListaEspera;
import com.plataformaeventos.listaespera.repositorio.ListaEsperaRepository;
import com.plataformaeventos.listaespera.servicio.ListaEsperaService;
import com.plataformaeventos.notificaciones.repositorio.AlertaPushRepository;
import com.plataformaeventos.organizaciones.modelo.Organizacion;
import com.plataformaeventos.organizaciones.repositorio.MembresiaOrganizacionRepository;
import com.plataformaeventos.organizaciones.repositorio.OrganizacionRepository;
import com.plataformaeventos.ponentes.modelo.Ponente;
import com.plataformaeventos.ponentes.repositorio.EventoPonenteRepository;
import com.plataformaeventos.ponentes.repositorio.PonenteRepository;
import com.plataformaeventos.roles.modelo.EstadoRol;
import com.plataformaeventos.roles.modelo.Rol;
import com.plataformaeventos.roles.repositorio.RolRepository;
import com.plataformaeventos.usuarios.modelo.EstadoUsuario;
import com.plataformaeventos.usuarios.modelo.Usuario;
import com.plataformaeventos.usuarios.repositorio.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@DataJpaTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class RepechajeDemoInicializadorTest {

    @Autowired private OrganizacionRepository organizaciones;
    @Autowired private CategoriaRepository categorias;
    @Autowired private EventoRepository eventos;
    @Autowired private TipoEntradaRepository tiposEntrada;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private RolRepository roles;
    @Autowired private MembresiaOrganizacionRepository membresias;
    @Autowired private PonenteRepository ponentes;
    @Autowired private EventoPonenteRepository eventoPonentes;
    @Autowired private CuponDescuentoRepository cupones;
    @Autowired private InscripcionRepository inscripciones;
    @Autowired private ListaEsperaRepository listaEspera;
    @Autowired private EncuestaSatisfaccionRepository encuestas;
    @Autowired private AlertaPushRepository alertasPush;
    @Autowired private AsistenciaRepository asistencias;

    @Test
    void seederRepechajeDeshabilitadoPorDefectoYHabilitadoPorPropiedad() {
        new ApplicationContextRunner()
                .withUserConfiguration(RepechajeDemoInicializador.class)
                .withBean(OrganizacionRepository.class, () -> mock(OrganizacionRepository.class))
                .withBean(CategoriaRepository.class, () -> mock(CategoriaRepository.class))
                .withBean(EventoRepository.class, () -> mock(EventoRepository.class))
                .withBean(TipoEntradaRepository.class, () -> mock(TipoEntradaRepository.class))
                .withBean(UsuarioRepository.class, () -> mock(UsuarioRepository.class))
                .withBean(RolRepository.class, () -> mock(RolRepository.class))
                .withBean(MembresiaOrganizacionRepository.class, () -> mock(MembresiaOrganizacionRepository.class))
                .withBean(PasswordEncoder.class, () -> mock(PasswordEncoder.class))
                .withBean(PonenteRepository.class, () -> mock(PonenteRepository.class))
                .withBean(EventoPonenteRepository.class, () -> mock(EventoPonenteRepository.class))
                .withBean(CuponDescuentoRepository.class, () -> mock(CuponDescuentoRepository.class))
                .withBean(InscripcionRepository.class, () -> mock(InscripcionRepository.class))
                .withBean(ListaEsperaRepository.class, () -> mock(ListaEsperaRepository.class))
                .withBean(EncuestaSatisfaccionRepository.class, () -> mock(EncuestaSatisfaccionRepository.class))
                .withBean(AlertaPushRepository.class, () -> mock(AlertaPushRepository.class))
                .withBean(TransactionTemplate.class, () -> mock(TransactionTemplate.class))
                .run(ctx -> assertThat(ctx).doesNotHaveBean(ApplicationRunner.class));

        new ApplicationContextRunner()
                .withUserConfiguration(RepechajeDemoInicializador.class)
                .withPropertyValues("demo.seed.enabled=true")
                .withBean(OrganizacionRepository.class, () -> mock(OrganizacionRepository.class))
                .withBean(CategoriaRepository.class, () -> mock(CategoriaRepository.class))
                .withBean(EventoRepository.class, () -> mock(EventoRepository.class))
                .withBean(TipoEntradaRepository.class, () -> mock(TipoEntradaRepository.class))
                .withBean(UsuarioRepository.class, () -> mock(UsuarioRepository.class))
                .withBean(RolRepository.class, () -> mock(RolRepository.class))
                .withBean(MembresiaOrganizacionRepository.class, () -> mock(MembresiaOrganizacionRepository.class))
                .withBean(PasswordEncoder.class, () -> mock(PasswordEncoder.class))
                .withBean(PonenteRepository.class, () -> mock(PonenteRepository.class))
                .withBean(EventoPonenteRepository.class, () -> mock(EventoPonenteRepository.class))
                .withBean(CuponDescuentoRepository.class, () -> mock(CuponDescuentoRepository.class))
                .withBean(InscripcionRepository.class, () -> mock(InscripcionRepository.class))
                .withBean(ListaEsperaRepository.class, () -> mock(ListaEsperaRepository.class))
                .withBean(EncuestaSatisfaccionRepository.class, () -> mock(EncuestaSatisfaccionRepository.class))
                .withBean(AlertaPushRepository.class, () -> mock(AlertaPushRepository.class))
                .withBean(TransactionTemplate.class, () -> mock(TransactionTemplate.class))
                .run(ctx -> assertThat(ctx).hasSingleBean(ApplicationRunner.class));
    }

    @Test
    void datasetCumpleLosCincoEscenariosYEsIdempotente() {
        Rol rolParticipante = roles.saveAndFlush(new Rol("PARTICIPANTE", "Participante", EstadoRol.ACTIVO));
        List<String> slugsDemo = List.of(
                "principal",
                "waow-conciertos",
                "demo-universidad-norte",
                "demo-centro-cultural-sur",
                "fundacion-suma-qamana",
                "nexo-andino-tecnologia",
                "casa-cultural-la-estacion",
                "camara-creativa-del-valle",
                "club-deportivo-illimani"
        );
        for (String slug : slugsDemo) {
            organizaciones.saveAndFlush(new Organizacion("Org " + slug, slug));
        }

        PasswordEncoder encoder = new BCryptPasswordEncoder();
        Usuario participantePrincipal = new Usuario("Participante", "Eventos", "participanteeventos@gmail.com",
                encoder.encode("Participante123"), EstadoUsuario.ACTIVO);
        participantePrincipal.asignarRoles(Set.of(rolParticipante));
        usuarios.saveAndFlush(participantePrincipal);

        RepechajeDemoInicializador seeder = new RepechajeDemoInicializador();

        // Primera ejecucion
        seeder.sembrarDatos(organizaciones, categorias, eventos, tiposEntrada, usuarios, roles,
                membresias, encoder, ponentes, eventoPonentes, cupones, inscripciones, listaEspera, encuestas, alertasPush);

        long usuariosAntes = usuarios.count();
        long eventosAntes = eventos.count();
        long inscripcionesAntes = inscripciones.count();
        long waitlistAntes = listaEspera.count();
        long encuestasAntes = encuestas.count();
        long cuponesAntes = cupones.count();
        long ponentesAntes = ponentes.count();
        long eventoPonentesAntes = eventoPonentes.count();
        long alertasAntes = alertasPush.count();

        // Segunda ejecucion (idempotencia)
        seeder.sembrarDatos(organizaciones, categorias, eventos, tiposEntrada, usuarios, roles,
                membresias, encoder, ponentes, eventoPonentes, cupones, inscripciones, listaEspera, encuestas, alertasPush);

        assertThat(usuarios.count()).isEqualTo(usuariosAntes);
        assertThat(eventos.count()).isEqualTo(eventosAntes);
        assertThat(inscripciones.count()).isEqualTo(inscripcionesAntes);
        assertThat(listaEspera.count()).isEqualTo(waitlistAntes);
        assertThat(encuestas.count()).isEqualTo(encuestasAntes);
        assertThat(cupones.count()).isEqualTo(cuponesAntes);
        assertThat(ponentes.count()).isEqualTo(ponentesAntes);
        assertThat(eventoPonentes.count()).isEqualTo(eventoPonentesAntes);
        assertThat(alertasPush.count()).isEqualTo(alertasAntes);

        Organizacion principal = organizaciones.findBySlug("principal").orElseThrow();
        Organizacion waow = organizaciones.findBySlug("waow-conciertos").orElseThrow();

        // === Escenario 5: Branding White-Label ===
        List<Organizacion> todasOrgs = organizaciones.findAll();
        assertThat(todasOrgs).hasSize(9);
        Set<String> coloresPrimarios = todasOrgs.stream().map(Organizacion::getColorPrimario).collect(Collectors.toSet());
        assertThat(coloresPrimarios).hasSize(9);
        for (Organizacion org : todasOrgs) {
            assertThat(org.getLema()).isNotBlank();
            assertThat(org.getLogoUrl()).startsWith("/branding/logo-").endsWith(".svg");
        }

        // === Escenario 4: Ponentes ===
        List<Ponente> listaPonentes = ponentes.findByOrganizacionIdOrderByNombreCompletoAsc(principal.getId());
        assertThat(listaPonentes).hasSizeBetween(6, 8);
        assertThat(listaPonentes).allSatisfy(p -> {
            assertThat(p.getBiografia()).isNotBlank();
            assertThat(p.getEspecialidad()).isNotBlank();
            assertThat(p.getFotoUrl()).startsWith("/branding/speakers/").endsWith(".svg");
        });

        // === Escenario 3: Cupones y aislamiento multi-tenant ===
        Evento eventoCupones = eventos.findFirstByNombreIgnoreCaseAndOrganizacionId(RepechajeDemoInicializador.EVENTO_CUPONES, principal.getId()).orElseThrow();
        assertThat(eventoCupones.getEstado()).isEqualTo(EstadoEvento.PUBLICADO);
        assertThat(eventoCupones.getFechaInicio()).isAfter(OffsetDateTime.now());

        CuponDescuentoService cuponService = new CuponDescuentoService(cupones, eventos, tiposEntrada);

        ValidacionCuponRespuesta r20 = cuponService.validar(new ValidarCuponSolicitud(eventoCupones.getId(), null, "DESCUENTO20"), principal);
        assertThat(r20.valido()).isTrue();
        assertThat(r20.descuentoAplicado()).isEqualByComparingTo(new BigDecimal("30.00"));
        assertThat(r20.precioFinal()).isEqualByComparingTo(new BigDecimal("120.00"));

        ValidacionCuponRespuesta rVip = cuponService.validar(new ValidarCuponSolicitud(eventoCupones.getId(), null, "VIP50"), principal);
        assertThat(rVip.valido()).isTrue();
        assertThat(rVip.descuentoAplicado()).isEqualByComparingTo(new BigDecimal("50.00"));
        assertThat(rVip.precioFinal()).isEqualByComparingTo(new BigDecimal("100.00"));

        ValidacionCuponRespuesta rVencido = cuponService.validar(new ValidarCuponSolicitud(eventoCupones.getId(), null, "VENCIDO10"), principal);
        assertThat(rVencido.valido()).isFalse();
        assertThat(rVencido.mensaje()).contains("expirado");

        ValidacionCuponRespuesta rAgotado = cuponService.validar(new ValidarCuponSolicitud(eventoCupones.getId(), null, "AGOTADO"), principal);
        assertThat(rAgotado.valido()).isFalse();
        assertThat(rAgotado.mensaje()).contains("limite de usos");

        // Aislamiento entre tenants: DESCUENTO20 de principal no debe existir en waow-conciertos
        ValidacionCuponRespuesta rOtroTenant = cuponService.validar(new ValidarCuponSolicitud(eventoCupones.getId(), null, "DESCUENTO20"), waow);
        assertThat(rOtroTenant.valido()).isFalse();
        assertThat(rOtroTenant.mensaje()).contains("no existe");

        // === Escenario 2: Encuestas e IA ===
        Evento eventoIa = eventos.findFirstByNombreIgnoreCaseAndOrganizacionId(RepechajeDemoInicializador.EVENTO_ENCUESTAS_IA, principal.getId()).orElseThrow();
        assertThat(eventoIa.getEstado()).isEqualTo(EstadoEvento.FINALIZADO);
        assertThat(eventoIa.getFechaFin()).isBefore(OffsetDateTime.now());

        EncuestaSatisfaccionService encuestaService = new EncuestaSatisfaccionService(
                encuestas, eventos, usuarios, inscripciones, new ObjectMapper(), "http://127.0.0.1:1", ""
        );
        ResumenEncuestasRespuesta resumen = encuestaService.obtenerResumen(eventoIa.getId(), principal);
        assertThat(resumen.totalRespuestas()).isGreaterThanOrEqualTo(10);
        assertThat(resumen.promedioCalificacion()).isBetween(2.0, 4.9);

        Evento eventoPendiente = eventos.findFirstByNombreIgnoreCaseAndOrganizacionId(RepechajeDemoInicializador.EVENTO_ENCUESTA_PENDIENTE, principal.getId()).orElseThrow();
        assertThat(eventoPendiente.getEstado()).isEqualTo(EstadoEvento.FINALIZADO);
        assertThat(eventoPendiente.getFechaFin()).isBefore(OffsetDateTime.now());
        assertThat(encuestas.findByEventoIdAndParticipanteIdAndOrganizacionId(eventoPendiente.getId(), participantePrincipal.getId(), principal.getId())).isEmpty();

        var enviada = encuestaService.enviar(
                eventoPendiente.getId(),
                new EnviarEncuestaSolicitud(5, 9, "Muy buen taller practico de seguridad"),
                participantePrincipal.getCorreo(),
                principal
        );
        assertThat(enviada.calificacion()).isEqualTo(5);

        // === Escenario 1: Lista de espera y promocion automatica ===
        Evento eventoWaitlist = eventos.findFirstByNombreIgnoreCaseAndOrganizacionId(RepechajeDemoInicializador.EVENTO_WAITLIST, principal.getId()).orElseThrow();
        assertThat(eventoWaitlist.getEstado()).isEqualTo(EstadoEvento.PUBLICADO);
        assertThat(eventoWaitlist.getFechaInicio()).isAfter(OffsetDateTime.now());
        assertThat(inscripciones.countByEventoIdAndOrganizacionIdAndEstado(eventoWaitlist.getId(), principal.getId(), EstadoInscripcion.CONFIRMADA))
                .isEqualTo(eventoWaitlist.getAforoMaximo().longValue());

        List<ListaEspera> colaInicial = listaEspera.findColaActiva(eventoWaitlist.getId(), principal.getId());
        assertThat(colaInicial).hasSizeGreaterThanOrEqualTo(3);
        Usuario primeroEnCola = colaInicial.get(0).getParticipante();
        assertThat(primeroEnCola.getCorreo()).isEqualTo("valeria.waitlist@demo.local");

        Usuario lucia = usuarios.findByCorreo("lucia.waitlist@demo.local").orElseThrow();
        Inscripcion inscripcionLucia = inscripciones.findByEventoIdAndParticipanteIdAndOrganizacionId(
                eventoWaitlist.getId(), lucia.getId(), principal.getId()).orElseThrow();

        ListaEsperaService waitlistService = new ListaEsperaService(
                listaEspera, eventos, usuarios, inscripciones, tiposEntrada, null
        );
        InscripcionService inscripcionService = new InscripcionService(
                inscripciones, eventos, usuarios, asistencias, null, tiposEntrada, cuponService, waitlistService
        );

        inscripcionService.cancelarInscripcion(inscripcionLucia.getId(), lucia.getCorreo(), principal);

        // Valeria debe haberse promovido automaticamente
        ListaEspera entradaValeria = listaEspera.findByEventoIdAndParticipanteIdAndOrganizacionId(
                eventoWaitlist.getId(), primeroEnCola.getId(), principal.getId()).orElseThrow();
        assertThat(entradaValeria.getEstado()).isEqualTo(ListaEspera.EstadoListaEspera.PROMOVIDO);
        assertThat(inscripciones.findByEventoIdAndParticipanteIdAndOrganizacionId(
                eventoWaitlist.getId(), primeroEnCola.getId(), principal.getId()))
                .isPresent()
                .get()
                .extracting(Inscripcion::estaConfirmada)
                .isEqualTo(true);
        assertThat(listaEspera.findColaActiva(eventoWaitlist.getId(), principal.getId())).hasSize(2);
    }
}
