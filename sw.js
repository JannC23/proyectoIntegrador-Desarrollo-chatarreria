self.addEventListener("install", (event) => {
  event.waitUntil(self.skipWaiting());
});

self.addEventListener("activate", (event) => {
  event.waitUntil(self.clients.claim());
});

self.addEventListener("push", (event) => {
  let datos = {
    title: "Chatarrería · Actualización de precios",
    body: "Consulta las tarifas vigentes por kilogramo en el catálogo.",
    url: "precios.html"
  };

  if (event.data) {
    try {
      const recibido = event.data.json();
      datos = { ...datos, ...recibido };
    } catch {
      datos.body = event.data.text();
    }
  }

  event.waitUntil(
    self.registration.showNotification(datos.title, {
      body: datos.body,
      icon: "img/logo-chatarreria.png",
      tag: "chatarreria-precios",
      data: { url: datos.url }
    })
  );
});

self.addEventListener("notificationclick", (event) => {
  event.notification.close();
  const destino = event.notification.data?.url || "precios.html";
  event.waitUntil(self.clients.openWindow(destino));
});
