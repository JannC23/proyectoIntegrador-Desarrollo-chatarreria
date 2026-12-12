(() => {
  const token = () => localStorage.getItem("token");
  const idioma = () => window.chatarreriaI18n?.idioma() || "es";
  const texto = (clave) => window.chatarreriaI18n?.t(clave) || clave;
  const formatoCOP = new Intl.NumberFormat("es-CO", {
    style: "currency",
    currency: "COP",
    maximumFractionDigits: 0
  });

  function celda(fila, valor) {
    const elemento = document.createElement("td");
    elemento.textContent = valor;
    fila.append(elemento);
    return elemento;
  }

  function mostrarMensaje(elemento, mensaje, esError = false) {
    if (!elemento) return;
    elemento.textContent = mensaje;
    elemento.classList.toggle("text-danger", esError);
    elemento.classList.toggle("text-success", !esError);
  }

  async function solicitar(ruta, opciones = {}) {
    const encabezados = {};
    if (opciones.auth && token()) {
      encabezados.Authorization = `Bearer ${token()}`;
    }
    const config = { method: opciones.method || "GET", headers: encabezados };
    if (opciones.form) {
      config.body = new URLSearchParams(opciones.form);
    }
    let respuesta;
    try {
      respuesta = await fetch(API_URL + ruta, config);
    } catch (error) {
      throw new Error("No se pudo conectar con el servidor. " + texto("common.retry"));
    }

    let datos;
    try {
      datos = await respuesta.json();
    } catch (error) {
      throw new Error("El servidor devolvió una respuesta que no se pudo leer.");
    }
    if (respuesta.status === 401 && opciones.auth) {
      sessionStorage.setItem("avisoLogin", datos.error || texto("common.loginNeeded"));
      localStorage.removeItem("token");
      localStorage.removeItem("nombre");
      localStorage.removeItem("rol");
      window.location.href = "login.html";
      throw new Error(datos.error || texto("common.loginNeeded"));
    }
    if (!respuesta.ok) throw new Error(datos.error || `Error HTTP ${respuesta.status}`);
    return datos;
  }

  function irALogin() {
    const siguiente = encodeURIComponent(window.location.pathname.split("/").pop() || "precios.html");
    window.location.href = `login.html?next=${siguiente}`;
  }

  function prepararMenu() {
    const nombre = localStorage.getItem("nombre");
    const rol = localStorage.getItem("rol");
    const saludo = document.getElementById("saludoUsuario");
    const ingreso = document.getElementById("enlaceIngreso");
    const registro = document.getElementById("enlaceRegistro");
    const salir = document.getElementById("cerrarSesion");
    const admin = document.getElementById("enlaceAdmin");
    const cotizaciones = document.getElementById("enlaceCotizaciones");
    const negocio = document.getElementById("enlaceNegocio");
    const personal = Boolean(token()) && (rol === "ADMIN" || rol === "VENDEDOR");
    if (saludo && nombre && token()) {
      saludo.textContent = `${idioma() === "en" ? "Hi" : "Hola"}, ${nombre}`;
      saludo.classList.remove("d-none");
    }
    if (ingreso) ingreso.classList.toggle("d-none", Boolean(token()));
    if (registro) registro.classList.add("d-none");
    if (salir) salir.classList.toggle("d-none", !token());
    if (admin) admin.classList.toggle("d-none", rol !== "ADMIN" || !token());
    if (cotizaciones) cotizaciones.classList.toggle("d-none", !token());
    if (negocio) negocio.href = personal ? "precios.html#negocio" : "login.html";
    salir?.addEventListener("click", () => {
      localStorage.removeItem("token");
      localStorage.removeItem("nombre");
      localStorage.removeItem("rol");
      window.location.href = "index.html";
    });
  }

  let materiales = [];
  async function cargarMateriales() {
    const tabla = document.getElementById("filasMateriales");
    const selector = document.getElementById("materialId");
    const estado = document.getElementById("estadoPrecios");
    if (!tabla && !selector) return;
    if (estado) mostrarMensaje(estado, texto("common.loading"));

    try {
      materiales = await solicitar("/api/materiales");
      if (tabla) {
        tabla.replaceChildren();
        const columnas = tabla.closest("table").tHead.rows[0].cells.length;
        materiales.forEach((material) => {
          const fila = document.createElement("tr");
          celda(fila, material.nombre);
          celda(fila, material.categoria);
          celda(fila, formatoCOP.format(material.precioKg));
          if (columnas > 3) {
            celda(fila, material.precioInternacionalKg == null
              ? "—"
              : formatoCOP.format(material.precioInternacionalKg));
            const fecha = material.actualizado
              ? new Date(material.actualizado).toLocaleString(idioma() === "en" ? "en-US" : "es-CO")
              : "—";
            celda(fila, material.fuentePrecio === "CACHE"
              ? `${texto("prices.cacheInfo")} · ${fecha}`
              : material.precioInternacionalKg != null
                ? `${texto("prices.marketInfo")} · ${fecha}`
                : `${texto("prices.manualInfo")} · ${fecha}`);
          }
          tabla.append(fila);
        });
      }
      if (selector) {
        selector.replaceChildren();
        const vacio = document.createElement("option");
        vacio.value = "";
        vacio.textContent = texto("quote.choose");
        selector.append(vacio);
        materiales.forEach((material) => {
          const opcion = document.createElement("option");
          opcion.value = material.id;
          opcion.textContent = `${material.nombre} — ${formatoCOP.format(material.precioKg)}/kg`;
          selector.append(opcion);
        });
      }
      if (document.getElementById("renglonesCotizador")) inicializarRenglonesCotizador();
      if (estado) mostrarMensaje(estado, "");
    } catch (error) {
      if (estado) mostrarMensaje(estado, error.message, true);
      else console.error(error);
    }
  }

  let siguienteRenglonCotizacion = 0;
  function inicializarRenglonesCotizador() {
    const contenedor = document.getElementById("renglonesCotizador");
    const agregar = document.getElementById("agregarRenglonCotizador");
    if (!contenedor || !agregar) return;
    agregar.disabled = false;
    const botonCalcular = document.querySelector('#formCotizacion [type="submit"]');
    if (botonCalcular) botonCalcular.disabled = false;
    if (!agregar.dataset.configurado) {
      agregar.dataset.configurado = "true";
      agregar.addEventListener("click", crearRenglonCotizador);
    }
    if (!contenedor.children.length) crearRenglonCotizador();
  }

  function crearRenglonCotizador() {
    const contenedor = document.getElementById("renglonesCotizador");
    const id = siguienteRenglonCotizacion++;
    const fila = document.createElement("div");
    fila.className = "renglon-cotizacion row g-2 align-items-end border rounded p-3";

    const columnaMaterial = document.createElement("div");
    columnaMaterial.className = "col-md-5";
    const etiquetaMaterial = document.createElement("label");
    etiquetaMaterial.className = "form-label";
    etiquetaMaterial.htmlFor = `material-cotizacion-${id}`;
    etiquetaMaterial.textContent = "Material";
    const selector = document.createElement("select");
    selector.className = "form-select";
    selector.id = etiquetaMaterial.htmlFor;
    selector.required = true;
    const opcionVacia = document.createElement("option");
    opcionVacia.value = "";
    opcionVacia.textContent = "Selecciona un material";
    selector.append(opcionVacia);
    materiales.forEach((material) => {
      const opcion = document.createElement("option");
      opcion.value = material.id;
      opcion.textContent = `${material.nombre} — ${formatoCOP.format(material.precioKg)}/kg`;
      selector.append(opcion);
    });
    columnaMaterial.append(etiquetaMaterial, selector);

    const columnaKilos = document.createElement("div");
    columnaKilos.className = "col-md-3";
    const etiquetaKilos = document.createElement("label");
    etiquetaKilos.className = "form-label";
    etiquetaKilos.htmlFor = `kilos-cotizacion-${id}`;
    etiquetaKilos.textContent = "Peso (kg)";
    const kilos = document.createElement("input");
    kilos.className = "form-control";
    kilos.id = etiquetaKilos.htmlFor;
    kilos.type = "number";
    kilos.min = "0.1";
    kilos.max = "1000";
    kilos.step = "any";
    kilos.inputMode = "decimal";
    kilos.required = true;
    columnaKilos.append(etiquetaKilos, kilos);

    const columnaSubtotal = document.createElement("div");
    columnaSubtotal.className = "col-md-2";
    const etiquetaSubtotal = document.createElement("span");
    etiquetaSubtotal.className = "form-label d-block";
    etiquetaSubtotal.textContent = "Subtotal";
    const subtotal = document.createElement("output");
    subtotal.className = "d-block fw-semibold";
    subtotal.textContent = formatoCOP.format(0);
    columnaSubtotal.append(etiquetaSubtotal, subtotal);

    const columnaAccion = document.createElement("div");
    columnaAccion.className = "col-md-2";
    const quitar = document.createElement("button");
    quitar.type = "button";
    quitar.className = "btn btn-outline-secondary w-100";
    quitar.textContent = "Quitar";
    quitar.addEventListener("click", () => {
      if (contenedor.children.length > 1) fila.remove();
      actualizarTotalCotizador();
    });
    columnaAccion.append(quitar);
    fila.append(columnaMaterial, columnaKilos, columnaSubtotal, columnaAccion);
    fila.addEventListener("input", actualizarTotalCotizador);
    fila.addEventListener("change", actualizarTotalCotizador);
    contenedor.append(fila);
    actualizarTotalCotizador();
  }

  function actualizarTotalCotizador() {
    let total = 0;
    document.querySelectorAll(".renglon-cotizacion").forEach((fila) => {
      const materialId = Number(fila.querySelector("select").value);
      const kilos = Number(fila.querySelector('input[type="number"]').value);
      const material = materiales.find((item) => item.id === materialId);
      const subtotal = material && Number.isFinite(kilos) && kilos > 0
        ? Math.round(material.precioKg * kilos)
        : 0;
      fila.querySelector("output").textContent = formatoCOP.format(subtotal);
      total += subtotal;
    });
    const totalEstimado = document.getElementById("totalEstimado");
    if (totalEstimado) totalEstimado.textContent = formatoCOP.format(total);
  }

  function configurarCotizador() {
    const formulario = document.getElementById("formCotizacion");
    if (!formulario) return;
    formulario.addEventListener("submit", async (evento) => {
      evento.preventDefault();
      if (!formulario.reportValidity()) return;
      const estado = document.getElementById("resultadoCotizacion");
      const boton = formulario.querySelector('[type="submit"]');
      boton.disabled = true;
      try {
        const filas = [...document.querySelectorAll(".renglon-cotizacion")];
        const datos = { cantidadRenglones: String(filas.length) };
        filas.forEach((fila, i) => {
          datos[`materialId_${i}`] = fila.querySelector("select").value;
          datos[`kilos_${i}`] = fila.querySelector('input[type="number"]').value;
        });
        const estimacion = await solicitar("/api/cotizaciones", {
          method: "POST",
          form: datos
        });
        if (estado) {
          estado.replaceChildren();
          const titulo = document.createElement("p");
          titulo.className = "fw-bold";
          titulo.textContent = "Estimación — no se guardó.";
          estado.append(titulo);
          estimacion.renglones.forEach((renglon) => {
            const detalle = document.createElement("p");
            detalle.className = "mb-1";
            detalle.textContent = `${renglon.material}: ${renglon.kilos} kg × ${formatoCOP.format(renglon.precioKg)}/kg = ${formatoCOP.format(renglon.totalCop)}`;
            estado.append(detalle);
          });
          const total = document.createElement("p");
          total.className = "h5 mt-2";
          total.textContent = `Total estimado: ${formatoCOP.format(estimacion.totalCop)}`;
          estado.append(total);
        }
      } catch (error) {
        if (estado) mostrarMensaje(estado, error.message, true);
      } finally {
        boton.disabled = false;
      }
    });
  }

  function configurarAcceso() {
    const login = document.getElementById("formLogin");
    const mensaje = document.getElementById("mensajeAcceso");
    if (mensaje && sessionStorage.getItem("avisoLogin")) {
      mostrarMensaje(mensaje, sessionStorage.getItem("avisoLogin"), true);
      sessionStorage.removeItem("avisoLogin");
    }
    if (login) {
      login.addEventListener("submit", async (evento) => {
        evento.preventDefault();
        if (!login.reportValidity()) return;
        const boton = login.querySelector('[type="submit"]');
        boton.disabled = true;
        try {
          const datos = await solicitar("/api/auth/login", {
            method: "POST",
            form: {
              email: login.elements.email.value.trim(),
              password: login.elements.password.value
            }
          });
          localStorage.setItem("token", datos.token);
          localStorage.setItem("nombre", datos.nombre);
          localStorage.setItem("rol", datos.rol);
          window.location.href = datos.rol === "ADMIN" ? "admin.html" : "precios.html#negocio";
        } catch (error) {
          mostrarMensaje(mensaje, error.message, true);
        } finally {
          boton.disabled = false;
        }
      });
    }
  }

  async function cargarCotizaciones() {
    const cuerpo = document.getElementById("filasCotizaciones");
    const estado = document.getElementById("estadoCotizaciones");
    if (!cuerpo) return;
    if (!token()) {
      irALogin();
      return;
    }
    try {
      const cotizaciones = await solicitar("/api/cotizaciones", { auth: true });
      cuerpo.replaceChildren();
      if (cotizaciones.length === 0) {
        mostrarMensaje(estado, idioma() === "en" ? "You have no quotes yet." : "Aún no tienes cotizaciones.");
        return;
      }
      mostrarMensaje(estado, "");
      cotizaciones.forEach((cotizacion) => {
        const fila = document.createElement("tr");
        celda(fila, cotizacion.material);
        celda(fila, `${cotizacion.kilos} kg`);
        celda(fila, formatoCOP.format(cotizacion.precioKg));
        celda(fila, formatoCOP.format(cotizacion.totalCop));
        celda(fila, new Date(cotizacion.fecha).toLocaleString(idioma() === "en" ? "en-US" : "es-CO"));
        cuerpo.append(fila);
      });
    } catch (error) {
      mostrarMensaje(estado, error.message, true);
    }
  }

  function exigirAdmin() {
    if (!token()) {
      irALogin();
      return false;
    }
    if (localStorage.getItem("rol") !== "ADMIN") {
      window.location.href = "precios.html";
      return false;
    }
    return true;
  }

  async function cargarAdmin() {
    const tabla = document.getElementById("filasAdminMateriales");
    if (!tabla || !exigirAdmin()) return;
    try {
      materiales = await solicitar("/api/materiales");
      tabla.replaceChildren();
      materiales.forEach((material) => {
        const fila = document.createElement("tr");
        celda(fila, material.nombre);
        celda(fila, formatoCOP.format(material.precioKg));
        const celdaEdicion = document.createElement("td");
        const formulario = document.createElement("form");
        formulario.className = "formulario-precio d-flex flex-wrap gap-2 align-items-end";
        formulario.setAttribute("aria-label", `Editar precio de ${material.nombre}`);
        const etiqueta = document.createElement("label");
        etiqueta.className = "visually-hidden";
        etiqueta.htmlFor = `valor-material-${material.id}`;
        etiqueta.textContent = material.referencia ? texto("admin.paymentPercent") : texto("admin.manualPrice");
        const campo = document.createElement("input");
        campo.className = "form-control campo-precio";
        campo.id = etiqueta.htmlFor;
        campo.type = "number";
        campo.required = true;
        campo.min = material.referencia ? "10" : "1";
        campo.max = material.referencia ? "90" : "100000";
        campo.value = material.referencia ? material.porcentajePago : material.precioManualKg;
        campo.setAttribute("aria-label", etiqueta.textContent);
        formulario.append(etiqueta, campo);
        const etiquetaVenta = document.createElement("label");
        etiquetaVenta.className = "visually-hidden";
        etiquetaVenta.htmlFor = `venta-material-${material.id}`;
        etiquetaVenta.textContent = `Precio de venta por kg de ${material.nombre}`;
        const campoVenta = document.createElement("input");
        campoVenta.className = "form-control campo-precio";
        campoVenta.id = etiquetaVenta.htmlFor;
        campoVenta.type = "number";
        campoVenta.min = "1";
        campoVenta.max = "100000";
        campoVenta.placeholder = "Precio de venta/kg";
        campoVenta.value = material.precioVentaKg ?? "";
        campoVenta.setAttribute("aria-label", etiquetaVenta.textContent);
        formulario.append(etiquetaVenta, campoVenta);
        const boton = document.createElement("button");
        boton.type = "submit";
        boton.className = "btn btn-verde";
        boton.textContent = texto("admin.save");
        formulario.append(boton);
        const estado = document.createElement("small");
        estado.className = "d-block mt-2";
        formulario.append(estado);
        formulario.addEventListener("submit", async (evento) => {
          evento.preventDefault();
          boton.disabled = true;
          const nuevoValor = Number(campo.value);
          const datosFormulario = {
            porcentajePago: material.referencia ? String(nuevoValor) : "0",
            precioManualKg: String(material.precioManualKg),
            precioVentaKg: campoVenta.value
          };
          if (!material.referencia) datosFormulario.precioManualKg = String(nuevoValor);
          try {
            await solicitar(`/api/materiales/${material.id}`, {
              method: "PUT",
              auth: true,
              form: datosFormulario
            });
            mostrarMensaje(estado, idioma() === "en" ? "Saved." : "Guardado.");
            await cargarMateriales();
            await cargarAdmin();
          } catch (error) {
            mostrarMensaje(estado, error.message, true);
          } finally {
            boton.disabled = false;
          }
        });
        celdaEdicion.append(formulario);
        fila.append(celdaEdicion);
        tabla.append(fila);
      });

      const metricas = await solicitar("/api/admin/metricas", { auth: true });
      document.getElementById("totalUsuarios").textContent = metricas.totalUsuarios;
      document.getElementById("totalCotizaciones").textContent = metricas.totalCotizaciones;
      document.getElementById("kilosCotizados").textContent = `${metricas.kilosCotizados} kg`;
      document.getElementById("totalOperaciones").textContent = metricas.totalOperaciones;
      document.getElementById("totalCompras").textContent = formatoCOP.format(metricas.totalComprasCop);
      document.getElementById("totalVentas").textContent = formatoCOP.format(metricas.totalVentasCop);
      document.getElementById("kilosOperados").textContent = `${metricas.kilosOperados} kg`;
      const filasKilos = document.getElementById("filasKilosMaterial");
      filasKilos.replaceChildren();
      metricas.kilosPorMaterial.forEach((item) => {
        const fila = document.createElement("tr");
        celda(fila, item.material);
        celda(fila, `${item.kilos} kg`);
        filasKilos.append(fila);
      });
      await cargarVendedores();
      await cargarHistorialOperaciones();
    } catch (error) {
      mostrarMensaje(document.getElementById("estadoAdmin"), error.message, true);
    }
  }

  async function cargarVendedores() {
    const cuerpo = document.getElementById("filasVendedores");
    if (!cuerpo) return;
    const vendedores = await solicitar("/api/admin/vendedores", { auth: true });
    cuerpo.replaceChildren();
    vendedores.forEach((vendedor) => {
      const fila = document.createElement("tr");
      celda(fila, vendedor.nombre);
      celda(fila, vendedor.email);
      cuerpo.append(fila);
    });
  }

  async function cargarHistorialOperaciones() {
    const cuerpo = document.getElementById("filasOperaciones");
    if (!cuerpo) return;
    const operaciones = await solicitar("/api/admin/operaciones", { auth: true });
    cuerpo.replaceChildren();
    operaciones.forEach((operacion) => {
      const fila = document.createElement("tr");
      celda(fila, `#${operacion.id} · ${operacion.tipo}`);
      celda(fila, new Date(operacion.fecha).toLocaleString(idioma() === "en" ? "en-US" : "es-CO"));
      celda(fila, operacion.registradoPor);
      celda(fila, operacion.renglones.map((renglon) =>
        `${renglon.material}: ${renglon.kilos} kg × ${formatoCOP.format(renglon.precioKg)}/kg = ${formatoCOP.format(renglon.totalCop)}`
      ).join("; "));
      celda(fila, formatoCOP.format(operacion.totalCop));
      cuerpo.append(fila);
    });
  }

  function configurarVendedores() {
    const formulario = document.getElementById("formVendedor");
    if (!formulario || !exigirAdmin()) return;
    formulario.addEventListener("submit", async (evento) => {
      evento.preventDefault();
      if (!formulario.reportValidity()) return;
      const estado = document.getElementById("estadoVendedor");
      const boton = formulario.querySelector('[type="submit"]');
      boton.disabled = true;
      try {
        await solicitar("/api/admin/vendedores", {
          method: "POST",
          auth: true,
          form: {
            nombre: formulario.elements.nombre.value.trim(),
            email: formulario.elements.email.value.trim(),
            password: formulario.elements.password.value
          }
        });
        formulario.reset();
        mostrarMensaje(estado, "Cuenta de vendedor creada.");
        await cargarVendedores();
      } catch (error) {
        mostrarMensaje(estado, error.message, true);
      } finally {
        boton.disabled = false;
      }
    });
  }

  let siguienteRenglonOperacion = 0;
  async function configurarOperacion() {
    const formulario = document.getElementById("formOperacion");
    if (!formulario) return;
    const rol = localStorage.getItem("rol");
    if (!token() || (rol !== "ADMIN" && rol !== "VENDEDOR")) return;
    const panel = document.getElementById("panelOperacion");
    const aviso = document.getElementById("avisoAccesoNegocio");
    panel?.classList.remove("d-none");
    aviso?.classList.add("d-none");
    try {
      materiales = await solicitar("/api/materiales");
      const contenedor = document.getElementById("renglonesOperacion");
      const agregar = document.getElementById("agregarRenglonOperacion");
      const tipo = document.getElementById("tipoOperacion");
      agregar.disabled = false;
      formulario.querySelector('[type="submit"]').disabled = false;
      const actualizar = () => {
        let total = 0;
        contenedor.querySelectorAll(".renglon-operacion").forEach((fila) => {
          const material = materiales.find((item) => item.id === Number(fila.querySelector("select").value));
          const kilos = Number(fila.querySelector("input").value);
          const precio = tipo.value === "COMPRA" ? material?.precioKg : material?.precioVentaKg;
          const subtotal = precio && Number.isFinite(kilos) && kilos > 0 ? Math.round(precio * kilos) : 0;
          fila.querySelector("output").textContent = formatoCOP.format(subtotal);
          total += subtotal;
        });
        document.getElementById("totalOperacion").textContent = formatoCOP.format(total);
      };
      const crearFila = () => {
        const id = siguienteRenglonOperacion++;
        const fila = document.createElement("div");
        fila.className = "renglon-operacion row g-2 align-items-end border rounded p-3";
        const columnaMaterial = document.createElement("div");
        columnaMaterial.className = "col-md-5";
        const etiquetaMaterial = document.createElement("label");
        etiquetaMaterial.className = "form-label";
        etiquetaMaterial.textContent = "Material";
        etiquetaMaterial.htmlFor = `material-operacion-${id}`;
        const selector = document.createElement("select");
        selector.className = "form-select";
        selector.id = etiquetaMaterial.htmlFor;
        selector.required = true;
        const opcionVacia = document.createElement("option");
        opcionVacia.value = "";
        opcionVacia.textContent = "Selecciona un material";
        selector.append(opcionVacia);
        materiales.forEach((material) => {
          const opcion = document.createElement("option");
          opcion.value = material.id;
          opcion.textContent = material.nombre;
          opcion.dataset.ventaDisponible = String(material.precioVentaKg != null);
          selector.append(opcion);
        });
        columnaMaterial.append(etiquetaMaterial, selector);

        const columnaKilos = document.createElement("div");
        columnaKilos.className = "col-md-3";
        const etiquetaKilos = document.createElement("label");
        etiquetaKilos.className = "form-label";
        etiquetaKilos.textContent = "Peso (kg)";
        etiquetaKilos.htmlFor = `kilos-operacion-${id}`;
        const kilos = document.createElement("input");
        kilos.className = "form-control";
        kilos.id = etiquetaKilos.htmlFor;
        kilos.type = "number";
        kilos.min = "0.1";
        kilos.max = "1000";
        kilos.step = "any";
        kilos.required = true;
        columnaKilos.append(etiquetaKilos, kilos);

        const columnaSubtotal = document.createElement("div");
        columnaSubtotal.className = "col-md-2";
        const etiquetaSubtotal = document.createElement("span");
        etiquetaSubtotal.className = "form-label d-block";
        etiquetaSubtotal.textContent = "Subtotal";
        const subtotal = document.createElement("output");
        subtotal.className = "d-block fw-semibold";
        subtotal.textContent = formatoCOP.format(0);
        columnaSubtotal.append(etiquetaSubtotal, subtotal);

        const columnaAccion = document.createElement("div");
        columnaAccion.className = "col-md-2";
        const quitar = document.createElement("button");
        quitar.type = "button";
        quitar.className = "btn btn-outline-secondary w-100";
        quitar.textContent = "Quitar";
        quitar.addEventListener("click", () => {
          if (contenedor.children.length > 1) fila.remove();
          actualizar();
        });
        columnaAccion.append(quitar);
        fila.append(columnaMaterial, columnaKilos, columnaSubtotal, columnaAccion);
        fila.addEventListener("input", actualizar);
        fila.addEventListener("change", actualizar);
        contenedor.append(fila);
        actualizar();
      };
      const filtrarVentas = () => {
        contenedor.querySelectorAll("select").forEach((selector) => {
          [...selector.options].forEach((opcion) => {
            opcion.disabled = tipo.value === "VENTA" && opcion.value !== ""
              && opcion.dataset.ventaDisponible !== "true";
          });
          if (selector.selectedOptions[0]?.disabled) selector.value = "";
        });
        actualizar();
      };

      agregar.addEventListener("click", crearFila);
      tipo.addEventListener("change", filtrarVentas);
      crearFila();
      formulario.addEventListener("submit", async (evento) => {
        evento.preventDefault();
        if (!formulario.reportValidity()) return;
        const filas = [...contenedor.querySelectorAll(".renglon-operacion")];
        const datos = { tipo: tipo.value, cantidadRenglones: String(filas.length) };
        filas.forEach((fila, i) => {
          datos[`materialId_${i}`] = fila.querySelector("select").value;
          datos[`kilos_${i}`] = fila.querySelector("input").value;
        });
        const boton = formulario.querySelector('[type="submit"]');
        boton.disabled = true;
        try {
          const operacion = await solicitar("/api/operaciones", {
            method: "POST",
            auth: true,
            form: datos
          });
          mostrarComprobante(operacion);
          formulario.reset();
          contenedor.replaceChildren();
          crearFila();
          filtrarVentas();
          mostrarMensaje(document.getElementById("estadoOperacion"), "");
        } catch (error) {
          mostrarMensaje(document.getElementById("estadoOperacion"), error.message, true);
        } finally {
          boton.disabled = false;
        }
      });
    } catch (error) {
      mostrarMensaje(document.getElementById("estadoOperacion"), error.message, true);
    }
  }

  function mostrarComprobante(operacion) {
    const comprobante = document.getElementById("comprobante");
    comprobante.replaceChildren();
    comprobante.classList.remove("d-none");
    const titulo = document.createElement("h2");
    titulo.textContent = `Comprobante #${operacion.id} · ${operacion.tipo}`;
    const metadata = document.createElement("p");
    metadata.textContent = `${new Date(operacion.fecha).toLocaleString("es-CO")} · Registró: ${operacion.registradoPor}`;
    const tabla = document.createElement("table");
    tabla.className = "table table-bordered";
    const encabezado = document.createElement("thead");
    const filaEncabezado = document.createElement("tr");
    ["Material", "Kg", "Precio unitario", "Total"].forEach((textoEncabezado) => {
      const columna = document.createElement("th");
      columna.scope = "col";
      columna.textContent = textoEncabezado;
      filaEncabezado.append(columna);
    });
    encabezado.append(filaEncabezado);
    const cuerpo = document.createElement("tbody");
    operacion.renglones.forEach((renglon) => {
      const fila = document.createElement("tr");
      celda(fila, renglon.material);
      celda(fila, `${renglon.kilos} kg`);
      celda(fila, `${formatoCOP.format(renglon.precioKg)}/kg`);
      celda(fila, formatoCOP.format(renglon.totalCop));
      cuerpo.append(fila);
    });
    tabla.append(encabezado, cuerpo);
    const total = document.createElement("p");
    total.className = "h5";
    total.textContent = `Total: ${formatoCOP.format(operacion.totalCop)}`;
    const imprimir = document.createElement("button");
    imprimir.type = "button";
    imprimir.className = "btn btn-outline-success no-imprimir";
    imprimir.textContent = "Imprimir comprobante";
    imprimir.addEventListener("click", () => {
      document.body.classList.add("imprimir-comprobante");
      window.print();
    });
    window.addEventListener("afterprint", () => document.body.classList.remove("imprimir-comprobante"), { once: true });
    comprobante.append(titulo, metadata, tabla, total, imprimir);
  }

  async function iniciarAvisosPrecios() {
    let registroSW = null;
    if ("serviceWorker" in navigator) {
      try {
        registroSW = await navigator.serviceWorker.register("sw.js");
      } catch (error) {
        console.warn("Service Worker no disponible en este entorno:", error);
      }
    }
    if (!("Notification" in window)) return;
    try {
      if (Notification.permission === "default") await Notification.requestPermission();
      if (Notification.permission !== "granted") return;
      const consultarCambios = async () => {
        const lista = await solicitar("/api/materiales");
        const actualizaciones = Object.fromEntries(lista.map((m) => [m.id, m.actualizado]));
        const anterior = JSON.parse(localStorage.getItem("fechasMateriales") || "null");
        if (anterior) {
          lista.filter((m) => anterior[m.id] && anterior[m.id] !== m.actualizado)
            .forEach((m) => {
              const titulo = `${m.nombre} ahora a ${formatoCOP.format(m.precioKg)}/kg`;
              if (registroSW && typeof registroSW.showNotification === "function") {
                registroSW.showNotification(titulo, {
                  body: "Tarifa actualizada en Chatarrería",
                  icon: "img/logo-chatarreria.png",
                  tag: `precio-${m.id}`
                });
              } else {
                new Notification(titulo);
              }
            });
        }
        localStorage.setItem("fechasMateriales", JSON.stringify(actualizaciones));
      };
      await consultarCambios();
      window.setInterval(() => consultarCambios().catch((error) => console.error("No se pudieron revisar los precios:", error)), 60_000);
    } catch (error) {
      console.error("No se pudieron activar las notificaciones de precios:", error);
    }
  }

  document.addEventListener("DOMContentLoaded", () => {
    prepararMenu();
    cargarMateriales();
    configurarCotizador();
    configurarAcceso();
    cargarCotizaciones();
    cargarAdmin();
    configurarVendedores();
    configurarOperacion();
    iniciarAvisosPrecios();
  });
})();
