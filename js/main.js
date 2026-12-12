// JavaScript compartido por todas las páginas.
document.addEventListener("DOMContentLoaded", () => {
  // Se conserva la prueba que tenía el equipo, sin romper las páginas
  // en las que el botón no existe. Se acepta el ID nuevo y el antiguo.
  const botonPrueba = document.getElementById("botonPrueba") || document.getElementById("boton Prueba");
  if (botonPrueba) {
    botonPrueba.addEventListener("click", () => alert("Hello World!"));
  }

  // Punto 4: mostrar y ocultar información adicional de los avances.
  const botonDetalles = document.getElementById("botonDetallesAvances");
  const detalles = document.getElementById("detallesAvances");
  if (botonDetalles && detalles) {
    botonDetalles.addEventListener("click", () => {
      const estaOculto = detalles.classList.contains("d-none");
      detalles.classList.toggle("d-none");
      botonDetalles.textContent = window.chatarreriaI18n
        ? window.chatarreriaI18n.t(estaOculto ? "progress.hide" : "progress.show")
        : estaOculto ? "Ocultar detalles" : "Mostrar detalles";
      botonDetalles.setAttribute("aria-expanded", String(estaOculto));
    });
  }

  // Contacto: validación básica del formulario.
  const formulario = document.getElementById("formContacto");
  if (formulario) {
    const regexCorreo = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;
    const regexNombre = /^[\p{L}][\p{L}\s'.-]*$/u;
    const traducir = (clave, respaldo) => window.chatarreriaI18n
      ? window.chatarreriaI18n.t(clave)
      : respaldo;

    // Cada campo tiene una función que devuelve el error ("" = válido).
    const reglas = {
      nombre: (v) => v.length < 3 ? traducir("contact.nameRequired", "Escribe tu nombre (mínimo 3 caracteres).")
        : !regexNombre.test(v) ? traducir("contact.nameFormat", "El nombre solo puede tener letras y espacios.") : "",
      correo: (v) => v === "" ? traducir("contact.emailRequired", "Escribe tu correo electrónico.")
        : !regexCorreo.test(v) ? traducir("contact.emailFormat", "Escribe un correo válido, por ejemplo nombre@correo.com.") : "",
      mensaje: (v) => v.length < 10 ? traducir("contact.messageMin", "El mensaje debe tener al menos 10 caracteres.") : ""
    };

    // Valida un campo y pinta el estado (verde/rojo + texto de error).
    const validarCampo = (campo) => {
      const error = reglas[campo.name](campo.value.trim());
      campo.classList.toggle("is-invalid", error !== "");
      campo.classList.toggle("is-valid", error === "");
      campo.parentElement.querySelector(".invalid-feedback").textContent = error;
      return error === "";
    };

    const campos = Object.keys(reglas).map((n) => formulario.elements[n]);
    const contador = document.getElementById("contadorMensaje");

    // Validación en vivo: solo después de que el usuario ya interactuó.
    campos.forEach((campo) => {
      campo.addEventListener("blur", () => validarCampo(campo));
      campo.addEventListener("input", () => {
        if (campo.classList.contains("is-invalid")) validarCampo(campo);
      });
    });
    formulario.elements["mensaje"].addEventListener("input", (e) => {
      contador.textContent = e.target.value.length;
    });

    formulario.addEventListener("submit", (evento) => {
      evento.preventDefault();
      const resultados = campos.map(validarCampo);
      if (resultados.includes(false)) {
        campos[resultados.indexOf(false)].focus();
        return;
      }
      const nombre = formulario.elements["nombre"].value.trim().split(" ")[0];
      document.getElementById("toastTexto").textContent =
        traducir("contact.thanks", "¡Gracias, {name}! Recibimos tu mensaje (envío simulado).").replace("{name}", nombre);
      bootstrap.Toast.getOrCreateInstance(document.getElementById("toastContacto")).show();
      formulario.reset();
      campos.forEach((c) => c.classList.remove("is-valid", "is-invalid"));
      contador.textContent = "0";
    });
  }

  // Mantener actualizado el año del pie de página.
  document.querySelectorAll(".anio-actual").forEach((el) => {
    el.textContent = new Date().getFullYear();
  });

  iniciarWidgetAccesibilidad();
});

function iniciarWidgetAccesibilidad() {
  if (document.getElementById("widgetAccesibilidad")) return;
  const CLAVE_STORAGE = "chatarreriaAccesibilidad";
  const defecto = {
    tamano: 100,
    contraste: false,
    grises: false,
    subrayado: false,
    legible: false
  };

  let estado = { ...defecto };
  try {
    const guardado = JSON.parse(localStorage.getItem(CLAVE_STORAGE) || "null");
    if (guardado && typeof guardado === "object") {
      estado = { ...defecto, ...guardado };
    }
  } catch {
    estado = { ...defecto };
  }

  const contenedor = document.createElement("aside");
  contenedor.id = "widgetAccesibilidad";
  contenedor.className = "widget-accesibilidad";
  contenedor.setAttribute("aria-label", "Herramientas de accesibilidad");

  const boton = document.createElement("button");
  boton.type = "button";
  boton.id = "botonAccesibilidad";
  boton.className = "acc-boton-flotante";
  boton.setAttribute("aria-label", "Abrir opciones de accesibilidad");
  boton.setAttribute("aria-expanded", "false");
  boton.setAttribute("aria-controls", "panelAccesibilidad");
  boton.innerHTML = `<svg width="26" height="26" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
    <circle cx="12" cy="4.5" r="2.2"></circle>
    <path d="M4.5 8.5h15a1 1 0 0 1 0 2h-4.7v3.2l2.1 6.1a1 1 0 0 1-1.9.65L12.8 14.8h-1.6L9 20.45a1 1 0 0 1-1.9-.65l2.1-6.1V10.5H4.5a1 1 0 0 1 0-2z"></path>
  </svg>`;

  const panel = document.createElement("div");
  panel.id = "panelAccesibilidad";
  panel.className = "acc-panel d-none";
  panel.setAttribute("role", "region");
  panel.setAttribute("aria-label", "Preferencias de accesibilidad");

  const titulo = document.createElement("h2");
  titulo.className = "acc-panel-titulo";
  titulo.textContent = "Accesibilidad";

  const filaTamano = document.createElement("div");
  filaTamano.className = "acc-fila-tamano";
  const btnMenor = document.createElement("button");
  btnMenor.type = "button";
  btnMenor.className = "btn btn-outline-success btn-sm";
  btnMenor.textContent = "A-";
  btnMenor.setAttribute("aria-label", "Reducir tamaño de texto");

  const etiquetaTamano = document.createElement("span");
  etiquetaTamano.id = "accTamanoValor";
  etiquetaTamano.className = "small fw-bold";

  const btnMayor = document.createElement("button");
  btnMayor.type = "button";
  btnMayor.className = "btn btn-outline-success btn-sm";
  btnMayor.textContent = "A+";
  btnMayor.setAttribute("aria-label", "Aumentar tamaño de texto");
  filaTamano.append(btnMenor, etiquetaTamano, btnMayor);

  const opciones = document.createElement("div");
  opciones.className = "acc-opciones";

  const crearToggle = (clave, texto) => {
    const btn = document.createElement("button");
    btn.type = "button";
    btn.className = "acc-opcion";
    btn.textContent = texto;
    btn.dataset.accClave = clave;
    btn.addEventListener("click", () => {
      estado[clave] = !estado[clave];
      aplicarEstado(texto + (estado[clave] ? " activado" : " desactivado"));
    });
    return btn;
  };

  const btnContraste = crearToggle("contraste", "Alto contraste");
  const btnGrises = crearToggle("grises", "Escala de grises");
  const btnSubrayado = crearToggle("subrayado", "Subrayar enlaces");
  const btnLegible = crearToggle("legible", "Fuente legible");
  opciones.append(btnContraste, btnGrises, btnSubrayado, btnLegible);

  const btnRestablecer = document.createElement("button");
  btnRestablecer.type = "button";
  btnRestablecer.className = "acc-restablecer";
  btnRestablecer.textContent = "Restablecer";

  const aviso = document.createElement("p");
  aviso.className = "visually-hidden";
  aviso.setAttribute("role", "status");
  aviso.setAttribute("aria-live", "polite");

  panel.append(titulo, filaTamano, opciones, btnRestablecer, aviso);
  contenedor.append(boton, panel);
  document.body.append(contenedor);

  const aplicarEstado = (mensajeAviso = "") => {
    const tamanoSeguro = Math.min(130, Math.max(90, Number(estado.tamano) || 100));
    estado.tamano = tamanoSeguro;
    document.documentElement.style.fontSize = `${tamanoSeguro}%`;
    document.documentElement.classList.toggle("acc-alto-contraste", Boolean(estado.contraste));
    document.documentElement.classList.toggle("acc-escala-grises", Boolean(estado.grises));
    document.documentElement.classList.toggle("acc-subrayar-enlaces", Boolean(estado.subrayado));
    document.documentElement.classList.toggle("acc-fuente-legible", Boolean(estado.legible));

    etiquetaTamano.textContent = `Texto ${tamanoSeguro}%`;
    btnMenor.disabled = tamanoSeguro <= 90;
    btnMayor.disabled = tamanoSeguro >= 130;
    [btnContraste, btnGrises, btnSubrayado, btnLegible].forEach((b) => {
      b.setAttribute("aria-pressed", String(Boolean(estado[b.dataset.accClave])));
    });
    if (mensajeAviso) aviso.textContent = mensajeAviso;
    try {
      localStorage.setItem(CLAVE_STORAGE, JSON.stringify(estado));
    } catch {
      // Ignorar si el almacenamiento local está bloqueado
    }
  };

  btnMenor.addEventListener("click", () => {
    estado.tamano = Math.max(90, estado.tamano - 10);
    aplicarEstado(`Tamaño de texto al ${estado.tamano}%`);
  });

  btnMayor.addEventListener("click", () => {
    estado.tamano = Math.min(130, estado.tamano + 10);
    aplicarEstado(`Tamaño de texto al ${estado.tamano}%`);
  });

  btnRestablecer.addEventListener("click", () => {
    estado = { ...defecto };
    aplicarEstado("Preferencias de accesibilidad restablecidas");
  });

  const alternarPanel = (abrir) => {
    const mostrar = typeof abrir === "boolean" ? abrir : panel.classList.contains("d-none");
    panel.classList.toggle("d-none", !mostrar);
    boton.setAttribute("aria-expanded", String(mostrar));
  };

  boton.addEventListener("click", () => alternarPanel());
  document.addEventListener("keydown", (evento) => {
    if (evento.key === "Escape" && !panel.classList.contains("d-none")) {
      alternarPanel(false);
      boton.focus();
    }
  });

  aplicarEstado();
}
