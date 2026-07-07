package com.example.farmaciainventario

fun main() {
    val medicamentos = listOf(
        Medicamento("Ibuprofeno", "AstraZeneca", "Analgésico", 1500, 75, "2025-12-31", false),
        Medicamento("Paracetamol", null, "Analgésico", 800, 30, "2024-08-10", false),
        Medicamento("Amoxicilina", "Pfizer", null, 2300, 15, "2024-06-01", true),
        Medicamento("Loratadina", null, "Antialérgico", 1200, 55, null, false),
        Medicamento("Omeprazol", "Bayer", "Gastrointestinal", 1750, 10, "2025-01-20", false),
        Medicamento("Metformina", "NOVO", "Antidiabético", 2600, 0, "2024-11-15", true),
        Medicamento("Vitamina C", "NatureBio", "Suplemento", 900, 45, null, false),
        Medicamento("Enalapril", "Menarini", null, 3100, 20, "2025-09-01", true),
        Medicamento("Ibuprofeno + Paracetamol", "Genfar", "Analgésico", 2000, 5, null, false),
        Medicamento("Cetirizina", null, "Antialérgico", 1400, 65, "2025-07-30", false),
        Medicamento("Dextrometorfano", "Roche", "Respiratorio", 1800, 18, "2024-10-12", false),
        Medicamento("Clindamicina", "Sandoz", "Antibiótico", 2900, 50, "2026-03-10", true),
        Medicamento("Bicarbonato", "Salud", "Antiacido", 700, 2, null, false),
        Medicamento("Aspirina", null, null, 1100, 8, "2025-05-18", false),
        Medicamento("Enjuague Bucal", "LAC", "Higiene Oral", 950, 0, null, false)
    )

    val totalMedicamentos = medicamentos.size
    val medicamentosConCategoria = medicamentos.count { it.categoría != null }
    val medicamentosSinCategoria = medicamentos.count { it.categoría == null }
    val medicamentosSinLaboratorio = medicamentos.count { it.laboratorio == null }
    val medicamentosSinFechaCaducidad = medicamentos.count { it.fecha_caducidad == null }
    val medicamentosAgotados = medicamentos.count { it.cantidad == 0 }
    val medicamentosInventarioBajo = medicamentos.count { it.cantidad in 1..19 }
    val valorTotalInventario = medicamentos.sumOf { it.precio * it.cantidad }
    val precioPromedio = medicamentos.map { it.precio }.average()
    val recetaCount = medicamentos.count { it.requiere_receta }

    val medicamentosPorCategoria = medicamentos.groupBy { it.categoría ?: "Sin categoría" }

    val medicamentosEnRiesgo = medicamentos.filter { it.enRiesgo() }
    val porcentajeEnRiesgo = if (totalMedicamentos > 0) {
        medicamentosEnRiesgo.size * 100.0 / totalMedicamentos
    } else {
        0.0
    }

    println("=== Listado completo de medicamentos ===")
    medicamentos.forEach { medicamento ->
        println(medicamento.detalleCompleto())
    }

    println("\n=== Clasificación de inventario ===")
    medicamentos.groupBy { it.inventarioDescripcion() }
        .forEach { (clasificacion, lista) ->
            println("$clasificacion (${lista.size})")
            lista.forEach { println("  - ${it.nombre} (${it.cantidad} unidades)") }
        }

    println("\n=== Medicamentos en riesgo ===")
    if (medicamentosEnRiesgo.isEmpty()) {
        println("No hay medicamentos en riesgo.")
    } else {
        medicamentosEnRiesgo.forEach { println(it.detalleResumenRiesgo()) }
    }

    println("\n=== Agrupación por categoría ===")
    medicamentosPorCategoria.forEach { (categoria, lista) ->
        println("$categoria (${lista.size})")
        lista.forEach { println("  - ${it.nombre}") }
    }

    println("\n=== Resumen ejecutivo ===")
    println("Total de medicamentos: $totalMedicamentos")
    println("Medicamentos con categoría registrada: $medicamentosConCategoria")
    println("Medicamentos sin categoría: $medicamentosSinCategoria")
    println("Medicamentos sin laboratorio: $medicamentosSinLaboratorio")
    println("Medicamentos sin fecha de caducidad: $medicamentosSinFechaCaducidad")
    println("Medicamentos agotados: $medicamentosAgotados")
    println("Medicamentos con inventario bajo: $medicamentosInventarioBajo")
    println("Precio promedio: ${"%.2f".format(precioPromedio)}")
    println("Valor total del inventario: $valorTotalInventario")
    println("Porcentaje de medicamentos en riesgo: ${"%.2f".format(porcentajeEnRiesgo)}%")
    println("Medicamentos que requieren receta: $recetaCount")
}

private fun Medicamento.detalleCompleto(): String {
    val laboratorioTexto = laboratorio ?: "Laboratorio no registrado"
    val categoriaTexto = categoría ?: "Categoría no registrada"
    val fechaTexto = fecha_caducidad ?: "Fecha de caducidad pendiente"
    return "Nombre: $nombre | Laboratorio: $laboratorioTexto | Categoría: $categoriaTexto | Precio: $precio | Cantidad: $cantidad | Fecha caducidad: $fechaTexto | Receta: ${if (requiere_receta) "Sí" else "No"} | ${inventarioDescripcion()}"
}

private fun Medicamento.detalleResumenRiesgo(): String {
    val razones = mutableListOf<String>()
    if (cantidad == 0) razones += "Agotado"
    if (cantidad in 1..19) razones += "Inventario bajo"
    if (laboratorio == null) razones += "Laboratorio no registrado"
    if (categoría == null) razones += "Categoría no registrada"
    if (fecha_caducidad == null) razones += "Fecha de caducidad pendiente"
    val estado = if (razones.isEmpty()) "Riesgo detectado" else razones.joinToString(", ")
    return "- $nombre: $estado"
}

private fun Medicamento.inventarioDescripcion(): String = when {
    cantidad >= 50 -> "Inventario suficiente"
    cantidad in 20..49 -> "Inventario medio"
    cantidad in 1..19 -> "Inventario bajo"
    else -> "Agotado"
}

private fun Medicamento.enRiesgo(): Boolean = cantidad < 20 || laboratorio == null || categoría == null || fecha_caducidad == null
