import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import '../../core/theme/app_theme.dart';

class AlertaPushModel {
  const AlertaPushModel({
    required this.id,
    required this.idEvento,
    required this.nombreEvento,
    required this.tipo,
    required this.titulo,
    required this.mensaje,
    required this.leida,
    required this.fechaCreacion,
  });

  final int id;
  final int idEvento;
  final String nombreEvento;
  final String tipo;
  final String titulo;
  final String mensaje;
  final bool leida;
  final DateTime fechaCreacion;

  factory AlertaPushModel.fromJson(Map<String, dynamic> json) {
    return AlertaPushModel(
      id: (json['id'] as num).toInt(),
      idEvento: (json['idEvento'] as num).toInt(),
      nombreEvento: (json['nombreEvento'] as String? ?? '').trim(),
      tipo: (json['tipo'] as String? ?? 'RECORDATORIO').trim(),
      titulo: (json['titulo'] as String? ?? '').trim(),
      mensaje: (json['mensaje'] as String? ?? '').trim(),
      leida: json['leida'] == true,
      fechaCreacion:
          DateTime.tryParse(json['fechaCreacion'] as String? ?? '')?.toLocal() ??
          DateTime.now(),
    );
  }
}

class NativePushCalendar {
  static const _channel = MethodChannel('com.plataformaeventos/nativo');

  static Future<void> solicitarPermisoNotificaciones() async {
    try {
      await _channel.invokeMethod('solicitarPermisoNotificaciones');
    } catch (_) {}
  }

  static Future<void> mostrarNotificacionPush({
    required int id,
    required String titulo,
    required String cuerpo,
  }) async {
    try {
      await _channel.invokeMethod('mostrarNotificacionPush', {
        'id': id,
        'titulo': titulo,
        'cuerpo': cuerpo,
      });
    } catch (_) {}
  }

  static Future<bool> abrirCalendarioNativo({
    required String titulo,
    required String descripcion,
    required String lugar,
    required DateTime inicio,
    DateTime? fin,
  }) async {
    try {
      final finReal = fin != null && fin.isAfter(inicio)
          ? fin
          : inicio.add(const Duration(hours: 2));
      final ok = await _channel.invokeMethod<bool>('agregarCalendarioNativo', {
        'titulo': titulo,
        'descripcion': descripcion,
        'lugar': lugar,
        'inicioMs': inicio.millisecondsSinceEpoch,
        'finMs': finReal.millisecondsSinceEpoch,
      });
      return ok == true;
    } catch (_) {
      return false;
    }
  }
}

class AlertasPushSheet extends StatelessWidget {
  const AlertasPushSheet({
    required this.alertas,
    required this.onRefresh,
    required this.onMarcarLeida,
    required this.onMarcarTodas,
    super.key,
  });

  final List<AlertaPushModel> alertas;
  final Future<void> Function() onRefresh;
  final Future<void> Function(int id) onMarcarLeida;
  final Future<void> Function() onMarcarTodas;

  IconData _iconFor(String tipo) {
    switch (tipo) {
      case 'APERTURA_PUERTAS':
        return Icons.door_front_door_outlined;
      case 'CAMBIO_HORARIO':
        return Icons.schedule_rounded;
      case 'CONFIRMACION_ENTRADA':
        return Icons.confirmation_number_outlined;
      case 'LISTA_ESPERA':
        return Icons.queue_rounded;
      default:
        return Icons.notifications_active_outlined;
    }
  }

  String _formatDate(DateTime d) =>
      '${d.day.toString().padLeft(2, '0')}/${d.month.toString().padLeft(2, '0')} ${d.hour.toString().padLeft(2, '0')}:${d.minute.toString().padLeft(2, '0')}';

  @override
  Widget build(BuildContext context) {
    final noLeidas = alertas.where((a) => !a.leida).length;
    return SafeArea(
      child: Padding(
        padding: const EdgeInsets.fromLTRB(18, 8, 18, 20),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                const Icon(Icons.notifications_active_rounded, color: AppColors.forest),
                const SizedBox(width: 8),
                Expanded(
                  child: Text(
                    'Alertas Push ($noLeidas nuevas)',
                    style: Theme.of(context).textTheme.titleLarge?.copyWith(
                      fontWeight: FontWeight.w800,
                    ),
                  ),
                ),
                IconButton(
                  tooltip: 'Buscar nuevas alertas',
                  icon: const Icon(Icons.refresh_rounded),
                  onPressed: () => onRefresh(),
                ),
                if (noLeidas > 0)
                  TextButton(
                    onPressed: () => onMarcarTodas(),
                    child: const Text('Leer todas'),
                  ),
              ],
            ),
            const SizedBox(height: 8),
            if (alertas.isEmpty)
              const Padding(
                padding: EdgeInsets.symmetric(vertical: 28),
                child: Center(
                  child: Text('No tienes alertas todavía.'),
                ),
              )
            else
              ConstrainedBox(
                constraints: BoxConstraints(
                  maxHeight: MediaQuery.of(context).size.height * 0.55,
                ),
                child: ListView.separated(
                  shrinkWrap: true,
                  itemCount: alertas.length,
                  separatorBuilder: (_, _) => const SizedBox(height: 8),
                  itemBuilder: (context, index) {
                    final a = alertas[index];
                    return InkWell(
                      borderRadius: BorderRadius.circular(12),
                      onTap: a.leida ? null : () => onMarcarLeida(a.id),
                      child: Container(
                        padding: const EdgeInsets.all(12),
                        decoration: BoxDecoration(
                          color: a.leida
                              ? Colors.white
                              : AppColors.forest.withValues(alpha: 0.08),
                          borderRadius: BorderRadius.circular(12),
                          border: Border.all(
                            color: a.leida
                                ? Colors.grey.shade300
                                : AppColors.forest,
                          ),
                        ),
                        child: Row(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            CircleAvatar(
                              radius: 18,
                              backgroundColor: a.leida
                                  ? Colors.grey.shade200
                                  : AppColors.forest,
                              foregroundColor:
                                  a.leida ? Colors.black54 : Colors.white,
                              child: Icon(_iconFor(a.tipo), size: 18),
                            ),
                            const SizedBox(width: 10),
                            Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Row(
                                    children: [
                                      Expanded(
                                        child: Text(
                                          a.titulo,
                                          style: const TextStyle(
                                            fontWeight: FontWeight.w800,
                                            fontSize: 14,
                                          ),
                                        ),
                                      ),
                                      Text(
                                        _formatDate(a.fechaCreacion),
                                        style: TextStyle(
                                          fontSize: 11,
                                          color: Colors.grey.shade600,
                                        ),
                                      ),
                                    ],
                                  ),
                                  const SizedBox(height: 4),
                                  Text(
                                    a.mensaje,
                                    style: const TextStyle(fontSize: 13),
                                  ),
                                ],
                              ),
                            ),
                          ],
                        ),
                      ),
                    );
                  },
                ),
              ),
          ],
        ),
      ),
    );
  }
}
