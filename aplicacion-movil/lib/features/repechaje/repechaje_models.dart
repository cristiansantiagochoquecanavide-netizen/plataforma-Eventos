class PonenteEventoModel {
  const PonenteEventoModel({
    required this.idPonente,
    required this.nombreCompleto,
    required this.especialidad,
    required this.empresa,
    required this.temaCharla,
    required this.ordenAparicion,
  });

  final int idPonente;
  final String nombreCompleto;
  final String especialidad;
  final String empresa;
  final String temaCharla;
  final int ordenAparicion;

  factory PonenteEventoModel.fromJson(Map<String, dynamic> json) {
    return PonenteEventoModel(
      idPonente: (json['idPonente'] as num).toInt(),
      nombreCompleto: (json['nombreCompleto'] as String? ?? '').trim(),
      especialidad: (json['especialidad'] as String? ?? '').trim(),
      empresa: (json['empresa'] as String? ?? '').trim(),
      temaCharla: (json['temaCharla'] as String? ?? '').trim(),
      ordenAparicion: (json['ordenAparicion'] as num?)?.toInt() ?? 1,
    );
  }
}

class ValidacionCuponModel {
  const ValidacionCuponModel({
    required this.valido,
    required this.mensaje,
    required this.codigo,
    required this.precioOriginal,
    required this.descuentoAplicado,
    required this.precioFinal,
  });

  final bool valido;
  final String mensaje;
  final String codigo;
  final double precioOriginal;
  final double descuentoAplicado;
  final double precioFinal;

  factory ValidacionCuponModel.fromJson(Map<String, dynamic> json) {
    return ValidacionCuponModel(
      valido: json['valido'] == true,
      mensaje: (json['mensaje'] as String? ?? '').trim(),
      codigo: (json['codigo'] as String? ?? '').trim(),
      precioOriginal: (json['precioOriginal'] as num?)?.toDouble() ?? 0,
      descuentoAplicado: (json['descuentoAplicado'] as num?)?.toDouble() ?? 0,
      precioFinal: (json['precioFinal'] as num?)?.toDouble() ?? 0,
    );
  }
}

class ListaEsperaEntradaModel {
  const ListaEsperaEntradaModel({
    required this.id,
    required this.estado,
    required this.posicion,
  });

  final int id;
  final String estado;
  final int? posicion;

  factory ListaEsperaEntradaModel.fromJson(Map<String, dynamic> json) {
    return ListaEsperaEntradaModel(
      id: (json['id'] as num).toInt(),
      estado: (json['estado'] as String? ?? 'EN_ESPERA'),
      posicion: (json['posicion'] as num?)?.toInt(),
    );
  }
}
