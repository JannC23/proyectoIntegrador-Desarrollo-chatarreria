(() => {
  const textos = {
    es: {
      "nav.home": "Inicio",
      "nav.prices": "Precios",
      "nav.about": "Nosotros",
      "nav.goals": "Objetivos",
      "nav.progress": "Avances",
      "nav.contact": "Contacto",
      "nav.login": "Iniciar sesión",
      "nav.register": "Registro",
      "nav.logout": "Cerrar sesión",
      "nav.admin": "Administración",
      "nav.myQuotes": "Mis cotizaciones",
      "nav.openMenu": "Abrir menú",
      "page.home": "Inicio | Chatarrería",
      "page.about": "Nosotros | Chatarrería",
      "page.goals": "Objetivos | Chatarrería",
      "page.progress": "Avances | Chatarrería",
      "page.contact": "Contacto | Chatarrería",
      "page.prices": "Precios y cotización | Chatarrería",
      "page.login": "Iniciar sesión | Chatarrería",
      "page.register": "Registro | Chatarrería",
      "page.quotes": "Mis cotizaciones | Chatarrería",
      "page.admin": "Administración | Chatarrería",
      "page.aboutHeading": "Nosotros",
      "page.goalsHeading": "Objetivos del proyecto",
      "page.progressHeading": "Desarrollo y avances",
      "home.heading": "Gestión de chatarrerías",
      "home.pricesHeading": "Consulta de precios",
      "home.inventoryHeading": "Control de inventarios",
      "prices.title": "Precios de materiales",
      "prices.intro": "Consulta cuánto paga la chatarrería por kilogramo. Los precios se expresan en pesos colombianos (COP).",
      "prices.material": "Material",
      "prices.category": "Categoría",
      "prices.price": "Precio de compra por kg",
      "prices.market": "Referencia internacional",
      "prices.updated": "Estado y actualización",
      "prices.marketInfo": "Actualizado con el mercado internacional",
      "prices.cacheInfo": "Precio del último día disponible",
      "prices.manualInfo": "Precio manual",
      "quote.title": "Cotiza tu material",
      "quote.intro": "Elige un material e indica su peso para conocer un valor aproximado.",
      "quote.material": "Material",
      "quote.choose": "Selecciona un material",
      "quote.kilos": "Peso (kg)",
      "quote.submit": "Calcular cotización",
      "quote.login": "Inicia sesión para guardar una cotización.",
      "auth.loginTitle": "Iniciar sesión",
      "auth.registerTitle": "Crear cuenta",
      "auth.name": "Nombre completo",
      "auth.email": "Correo electrónico",
      "auth.password": "Contraseña (mínimo 6 caracteres)",
      "auth.loginButton": "Ingresar",
      "auth.registerButton": "Crear cuenta",
      "auth.noAccount": "¿No tienes cuenta?",
      "auth.hasAccount": "¿Ya tienes cuenta?",
      "auth.openRegister": "Regístrate",
      "auth.openLogin": "Inicia sesión",
      "quotes.title": "Mis cotizaciones",
      "quotes.intro": "Consulta las cotizaciones que has guardado.",
      "admin.title": "Administración",
      "admin.materials": "Precios de materiales",
      "admin.users": "Usuarios registrados",
      "admin.quotes": "Cotizaciones realizadas",
      "admin.kilos": "Kilos cotizados",
      "admin.byMaterial": "Kilos cotizados por material",
      "admin.save": "Guardar",
      "admin.paymentPercent": "Porcentaje de pago (%)",
      "admin.manualPrice": "Precio manual por kg (COP)",
      "common.loading": "Cargando…",
      "common.retry": "Intenta de nuevo en unos momentos.",
      "common.date": "Actualizado",
      "common.loginNeeded": "Inicia sesión para continuar.",
      "contact.title": "Contacto",
      "contact.description": "¿Tienes preguntas o sugerencias sobre el proyecto? Escríbenos y el equipo revisará tu mensaje.",
      "contact.name": "Nombre",
      "contact.namePlaceholder": "Tu nombre completo",
      "contact.email": "Correo electrónico",
      "contact.emailPlaceholder": "nombre@correo.com",
      "contact.message": "Mensaje",
      "contact.messagePlaceholder": "Cuéntanos tu duda o sugerencia",
      "contact.send": "Enviar mensaje",
      "contact.thanks": "¡Gracias, {name}! Recibimos tu mensaje (envío simulado).",
      "contact.nameRequired": "Escribe tu nombre (mínimo 3 caracteres).",
      "contact.nameFormat": "El nombre solo puede tener letras y espacios.",
      "contact.emailRequired": "Escribe tu correo electrónico.",
      "contact.emailFormat": "Escribe un correo válido, por ejemplo nombre@correo.com.",
      "contact.messageMin": "El mensaje debe tener al menos 10 caracteres.",
      "progress.show": "Mostrar detalles",
      "progress.hide": "Ocultar detalles",
      "home.team": "Conoce nuestro equipo",
      "home.viewPrices": "Ver precios y cotizar",
      "quotes.material": "Material",
      "quotes.weight": "Peso",
      "quotes.price": "Precio por kg",
      "quotes.total": "Total",
      "quotes.date": "Fecha",
      "objective.one": "1. Organizar la información de materiales y precios",
      "objective.two": "2. Facilitar el registro de compras y ventas",
      "objective.three": "3. Mejorar el control del inventario",
      "objective.four": "4. Definir el acceso según el tipo de usuario",
      "objective.five": "5. Preparar el seguimiento de las transacciones",
      "carousel.slide1": "Diapositiva 1",
      "carousel.slide2": "Diapositiva 2",
      "carousel.slide3": "Diapositiva 3",
      "carousel.previous": "Anterior",
      "carousel.next": "Siguiente",
      "progress.pdf": "Ver actividad en PDF",
      "toast.close": "Cerrar"
    },
    en: {
      "nav.home": "Home",
      "nav.prices": "Prices",
      "nav.about": "About us",
      "nav.goals": "Goals",
      "nav.progress": "Progress",
      "nav.contact": "Contact",
      "nav.login": "Log in",
      "nav.register": "Sign up",
      "nav.logout": "Log out",
      "nav.admin": "Administration",
      "nav.myQuotes": "My quotes",
      "nav.openMenu": "Open menu",
      "page.home": "Home | Scrap Yard",
      "page.about": "About us | Scrap Yard",
      "page.goals": "Goals | Scrap Yard",
      "page.progress": "Progress | Scrap Yard",
      "page.contact": "Contact | Scrap Yard",
      "page.prices": "Prices and quote | Scrap Yard",
      "page.login": "Log in | Scrap Yard",
      "page.register": "Sign up | Scrap Yard",
      "page.quotes": "My quotes | Scrap Yard",
      "page.admin": "Administration | Scrap Yard",
      "page.aboutHeading": "About us",
      "page.goalsHeading": "Project goals",
      "page.progressHeading": "Development and progress",
      "home.heading": "Scrap yard management",
      "home.pricesHeading": "Price list",
      "home.inventoryHeading": "Inventory management",
      "prices.title": "Material prices",
      "prices.intro": "See what the scrap yard pays per kilogram. Prices are shown in Colombian pesos (COP).",
      "prices.material": "Material",
      "prices.category": "Category",
      "prices.price": "Purchase price per kg",
      "prices.market": "International reference",
      "prices.updated": "Status and update",
      "prices.marketInfo": "Updated using the international market",
      "prices.cacheInfo": "Price from the latest available day",
      "prices.manualInfo": "Manual price",
      "quote.title": "Get a quote",
      "quote.intro": "Choose a material and enter its weight for an estimated value.",
      "quote.material": "Material",
      "quote.choose": "Choose a material",
      "quote.kilos": "Weight (kg)",
      "quote.submit": "Calculate quote",
      "quote.login": "Log in to save a quote.",
      "auth.loginTitle": "Log in",
      "auth.registerTitle": "Create an account",
      "auth.name": "Full name",
      "auth.email": "Email address",
      "auth.password": "Password (at least 6 characters)",
      "auth.loginButton": "Log in",
      "auth.registerButton": "Create account",
      "auth.noAccount": "Don't have an account?",
      "auth.hasAccount": "Already have an account?",
      "auth.openRegister": "Sign up",
      "auth.openLogin": "Log in",
      "quotes.title": "My quotes",
      "quotes.intro": "Review your saved quotes.",
      "admin.title": "Administration",
      "admin.materials": "Material prices",
      "admin.users": "Registered users",
      "admin.quotes": "Quotes made",
      "admin.kilos": "Kilograms quoted",
      "admin.byMaterial": "Kilograms quoted by material",
      "admin.save": "Save",
      "admin.paymentPercent": "Payment percentage (%)",
      "admin.manualPrice": "Manual price per kg (COP)",
      "common.loading": "Loading…",
      "common.retry": "Try again in a moment.",
      "common.date": "Updated",
      "common.loginNeeded": "Log in to continue.",
      "contact.title": "Contact",
      "contact.description": "Have questions or suggestions about the project? Write to us and the team will review your message.",
      "contact.name": "Name",
      "contact.namePlaceholder": "Your full name",
      "contact.email": "Email address",
      "contact.emailPlaceholder": "name@email.com",
      "contact.message": "Message",
      "contact.messagePlaceholder": "Tell us your question or suggestion",
      "contact.send": "Send message",
      "contact.thanks": "Thanks, {name}! We received your message (demo submission).",
      "contact.nameRequired": "Enter your name (at least 3 characters).",
      "contact.nameFormat": "The name can only contain letters and spaces.",
      "contact.emailRequired": "Enter your email address.",
      "contact.emailFormat": "Enter a valid email address, for example name@email.com.",
      "contact.messageMin": "The message must be at least 10 characters.",
      "progress.show": "Show details",
      "progress.hide": "Hide details",
      "home.team": "Meet the team",
      "home.viewPrices": "View prices and get a quote",
      "quotes.material": "Material",
      "quotes.weight": "Weight",
      "quotes.price": "Price per kg",
      "quotes.total": "Total",
      "quotes.date": "Date",
      "objective.one": "1. Organize material and price information",
      "objective.two": "2. Facilitate purchase and sales records",
      "objective.three": "3. Improve inventory control",
      "objective.four": "4. Define access by user type",
      "objective.five": "5. Prepare transaction tracking",
      "carousel.slide1": "Slide 1",
      "carousel.slide2": "Slide 2",
      "carousel.slide3": "Slide 3",
      "carousel.previous": "Previous",
      "carousel.next": "Next",
      "progress.pdf": "View activity PDF",
      "toast.close": "Close"
    }
  };

  let idioma = localStorage.getItem("chatarreriaIdioma") || "es";
  if (!textos[idioma]) idioma = "es";

  function aplicar() {
    document.documentElement.lang = idioma;
    document.querySelectorAll("[data-i18n]").forEach((elemento) => {
      const texto = textos[idioma][elemento.dataset.i18n];
      if (texto) elemento.textContent = texto;
    });
    document.querySelectorAll("[data-i18n-placeholder]").forEach((elemento) => {
      const texto = textos[idioma][elemento.dataset.i18nPlaceholder];
      if (texto) elemento.setAttribute("placeholder", texto);
    });
    document.querySelectorAll("[data-i18n-title]").forEach((elemento) => {
      const texto = textos[idioma][elemento.dataset.i18nTitle];
      if (texto) elemento.setAttribute("title", texto);
    });
    document.querySelectorAll("[data-i18n-aria-label]").forEach((elemento) => {
      const texto = textos[idioma][elemento.dataset.i18nAriaLabel];
      if (texto) elemento.setAttribute("aria-label", texto);
    });
    const pagina = document.querySelector("[data-page-title]");
    if (pagina && textos[idioma][pagina.dataset.pageTitle]) {
      document.title = textos[idioma][pagina.dataset.pageTitle];
    }
    const boton = document.getElementById("cambiarIdioma");
    if (boton) {
      boton.textContent = idioma.toUpperCase();
      boton.setAttribute("aria-label", idioma === "es" ? "Change language to English" : "Cambiar idioma a español");
    }
  }

  document.addEventListener("DOMContentLoaded", () => {
    aplicar();
    const boton = document.getElementById("cambiarIdioma");
    if (boton) {
      boton.addEventListener("click", () => {
        idioma = idioma === "es" ? "en" : "es";
        localStorage.setItem("chatarreriaIdioma", idioma);
        aplicar();
      });
    }
  });

  window.chatarreriaI18n = {
    t: (clave) => textos[idioma][clave] || textos.es[clave] || clave,
    idioma: () => idioma
  };
})();
