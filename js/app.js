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
    if (saludo && nombre && token()) {
      saludo.textContent = `${idioma() === "en" ? "Hi" : "Hola"}, ${nombre}`;
      saludo.classList.remove("d-none");
    }
    if (ingreso) ingreso.classList.toggle("d-none", Boolean(token()));
    if (registro) registro.classList.toggle("d-none", Boolean(token()));
    if (salir) salir.classList.toggle("d-none", !token());
    if (admin) admin.classList.toggle("d-none", rol !== "ADMIN" || !token());
    if (cotizaciones) cotizaciones.classList.toggle("d-none", !token());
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
      if (estado) mostrarMensaje(estado, "");
    } catch (error) {
      if (estado) mostrarMensaje(estado, error.message, true);
      else console.error(error);
    }
  }

  function configurarCotizador() {
    const formulario = document.getElementById("formCotizacion");
    if (!formulario) return;
    formulario.addEventListener("submit", async (evento) => {
      evento.preventDefault();
      const estado = document.getElementById("resultadoCotizacion");
      if (!token()) {
        if (estado) mostrarMensaje(estado, texto("quote.login"), true);
        irALogin();
        return;
      }
      const boton = formulario.querySelector('[type="submit"]');
      boton.disabled = true;
      try {
        const cotizacion = await solicitar("/api/cotizaciones", {
          method: "POST",
          auth: true,
          form: {
            materialId: formulario.elements.materialId.value,
            kilos: formulario.elements.kilos.value
          }
        });
        if (estado) {
          mostrarMensaje(estado,
            `${cotizacion.material}: ${cotizacion.kilos} kg × ${formatoCOP.format(cotizacion.precioKg)}/kg = ${formatoCOP.format(cotizacion.totalCop)} COP.`);
        }
      } catch (error) {
        if (estado && window.location.pathname.endsWith("login.html")) return;
        if (estado) mostrarMensaje(estado, error.message, true);
      } finally {
        boton.disabled = false;
      }
    });
  }

  function configurarAcceso() {
    const login = document.getElementById("formLogin");
    const registro = document.getElementById("formRegistro");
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
          const destinos = ["index.html", "precios.html", "mis-cotizaciones.html", "admin.html"];
          const destinoSolicitado = new URLSearchParams(window.location.search).get("next");
          window.location.href = destinos.includes(destinoSolicitado) ? destinoSolicitado : "index.html";
        } catch (error) {
          mostrarMensaje(mensaje, error.message, true);
        } finally {
          boton.disabled = false;
        }
      });
    }
    if (registro) {
      registro.addEventListener("submit", async (evento) => {
        evento.preventDefault();
        if (!registro.reportValidity()) return;
        const boton = registro.querySelector('[type="submit"]');
        boton.disabled = true;
        try {
          const datos = await solicitar("/api/auth/registro", {
            method: "POST",
            form: {
              nombre: registro.elements.nombre.value.trim(),
              email: registro.elements.email.value.trim(),
              password: registro.elements.password.value
            }
          });
          mostrarMensaje(mensaje, `${datos.nombre}, tu cuenta fue creada. Ya puedes iniciar sesión.`);
          registro.reset();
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
            precioManualKg: String(material.precioManualKg)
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
      const filasKilos = document.getElementById("filasKilosMaterial");
      filasKilos.replaceChildren();
      metricas.kilosPorMaterial.forEach((item) => {
        const fila = document.createElement("tr");
        celda(fila, item.material);
        celda(fila, `${item.kilos} kg`);
        filasKilos.append(fila);
      });
    } catch (error) {
      mostrarMensaje(document.getElementById("estadoAdmin"), error.message, true);
    }
  }

  async function iniciarAvisosPrecios() {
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
            .forEach((m) => new Notification(`${m.nombre} ahora a ${formatoCOP.format(m.precioKg)}/kg`));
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
    iniciarAvisosPrecios();
  });
})();
