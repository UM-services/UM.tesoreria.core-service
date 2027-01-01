document.getElementById('update-date').textContent = new Date().toLocaleString('es-AR');

// --- Carga de datos del proyecto (issues, PRs, etc.) ---
Promise.all([
  fetch('dependency-tree.txt').then(res => res.ok ? res.text() : Promise.resolve('Error al cargar dependencias.')),
  fetch('milestones.json').then(res => res.ok ? res.json() : Promise.resolve([])),
  fetch('issues.json').then(res => res.ok ? res.json() : Promise.resolve([])),
  fetch('prs.json').then(res => res.ok ? res.json() : Promise.resolve([]))
]).then(([dependencyData, milestonesData, issuesData, prsData]) => {
  // --- Dependency Tree ---
  document.getElementById('dependency-tree-content').textContent = dependencyData;

  // --- Statistics ---
  const totalIssues = issuesData.length;
  const openIssues = issuesData.filter(i => i.state === 'open').length;
  const closedIssues = totalIssues - openIssues;
  const progress = totalIssues > 0 ? Math.round((closedIssues / totalIssues) * 100) : 0;
  const statsHTML = `
    <div class="stat-card"><div class="stat-number">${totalIssues}</div><div>Total Issues</div></div>
    <div class="stat-card"><div class="stat-number">${openIssues}</div><div>Issues Abiertos</div></div>
    <div class="stat-card"><div class="stat-number">${closedIssues}</div><div>Issues Cerrados</div></div>
    <div class="stat-card"><div class="stat-number">${progress}%</div><div>Progreso</div><div class="progress-bar" style="margin-top: 10px;"><div class="progress-fill" style="width: ${progress}%"></div></div></div>
  `;
  document.getElementById('stats').innerHTML = statsHTML;

  // --- Milestones ---
  let milestonesHTML = '<h2>🎯 Milestones</h2>';
  if (milestonesData.length > 0) {
    milestonesData.forEach(milestone => {
      const milestoneIssues = issuesData.filter(i => i.milestone && i.milestone.id === milestone.id);
      const openCount = milestoneIssues.filter(i => i.state === 'open').length;
      const totalCount = milestoneIssues.length;
      milestonesHTML += `
        <div class="section">
          <h3><a href="${milestone.html_url}" target="_blank">${milestone.title}</a></h3>
          <p>${milestone.description || 'Sin descripción'}</p>
          <p><strong>Fecha límite:</strong> ${milestone.due_on ? new Date(milestone.due_on).toLocaleDateString('es-AR') : 'No definida'}</p>
          <p><strong>Progreso:</strong> ${totalCount - openCount} de ${totalCount} completados</p>
          <div class="progress-bar"><div class="progress-fill" style="width: ${totalCount > 0 ? ((totalCount - openCount) / totalCount * 100) : 0}%"></div></div>
          <h4>Issues:</h4>
          ${milestoneIssues.length > 0 ? milestoneIssues.map(issue => `
            <div class="item">
              <strong><a href="${issue.html_url}" target="_blank">#${issue.number} - ${issue.title}</a></strong>
              ${issue.labels.map(label => `<span class="label" style="background-color: #${label.color};">${label.name}</span>`).join('')}
              <span style="float: right; color: ${issue.state === 'open' ? '#dc3545' : '#28a745'}">${issue.state === 'open' ? '🔴 Abierto' : '✅ Cerrado'}</span>
            </div>
          `).join('') : '<p>No hay issues para este milestone.</p>'}
        </div>
      `;
    });
  } else {
    milestonesHTML += '<div class="warn">No se encontraron milestones.</div>';
  }
  document.getElementById('milestones').innerHTML = milestonesHTML;

  // --- Pull Requests ---
  let prsHTML = '<h2>🔄 Pull Requests</h2>';
  if (prsData.length > 0) {
    prsData.forEach(pr => {
      prsHTML += `
        <div class="item">
          <strong><a href="${pr.html_url}" target="_blank">#${pr.number} - ${pr.title}</a></strong>
          <p style="margin: 0; font-size: 0.9rem;">Creado por: ${pr.user.login}</p>
          <span style="float: right; color: ${pr.state === 'open' ? '#dc3545' : '#28a745'}">${pr.state === 'open' ? '🔴 Abierto' : '✅ Cerrado'}</span>
        </div>
      `;
    });
  } else {
    prsHTML += '<div class="warn">No se encontraron pull requests.</div>';
  }
  document.getElementById('pull-requests').innerHTML = prsHTML;

}).catch(error => {
  console.error("Error al cargar los datos del proyecto:", error);
  document.getElementById('stats').innerHTML = '<div class="warn">No se pudieron cargar las estadísticas y datos del proyecto.</div>';
});

// --- Diagramas Mermaid ---
const diagrams = [
  { id: 'architecture', file: 'architecture.mmd', title: 'Arquitectura General del Servicio' },
  { id: 'security-perimeter', file: 'security-perimeter.mmd', title: 'Perímetro de Seguridad (v17.0.0)' },
  { id: 'hexagonal-architecture', file: 'hexagonal-architecture.mmd', title: 'Arquitectura Hexagonal - Caso de Uso Curso Cargo Contratado' },
  { id: 'hexagonal-articulo', file: 'hexagonal-articulo.mmd', title: 'Arquitectura Hexagonal - Articulo' },
  { id: 'hexagonal-chequeraCuota', file: 'hexagonal-chequeraCuota.mmd', title: 'Arquitectura Hexagonal - Chequera Cuota' },
  { id: 'hexagonal-auth', file: 'hexagonal-auth.mmd', title: 'Arquitectura Hexagonal - Auth (Autenticacion)' },
  { id: 'hexagonal-geografica', file: 'hexagonal-geografica.mmd', title: 'Arquitectura Hexagonal - Geografica' },
  { id: 'hexagonal-proveedor', file: 'hexagonal-proveedor.mmd', title: 'Arquitectura Hexagonal - Proveedor' },
  { id: 'hexagonal-cuenta', file: 'hexagonal-cuenta.mmd', title: 'Arquitectura Hexagonal - Cuenta' },
  { id: 'hexagonal-ubicacion', file: 'hexagonal-ubicacion.mmd', title: 'Arquitectura Hexagonal - Ubicacion' },
  { id: 'hexagonal-ubicacionArticulo', file: 'hexagonal-ubicacionArticulo.mmd', title: 'Arquitectura Hexagonal - UbicacionArticulo' },
  { id: 'hexagonal-mercadopago', file: 'hexagonal-mercadopago-context-history.mmd', title: 'Arquitectura Hexagonal - MercadoPago Context History' },
  { id: 'hexagonal-dependencia', file: 'hexagonal-dependencia.mmd', title: 'Arquitectura Hexagonal - Dependencia' },
  { id: 'hexagonal-facturaPendiente', file: 'hexagonal-facturaPendiente.mmd', title: 'Arquitectura Hexagonal - Factura Pendiente' },
  { id: 'hexagonal-facultad', file: 'hexagonal-facultad.mmd', title: 'Arquitectura Hexagonal - Facultad' },
  { id: 'hexagonal-contrato', file: 'hexagonal-contrato.mmd', title: 'Arquitectura Hexagonal - Contrato' },
  { id: 'hexagonal-contratados', file: 'hexagonal-contratados.mmd', title: 'Arquitectura Hexagonal - Contratados (catálogo, ajuste, Río y Santander)' },
  { id: 'hexagonal-chequeraSerie', file: 'hexagonal-chequeraSerie.mmd', title: 'Arquitectura Hexagonal - ChequeraSerie' },
  { id: 'hexagonal-emisionChequera', file: 'hexagonal-emisionChequera.mmd', title: 'Arquitectura Hexagonal - EmisionChequera' },
  { id: 'hexagonal-chequeraEnvio', file: 'hexagonal-chequeraEnvio.mmd', title: 'Arquitectura Hexagonal - EnvioChequeras (masivo, auditoría y reenvío)' },
  { id: 'hexagonal-chequeraProceso', file: 'hexagonal-chequeraProceso.mmd', title: 'Arquitectura Hexagonal - ProcesoChequera (emisión y envío por lote)' },
  { id: 'hexagonal-asientoIngreso', file: 'hexagonal-asientoIngreso.mmd', title: 'Arquitectura Hexagonal - AsientoIngreso' },
  { id: 'hexagonal-estadoChequera', file: 'hexagonal-estadoChequera.mmd', title: 'Arquitectura Hexagonal - EstadoChequera' },
  { id: 'hexagonal-escrituraHistorial', file: 'hexagonal-escrituraHistorial.mmd', title: 'Arquitectura Hexagonal - EscrituraHistorial (Gestión)' },
  { id: 'hexagonal-baja', file: 'hexagonal-baja.mmd', title: 'Arquitectura Hexagonal - Baja' },
  { id: 'hexagonal-campanha', file: 'hexagonal-campanha.mmd', title: 'Arquitectura Hexagonal - Campanha (UM Hub)' },
  { id: 'hexagonal-reservaVacante', file: 'hexagonal-reservaVacante.mmd', title: 'Arquitectura Hexagonal - ReservaVacante (UM Hub)' },
  { id: 'hexagonal-consulta', file: 'hexagonal-consulta.mmd', title: 'Arquitectura Hexagonal - Consulta Persona/Deuda (UM Hub)' },
  { id: 'hexagonal-consultas', file: 'hexagonal-consultas.mmd', title: 'Arquitectura Hexagonal - Consultas y Reportes de Chequeras' },
  { id: 'hexagonal-domicilio', file: 'hexagonal-domicilio.mmd', title: 'Arquitectura Hexagonal - Domicilio' },
  { id: 'hexagonal-alumnoGuarani', file: 'hexagonal-alumnoGuarani.mmd', title: 'Arquitectura Hexagonal - AlumnoGuarani (Guarani)' },
  { id: 'hexagonal-persona', file: 'hexagonal-persona.mmd', title: 'Arquitectura Hexagonal - Persona' },
  { id: 'hexagonal-mercadoPagoContext', file: 'hexagonal-mercadoPagoContext.mmd', title: 'Arquitectura Hexagonal - MercadoPagoContext' },
  { id: 'hexagonal-lectivoTotalImputacion', file: 'hexagonal-lectivoTotalImputacion.mmd', title: 'Arquitectura Hexagonal - LectivoTotalImputacion' },
  { id: 'hexagonal-movimientoConsulta', file: 'hexagonal-movimientoConsulta.mmd', title: 'Arquitectura Hexagonal - MovimientoConsulta' },
  { id: 'hexagonal-arancelTipo', file: 'hexagonal-arancelTipo.mmd', title: 'Arquitectura Hexagonal - ArancelTipo' },
  { id: 'hexagonal-arancelCalculo', file: 'hexagonal-arancelCalculo.mmd', title: 'Arquitectura Hexagonal - ArancelCalculo (arancel de grado por semestre)' },
  { id: 'hexagonal-facturacionElectronica', file: 'hexagonal-facturacionElectronica.mmd', title: 'Arquitectura Hexagonal - FacturacionElectronica (gestión de chequeras)' },
  { id: 'hexagonal-facturacionElectronicaAutomatica', file: 'hexagonal-facturacionElectronicaAutomatica.mmd', title: 'Arquitectura Hexagonal - FacturacionElectronicaAutomatica (cola AFIP)' },
  { id: 'hexagonal-facturacionElectronicaEnvio', file: 'hexagonal-facturacionElectronicaEnvio.mmd', title: 'Arquitectura Hexagonal - FacturacionElectronicaEnvio (cola de envío)' },
  { id: 'hexagonal-arancelPorcentaje', file: 'hexagonal-arancelPorcentaje.mmd', title: 'Arquitectura Hexagonal - ArancelPorcentaje' },
  { id: 'hexagonal-asiento', file: 'hexagonal-asiento.mmd', title: 'Arquitectura Hexagonal - Asiento' },
  { id: 'hexagonal-asientoApertura', file: 'hexagonal-asientoApertura.mmd', title: 'Arquitectura Hexagonal - Asiento de Apertura' },
  { id: 'hexagonal-asientoCierre', file: 'hexagonal-asientoCierre.mmd', title: 'Arquitectura Hexagonal - Asiento de Cierre' },
  { id: 'hexagonal-asientoManual', file: 'hexagonal-asientoManual.mmd', title: 'Arquitectura Hexagonal - Asiento Manual' },
  { id: 'hexagonal-asientoSueldos', file: 'hexagonal-asientoSueldos.mmd', title: 'Arquitectura Hexagonal - Asiento de Sueldos' },
  { id: 'hexagonal-chequeraProducto', file: 'hexagonal-chequeraProducto.mmd', title: 'Arquitectura Hexagonal - Producto' },
  { id: 'hexagonal-chequeraTipoChequera', file: 'hexagonal-chequeraTipoChequera.mmd', title: 'Arquitectura Hexagonal - TipoChequera' },
  { id: 'hexagonal-politicaArancelaria', file: 'hexagonal-politicaArancelaria.mmd', title: 'Arquitectura Hexagonal - PoliticaArancelaria' },
  { id: 'hexagonal-lectivoCuota', file: 'hexagonal-lectivoCuota.mmd', title: 'Arquitectura Hexagonal - LectivoCuota' },
  { id: 'hexagonal-claseChequera', file: 'hexagonal-claseChequera.mmd', title: 'Arquitectura Hexagonal - ClaseChequera' },
  { id: 'hexagonal-lectivo', file: 'hexagonal-lectivo.mmd', title: 'Arquitectura Hexagonal - Lectivo' },
  { id: 'hexagonal-documento', file: 'hexagonal-documento.mmd', title: 'Arquitectura Hexagonal - Documento' },
  { id: 'hexagonal-usuario', file: 'hexagonal-usuario.mmd', title: 'Arquitectura Hexagonal - Usuario' },
  { id: 'hexagonal-usuarioChequeraFacultad', file: 'hexagonal-usuarioChequeraFacultad.mmd', title: 'Arquitectura Hexagonal - UsuarioChequeraFacultad' },
  { id: 'hexagonal-usuarioChequeraClaseChequera', file: 'hexagonal-usuarioChequeraClaseChequera.mmd', title: 'Arquitectura Hexagonal - UsuarioChequeraClaseChequera' },
  { id: 'hexagonal-usuarioChequeraGeografica', file: 'hexagonal-usuarioChequeraGeografica.mmd', title: 'Arquitectura Hexagonal - UsuarioChequeraGeografica' },
  { id: 'hexagonal-permiso', file: 'hexagonal-permiso.mmd', title: 'Arquitectura Hexagonal - Permiso (catálogo)' },
  { id: 'hexagonal-rol', file: 'hexagonal-rol.mmd', title: 'Arquitectura Hexagonal - Rol' },
  { id: 'hexagonal-rolPermiso', file: 'hexagonal-rolPermiso.mmd', title: 'Arquitectura Hexagonal - RolPermiso' },
  { id: 'hexagonal-usuarioRol', file: 'hexagonal-usuarioRol.mmd', title: 'Arquitectura Hexagonal - UsuarioRol' },
  { id: 'hexagonal-usuarioPermiso', file: 'hexagonal-usuarioPermiso.mmd', title: 'Arquitectura Hexagonal - UsuarioPermiso' },
  { id: 'hexagonal-permisoEfectivo', file: 'hexagonal-permisoEfectivo.mmd', title: 'Arquitectura Hexagonal - PermisoEfectivo + gating' },
  { id: 'hexagonal-compraPedido', file: 'hexagonal-compraPedido.mmd', title: 'Arquitectura Hexagonal - CompraPedido' },
  { id: 'hexagonal-compraPedidoItem', file: 'hexagonal-compraPedidoItem.mmd', title: 'Arquitectura Hexagonal - CompraPedidoItem' },
  { id: 'hexagonal-compraPedidoSecuencia', file: 'hexagonal-compraPedidoSecuencia.mmd', title: 'Arquitectura Hexagonal - CompraPedidoSecuencia' },
  { id: 'hexagonal-autorizanteEnvio', file: 'hexagonal-autorizanteEnvio.mmd', title: 'Arquitectura Hexagonal - AutorizanteEnvio' },
  { id: 'hexagonal-compraPedidoHistorial', file: 'hexagonal-compraPedidoHistorial.mmd', title: 'Arquitectura Hexagonal - CompraPedidoHistorial' },
  { id: 'hexagonal-compraReferencia', file: 'hexagonal-compraReferencia.mmd', title: 'Arquitectura Hexagonal - CompraReferencia' },
  { id: 'hexagonal-compraAutoridadPerfil', file: 'hexagonal-compraAutoridadPerfil.mmd', title: 'Arquitectura Hexagonal - CompraAutoridadPerfil' },
  { id: 'hexagonal-compraAutoridadUsuario', file: 'hexagonal-compraAutoridadUsuario.mmd', title: 'Arquitectura Hexagonal - CompraAutoridadUsuario' },
  { id: 'hexagonal-compraCotizacion', file: 'hexagonal-compraCotizacion.mmd', title: 'Arquitectura Hexagonal - CompraCotizacion' },
  { id: 'hexagonal-compraCotizacionTramo', file: 'hexagonal-compraCotizacionTramo.mmd', title: 'Arquitectura Hexagonal - CompraCotizacionTramo' },
  { id: 'hexagonal-compraFormalizacion', file: 'hexagonal-compraFormalizacion.mmd', title: 'Arquitectura Hexagonal - CompraFormalizacion' },
  { id: 'hexagonal-compraRecepcion', file: 'hexagonal-compraRecepcion.mmd', title: 'Arquitectura Hexagonal - CompraRecepcion' },
  { id: 'hexagonal-setup', file: 'hexagonal-setup.mmd', title: 'Arquitectura Hexagonal - Setup' },
  { id: 'hexagonal-deudaExamen', file: 'hexagonal-deudaExamen.mmd', title: 'Arquitectura Hexagonal - DeudaExamen' },
  { id: 'hexagonal-chequeraPago', file: 'hexagonal-chequeraPago.mmd', title: 'Arquitectura Hexagonal - ChequeraPago' },
  { id: 'hexagonal-chequeraReemplazo', file: 'hexagonal-chequeraReemplazo.mmd', title: 'Arquitectura Hexagonal - ChequeraReemplazo' },
  { id: 'hexagonal-chequeraEliminacion', file: 'hexagonal-chequeraEliminacion.mmd', title: 'Arquitectura Hexagonal - ChequeraEliminacion' },
  { id: 'hexagonal-eliminacion', file: 'hexagonal-eliminacion.mmd', title: 'Arquitectura Hexagonal - Eliminación de Chequera' },
  { id: 'hexagonal-reemplazo', file: 'hexagonal-reemplazo.mmd', title: 'Arquitectura Hexagonal - Reemplazo de Chequera' },
  { id: 'hexagonal-proceso', file: 'hexagonal-proceso.mmd', title: 'Arquitectura Hexagonal - Proceso de Chequera' },
  { id: 'hexagonal-cobranzaImportacion', file: 'hexagonal-cobranzaImportacion.mmd', title: 'Arquitectura Hexagonal - Cobranzas / Importación de rendiciones' },
  { id: 'hexagonal-cobranzaGeneracion', file: 'hexagonal-cobranzaGeneracion.mmd', title: 'Arquitectura Hexagonal - Cobranzas / Generación de archivos' },
  { id: 'hexagonal-cobranzaOperativas', file: 'hexagonal-cobranzaOperativas.mmd', title: 'Arquitectura Hexagonal - Cobranzas / Operativas' },
  { id: 'hexagonal-solicitudAcceso', file: 'hexagonal-solicitudAcceso.mmd', title: 'Arquitectura Hexagonal - SolicitudAcceso' },
  { id: 'hexagonal-chequeraTotal', file: 'hexagonal-chequeraTotal.mmd', title: 'Arquitectura Hexagonal - ChequeraTotal' },
  { id: 'hexagonal-comprobante', file: 'hexagonal-comprobante.mmd', title: 'Arquitectura Hexagonal - Comprobante' },
  { id: 'hexagonal-cuentaMovimiento', file: 'hexagonal-cuentaMovimiento.mmd', title: 'Arquitectura Hexagonal - CuentaMovimiento' },
  { id: 'hexagonal-proveedorMovimiento', file: 'hexagonal-proveedorMovimiento.mmd', title: 'Arquitectura Hexagonal - ProveedorMovimiento' },
  { id: 'hexagonal-ordenPago', file: 'hexagonal-ordenPago.mmd', title: 'Arquitectura Hexagonal - OrdenPago' },
  { id: 'hexagonal-ordenPagoDirecta', file: 'hexagonal-ordenPagoDirecta.mmd', title: 'Arquitectura Hexagonal - OrdenPago Directa' },
  { id: 'hexagonal-trazaContable', file: 'hexagonal-trazaContable.mmd', title: 'Arquitectura Hexagonal - Traza Contable' },
  { id: 'hexagonal-track', file: 'hexagonal-track.mmd', title: 'Arquitectura Hexagonal - Track' },
  { id: 'hexagonal-guaraniBeneficio', file: 'hexagonal-guaraniBeneficio.mmd', title: 'Arquitectura Hexagonal - GuaraniBeneficio' },
  { id: 'hexagonal-tesoreriaEstado', file: 'hexagonal-tesoreriaEstado.mmd', title: 'Arquitectura Hexagonal - TesoreriaEstado' },
  { id: 'hexagonal-guaraniUbicacion', file: 'hexagonal-guaraniUbicacion.mmd', title: 'Arquitectura Hexagonal - GuaraniUbicacion' },
  { id: 'hexagonal-guaraniPropuestaTipoChequera', file: 'hexagonal-guaraniPropuestaTipoChequera.mmd', title: 'Arquitectura Hexagonal - GuaraniPropuestaTipoChequera' },
  { id: 'auditoria', file: 'auditoria.mmd', title: 'Auditoría transversal - tesoreria-core (v14.3.0)' },
  { id: 'hexagonal-asientoInflacion', file: 'hexagonal-asientoInflacion.mmd', title: 'Arquitectura Hexagonal - AsientoInflacion (Fase 5 parte 5b-4, 2026-12-20)' },
  { id: 'hexagonal-balance', file: 'hexagonal-balance.mmd', title: 'Arquitectura Hexagonal - Módulo Balance (Fase 5 parte 4b, 2026-12-20)' },
  { id: 'hexagonal-bancaria', file: 'hexagonal-bancaria.mmd', title: 'Arquitectura Hexagonal - Módulo Bancaria (Fase 4, 2026-12-20)' },
  { id: 'hexagonal-chequera', file: 'hexagonal-chequera.mmd', title: 'Arquitectura Hexagonal - Módulo Chequera (Fase 5 parte 3c, 2026-12-20)' },
  { id: 'hexagonal-chequeraVistas', file: 'hexagonal-chequeraVistas.mmd', title: 'Arquitectura Hexagonal - Vistas de chequera migradas - Fase 5 parte 5b-6 (2026-12-20)' },
  { id: 'hexagonal-coeficienteInflacion', file: 'hexagonal-coeficienteInflacion.mmd', title: 'Arquitectura Hexagonal - CoeficienteInflacion (Fase 5 parte 5b, corte 1, 2026-12-20)' },
  { id: 'hexagonal-compra', file: 'hexagonal-compra.mmd', title: 'Arquitectura Hexagonal - Módulo Compra (Fase 5 parte 2, 2026-12-20)' },
  { id: 'hexagonal-contabilidad', file: 'hexagonal-contabilidad.mmd', title: 'Arquitectura Hexagonal - Módulo Contabilidad (Fase 5 parte 4a, 2026-12-20)' },
  { id: 'hexagonal-contratoFactura', file: 'hexagonal-contratoFactura.mmd', title: 'Arquitectura Hexagonal - Contratos (facturas, períodos, exclusión y acreditación) - Fase 5 parte 5b-5 (2026-12-20)' },
  { id: 'hexagonal-costoParameter', file: 'hexagonal-costoParameter.mmd', title: 'Arquitectura Hexagonal - Módulo CostoParameter (Fase 5 parte 2, 2026-12-20)' },
  { id: 'hexagonal-debito', file: 'hexagonal-debito.mmd', title: 'Arquitectura Hexagonal - Módulo Debito (Fase 5 parte 3a, 2026-12-20 · v16.0.6)' },
  { id: 'hexagonal-ejercicio', file: 'hexagonal-ejercicio.mmd', title: 'Arquitectura Hexagonal - Módulo Ejercicio (Fase 4, 2026-12-20)' },
  { id: 'hexagonal-facturaCompra', file: 'hexagonal-facturaCompra.mmd', title: 'Arquitectura Hexagonal - Módulo FacturaCompra (v16.0.2)' },
  { id: 'hexagonal-facturacionElectronicaRecibos', file: 'hexagonal-facturacionElectronicaRecibos.mmd', title: 'Arquitectura Hexagonal - Recibos de Facturación Electrónica (Fase 5 parte 3a, 2026-12-20)' },
  { id: 'hexagonal-facultadPagoCuenta', file: 'hexagonal-facultadPagoCuenta.mmd', title: 'Arquitectura Hexagonal - Módulo FacultadPagoCuenta (Fase 5 parte 1, 2026-12-20)' },
  { id: 'hexagonal-guaraniCursada', file: 'hexagonal-guaraniCursada.mmd', title: 'Cursadas Guaraní en core (v14.3.0)' },
  { id: 'hexagonal-ingresoPeriodo', file: 'hexagonal-ingresoPeriodo.mmd', title: 'Arquitectura Hexagonal - IngresoPeriodo (Fase 5 parte 5b-4, 2026-12-20)' },
  { id: 'hexagonal-ldap', file: 'hexagonal-ldap.mmd', title: 'Arquitectura Hexagonal - LDAP (Fase 5 parte 5b, corte 1, 2026-12-20)' },
  { id: 'hexagonal-lectivoTotal', file: 'hexagonal-lectivoTotal.mmd', title: 'Arquitectura Hexagonal - LectivoTotal (Fase 5 parte 5b-2, 2026-12-20)' },
  { id: 'hexagonal-localidad', file: 'hexagonal-localidad.mmd', title: 'Arquitectura Hexagonal - Módulo Localidad (Fase 5 parte 1, 2026-12-20)' },
  { id: 'hexagonal-materia', file: 'hexagonal-materia.mmd', title: 'Arquitectura Hexagonal - Módulo Materia (Fase 5 parte 1, 2026-12-20)' },
  { id: 'hexagonal-materiasInscriptas', file: 'hexagonal-materiasInscriptas.mmd', title: 'Arquitectura Hexagonal - Módulo MateriasInscriptas bajo chequera/ (v16.0.2)' },
  { id: 'hexagonal-mercadoPagoCore', file: 'hexagonal-mercadoPagoCore.mmd', title: 'Arquitectura Hexagonal - MercadoPagoCore (Fase 5 parte 3b, 2026-12-20)' },
  { id: 'hexagonal-notificacion', file: 'hexagonal-notificacion.mmd', title: 'Arquitectura Hexagonal - Notificacion (Fase 5 parte 5a, 2026-12-20)' },
  { id: 'hexagonal-pagarFile', file: 'hexagonal-pagarFile.mmd', title: 'Arquitectura Hexagonal - PagarFile (Fase 5 parte 5b-2, 2026-12-20)' },
  { id: 'hexagonal-pago', file: 'hexagonal-pago.mmd', title: 'Arquitectura Hexagonal - Módulo Pago (Fase 5 parte 3b, 2026-12-20)' },
  { id: 'hexagonal-payPerTic', file: 'hexagonal-payPerTic.mmd', title: 'Arquitectura Hexagonal - PayPerTic y PayPerTicFile (Fase 5 parte 5b-3, 2026-12-20)' },
  { id: 'hexagonal-pendienteInfo', file: 'hexagonal-pendienteInfo.mmd', title: 'Arquitectura Hexagonal - Módulo PendienteInfo (extern/facultad, v16.0.2)' },
  { id: 'hexagonal-personaBeneficiario', file: 'hexagonal-personaBeneficiario.mmd', title: 'Arquitectura Hexagonal - PersonaBeneficiario (Fase 5 parte 5a, 2026-12-20)' },
  { id: 'hexagonal-personaSuspendido', file: 'hexagonal-personaSuspendido.mmd', title: 'Arquitectura Hexagonal - PersonaSuspendido (Fase 5 parte 5a, 2026-12-20)' },
  { id: 'hexagonal-plantillaArancel', file: 'hexagonal-plantillaArancel.mmd', title: 'Arquitectura Hexagonal - PlantillaArancel (Fase 5 parte 5b-4, 2026-12-20)' },
  { id: 'hexagonal-postal', file: 'hexagonal-postal.mmd', title: 'Arquitectura Hexagonal - Postal (Fase 5 parte 5a, 2026-12-20)' },
  { id: 'hexagonal-provincia', file: 'hexagonal-provincia.mmd', title: 'Arquitectura Hexagonal - Módulo Provincia (Fase 5 parte 1, 2026-12-20)' },
  { id: 'hexagonal-sheet', file: 'hexagonal-sheet.mmd', title: 'Arquitectura Hexagonal - Reportes Sheet - Fase 5 parte 5b-6 (2026-12-20)' },
  { id: 'hexagonal-sincronizacion', file: 'hexagonal-sincronizacion.mmd', title: 'Arquitectura Hexagonal - Sincronización de serie/legajo con facultad - Fase 5 parte 5b-5 (2026-12-20)' },
  { id: 'hexagonal-spoter', file: 'hexagonal-spoter.mmd', title: 'Arquitectura Hexagonal - Spoter y puente LegacyChequeraGateway - Fase 5 parte 5b-5 (2026-12-20)' },
  { id: 'hexagonal-tipoChequeraMercadoPagoCreditCard', file: 'hexagonal-tipoChequeraMercadoPagoCreditCard.mmd', title: 'Arquitectura Hexagonal - TipoChequeraMercadoPagoCreditCard (Fase 5 parte 3b, 2026-12-20)' },
  { id: 'hexagonal-tipoImpresion', file: 'hexagonal-tipoImpresion.mmd', title: 'Arquitectura Hexagonal - TipoImpresion (Fase 5 parte 5b-2, 2026-12-20)' },
  { id: 'hexagonal-tipoPagoFecha', file: 'hexagonal-tipoPagoFecha.mmd', title: 'Arquitectura Hexagonal - Módulo TipoPagoFecha (Fase 5 parte 3a, 2026-12-20)' },
  { id: 'hexagonal-tool', file: 'hexagonal-tool.mmd', title: 'Arquitectura Hexagonal - Tool (Fase 5 parte 5b, corte 1, 2026-12-20)' },
  { id: 'dependencies-diagram', file: 'dependencies.mmd', title: 'Diagrama de Dependencias' },
  { id: 'erd-diagram', file: 'entities.mmd', title: 'Diagrama de Entidad-Relacion (Simplificado)' },
  { id: 'deployment-diagram', file: 'deployment.mmd', title: 'Diagrama de Despliegue' },
  { id: 'sequence-diagrams', file: 'sequence-alta-usuario.mmd', title: 'Alta de Usuario' },
  { id: 'sequence-diagrams', file: 'sequence-baja-usuario.mmd', title: 'Baja de Usuario' },
  { id: 'sequence-diagrams', file: 'sequence-chequera-serie-sede.mmd', title: 'Chequera Serie Sede' },
  { id: 'sequence-diagrams', file: 'sequence-comprobante.mmd', title: 'Comprobante' },
  { id: 'sequence-diagrams', file: 'sequence-consulta-articulos.mmd', title: 'Consulta de Articulos' },
  { id: 'sequence-diagrams', file: 'sequence-example.mmd', title: 'Ejemplo de Secuencia' },
  { id: 'sequence-diagrams', file: 'sequence-liquidacion-sueldos.mmd', title: 'Liquidacion de Sueldos' },
  { id: 'sequence-diagrams', file: 'sequence-mercadopago-to-change.mmd', title: 'MercadoPago to Change' },
  { id: 'sequence-diagrams', file: 'sequence-movimientos-cuenta.mmd', title: 'Movimientos de Cuenta' },
  { id: 'sequence-diagrams', file: 'sequence-notificacion-correo.mmd', title: 'Notificación de Correo (core → sender)' },
  { id: 'sequence-diagrams', file: 'sequence-pago-chequera.mmd', title: 'Pago de Chequera' },
  { id: 'sequence-diagrams', file: 'sequence-reemplazo-chequera.mmd', title: 'Reemplazo de Chequera' }
];

const sequenceDiagramsContainer = document.getElementById('sequence-diagrams');
sequenceDiagramsContainer.innerHTML = '<h2>Diagramas de Secuencia</h2>';

const getOrCreateContainer = (id) => {
  let container = document.getElementById(id);
  if (!container) {
    container = document.createElement('div');
    container.id = id;
    container.className = 'section';
    document.body.appendChild(container);
  }
  return container;
};

const diagramPromises = diagrams.map(diag => {
  return fetch(diag.file)
    .then(response => {
      if (!response.ok) throw new Error(`Network response was not ok for ${diag.file}`);
      return response.text();
    })
    .then(data => {
      let content = data.startsWith('---') ? data.substring(data.indexOf('---', 3) + 3).trim() : data;
      content = content.replace(/[ \t]*namespace\s+[\w_-]+\s*\{\s*\}[ \t]*\r?\n?/g, '');
      const withoutLeadingComments = content.replace(/^(?:\s*%%[^\n]*(?:\n|$))*/, '').trimStart();
      const valid = /^(flowchart|sequenceDiagram|erDiagram|classDiagram|stateDiagram|gantt|pie|journey|requirementDiagram|gitGraph|mindmap|timeline|quadrantChart)/.test(withoutLeadingComments);
      const escapeHtml = (s) => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');

      const container = getOrCreateContainer(diag.id);
      const diagramElement = document.createElement('div');
      diagramElement.className = 'section';

      if (valid) {
        diagramElement.innerHTML = `<h3>${diag.title}</h3><div class="mermaid">${escapeHtml(content)}</div>`;
      } else {
        diagramElement.innerHTML = `<div class="warn">El archivo <b>${diag.file}</b> no contiene un diagrama Mermaid valido.</div>`;
      }

      if (diag.id === 'sequence-diagrams') {
        sequenceDiagramsContainer.appendChild(diagramElement);
      } else {
        container.innerHTML = `<h2>${diag.title}</h2>`;
        container.appendChild(diagramElement);
      }
    })
    .catch(error => {
      console.error(`Error al cargar el diagrama ${diag.file}:`, error);
      const container = getOrCreateContainer(diag.id);
      const errorElement = document.createElement('div');
      errorElement.className = 'warn';
      errorElement.textContent = `El archivo ${diag.file} no se encuentra o no pudo cargarse.`;

      if (diag.id === 'sequence-diagrams') {
        const diagramElement = document.createElement('div');
        diagramElement.className = 'section';
        diagramElement.appendChild(errorElement);
        sequenceDiagramsContainer.appendChild(diagramElement);
      } else {
        container.innerHTML = `<h2>${diag.title}</h2>`;
        container.appendChild(errorElement);
      }
    });
});

Promise.allSettled(diagramPromises).then(async () => {
  const targets = document.querySelectorAll('.mermaid');
  if (targets.length === 0) return;

  if (typeof mermaid === 'undefined') {
    const warning = document.createElement('div');
    warning.className = 'warn';
    warning.textContent = 'No se pudo cargar Mermaid desde el CDN; los diagramas no pueden renderizarse.';
    document.getElementById('architecture').prepend(warning);
    return;
  }

  mermaid.initialize({ startOnLoad: false, theme: 'default' });
  const results = await Promise.allSettled(Array.from(targets).map(target =>
    mermaid.run({ nodes: [target] })
  ));
  results.forEach((result, index) => {
    if (result.status === 'rejected') {
      console.error('Mermaid rendering error:', result.reason, targets[index]);
    }
  });
});
